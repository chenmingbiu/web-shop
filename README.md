# web-shop — 在线购物网站

> 网络应用架构设计与开发 · 课程实验（默认题目：设计并实现一个在线购物网站）

- **学号**：202430453007
- **姓名**：肖亦凡
- **班级**：2024 级 计算机科学与技术 1 班

## 技术栈

| 层 | 选型 |
|:--|:--|
| 运行时 | JDK 17 · Tomcat 11（Jakarta EE 11） |
| 控制器 | Servlet 6.1（`HttpServlet`、`RequestDispatcher`、`sendRedirect`） |
| 视图 | JSP 4.0 + EL + JSTL 3.0 |
| 会话 | `HttpSession` + Cookie（"记住我"） |
| 横切 | Filter（编码 / 登录校验 / 管理员校验）· Listener（启动连接池与 Spring 容器） |
| 数据层 | JDBC + `PreparedStatement` + 手写事务 + HikariCP · MySQL 8 |
| 轻量集成 | Spring Framework 6（依赖注入 + AOP 日志切面） |
| 邮件 | Jakarta Mail（angus-mail） |
| 构建 / 部署 | Maven（WAR）· Docker Compose（Tomcat + MySQL） |

## 目录结构

```
web-shop/
├── pom.xml                     Maven 工程描述（WAR 打包）
└── src/main/
    ├── java/com/chenmingbiu/shop/
    │   ├── config/             Spring 配置（DI / AOP）
    │   ├── listener/           ServletContextListener（HikariCP、Spring 容器）
    │   ├── filter/             EncodingFilter / AuthFilter / AdminFilter
    │   ├── servlet/            控制器（顾客端 + admin/ 管理端）
    │   ├── service/            业务层（事务边界、邮件、报表）
    │   ├── dao/                JDBC 数据访问层
    │   ├── model/              JavaBean 实体
    │   ├── aspect/             AOP 日志切面
    │   └── util/               工具类
    ├── resources/
    │   ├── db/                 schema.sql / seed.sql
    │   └── logback.xml         日志配置
    └── webapp/
        ├── WEB-INF/web.xml     Servlet 部署描述符
        ├── WEB-INF/views/      JSP 视图（禁止直接访问）
        └── static/             静态资源（css / js / 上传图片）
```

> 骨架初始化阶段，功能实现随各次提交逐步补充。
