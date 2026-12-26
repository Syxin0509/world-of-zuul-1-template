package cn.edu.whut.sept.zuul;

import java.util.Locale;
import java.util.Scanner;

/**
 * 命令解析器。
 * <p>
 * 从标准输入读取一行文本，拆分为至多两个词，并向 {@link CommandRegistry}
 * 查询第一个词是否为有效命令词，最终封装成 {@link Command} 对象返回。
 * 解析器只负责拆分与校验，不关心命令的具体执行逻辑。
 *
 * @author Michael Kölling and David J. Barnes
 * @version 2.0
 */
public class Parser
{
    /** 命令注册表，用于校验命令词是否有效。 */
    private final CommandRegistry registry;

    /** 读取终端输入的扫描器。 */
    private final Scanner reader;

    /**
     * 创建解析器。
     *
     * @param registry 命令注册表
     */
    public Parser(CommandRegistry registry)
    {
        this.registry = registry;
        this.reader = new Scanner(System.in);
    }

    /**
     * 读取并解析一条用户命令。
     *
     * @return 解析得到的命令；命令词无效时命令词为 null
     */
    public Command getCommand()
    {
        String word1 = null;
        String word2 = null;

        System.out.print("> ");
        String inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if (tokenizer.hasNext()) {
            word1 = normalize(tokenizer.next());
            if (tokenizer.hasNext()) {
                word2 = normalize(tokenizer.next());
            }
        }

        if (word1 != null && registry.isCommand(word1)) {
            return new Command(word1, word2);
        }
        return new Command(null, word2);
    }

    /**
     * 归一化用户输入的单个词：去除首尾空白并统一转为小写。
     * <p>
     * 注册表命令词、地图方向与物品名均以小写存储，归一化后可保证
     * 大小写与首尾空白不影响命令识别。
     *
     * @param raw 原始输入词，可能为 null
     * @return 归一化后的词；原始为 null 或仅含空白时返回 null
     */
    static String normalize(String raw)
    {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    /**
     * 获取所有有效命令词的空格分隔列表。
     *
     * @return 命令词列表字符串
     */
    public String getCommandList()
    {
        return String.join(" ", registry.allCommands());
    }
}
