# Java RAG Prototype

基于 `Java 21 + Spring Boot 3.5 + Maven + MyBatis-Plus + MySQL 8 + Qdrant` 的最小可运行 RAG 原型项目。

## 1. 项目特性

- 支持上传 `pdf / docx / txt / md`
- 本地保存原始文件，并将元数据写入 MySQL
- 按文件类型解析文本内容
- 对文本进行清洗与按段落优先切片
- 调用 SiliconFlow `BAAI/bge-m3` 进行向量化
- 将向量写入 Qdrant，支持按知识库过滤检索
- 支持普通问答与基于 SSE 的流式问答
- 支持多轮会话、消息记录与会话删除

## 2. 运行准备

### 2.1 基础环境

- JDK 21
- Maven 3.9+
- MySQL 8.x
- Qdrant

### 2.2 初始化数据库

执行脚本：

`src/main/resources/sql/schema.sql`

### 2.3 配置项

主要配置文件：

`src/main/resources/application.yml`

API 密钥建议通过环境变量注入：

- `DEEPSEEK_API_KEY`
- `SILICONFLOW_API_KEY`
- `QDRANT_API_KEY`（如果你的 Qdrant 开启了鉴权）

PowerShell 示例：

```powershell
$env:DEEPSEEK_API_KEY="your-deepseek-key"
$env:SILICONFLOW_API_KEY="your-siliconflow-key"
$env:QDRANT_API_KEY="your-qdrant-key"
./mvnw spring-boot:run
```

也可以参考环境变量模板：

`.env.example`

### 2.4 启动项目

```bash
./mvnw spring-boot:run
```

## 3. 核心接口

### 3.1 知识库

- `POST /api/knowledge-bases`
- `GET /api/knowledge-bases`
- `GET /api/knowledge-bases/{knowledgeBaseId}/documents`
- `POST /api/knowledge-bases/{knowledgeBaseId}/documents/upload`
- `DELETE /api/knowledge-bases/{knowledgeBaseId}/documents/{documentId}`

### 3.2 文档记录

- `GET /api/documents`
- `GET /api/documents/{documentId}`
- `DELETE /api/documents/{documentId}`

### 3.3 会话与对话

- `POST /api/chat/sessions`
- `GET /api/chat/sessions`
- `GET /api/chat/sessions/{sessionId}/messages`
- `POST /api/chat/messages`
- `POST /api/chat/sessions/{sessionId}/messages`
- `POST /api/chat/messages/stream`
- `POST /api/chat/sessions/{sessionId}/messages/stream`
- `DELETE /api/chat/sessions/{sessionId}`

## 4. 流式对话示例

```bash
curl --location 'http://localhost:8080/api/chat/sessions/1/messages/stream' \
--header 'Content-Type: application/json' \
--data '{
  "question": "请总结这个知识库的核心内容",
  "useRag": true,
  "knowledgeBaseId": 1,
  "topK": 5
}'
```

SSE 事件说明：

- `start`：返回会话 ID、用户消息 ID、召回片段
- `delta`：返回增量文本
- `done`：返回完整答案、助手消息 ID、来源片段
- `error`：返回错误信息

## 5. 目录说明

```text
src/main/java/com/example/rag
├─ common       统一响应、异常处理
├─ config       项目配置、Qdrant 初始化
├─ controller   REST 接口
├─ dto          请求/响应 DTO
├─ entity       数据库实体
├─ mapper       MyBatis-Plus Mapper
├─ parser       文档解析器
├─ rag          清洗、切片、检索、Prompt、向量化
└─ service      业务服务
```

## 6. 当前实现说明

- 文档切片策略已调整为“按段落优先切割，超长段落再递归切分”
- `docx` 解析会保留段落边界，提升切片质量
- Embedding 调用已支持自动分批，避免单次请求超过供应商批量限制
- API 密钥已改为通过环境变量读取，适合上传到 GitHub

## 7. 建议的 GitHub 提交前检查

- 确认 `src/main/resources/application.yml` 中没有真实密钥
- 确认本地上传文件目录 `data/` 不会被提交
- 确认 `target/`、日志、`.env` 等文件已被 `.gitignore` 忽略
- 如需公开仓库，建议进一步将数据库账号密码也改为环境变量