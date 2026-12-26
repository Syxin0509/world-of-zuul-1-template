# 软件工程实践一 实训报告

## 一、样例工程概述

World of Zuul 是一个基于 Java 的文本探险游戏框架。玩家在由若干房间组成的校园地图中移动，通过输入“命令词 + 第二词”的方式与程序交互（例如 `go east`、`take book`）。样例工程只包含最基本的地图移动、帮助与退出功能，本实践在其基础上完成代码标注、设计改进与功能扩充。

## 二、样例工程结构分析

### 2.1 原始类与职责

样例工程初始包含 6 个类，均位于包 `cn.edu.whut.sept.zuul`：

| 类 | 职责 |
| --- | --- |
| `Main` | 程序入口，创建 `Game` 对象并调用 `play()` 启动游戏 |
| `Game` | 主控类：构建地图、进入命令循环、分派并执行用户命令 |
| `Parser` | 从标准输入读取一行文本，拆分为至多两个词，封装为 `Command` |
| `Command` | 命令值对象，保存命令词与第二词，提供判断访问器 |
| `CommandWords` | 维护有效命令词数组，判断输入是否为合法命令 |
| `Room` | 表示一个房间，保存描述、出口映射与相关展示信息 |

### 2.2 原始结构 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +play()
        -processCommand(Command) boolean
        -goRoom(Command)
        -printHelp()
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands()
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll()
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        +setExit(String, Room)
        +getExit(String) Room
        +getLongDescription() String
    }

    Main --> Game
    Game --> Parser
    Game --> Room
    Parser --> CommandWords
    Parser --> Command
    Game --> Command
```

### 2.3 原始设计中可改进的问题

结合耦合、内聚、封装与责任驱动设计原则，阅读源码后发现以下问题：

1. **命令分派使用一串 if-else（紧耦合、难扩展）**
   `Game.processCommand()` 中通过多个 `if / else if` 比较命令词并分支调用对应方法。每新增一条命令，都要在这串分支中再加一个 `if`，方法会不断膨胀，且命令的执行逻辑与主控流程混杂在一起。

2. **命令词列表与帮助文本存在隐性耦合**
   有效命令词集中在 `CommandWords`，而帮助文本中展示的命令列表需要人工保持一致；新增命令时容易遗漏帮助文本，编译器无法察觉这种依赖。

3. **职责划分可以进一步明确**
   样例中“当前所在房间”保存在 `Game` 中，属于玩家自身状态；随着后续加入背包、负重等玩家属性，继续堆在 `Game` 中会导致该类职责过多、内聚度下降。

## 三、设计改进与重构

### 3.1 命令模式重构命令分派

针对问题 1，引入命令模式，把每一条命令的执行逻辑封装为独立的处理器：

- 新增接口 `CommandHandler`，声明 `boolean execute(Command command, Game game)`；
- 新增 `CommandRegistry` 命令注册表，维护“命令词 → 处理器”的映射，作为有效命令词的唯一来源；
- 每一条命令对应一个处理器类（`GoCommand`、`HelpCommand`、`QuitCommand`、`LookCommand`、`BackCommand`、`TakeCommand`、`DropCommand`、`ItemsCommand`、`EatCommand`）。

重构后，`Game.processCommand()` 只做一件事：从注册表查找处理器并调用，不再包含任何命令分支判断：

```java
private boolean processCommand(Command command)
{
    if (command.isUnknown()) {
        System.out.println("I don't know what you mean...");
        return false;
    }
    CommandHandler handler = registry.getHandler(command.getCommandWord());
    return handler.execute(command, this);
}
```

**改进效果**：新增命令时只需“新建一个处理器类 + 在注册表注册一行”，无需改动分派逻辑；各命令行为独立封装，类与方法的内聚度更高。原 `CommandWords` 的命令词识别与展示职责并入 `CommandRegistry`，消除了两份命令清单的隐性耦合。

### 3.2 重构后结构 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class Game {
        -Parser parser
        -Player player
        -CommandRegistry registry
        -Deque~Room~ history
        +play()
        +moveTo(Room)
        +goBack() Room
    }
    class Parser {
        -CommandRegistry registry
        -Scanner reader
        +getCommand() Command
        +getCommandList() String
    }
    class CommandRegistry {
        -HashMap~String,CommandHandler~ handlers
        +register(String, CommandHandler)
        +getHandler(String) CommandHandler
        +isCommand(String) boolean
    }
    class CommandHandler {
        <<interface>>
        +execute(Command, Game) boolean
    }
    class Command {
        -String commandWord
        -String secondWord
    }
    class Player {
        -String name
        -Room currentRoom
        -HashMap~String,Item~ inventory
        -int maxWeight
        +addItem(Item)
        +removeItem(String) Item
        +canCarry(Item) boolean
        +inventoryWeight() int
        +increaseCapacity(int)
    }
    class Room {
        -String description
        -HashMap~String,Room~ exits
        -HashMap~String,Item~ items
        +addItem(Item)
        +removeItem(String) Item
        +getLongDescription() String
    }
    class Item {
        -String name
        -String description
        -int weight
        -boolean canPickUp
        -boolean magic
    }

    Main --> Game
    Game --> Parser
    Game --> Player
    Game --> CommandRegistry
    CommandRegistry --> CommandHandler
    CommandRegistry --> Command
    Parser --> CommandRegistry
    Player --> Room
    Player --> Item
    Room --> Item
    CommandHandler <|.. GoCommand
    CommandHandler <|.. HelpCommand
    CommandHandler <|.. QuitCommand
    CommandHandler <|.. LookCommand
    CommandHandler <|.. BackCommand
    CommandHandler <|.. TakeCommand
    CommandHandler <|.. DropCommand
    CommandHandler <|.. ItemsCommand
    CommandHandler <|.. EatCommand
```

