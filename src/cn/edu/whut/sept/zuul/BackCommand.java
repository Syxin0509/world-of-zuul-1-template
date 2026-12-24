package cn.edu.whut.sept.zuul;

/**
 * back 命令处理器：沿历史记录逐层回退到上一个房间。
 * <p>
 * 历史房间由 {@link Game} 用栈维护，连续使用 back 可逐层退回到游戏起点；
 * 当历史栈为空（已回到起点）时给出提示。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class BackCommand implements CommandHandler
{
    /**
     * 执行回退。
     *
     * @param command 被解析的命令；back 不使用第二词
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        if (command.hasSecondWord()) {
            System.out.println("Back what?");
            return false;
        }

        Room previous = game.goBack();
        if (previous == null) {
            System.out.println("You can't go back further.");
        } else {
            System.out.println(previous.getLongDescription());
        }
        return false;
    }
}
