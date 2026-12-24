package cn.edu.whut.sept.zuul;

/**
 * 命令处理器接口（命令模式）。
 * <p>
 * 每一种可被游戏识别的命令都实现该接口，把自身的执行逻辑封装在
 * {@link #execute(Command, Game)} 方法中。主控类 {@link Game} 只负责
 * 根据命令词从注册表中查找对应处理器并调用，不再用一串 if-else 判断分支。
 * 新增命令时，只需新增一个实现类并注册，无需改动命令分派逻辑。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public interface CommandHandler
{
    /**
     * 执行该命令。
     *
     * @param command 解析后的命令（含命令词与可选第二词）
     * @param game    当前游戏对象，提供访问玩家、房间等上下文的能力
     * @return true 表示请求结束游戏（如 quit 命令）
     */
    boolean execute(Command command, Game game);
}
