package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Set;

/**
 * 命令注册表。
 * <p>
 * 维护命令词与其对应处理器之间的映射，是游戏中所有有效命令词的唯一来源。
 * 解析器据此判断命令是否有效，主控类据此分派命令。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class CommandRegistry
{
    /** 命令词 → 命令处理器。 */
    private final HashMap<String, CommandHandler> handlers = new HashMap<>();

    /**
     * 注册一条命令。
     *
     * @param commandWord 命令词，如 "go"
     * @param handler     对应的处理器
     */
    public void register(String commandWord, CommandHandler handler)
    {
        handlers.put(commandWord, handler);
    }

    /**
     * 查找命令词对应的处理器。
     *
     * @param commandWord 命令词
     * @return 对应处理器；未注册时返回 null
     */
    public CommandHandler getHandler(String commandWord)
    {
        return handlers.get(commandWord);
    }

    /**
     * @return 所有已注册命令词的集合
     */
    public Set<String> allCommands()
    {
        return handlers.keySet();
    }

    /**
     * 判断命令词是否已注册。
     *
     * @param commandWord 命令词
     * @return 已注册返回 true
     */
    public boolean isCommand(String commandWord)
    {
        return handlers.containsKey(commandWord);
    }
}
