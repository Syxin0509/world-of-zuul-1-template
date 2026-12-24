package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Set;

/**
 * 表示游戏中的玩家。
 * <p>
 * 玩家负责保存自身姓名、当前所在房间、随身携带的物品以及负重上限。
 * 把这些与玩家相关的状态集中到本类，而不是放在主控类 {@link Game} 中，
 * 遵循责任驱动设计原则：谁的数据由谁负责。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class Player
{
    /** 玩家姓名。 */
    private final String name;

    /** 当前所在房间。 */
    private Room currentRoom;

    /** 随身携带的物品，键为物品名称。 */
    private final HashMap<String, Item> inventory;

    /** 可携带物品的总重量上限。 */
    private int maxWeight;

    /**
     * 创建玩家。
     *
     * @param name       玩家姓名
     * @param startRoom  初始房间
     * @param maxWeight  初始负重上限
     */
    public Player(String name, Room startRoom, int maxWeight)
    {
        this.name = name;
        this.currentRoom = startRoom;
        this.maxWeight = maxWeight;
        this.inventory = new HashMap<>();
    }

    /**
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return 当前所在房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家当前所在房间。
     *
     * @param room 新的房间
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    /**
     * 计算当前已携带物品的总重量。
     *
     * @return 总重量
     */
    public int inventoryWeight()
    {
        int total = 0;
        for (Item item : inventory.values()) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断在现有负重基础上，是否还能再携带指定物品。
     *
     * @param item 待判断的物品
     * @return 不超过负重上限时返回 true
     */
    public boolean canCarry(Item item)
    {
        return inventoryWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 将物品放入背包。调用前应先用 {@link #canCarry(Item)} 判断负重。
     *
     * @param item 要携带的物品
     */
    public void addItem(Item item)
    {
        inventory.put(item.getName(), item);
    }

    /**
     * 按名称取出并移除背包中的物品。
     *
     * @param itemName 物品名称
     * @return 被移除的物品；不存在时返回 null
     */
    public Item removeItem(String itemName)
    {
        return inventory.remove(itemName);
    }

    /**
     * 按名称查看背包中的物品，不移除。
     *
     * @param itemName 物品名称
     * @return 对应物品；不存在时返回 null
     */
    public Item getItem(String itemName)
    {
        return inventory.get(itemName);
    }

    /**
     * @return 背包中所有物品的名称集合
     */
    public Set<String> getItemNames()
    {
        return inventory.keySet();
    }

    /**
     * @return 背包中的物品集合（只读视图语义，供展示使用）
     */
    public HashMap<String, Item> getInventory()
    {
        return inventory;
    }

    /**
     * 提升负重上限（食用魔法饼干时调用）。
     *
     * @param amount 增加的负重上限
     */
    public void increaseCapacity(int amount)
    {
        this.maxWeight += amount;
    }

    /**
     * @return 当前负重上限
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }
}
