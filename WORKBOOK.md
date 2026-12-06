# 为 Java 任务清单增加未完成项视图

课程基线有 `create`、`list`、`complete`、`help` 和 `quit`。本工作簿让你在源码副本中用测试先行增加 `pending`，只列未完成任务并保持创建顺序。扩展不属于基线程序；保留干净副本，以便重做并和已有十个场景对照。

## 先记录基线

先从解压后的课程源码目录创建练习副本，不要直接修改基线文件。

Windows PowerShell：

```powershell
$practice = Join-Path (Get-Location) 'java-task-pending-practice'
if (Test-Path -LiteralPath $practice) {
    throw "Practice directory already exists. Choose a new directory: $practice"
}
New-Item -ItemType Directory -Path $practice | Out-Null
Copy-Item TaskList.java, TaskCli.java, TaskCliTest.java -Destination $practice
New-Item -ItemType Directory -Path (Join-Path $practice 'exercises') | Out-Null
Copy-Item exercises/PendingTest.java -Destination (Join-Path $practice 'exercises')
Set-Location $practice
```

macOS zsh / Linux bash：

```bash
practice=java-task-pending-practice
if [ -e "$practice" ]; then
  printf 'Practice directory already exists. Choose a new directory: %s\n' "$practice" >&2
  exit 1
fi
mkdir "$practice"
mkdir "$practice/exercises"
cp TaskList.java TaskCli.java TaskCliTest.java "$practice/"
cp exercises/PendingTest.java "$practice/exercises/"
cd "$practice"
```

如果副本目录已存在，先决定是否要保留自己的改动；不要直接覆盖它。以下命令均从副本目录运行。记录操作系统、shell、`java -version` 和 `javac -version`。基线测试应输出 `PASS 10 behavioral scenarios`。

再输入两项并完成第一项：

```text
create 准备接口练习
create 复核回归测试
complete 1
list
quit
```

`list` 应显示一条 DONE 和一条 OPEN。记下完整列表的顺序，后续比较过滤结果。

## 写下行为契约

- `pending` 不接受参数；多余参数输出 `ERROR command takes no argument`，然后继续读下一行。
- 没有未完成任务时输出 `EMPTY`。
- 否则只输出 OPEN 任务，使用完整 `list` 的列格式，并保持原始创建顺序和 ID。
- 查询不改变列表；得到的集合是不可修改快照，不暴露内部可变存储。
- 现有 `list` 仍输出全部任务，不改变 `complete` 或任务 ID 行为。
- 帮助文字应列出 `pending`。

扩展测试已经在 `exercises/PendingTest.java` 中，不需要把新测试塞进基线 `TaskCliTest`。后面增加帮助文字时，只同步更新基线测试中对应的帮助预期。先尝试编译扩展测试：

Windows PowerShell：

```powershell
$classes = Join-Path ([IO.Path]::GetTempPath()) ('java-pending-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $classes | Out-Null
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d $classes TaskList.java TaskCli.java TaskCliTest.java exercises/PendingTest.java
if ($LASTEXITCODE -eq 0) { java -cp $classes PendingTest }
```

macOS zsh / Linux bash：

```bash
classes="$(mktemp -d)"
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d "$classes" TaskList.java TaskCli.java TaskCliTest.java exercises/PendingTest.java && java -cp "$classes" PendingTest
```

第一次编译应因 `TaskList.pending()` 尚未实现而失败，这是预期红灯。记录编译错误和退出码；不要运行旧 class 冒充测试结果。之后基线 `TaskCliTest` 仍单独运行并保持 `PASS 10 behavioral scenarios`。

`PendingTest` 包含两个独立场景：模型层检查空列表、混合状态、顺序、不可修改快照和后续状态变化；CLI 层检查空结果、过滤输出、额外参数错误通道、错误后继续执行及帮助文字。实现后预期输出 `PASS 2 pending scenarios`。基线 10 个场景和扩展 2 个场景由不同 main 类运行，不是一个入口中的 12 个场景。

## 实现提示

在 `TaskList` 中筛选 immutable `Task` records，再用 `List.copyOf` 返回独立、不可修改的列表：

```java
public List<Task> pending() {
    List<Task> result = new ArrayList<>();
    for (Task task : tasks) {
        if (!task.done()) {
            result.add(task);
        }
    }
    return List.copyOf(result);
}
```

这里按 `tasks` 顺序扫描，不要先转成 HashMap 再输出。模型字段 `tasks` 保持 private；CLI 只依赖 `pending()` 的返回值。

