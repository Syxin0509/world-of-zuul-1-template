package cn.edu.whut.sept.zuul;

/**
 * drop 命令处理器：把玩家背包中指定物品丢弃到当前房间。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class DropCommand implements CommandHandler
{
    /**
     * 校验背包中存在该物品后，将其放回当前房间。
     *
     * @param command 被解析的命令，第二词为物品名称
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Player player = game.getPlayer();
        Item item = player.getItem(itemName);

        if (item == null) {
            System.out.println("You are not carrying that.");
            return false;
        }

        player.removeItem(itemName);
        game.getCurrentRoom().addItem(item);
        System.out.println("You dropped the " + itemName + ".");
        return false;
    }
}
