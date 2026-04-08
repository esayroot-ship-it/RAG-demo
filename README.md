# RAG 前后端项目

这个仓库根目录用于统一管理两个子项目：

- `demo1`：Java / Spring Boot 后端 RAG 服务
- `rag-chat2`：Vue 3 / Vite 前端管理与对话界面

## 项目结构

```text
rag/
├─ demo1/      后端服务
└─ rag-chat2/  前端项目
```

## 后端说明（`demo1`）

基于 `Java 21 + Spring Boot 3.5 + Maven + MyBatis-Plus + MySQL 8 + Qdrant` 的最小可运行 RAG 原型项目。

### 主要功能

- 支持上传 `pdf / docx / txt / md`
- 本地保存原始文件，并将元数据写入 MySQL
- 按文件类型解析文本内容
- 对文本进行清洗与按段落优先切片
- 调用 SiliconFlow `BAAI/bge-m3` 进行向量化
- 将向量写入 Qdrant，支持按知识库过滤检索
- 支持普通问答与基于 SSE 的流式问答
- 支持多轮会话、消息记录与会话删除

### 后端运行准备

- JDK 21
- Maven 3.9+
- MySQL 8.x
- Qdrant

初始化数据库脚本：`demo1/src/main/resources/sql/schema.sql`

主要配置文件：`demo1/src/main/resources/application.yml`

建议通过环境变量注入 API 密钥：

- `DEEPSEEK_API_KEY`
- `SILICONFLOW_API_KEY`
- `QDRANT_API_KEY`

PowerShell 示例：

```powershell
$env:DEEPSEEK_API_KEY="your-deepseek-key"
$env:SILICONFLOW_API_KEY="your-siliconflow-key"
$env:QDRANT_API_KEY="your-qdrant-key"
cd demo1
./mvnw spring-boot:run
```

也可以参考环境变量模板：`demo1/.env.example`

### 后端核心接口

#### 知识库

- `POST /api/knowledge-bases`
- `GET /api/knowledge-bases`
- `GET /api/knowledge-bases/{knowledgeBaseId}/documents`
- `POST /api/knowledge-bases/{knowledgeBaseId}/documents/upload`
- `DELETE /api/knowledge-bases/{knowledgeBaseId}/documents/{documentId}`

#### 文档记录

- `GET /api/documents`
- `GET /api/documents/{documentId}`
- `DELETE /api/documents/{documentId}`

#### 会话与对话

- `POST /api/chat/sessions`
- `GET /api/chat/sessions`
- `GET /api/chat/sessions/{sessionId}/messages`
- `POST /api/chat/messages`
- `POST /api/chat/sessions/{sessionId}/messages`
- `POST /api/chat/messages/stream`
- `POST /api/chat/sessions/{sessionId}/messages/stream`
- `DELETE /api/chat/sessions/{sessionId}`

### 流式对话示例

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

## 前端说明（`rag-chat2`）

前端基于 `Vue 3 + Vite + Element Plus + Pinia + Vue Router`，用于对接后端 RAG 接口，实现知识库、文档和聊天页面。

### 前端运行方式

```powershell
cd rag-chat2
npm install
npm run dev
```

可用脚本：

- `npm run dev`
- `npm run build`
- `npm run preview`

默认接口地址配置在：

- `rag-chat2/.env`
- `rag-chat2/.env.development`

当前默认值：`VITE_API_BASE_URL=http://localhost:8080`

## 推荐启动顺序

1. 先启动 MySQL 和 Qdrant
2. 启动后端 `demo1`
3. 启动前端 `rag-chat2`
4. 在浏览器访问 Vite 开发地址

## 提交前建议

- 确认 `demo1/src/main/resources/application.yml` 中没有真实密钥
- 确认本地上传文件目录 `demo1/data/` 不会被提交
- 确认 `target/`、`node_modules/`、`dist/`、日志、`.env` 等文件已被忽略
- 如需公开仓库，建议将数据库账号密码也改为环境变量
