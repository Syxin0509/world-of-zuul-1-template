package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Set;

/**
 * 表示游戏地图中的一个房间（位置）。
 * <p>
 * 房间保存自身描述、通往其他房间的出口（方向名 → 房间），
 * 以及放置在房间内的物品。出口与物品均用哈希表存储，
 * 以便在不修改本类接口的前提下支持任意数量的方向和物品。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Room
{
    /** 房间描述。 */
    private final String description;

    /** 出口映射：方向名 → 相邻房间。 */
    private final HashMap<String, Room> exits;

    /** 房间内的物品，键为物品名称。 */
    private final HashMap<String, Item> items;

    /**
     * 创建一个描述指定、初始没有出口和物品的房间。
     *
     * @param description 房间描述，例如 "in a computing lab"
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new HashMap<>();
    }

    /**
     * 设置某一方向的出口。
     *
     * @param direction 方向名，如 "north"
     * @param neighbor 该方向通往的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取某一方向上的房间。
     *
     * @param direction 方向名
     * @return 对应房间；该方向没有出口时返回 null
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 向房间内添加一件物品。
     *
     * @param item 要放置的物品
     */
    public void addItem(Item item)
    {
        items.put(item.getName(), item);
    }

    /**
     * 按名称取出并移除房间内的物品。
     *
     * @param itemName 物品名称
     * @return 被移除的物品；不存在时返回 null
     */
    public Item removeItem(String itemName)
    {
        return items.remove(itemName);
    }

    /**
     * 按名称查看房间内的物品，不移除。
     *
     * @param itemName 物品名称
     * @return 对应物品；不存在时返回 null
     */
    public Item getItem(String itemName)
    {
        return items.get(itemName);
    }

    /**
     * @return 房间内所有物品
     */
    public HashMap<String, Item> getItems()
    {
        return items;
    }

    /**
     * @return 房间内物品的名称集合
     */
    public Set<String> getItemNames()
    {
        return items.keySet();
    }

    /**
     * @return 房间的简短描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回房间的完整描述，包含位置描述、出口和室内物品清单。
     *
     * @return 房间长描述字符串
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n"
                + getExitString() + "\n"
                + getItemString();
    }

    /**
     * 拼接所有出口方向名。
     *
     * @return 形如 "Exits: north west" 的字符串
     */
    private String getExitString()
    {
        StringBuilder returnString = new StringBuilder("Exits:");
        for (String exit : exits.keySet()) {
            returnString.append(" ").append(exit);
        }
        return returnString.toString();
    }

    /**
     * 拼接房间内的物品清单及总重量；没有物品时给出提示。
     *
     * @return 物品描述字符串
     */
    private String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: (none)";
        }
        StringBuilder builder = new StringBuilder("Items:");
        int total = 0;
        for (Item item : items.values()) {
            builder.append(" ").append(item.getName());
            total += item.getWeight();
        }
        builder.append("  (total weight: ").append(total).append(")");
        return builder.toString();
    }
}
