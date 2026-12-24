package cn.edu.whut.sept.zuul;

/**
 * quit 命令处理器：请求退出游戏。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class QuitCommand implements CommandHandler
{
    /**
     * 若命令附带多余第二词，则提示并取消退出；否则返回退出标志。
     *
     * @param command 被解析的命令
     * @param game    当前游戏对象
     * @return 确认退出时返回 true
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        if (command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
