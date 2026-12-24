package cn.edu.whut.sept.zuul;

/**
 * look 命令处理器：重新查看当前房间的完整描述（含出口与物品）。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class LookCommand implements CommandHandler
{
    /**
     * 输出当前房间的长描述。
     *
     * @param command 被解析的命令
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        System.out.println(game.getCurrentRoom().getLongDescription());
        return false;
    }
}
