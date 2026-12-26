package cn.edu.whut.sept.zuul;

/**
 * 单元测试（零第三方依赖，使用 JDK 原生断言）。
 * <p>
 * 覆盖房间出口与物品、玩家负重、命令注册表、移动与回退、拾取/丢弃/食用魔法饼干
 * 等核心逻辑。运行方式见 REPORT.md 中“单元测试”一节。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class ZuulTest
{
    /** 已通过的断言计数。 */
    private static int passed = 0;

    /**
     * 断言条件成立；不成立时抛出异常并终止测试。
     *
     * @param cond 待验证条件
     * @param message 失败时的提示信息
     */
    private static void check(boolean cond, String message)
    {
        if (cond) {
            passed++;
        } else {
            throw new AssertionError("测试失败: " + message);
        }
    }

    /**
     * 测试入口，依次执行各组用例。
     *
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args)
    {
        testRoom();
        testPlayer();
        testRegistry();
        testGameMovementAndBack();
        testTakeDropEat();
        testOverweightTakeRejected();
        testDropAndTakeAgain();
        testBackMultipleTimes();
        testUnknownCommandAndNoExit();
        testQuitCommand();
        testMissingSecondWord();
        testNormalize();
        testUpperCaseCommand();
        System.out.println("全部测试通过，共 " + passed + " 项断言。");
    }

    /** 测试房间的出口与物品存取。 */
    private static void testRoom()
    {
        Room a = new Room("room A");
        Room b = new Room("room B");
        a.setExit("east", b);

        check(a.getExit("east") == b, "应能取到 east 方向的房间");
        check(a.getExit("west") == null, "west 方向应无出口");

        Item book = new Item("book", "an old book", 10, true);
        a.addItem(book);
        check(a.getItem("book") == book, "房间内应存在 book");
        check(a.removeItem("book") == book, "应能移除 book");
        check(a.getItem("book") == null, "移除后房间内应无 book");
    }

    /** 测试玩家负重计算、拾取限制与容量提升。 */
    private static void testPlayer()
    {
        Room start = new Room("start");
        Player player = new Player("Tom", start, 100);

        Item light = new Item("light", "a small lamp", 30, true);
        Item heavy = new Item("heavy", "a heavy box", 80, true);

        check(player.canCarry(light), "初始应能携带 light");
        player.addItem(light);
        check(player.inventoryWeight() == 30, "背包总重应为 30");
        check(!player.canCarry(heavy), "30+80 超出上限，不应再携带 heavy");

        player.increaseCapacity(50);
        check(player.getMaxWeight() == 150, "食用增益后上限应为 150");
        check(player.canCarry(heavy), "增益后应能携带 heavy");
        check(player.removeItem("light") == light, "应能从背包移除 light");
    }

    /** 测试命令注册表的注册、查找与识别。 */
    private static void testRegistry()
    {
        CommandRegistry registry = new CommandRegistry();
        registry.register("go", new GoCommand());

        check(registry.isCommand("go"), "go 应已注册");
        check(registry.getHandler("go") instanceof GoCommand, "go 对应处理器类型正确");
        check(!registry.isCommand("fly"), "fly 应未注册");
    }

    /** 测试移动、历史记录与 back 逐层回退。 */
    private static void testGameMovementAndBack()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        new GoCommand().execute(new Command("go", "east"), game);
        check(game.getCurrentRoom() != start, "移动后应离开初始房间");
        check(game.hasHistory(), "移动后应存在历史记录");

        new BackCommand().execute(new Command("back", null), game);
        check(game.getCurrentRoom() == start, "back 后应回到初始房间");
        check(!game.hasHistory(), "回到起点后历史应为空");
    }

    /** 测试拾取、不可拾取物品、丢弃与食用魔法饼干。 */
    private static void testTakeDropEat()
    {
        Game game = new Game();
        Player player = game.getPlayer();

        // 从初始房间向西进入 pub，拾取魔法饼干
        new GoCommand().execute(new Command("go", "west"), game);
        check(game.getCurrentRoom().getItem("cookie") != null, "pub 内应有魔法饼干");

        new TakeCommand().execute(new Command("take", "cookie"), game);
        check(player.getItem("cookie") != null, "拾取后应携带 cookie");
        check(game.getCurrentRoom().getItem("cookie") == null, "拾取后房间内应无 cookie");

        // 食用魔法饼干，负重上限提升
        int oldLimit = player.getMaxWeight();
        new EatCommand().execute(new Command("eat", "cookie"), game);
        check(player.getItem("cookie") == null, "食用后背包内应无 cookie");
        check(player.getMaxWeight() == oldLimit + 50, "食用后负重上限应增加 50");

        // 回到 lab，laptop 为不可拾取物品
        new GoCommand().execute(new Command("go", "east"), game); // pub -> outside
        new GoCommand().execute(new Command("go", "south"), game); // outside -> lab
        new TakeCommand().execute(new Command("take", "laptop"), game);
        check(player.getItem("laptop") == null, "不可拾取物品不应进入背包");
    }

    /** 测试超重物品拾取被拒绝：背包重量不增加，物品留在房间。 */
    private static void testOverweightTakeRejected()
    {
        Game game = new Game();
        Player player = game.getPlayer();
        Room room = game.getCurrentRoom();

        Item lamp = new Item("lamp", "a small lamp", 30, true);
        Item box = new Item("box", "a heavy box", 80, true);
        room.addItem(lamp);
        room.addItem(box);

        new TakeCommand().execute(new Command("take", "lamp"), game);
        check(player.getItem("lamp") != null, "应能拾取较轻的 lamp");

        // 30 + 80 = 110，超出负重上限 100，超重物品不应进入背包
        new TakeCommand().execute(new Command("take", "box"), game);
        check(player.getItem("box") == null, "超重物品不应进入背包");
        check(player.inventoryWeight() == 30, "背包总重应仍为 30");
        check(room.getItem("box") != null, "超重物品应留在房间内");
    }

    /** 测试丢弃后物品回到房间，并可再次拾取。 */
    private static void testDropAndTakeAgain()
    {
        Game game = new Game();
        Player player = game.getPlayer();

        new GoCommand().execute(new Command("go", "west"), game);
        new TakeCommand().execute(new Command("take", "cookie"), game);
        check(player.getItem("cookie") != null, "拾取后应携带 cookie");

        new DropCommand().execute(new Command("drop", "cookie"), game);
        check(player.getItem("cookie") == null, "丢弃后背包内应无 cookie");
        check(game.getCurrentRoom().getItem("cookie") != null, "丢弃后房间内应重新出现 cookie");

        new TakeCommand().execute(new Command("take", "cookie"), game);
        check(player.getItem("cookie") != null, "丢弃后应能再次拾取 cookie");
    }

    /** 测试连续多次 back 可逐层退回起点，历史为空时再回退返回 null。 */
    private static void testBackMultipleTimes()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        new GoCommand().execute(new Command("go", "east"), game);
        new GoCommand().execute(new Command("go", "west"), game);
        new GoCommand().execute(new Command("go", "east"), game);

        new BackCommand().execute(new Command("back", null), game);
        new BackCommand().execute(new Command("back", null), game);
        new BackCommand().execute(new Command("back", null), game);
        check(game.getCurrentRoom() == start, "连续三次 back 后应回到起点");
        check(!game.hasHistory(), "回到起点后历史栈应为空");
        check(game.goBack() == null, "历史为空时再回退应返回 null");
    }

    /** 测试未知命令识别，以及朝不存在的出口移动时位置不变。 */
    private static void testUnknownCommandAndNoExit()
    {
        Game game = new Game();
        Room start = game.getCurrentRoom();

        Command unknown = new Command(null, "xyz");
        check(unknown.isUnknown(), "无法识别的命令应标记为未知");

        new GoCommand().execute(new Command("go", "north"), game);
        check(game.getCurrentRoom() == start, "无出口方向不应改变当前房间");
    }

    /** 测试 quit 命令：无参数请求退出，附带多余参数时不退出。 */
    private static void testQuitCommand()
    {
        check(new QuitCommand().execute(new Command("quit", null), new Game()),
                "无参数的 quit 应返回退出标志");
        check(!new QuitCommand().execute(new Command("quit", "now"), new Game()),
                "带第二词的 quit 不应退出");
    }

    /** 测试缺少第二词的命令只给出提示，不抛出异常。 */
    private static void testMissingSecondWord()
    {
        Game game = new Game();
        new TakeCommand().execute(new Command("take", null), game);
        new DropCommand().execute(new Command("drop", null), game);
        new GoCommand().execute(new Command("go", null), game);
        check(true, "缺少第二词的命令未抛出异常");
    }

    /** 测试输入归一化：去首尾空白、转小写、null 与纯空白处理。 */
    private static void testNormalize()
    {
        check("go".equals(Parser.normalize("  Go  ")), "首尾空白应去除并转为小写");
        check("east".equals(Parser.normalize("EAST")), "大写命令词应转为小写");
        check("cookie".equals(Parser.normalize("Cookie")), "大写物品名应转为小写");
        check(Parser.normalize(null) == null, "null 输入应返回 null");
        check(Parser.normalize("   ") == null, "纯空白输入应返回 null");
    }

    /** 测试大小写混合的方向与物品名经归一后仍能被正确识别。 */
    private static void testUpperCaseCommand()
    {
        Game game = new Game();
        Player player = game.getPlayer();

        new GoCommand().execute(
                new Command(Parser.normalize("GO"), Parser.normalize("WEST")), game);
        check(game.getCurrentRoom().getItem("cookie") != null, "大写方向应能移动到 pub");

        new TakeCommand().execute(
                new Command("take", Parser.normalize("COOKIE")), game);
        check(player.getItem("cookie") != null, "大写物品名应能拾取 cookie");
    }
}
