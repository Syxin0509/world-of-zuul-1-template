package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * “World-of-Zuul”游戏的主控类。
 * <p>
 * 负责创建并初始化房间、玩家与命令注册表，进入主命令循环：反复读取用户输入、
 * 通过注册表分派给对应命令处理器执行，直到收到退出命令。
 * <p>
 * 本类只承担流程编排职责；具体命令的行为由各 {@link CommandHandler} 实现，
 * 玩家状态由 {@link Player} 维护，房间与物品由 {@link Room}、{@link Item} 维护，
 * 以保持较低的耦合度与较高的内聚度。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Game
{
    /** 命令解析器。 */
    private final Parser parser;

    /** 当前玩家。 */
    private final Player player;

    /** 命令注册表。 */
    private final CommandRegistry registry;

    /** 历史房间栈，供 back 命令逐层回退。 */
    private final Deque<Room> history;

    /**
     * 创建游戏：构建地图、玩家与命令注册表，并初始化解析器。
     */
    public Game()
    {
        registry = new CommandRegistry();
        history = new ArrayDeque<>();
        Room startRoom = buildRooms();
        player = new Player("Explorer", startRoom, 100);
        registerCommands();
        parser = new Parser(registry);
    }

    /**
     * 创建所有房间、出口与物品，并返回玩家的初始房间。
     *
     * @return 玩家出生房间
     */
    private Room buildRooms()
    {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        // 连接出口
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 放置物品
        theater.addItem(new Item("leaflet", "a folded lecture leaflet", 50, true));
        lab.addItem(new Item("laptop", "a fixed lab laptop that cannot be taken away", 800, false));
        office.addItem(new Item("key", "a small brass key", 20, true));
        pub.addItem(new Item("cookie", "a magic cookie that boosts carrying capacity", 10, true, true));

        // 玩家初始负重上限为 100
        return outside;
    }

    /**
     * 向注册表注册所有命令处理器。新增命令只需在此追加一行注册。
     */
    private void registerCommands()
    {
        registry.register("go", new GoCommand());
        registry.register("help", new HelpCommand());
        registry.register("quit", new QuitCommand());
        registry.register("look", new LookCommand());
        registry.register("back", new BackCommand());
        registry.register("take", new TakeCommand());
        registry.register("drop", new DropCommand());
        registry.register("items", new ItemsCommand());
        registry.register("eat", new EatCommand());
    }

    /**
     * 游戏主控循环：反复读取并执行命令，直到请求退出。
     */
    public void play()
    {
        printWelcome();

        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 分派并执行一条命令。
     *
     * @param command 待处理的命令
     * @return true 表示请求退出游戏
     */
    private boolean processCommand(Command command)
    {
        if (command.isUnknown()) {
            // 纯空白输入静默回到命令循环；带词的未知命令才给出提示
            if (command.hasSecondWord()) {
                System.out.println("I don't know what you mean...");
            }
            return false;
        }
        CommandHandler handler = registry.getHandler(command.getCommandWord());
        return handler.execute(command, this);
    }

    /**
     * 输出欢迎信息与初始位置描述。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a text adventure on campus.");
        System.out.println("Type 'help' if you need to see the command list.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    // ---- 供命令处理器使用的上下文访问与操作方法 ----

    /**
     * @return 当前玩家对象
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * @return 当前所在房间
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * @return 命令解析器
     */
    public Parser getParser()
    {
        return parser;
    }

    /**
     * 将玩家移动到指定房间，并把移动前的房间压入历史栈。
     *
     * @param nextRoom 目标房间
     */
    public void moveTo(Room nextRoom)
    {
        history.push(player.getCurrentRoom());
        player.setCurrentRoom(nextRoom);
    }

    /**
     * 沿历史栈回退到上一个房间。回退本身不会再压入历史栈。
     *
     * @return 回退到的房间；没有历史可回退时返回 null
     */
    public Room goBack()
    {
        if (history.isEmpty()) {
            return null;
        }
        Room previous = history.pop();
        player.setCurrentRoom(previous);
        return previous;
    }

    /**
     * @return 是否存在可回退的历史房间
     */
    public boolean hasHistory()
    {
        return !history.isEmpty();
    }
}
