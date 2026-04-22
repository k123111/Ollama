# qwen-doctor

基于 Spring Boot 3 + Spring AI + Ollama 的家庭医生对话后端示例项目，支持普通问答、流式响应（SSE）以及聊天记录存储。

## 项目特性

- 基于 `Spring Boot 3.5.1` 与 `Java 21`
- 通过 `spring-ai-ollama` 对接本地 Ollama 大模型
- 支持普通请求与流式响应（`text/event-stream`）
- 提供 SSE 连接管理与消息推送能力
- 使用 `MyBatis-Plus` 操作聊天记录（MySQL）

## 技术栈

- Spring Boot
- Spring AI (Ollama)
- MyBatis-Plus
- MySQL
- Lombok

## 目录结构

```text
qwen-doctor
├─ src/main/java/com/zhang
│  ├─ controller      # 接口层（Hello / Ollama / SSE）
│  ├─ service         # 业务层
│  ├─ mapper          # MyBatis Mapper
│  ├─ bean            # 实体类
│  ├─ config          # 配置类（CORS、编码、MyBatis）
│  └─ utils           # SSE 工具与枚举
├─ src/main/resources
│  ├─ application.yml # 应用配置
│  └─ mappers         # MyBatis XML
└─ pom.xml
```

## 环境要求

- JDK: `21`
- Maven: `3.9+`
- MySQL: `8.x`
- Ollama: 已安装并可访问（默认 `http://127.0.0.1:11434`）

## 运行前准备

### 1) 准备 Ollama 模型

项目默认模型配置为：

- `spring.ai.ollama.chat.model = my-doctor:0.2`

请确保本地 Ollama 已拉取该模型，或将 `application.yml` 中模型名改为你已有的模型（如 `qwen2.5:7b`）。

### 2) 配置数据库连接

当前 `application.yml` 未包含数据源配置，请补充如下内容（按你的环境调整）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/qwen_doctor?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 你的密码
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### 3) 初始化数据表

项目中聊天记录实体对应表 `chat_record`，可执行以下 SQL 创建：

```sql
CREATE TABLE IF NOT EXISTS chat_record (
  id VARCHAR(64) PRIMARY KEY,
  content VARCHAR(2048),
  chat_type VARCHAR(32),
  chat_time DATETIME,
  family_member VARCHAR(128)
);
```

## 启动项目

在项目根目录执行：

```bash
mvn spring-boot:run
```

或先打包再运行：

```bash
mvn clean package
java -jar target/qwen-doctor-0.0.1-SNAPSHOT.jar
```

## 主要接口

### 基础测试

- `GET /Hello/World`  
  返回：`HelloWorld`

### Ollama 对话

- `GET /ollama/ai/chat?msg=你好`  
  同步返回完整回答

- `GET /ollama/ai/stream?msg=你好`  
  流式返回回答（SSE）

- `POST /ollama/doctor/stream`  
  请求体：
  ```json
  {
    "currentUserName": "tom",
    "message": "最近头疼怎么办"
  }
  ```
  服务端会将分片结果推送到对应 SSE 连接，并在结束后发送 `finish` 事件。

- `GET /ollama/getRecords?who=tom`  
  查询指定用户聊天记录

### SSE 连接与推送

- `GET /sse/connect?userId=client_1001` 创建连接
- `GET /sse/sendMessage?userId=client_1001&message=你好` 单发消息
- `GET /sse/sendMessageAll?message=系统通知` 群发消息
- `GET /sse/sendMessageAdd?userId=client_1001&message=增量` 增量示例
- `GET /sse/getOnlineCounts` 获取在线连接数
- `GET /sse/stop?userId=client_1001` 关闭连接
- `POST /sse/push` / `POST /sse/close` 按请求体推送或关闭连接

## 配置说明

`src/main/resources/application.yml` 关键项：

- `spring.profiles.active: dev`
- `spring.ai.ollama.base-url: http://127.0.0.1:11434`
- `spring.ai.ollama.chat.model: my-doctor:0.2`
- `mybatis-plus.mapper-locations: classpath*:mappers/*.xml`

## 常见问题

- 模型不可用：确认 Ollama 服务已启动，模型名与本地一致
- 数据库报错：检查 `spring.datasource` 是否已正确配置
- SSE 收不到消息：先调用 `/sse/connect` 建立连接，再触发对话流接口

## 许可证

当前仓库根目录**未提供项目主许可证文件**（如 `LICENSE`）。

仓库中的部分前端静态依赖包含其各自许可证文件，例如：

- `src/main/resources/static/family-doctor/libs/cherry-markdown/LICENSE`
- `src/main/resources/static/family-doctor/libs/summernote/LICENSE`
- `src/main/resources/static/family-doctor/libs/swiper/LICENSE`

如需对外开源发布，建议在仓库根目录新增统一许可证（如 MIT 或 Apache-2.0），并补充第三方依赖许可证说明。