## 四、功能扩充实现说明

本次实践共完成三项功能扩充，对应任务清单中的物品系统、回退命令与玩家背包系统。

### 4.1 扩充一：物品系统与 `look` 命令

- 新建 `Item` 类，包含名称、描述、重量、是否可拾取、是否为魔法饼干等属性；
- `Room` 内使用 `HashMap<String, Item>` 保存任意数量物品，提供 `addItem`、`removeItem`、`getItem` 等方法；
- 房间长描述 `getLongDescription()` 会自动列出出口方向与室内物品清单及物品总重量；
- 新增 `look` 命令，重新输出当前房间的完整描述（含出口与物品）。

地图中布置的物品包括：报告厅的宣传册（leaflet）、办公室的钥匙（key）、酒吧的魔法饼干（cookie），以及机房中不可拾取的固定笔记本电脑（laptop）。

### 4.2 扩充二：`back` 逐层回退命令

- `Game` 用栈（`ArrayDeque<Room>`）记录每次移动前的历史房间；
- `go` 命令成功移动时，将原房间压入历史栈；
- 新增 `back` 命令，从栈顶取出上一个房间并进入；连续使用 `back` 可逐层回退，直到回到游戏起点；
- 边界处理：历史栈为空时提示“无法继续回退”；`back` 后若附带第二词，给出提示。

### 4.3 扩充三：独立 `Player` 类与背包系统

- 新建 `Player` 类，保存玩家姓名、当前房间、背包物品与负重上限，把原本散落在 `Game` 中的玩家状态集中管理；
- 新增命令：
  - `take <物品名>`：拾取房间内指定物品；校验物品存在、可拾取且未超过负重上限；
  - `drop <物品名>`：把背包中指定物品丢弃到当前房间；
  - `items`：分别列出当前房间与背包中的物品、单件描述及总重量，并显示当前负重 / 上限；
  - `eat cookie`：食用背包中的魔法饼干，移除饼干并将负重上限提升 50。
- 负重规则：拾取前调用 `canCarry()` 判断“当前负重 + 物品重量”是否超过上限；超限时给出提示，不会拾取。

## 五、单元测试

### 5.1 测试说明

由于样例工程未引入 Maven/Gradle 等构建工具，测试采用 JDK 原生断言实现（无第三方依赖），位于 `test/cn/edu/whut/sept/zuul/ZuulTest.java`，覆盖以下核心逻辑：

- 房间出口与物品的存取；
- 玩家负重计算、拾取限制与容量提升；
- 命令注册表的注册、查找与识别；
- 移动、历史记录与 `back` 回退；
- 拾取、不可拾取物品、丢弃与食用魔法饼干。

### 5.2 编译与运行

在工程根目录下执行（Windows）：

```bash
# 编译源码
javac -encoding UTF-8 -d out src\cn\edu\whut\sept\zuul\*.java

# 编译测试
javac -encoding UTF-8 -cp out -d test-out test\cn\edu\whut\sept\zuul\ZuulTest.java

# 运行测试
java -cp "out;test-out" cn.edu.whut.sept.zuul.ZuulTest
```

运行通过后会输出全部断言数量；测试类中的断言均通过即表示核心逻辑正常。

### 5.3 直接运行游戏

```bash
javac -encoding UTF-8 -d out src\cn\edu\whut\sept\zuul\*.java
java -cp out cn.edu.whut.sept.zuul.Main
```

## 六、个人过程与版本管理说明

- 所有代码均在个人 Fork 后的仓库中完成，未向模板仓库提交任何内容；
- 开发过程按“标注 → 重构 → 逐项扩充 → 测试与报告”分多次提交，便于在仓库中查看完整的软件过程痕迹；
- 主要提交阶段建议对应：
  1. 阅读并跑通样例工程，补全 Javadoc 注释；
  2. 重构命令分派为命令注册表；
  3. 实现物品系统与 `look` 命令；
  4. 实现 `back` 回退命令；
  5. 实现 `Player` 背包系统与 `take / drop / items / eat` 命令；
  6. 补充单元测试并完善本报告。
