package cn.edu.whut.sept.zuul;

/**
 * take 命令处理器：把当前房间内指定物品拾起到玩家背包。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class TakeCommand implements CommandHandler
{
    /**
     * 校验物品存在、可拾取且未超过负重上限后，完成拾取。
     *
     * @param command 被解析的命令，第二词为物品名称
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String itemName = command.getSecondWord();
        Room room = game.getCurrentRoom();
        Item item = room.getItem(itemName);

        if (item == null) {
            System.out.println("There is no such item here.");
            return false;
        }
        if (!item.isCanPickUp()) {
            System.out.println("This item cannot be picked up.");
            return false;
        }

        Player player = game.getPlayer();
        if (!player.canCarry(item)) {
            System.out.println("That is too heavy to carry. Current weight: "
                    + player.inventoryWeight() + ", limit: " + player.getMaxWeight() + ".");
            return false;
        }

        room.removeItem(itemName);
        player.addItem(item);
        System.out.println("You took the " + itemName + ".");
        return false;
    }
}
