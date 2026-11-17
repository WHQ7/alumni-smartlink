# 校友智联后端

Spring Boot 2.7.18 / Java 21 / Spring Data JPA / MySQL / Spring Security / WebSocket。

配置与启动步骤见[项目首页](../README.md#本地运行)。从环境变量读取 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET` 和可选的 `DEEPSEEK_API_KEY`。

```bash
mvn spring-boot:run
# 打包
mvn package -DskipTests
# 运行打包产物
java -jar target/alumni-platform-backend-1.0.0.jar
```

默认 API 前缀为 `/api`，端口为 `5000`。当前初始化器面向本地演示，会创建学校、专业及演示账号，并校正管理员演示密码；用于真实业务前需调整初始化逻辑。
