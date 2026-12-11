# 架构与模块

运行环境为 JDK 17、Spring Boot、Spring MVC、Thymeleaf、Spring JDBC、MySQL 8 / InnoDB。依赖与版本由根目录 pom.xml 管理。数据库访问使用 JdbcTemplate 和绑定参数，保留可独立执行、可解释的 SQL。

```text
浏览器 → MVC Controller → Service → Repository → JDBC → MySQL
            ↓               ↑
        Thymeleaf 页面    事务边界
```

Controller 校验表单格式，从会话取得身份，调用服务并选择页面。Service 检查权限与业务前置条件，协调事务。Repository 接收明确的参数，将查询行映射为 Java 对象。模板只展示结果。基础设施连接检查直接执行 SELECT 1，业务代码按上图分层。

## 文件定位

Java 包均位于 src/main/java/cn/bookstore。以下包已创建，业务类在相应练习中添加。模板位于 src/main/resources/templates，样式位于同级 static。

| 包 | 数据或职责 | 本阶段入口与后续约定 |
|---|---|---|
| web | 两个起始页和本机连接检查 | EntryController 处理 GET /、GET /admin、POST /admin/database-check |
| browse | 顾客查书、历史订单、询价 | 第一课建立 BookSearchController、BookSearchService，复用 catalog 的查询方法 |
| catalog | 书目、作者、关键词、分册和库存 | 第一课建立 BookRepository 与供页面使用的 BookSummary；之后补库存操作 |
| supplier | 供应商档案、供货目录与报价 | 采购引用供应商，供应商身份限制可维护的记录 |
| purchasing | 缺书、采购、收货 | 收货服务在同一事务内更新采购、库存和待办 |
| customer | 登录身份、客户资料、信用与余额 | 统一身份校验，支持顾客、员工、供应商角色；订单服务调用信用规则 |
| orders | 下单、发货与订单状态 | 服务协调订单、客户、库存；查询本人订单时带上会话客户 ID |

## 第一条业务接口（待实现）

GET /books?number=... 从前台表单提交，Controller 去除首尾空格并检查空输入，Service 调用 BookRepository.findByNumber，返回可空结果（Java 使用 Optional<BookSummary>）。展示书号、书名和价格。查无记录时显示提示，数据库故障时显示可重试提示。SQL 参数与语句分开传入。以稳定书号查询；书名相同时仍能区分。

## 写入和错误处理

在开放员工或供应商写入口前加入会话登录、角色检查与表单 CSRF 防护。修改类动作使用 POST，成功后重定向。Service 方法负责事务，Repository 使用同一数据源参与事务。并发收货或发货先校验并锁定对应业务记录，再按固定顺序处理关联行；条件更新须检查受影响行数。用户看到可理解的失败原因，服务日志保留排障上下文且隐藏凭据。
