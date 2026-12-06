# 跨平台编译与运行

需要 JDK 21。项目仅用 Java 标准库，编译和运行不需要 Maven、Gradle 或管理员权限；安装 JDK 时可能需要系统安装权限。示例已在 Windows/amd64 与 Ubuntu 22.04.5 WSL2/Linux/amd64 上运行。源码包不含 JDK，需自行安装。macOS 提供 zsh 命令，原生 macOS 尚未验证。

## 安装 JDK 21（首次学习时）

课程需要完整的 JDK 21，不能只安装 JRE。已经安装 JDK 的读者直接跳到“检查工具链”。请从 JDK 官方发行版或操作系统的可信软件源安装，不要从不明链接下载安装包。

Windows：可以从 [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=21) 下载 JDK 21 安装器，安装时选择加入 `PATH` 并设置 `JAVA_HOME`；也可以在 Windows 11 的 PowerShell 使用：

```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK
```

安装完成后关闭并重新打开 PowerShell，再运行 `java -version` 和 `javac -version`。如果命令仍找不到，检查 `JAVA_HOME` 是否指向 JDK 目录，并把它的 `bin` 目录加入当前用户的 `PATH`。

macOS：使用 Homebrew 安装 Temurin 21：

```sh
brew install --cask temurin@21
java -version
javac -version
```

没有 Homebrew 时，可使用 Temurin 的 macOS 安装器。安装器和 Homebrew 任选其一；如果本机同时存在多个 JDK，先用 `java_home` 选择 21：

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
```

Linux：例如 Ubuntu 24.04，可使用系统软件源安装：

```sh
sudo apt update
sudo apt install openjdk-21-jdk
java -version
javac -version
```

Ubuntu 22.04 的软件源是否提供该包取决于启用的软件源和更新状态；若提示找不到软件包，可从上面的 Temurin 官方页面选择 Linux、JDK 21 和本机架构，下载 tar.gz 压缩包。用文件管理器解压到个人目录下的新文件夹，例如 `~/tools/jdk-21`，确认目录内直接有 `bin/java` 和 `bin/javac`。然后在当前终端选择该目录：

```sh
export JAVA_HOME="$HOME/tools/jdk-21"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
```

示例目录需要替换为实际解压路径；Intel/AMD 64 位通常选 x64，ARM 电脑选 aarch64。其他发行版也可用对应的软件源安装 JDK 21。不要删除系统仍在使用的其他 Java 版本。

## 检查工具链

Windows PowerShell、macOS zsh、Linux bash 均运行：

```text
java -version
javac -version
```

两条命令都应显示 21。若系统未安装 JDK 或命令找不到，请先安装 JDK 21 并将其 `bin` 目录加入 `PATH`。源码使用 UTF-8，要求完整 JDK，不是仅含运行时的 JRE。

## 对照课程结束后的参考项目

下列命令在课程源码根目录运行，用于复现最终项目的基线行为。它们不属于逐课学习路径，也不要用它们跳过正文中的实现过程。逐课从零完成的操作请直接跟随网站课程正文。

在三个 `.java` 文件所在目录运行。

Windows PowerShell：

```powershell
$classes = Join-Path ([IO.Path]::GetTempPath()) ('java-task-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $classes | Out-Null
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d $classes TaskList.java TaskCli.java TaskCliTest.java
if ($LASTEXITCODE -ne 0) { throw '编译失败，请先修正错误' }
java -cp $classes TaskCliTest
```

macOS zsh / Linux bash：

```bash
classes="$(mktemp -d)"
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d "$classes" TaskList.java TaskCli.java TaskCliTest.java &&
java -cp "$classes" TaskCliTest
```

预期显示 `PASS 10 behavioral scenarios`。编译产物写入本次新建的临时目录，不会污染源码目录。需要清理时只删除本次 `$classes` / `classes` 指向的目录；请先核对变量路径。

## 运行一次 CLI 会话

Windows PowerShell：

```powershell
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)
@('create 阅读 Java 文档', 'list', 'complete 1', 'list', 'quit') | java -cp $classes TaskCli
```

macOS zsh / Linux bash：

```bash
printf 'create 阅读 Java 文档\nlist\ncomplete 1\nlist\nquit\n' | java -cp "$classes" TaskCli
```

预期创建任务编号 `1`，列表先显示 `OPEN`，完成后显示 `DONE`，最后输出 `BYE`。输入错误写到标准错误；新进程重新启动后显示 `EMPTY`，因为课程尚未实现文件或数据库持久化。

## 导出一次阶段交接快照

基础 CLI 仍不会自动保存。交接练习会在一段会话结束后，把当次内存任务显式导出为下一课的 JSON 输入；它不是自动持久化，也不能覆盖已有文件。

Windows PowerShell：

```powershell
$handoffClasses = Join-Path ([IO.Path]::GetTempPath()) ('java-handoff-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $handoffClasses | Out-Null
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d $handoffClasses TaskList.java TaskCli.java exercises/TaskHandoff.java exercises/TaskHandoffTest.java
if ($LASTEXITCODE -ne 0) { throw '编译失败，请先修正错误' }
java -cp $handoffClasses TaskHandoffTest
if ($LASTEXITCODE -ne 0) { throw '交接测试失败' }
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)
@('create 复习 HTTP 状态码', 'complete 1', 'create 补一条回归测试', 'quit') | java -cp $handoffClasses TaskHandoff .\stage0-handoff-learner.v1.json
Get-Content -LiteralPath .\stage0-handoff-learner.v1.json -Raw
```

macOS zsh / Linux bash：

```bash
handoff_classes="$(mktemp -d)"
javac -encoding UTF-8 --release 21 -Xlint:all -Werror -d "$handoff_classes" TaskList.java TaskCli.java exercises/TaskHandoff.java exercises/TaskHandoffTest.java &&
java -cp "$handoff_classes" TaskHandoffTest &&
printf 'create 复习 HTTP 状态码\ncomplete 1\ncreate 补一条回归测试\nquit\n' | java -cp "$handoff_classes" TaskHandoff ./stage0-handoff-learner.v1.json
cat ./stage0-handoff-learner.v1.json
```

应先看到 CLI 的创建/完成结果和 `BYE`，随后看到 `EXPORTED`。JSON 中任务状态应分别为 `true`、`false`。如果文件已存在，导出会失败且保留旧文件；先检查目标内容，再选择一个全新的文件名，不要加覆盖选项。保留新文件的绝对路径，按 Java HTTP/JSON 课程 `README.md` 的命令将它传给交接测试。编译输出只写入本次临时目录；该 JSON 是一次手动导出的快照，不会在 CLI 运行中持续更新。