在 `TaskCli.java` 的 `switch (parts[0])` 中、`case "complete"` 之前插入以下分支。它先拒绝多余参数，再读取快照，不调用创建或完成操作：

```java
                    case "pending" -> {
                        noArgument(argument);
                        var tasks = store.pending();
                        if (tasks.isEmpty()) {
                            out.println("EMPTY");
                        }
                        for (TaskList.Task task : tasks) {
                            out.println(task.id() + "\tOPEN\t" + task.title());
                        }
                    }
```

所有返回值都处于 OPEN，因此无需重复测试 done 分支格式。把 `TaskCli.java` 的 `case "help"` 和 `TaskCliTest.eofAndQuitAreDifferentBoundaries` 中的帮助文字都更新为 `create <title> | list | pending | complete <positive-id> | help | quit`。这是同一个帮助协议的两处修改，不要改测试数量、删除断言或把原基线的十项场景改成十二项；帮助文字的同步修改不要把它另算成新场景。

扩展的两个场景由 `PendingTest` 单独运行，不需要在 `TaskCliTest` 中新增方法或累加 `cases`。列表不可修改的用例会捕获 `UnsupportedOperationException`，随后再比较 `store.list()`，确认调用方尝试改返回列表也不会改模型。阅读这些断言时，关注公开状态与输出，不要反射访问内部字段。

## 回归与跨平台运行

在当前练习副本中重新严格编译，再分别运行两个入口；沿用前面新建的 class 输出目录。

Windows PowerShell：

```powershell
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d $classes TaskList.java TaskCli.java TaskCliTest.java exercises/PendingTest.java
if ($LASTEXITCODE -ne 0) { throw '编译失败，请先修正错误' }
java -cp $classes TaskCliTest
if ($LASTEXITCODE -ne 0) { throw '基线测试失败' }
java -cp $classes PendingTest
if ($LASTEXITCODE -ne 0) { throw '扩展测试失败' }
```

macOS zsh / Linux bash：

```bash
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d "$classes" TaskList.java TaskCli.java TaskCliTest.java exercises/PendingTest.java &&
java -cp "$classes" TaskCliTest &&
java -cp "$classes" PendingTest
```

两个入口应依次显示 `PASS 10 behavioral scenarios` 和 `PASS 2 pending scenarios`。如果只看到一行，先确认另一条命令是否执行；不要把基线入口的输出改成十二项。下面的完整会话可通过 `java -cp $classes TaskCli`（PowerShell）或 `java -cp "$classes" TaskCli`（bash/zsh）输入。

完整会话：

```text
create 准备接口练习
create 复核回归测试
complete 1
pending
pending extra
list
quit
```

预期成功输出：

```text
CREATED 1
CREATED 2
COMPLETED 1
2	OPEN	复核回归测试
1	DONE	准备接口练习
2	OPEN	复核回归测试
BYE
```

预期错误输出为单独一行：

```text
ERROR command takes no argument
```

完成所有任务后 `pending` 输出 `EMPTY`；用新进程启动后 `list` 也输出 `EMPTY`，因为项目仍只在内存中保存数据。不要把新的过滤命令写成持久化能力。

| 完成项 | 证据 |
| --- | --- |
| 模型筛选 | 混合状态中只返回未完成记录 |
| 顺序稳定 | pending ID 顺序等于完整 list 中这些记录的相对顺序 |
| 快照隔离 | 返回列表不可修改，查询前后模型 list 相同 |
| CLI 协议 | 空结果、混合结果、额外参数和错误后续命令均符合契约 |
| 兼容性 | 基线入口十个场景通过，扩展入口另两个场景通过 |

建议评分 20 分：契约 4 分，先失败测试 4 分，状态与顺序逻辑 4 分，快照/无副作用边界 4 分，平台命令与记录 4 分。若 `list` 被意外改为过滤结果、ID 被重新编号或错误输出导致会话中断，先修复再继续。

## 迁移说明

CLI 过滤的是当前进程内存列表。进入 `java-task-springboot` 后，列表分页和排序属于数据库查询契约；必须显式写 `ORDER BY`，不能把 `ArrayList` 遍历顺序推广到关系数据库。数据库还需要定义过滤条件与状态字段，HTTP 要处理参数校验和错误响应。当前扩展只训练状态建模与集合边界，不证明 SQL、API、鉴权或多用户隔离。
