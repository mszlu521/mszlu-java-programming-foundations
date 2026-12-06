# 在同一目录逐课完成 Java 项目

所有操作从源码包解压目录开始。新建 `learner` 文件夹，自己的源码放在这里。文件使用 UTF-8，Java 公共类名与文件名一致。

| 课次 | 在 learner 中修改的文件 | 完成后的操作 |
| --- | --- | --- |
| 1 | TaskApp.java | 打印任务标题和状态 |
| 2 | TaskApp.java | 用变量计算学习计划 |
| 3 | TaskApp.java | 用数组和循环统计任务 |
| 4 | TaskApp.java | 用方法复用统计规则 |
| 5 | TaskApp.java | 用 record 组合字段并校验 |
| 6 | TaskApp.java、TaskList.java | 在对象中维护多条任务与快照 |
| 7 | TaskList.java、TaskCli.java | 逐行处理创建、完成、列表命令 |
| 8 | 再加入 TaskSessionTest.java、TaskCliTest.java 和 exercises | 测试、扩展 pending、导出 JSON |

编号目录是相应课次结束时的完整源码，供比较与恢复。先按正文自己修改，再对照参考文件；恢复前将自己的文件另存为备份。前四课的单文件程序与正文 `basics` 实验使用相同规则，但入口类统一叫 `TaskApp`，可以在同一个文件里持续修改。

## 编译自己的程序

终端进入 `learner`。第 1–5 课只编译 `TaskApp.java`；第 6 课同时编译 `TaskList.java TaskApp.java`；第 7 课改为 `TaskList.java TaskCli.java`，入口类为 `TaskCli`。第 7 课不再运行旧的 `TaskApp`。

每次用新的输出目录，编译成功才启动。下面是第 1–5 课的命令。

Windows PowerShell：

```powershell
$classes = Join-Path ([IO.Path]::GetTempPath()) ('java-learner-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $classes -ErrorAction Stop | Out-Null
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d $classes TaskApp.java
if ($LASTEXITCODE -ne 0) { throw '请修正编译错误后重试' }
java -cp $classes TaskApp
```

macOS zsh / Linux bash：

```bash
classes="$(mktemp -d)"
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d "$classes" TaskApp.java &&
  java -cp "$classes" TaskApp
```

第 6 课只把 javac 后的源文件参数改为 `TaskList.java TaskApp.java`。第 7、8 课的完整命令见对应正文和根目录 `PLATFORM_COMMANDS.md`。不使用 `javac *.java`：练习中可能保留旧类或尚未完成的扩展，不应一起编译。

第八课先保持根目录参考文件不变，在自己的项目中补齐同样的测试；`pending` 在单独副本中完成。交接命令导出的是当次 CLI 会话中的任务。第 1–6 课的演示数据只存在每次新建的内存对象里，不会自动保留到下一进程。
