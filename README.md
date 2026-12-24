# World of Zuul —— 软件工程实践一

一个基于 Java 的文本冒险小游戏，在校园地图上通过输入命令进行移动、查看房间、拾取与丢弃物品、管理背包负重。本项目在课程模板工程的基础上，完成了代码规范标注、面向对象设计改进与功能扩充，并配有单元测试。

- 包名：`cn.edu.whut.sept.zuul`
- 运行环境：Java 8 及以上，无第三方依赖，命令行即可编译运行
- 实训报告与 UML 类图见同目录下 [`REPORT.md`](./REPORT.md)

## 一、项目结构

```
zuul-fork/
├── src/cn/edu/whut/sept/zuul/
│   ├── Main.java            # 程序入口
│   ├── Game.java            # 主控类：地图、玩家、历史栈、命令循环
│   ├── Parser.java          # 命令解析器：拆分输入并校验命令词
│   ├── Command.java         # 命令值对象（命令词 + 第二词）
│   ├── CommandHandler.java  # 命令处理器接口
│   ├── CommandRegistry.java# 命令注册表：命令词 → 处理器
│   ├── Room.java            # 房间：描述、出口、物品
│   ├── Item.java            # 物品：名称、描述、重量、可否拾取、是否魔法
│   ├── Player.java          # 玩家：姓名、当前房间、背包、负重上限
│   ├── GoCommand.java       # go 命令
│   ├── HelpCommand.java     # help 命令
│   ├── QuitCommand.java     # quit 命令
│   ├── LookCommand.java     # look 命令
│   ├── BackCommand.java     # back 命令
│   ├── TakeCommand.java     # take 命令
│   ├── DropCommand.java     # drop 命令
│   ├── ItemsCommand.java    # items 命令
│   └── EatCommand.java      # eat 命令
├── test/cn/edu/whut/sept/zuul/
│   └── ZuulTest.java        # 单元测试（JDK 原生断言，无第三方依赖）
├── REPORT.md                # 实训报告（含 UML 类图与实现说明）
└── README.md
```

## 二、编译与运行

在仓库根目录下执行。Windows 下 classpath 分隔符用 `;`，Linux / macOS 用 `:`。

**编译源码：**

```bash
javac --release 8 -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java
```

**启动游戏：**

```bash
java -cp out cn.edu.whut.sept.zuul.Main
```

**编译并运行单元测试：**

```bash
javac --release 8 -encoding UTF-8 -cp out -d test-out test/cn/edu/whut/sept/zuul/ZuulTest.java
java -cp "out;test-out" cn.edu.whut.sept.zuul.ZuulTest
```

测试通过时输出：`全部测试通过，共 N 项断言。`

## 三、可用命令

| 命令 | 格式 | 作用 |
| --- | --- | --- |
| `go` | `go <方向>` | 沿指定方向移动到相邻房间，方向为 `north` / `south` / `east` / `west` |
| `look` | `look` | 重新查看当前房间的完整描述（出口与物品） |
| `back` | `back` | 沿历史记录回退到上一个房间，可连续使用逐层退回起点 |
| `take` | `take <物品名>` | 拾取当前房间内的物品到背包；超重或不可拾取时给出提示 |
| `drop` | `drop <物品名>` | 把背包中的物品丢弃到当前房间 |
| `items` | `items` | 列出当前房间与背包中的物品及各自总重量、当前负重 |
| `eat` | `eat cookie` | 食用背包中的魔法饼干，负重上限 +50 |
| `help` | `help` | 显示当前所有有效命令词 |
| `quit` | `quit` | 退出游戏 |

输入由至多两个词组成：第一个词为命令词，第二个词为方向或物品名。

## 四、地图与物品

起点为 `outside the main entrance of the university`，各房间出口与物品如下：

| 房间 | 出口 | 室内物品 |
| --- | --- | --- |
| outside（起点） | east → theater；south → lab；west → pub | — |
| theater | west → outside | `leaflet`（50，可拾取） |
| pub | east → outside | `cookie`（10，可拾取，魔法饼干） |
| lab | north → outside；east → office | `laptop`（800，不可拾取） |
| office | west → lab | `key`（20，可拾取） |

玩家初始负重上限为 100；拾取物品后背包总重不能超过上限，吃掉魔法饼干后上限提升 50。

## 五、主要设计与扩充说明

1. **命令模式重构**：原模板在 `Game.processCommand()` 中用一串 `if-else` 分派命令。现抽取出 `CommandHandler` 接口与 `CommandRegistry` 注册表，每个命令对应一个处理器类；新增命令只需实现接口并在注册表中登记一处，主控类不再随命令增多而膨胀。
2. **物品系统与 `look`**：新增 `Item` 物品模型，房间可容纳任意数量物品；`look` 命令可查看当前房间的出口与全部物品信息。
3. **`back` 逐层回退**：用栈维护访问历史，连续执行 `back` 可沿路径逐层退回起点；回退本身不再写入历史。
4. **玩家背包系统**：新增 `Player` 类集中保存玩家姓名、当前房间、背包与负重上限；配套 `take` / `drop` / `items` / `eat cookie` 命令实现拾取、丢弃、物品清单查看与魔法饼干增益。

详细的结构分析、改进思路与 UML 类图见 [`REPORT.md`](./REPORT.md)。
