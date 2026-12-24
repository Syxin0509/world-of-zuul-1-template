package cn.edu.whut.sept.zuul;

/**
 * 表示游戏中的一件物品。
 * <p>
 * 物品拥有一个简短名称（用于在命令中指代，如 book）、一段描述、
 * 重量（用于判断玩家能否携带），以及是否可被拾取、是否为魔法饼干等属性。
 * 物品被放置在房间中，或由玩家随身携带。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class Item
{
    /** 简短名称，命令中用它指代物品。 */
    private final String name;

    /** 对物品的详细描述。 */
    private final String description;

    /** 物品重量（单位由游戏约定，用于负重计算）。 */
    private final int weight;

    /** 是否可以被玩家拾取。 */
    private final boolean canPickUp;

    /** 是否为魔法饼干（食用后可提升玩家负重上限）。 */
    private final boolean magic;

    /**
     * 创建一件普通物品。
     *
     * @param name        物品简短名称
     * @param description 物品描述
     * @param weight      物品重量
     * @param canPickUp   是否可被拾取
     */
    public Item(String name, String description, int weight, boolean canPickUp)
    {
        this(name, description, weight, canPickUp, false);
    }

    /**
     * 创建一件物品，可指定是否为魔法饼干。
     *
     * @param name        物品简短名称
     * @param description 物品描述
     * @param weight      物品重量
     * @param canPickUp   是否可被拾取
     * @param magic       是否为魔法饼干
     */
    public Item(String name, String description, int weight, boolean canPickUp, boolean magic)
    {
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.canPickUp = canPickUp;
        this.magic = magic;
    }

    /**
     * @return 物品简短名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * @return 物品重量
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * @return 是否可被拾取
     */
    public boolean isCanPickUp()
    {
        return canPickUp;
    }

    /**
     * @return 是否为魔法饼干
     */
    public boolean isMagic()
    {
        return magic;
    }

    /**
     * 返回物品的完整描述字符串。
     *
     * @return 形如 "book (an old book, 1200)" 的描述
     */
    public String toString()
    {
        return name + " (" + description + ", " + weight + ")";
    }
}
