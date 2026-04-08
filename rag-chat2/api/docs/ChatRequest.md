# ChatRequest


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**question** | **string** |  | [default to undefined]
**useRag** | **boolean** | 是否启用 RAG 检索增强。 | [optional] [default to false]
**knowledgeBaseId** | **number** | 当前提问可显式指定知识库；为空时回退到会话绑定的知识库。 | [optional] [default to undefined]
**topK** | **number** | 检索返回的上下文片段数量。 | [optional] [default to undefined]

## Example

```typescript
import { ChatRequest } from './api';

const instance: ChatRequest = {
    question,
    useRag,
    knowledgeBaseId,
    topK,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
