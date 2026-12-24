package cn.edu.whut.sept.zuul;

/**
 * eat 命令处理器：食用背包中的魔法饼干以提升负重上限。
 * <p>
 * 仅当玩家携带魔法饼干（magic 物品）时生效；食用后饼干被移除，
 * 负重上限提升 50。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class EatCommand implements CommandHandler
{
    /** 食用魔法饼干后提升的负重上限。 */
    private static final int CAPACITY_BONUS = 50;

    /**
     * 尝试食用魔法饼干。
     *
     * @param command 被解析的命令，第二词应为 cookie
     * @param game    当前游戏对象
     * @return 始终返回 false（不退出游戏）
     */
    @Override
    public boolean execute(Command command, Game game)
    {
        if (!command.hasSecondWord() || !"cookie".equals(command.getSecondWord())) {
            System.out.println("Eat what? Try 'eat cookie'.");
            return false;
        }

        Player player = game.getPlayer();
        Item cookie = player.getItem("cookie");
        if (cookie == null || !cookie.isMagic()) {
            System.out.println("You don't have a magic cookie.");
            return false;
        }

        player.removeItem("cookie");
        player.increaseCapacity(CAPACITY_BONUS);
        System.out.println("You ate the magic cookie. Your carrying capacity increased by "
                + CAPACITY_BONUS + ".");
        return false;
    }
}
