package cn.edu.whut.sept.zuul;

import java.util.HashMap;

/**
 * items 命令处理器：列出当前房间内与玩家背包中的物品及各自总重量。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class ItemsCommand implements CommandHandler
{
    /**
     * 分别打印房间物品与背包物品清单及重量。
     *
     * @param command 被解析的命令（本命令不使用第二词）
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();

        System.out.println("Items in this room:");
        printItems(room.getItems());

        System.out.println("Items you are carrying:");
        printItems(player.getInventory());

        System.out.println("Carrying weight: " + player.inventoryWeight()
                + " / " + player.getMaxWeight());
        return false;
    }

    /**
     * 打印一组物品清单及其总重量。
     *
     * @param items 物品映射（键为物品名）
     */
    private void printItems(HashMap<String, Item> items)
    {
        if (items.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        int total = 0;
        for (Item item : items.values()) {
            System.out.println("  - " + item);
            total += item.getWeight();
        }
        System.out.println("  total weight: " + total);
    }
}
