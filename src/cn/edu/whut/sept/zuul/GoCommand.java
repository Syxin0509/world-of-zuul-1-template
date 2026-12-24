package cn.edu.whut.sept.zuul;

/**
 * go 命令处理器：沿指定方向的出口移动到相邻房间。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class GoCommand implements CommandHandler
{
    /**
     * 解析方向并尝试移动；方向无效或没有对应出口时给出提示。
     *
     * @param command 被解析的命令，第二词为方向
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return false;
        }

        String direction = command.getSecondWord();
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        } else {
            game.moveTo(nextRoom);
            System.out.println(nextRoom.getLongDescription());
        }
        return false;
    }
}
