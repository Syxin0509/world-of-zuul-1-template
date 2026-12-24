package cn.edu.whut.sept.zuul;

/**
 * 程序入口类。
 * <p>
 * 创建游戏对象并启动主控循环，使游戏可以脱离 BlueJ、从命令行直接运行。
 *
 * @author 软件工程实践一
 * @version 2.0
 */
public class Main
{
    /**
     * 应用程序主方法。
     *
     * @param args 命令行参数（本游戏未使用）
     */
    public static void main(String[] args)
    {
        Game game = new Game();
        game.play();
    }
}
