# 图书管理系统 T5 代码实现

本项目是《软件体系结构》课程项目的 T5 代码交付物，技术栈与 T3 架构分析保持一致：

- Spring Boot 2.7
- Spring MVC
- Thymeleaf
- MyBatis
- HikariCP
- H2 本地演示数据库（MySQL 兼容模式），可切换 MySQL

## 运行

如果本机有 Maven：

```powershell
mvn spring-boot:run
```

如果没有 Maven，可使用仓库中的 Maven Wrapper：

```powershell
.\mvnw.cmd spring-boot:run
```

默认地址：

```text
http://127.0.0.1:8080
```

初始账号：

```text
读者：20260001 / 123456
管理员：admin / admin123
```

## 测试

```powershell
.\mvnw.cmd test
```

## 架构对应关系

| T3 架构层 | 代码位置 | 说明 |
| --- | --- | --- |
| 表示层 View | `src/main/resources/templates`、`static/css` | Thymeleaf 页面、表单、操作反馈 |
| 请求处理层 Controller | `web` 包 | Spring MVC Controller、Token/session 校验 |
| 业务逻辑层 Service | `service` 包 | 事务管理、密码加密、业务规则 |
| 持久层 DAO | `mapper` 包、`resources/mapper/*.xml` | MyBatis Mapper、预编译 SQL |
| 数据库层 DB | `schema.sql`、`data.sql` | 表结构、索引、初始数据 |
| 事件系统 | `event` 包 | 借阅成功事件、日志、库存预警 |

详细说明见 [docs/T5_代码实现说明.md](docs/T5_代码实现说明.md)。
