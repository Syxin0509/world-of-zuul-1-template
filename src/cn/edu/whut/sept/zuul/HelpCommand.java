package cn.edu.whut.sept.zuul;

/**
 * help 命令处理器：打印游戏帮助与当前可用命令列表。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class HelpCommand implements CommandHandler
{
    /**
     * 输出帮助信息。命令列表由注册表动态生成，避免命令增加后帮助文本遗漏。
     *
     * @param command 被解析的命令
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around the campus.");
        System.out.println();
        System.out.println("Your command words are:");
        System.out.println(game.getParser().getCommandList());
        return false;
    }
}
