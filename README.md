# 网上书店 · 数据库系统原理课程设计

这是供逐步开发的 Java 17 工程。当前可打开顾客前台、员工后台，并从后台执行一次 JDBC 连接检查。第一项业务练习是按书号查询一本书。

## 在 Windows 上启动

在仓库根目录打开 PowerShell，确认 `java -version` 为 17，运行以下命令。首次运行需要联网下载 Maven 和依赖。

```powershell
.\mvnw.cmd spring-boot:run
```

打开 [顾客前台](http://127.0.0.1:8080/) 或 [员工后台](http://127.0.0.1:8080/admin)，按 Ctrl+C 停止。若 8080 已占用，先在当前终端设置 `$env:SERVER_PORT = '8081'`，并换用该端口访问。此教学骨架默认只监听本机。

## 验证 MySQL 8 连接

先用 MySQL 客户端确认服务可用、目标库已存在、专用账号能够连接该库。若还没有实验库，可由管理账号执行 `CREATE DATABASE bookstore CHARACTER SET utf8mb4;`，并为开发者分配该库的权限。后续迁移用开发账号，应用使用按业务授权的账号。

在用于启动应用的 PowerShell 窗口中设置下面三项。输入密码时字符隐藏，变量只在该进程及其子进程生效。

```powershell
$env:BOOKSTORE_DB_URL = 'jdbc:mysql://127.0.0.1:3306/bookstore'
$env:BOOKSTORE_DB_USER = 'bookstore_app'
$env:BOOKSTORE_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'MySQL 密码' -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

在员工后台点击“检查连接”。成功时显示“MySQL 已返回 1”。如果提示未配置账号，检查启动终端的环境变量；如果提示失败，用相同主机、端口、库名和账号在客户端连接，核对服务状态和授权后重试。修改环境变量后要重启应用。连接检查只验证登录目标库并执行常量查询，业务表的权限将在对应练习中验证。

## 开发资料

| 顺序 | 文档 | 用途 |
|---|---|---|
| 1 | [需求与验收范围](docs/01-requirements.md) | 确认角色、信用规则、必选与选做范围 |
| 2 | [架构与模块](docs/02-architecture.md) | 从网页请求找到 Java 包、模板与 SQL |
| 3 | [数据库设计工作册](docs/03-database-design.md) | 完成概念模型、关系模式和数据字典 |
| 4 | [分步开发手册](docs/04-development.md) | 从第一条查询开始，按阶段实现和验证 |
| 5 | [验收与证据记录](docs/05-verification.md) | 记录测试、回归和需求追踪 |
| 6 | [综合报告提纲](docs/06-report.md) | 整理环境、执行计划、恢复、AI 使用与答辩材料 |

## 构建与版本记录

运行 `.\mvnw.cmd clean package` 生成可执行 JAR，再运行 `java -jar target/bookstore-0.1.0-SNAPSHOT.jar`。项目以 Maven Wrapper 固定 Maven 版本。每做通一个阶段，先核对 `git diff`，再提交该阶段的脚本、实现、文档与真实验证记录。
