package cn.edu.whut.sept.zuul;

/**
 * 表示一条被解析出来的游戏命令。
 * <p>
 * 一条命令由一个命令词（如 go、help、take）和一个可选的第二词
 * （如方向名、物品名）组成。若命令词无法被识别，则命令词为 {@code null}。
 * 该类是不可变的值对象，只提供读取属性的访问器。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Command
{
    /** 命令词；无法识别时为 null。 */
    private final String commandWord;

    /** 命令的第二词；没有时为 null。 */
    private final String secondWord;

    /**
     * 创建一条命令。
     *
     * @param firstWord   识别出的命令词，无法识别时传 null
     * @param secondWord  命令的第二词，没有时传 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     *
     * @return 命令词；无法识别的命令返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取命令的第二词。
     *
     * @return 第二词；不存在时返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该命令是否无法被识别。
     *
     * @return 命令词为 null 时返回 true
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二词。
     *
     * @return 存在第二词时返回 true
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
