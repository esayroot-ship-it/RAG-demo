# DefaultApi

All URIs are relative to *http://localhost*

|Method | HTTP request | Description|
|------------- | ------------- | -------------|
|[**apiChatMessagesPost**](#apichatmessagespost) | **POST** /api/chat/messages | 自动创建会话的同步问答接口。|
|[**apiChatMessagesStreamPost**](#apichatmessagesstreampost) | **POST** /api/chat/messages/stream | 自动创建会话的流式问答接口。|
|[**apiChatSessionsGet**](#apichatsessionsget) | **GET** /api/chat/sessions | 查询会话列表。|
|[**apiChatSessionsPost**](#apichatsessionspost) | **POST** /api/chat/sessions | 创建新的聊天会话。|
|[**apiChatSessionsSessionIdDelete**](#apichatsessionssessioniddelete) | **DELETE** /api/chat/sessions/{sessionId} | 删除会话及其消息。|
|[**apiChatSessionsSessionIdMessagesGet**](#apichatsessionssessionidmessagesget) | **GET** /api/chat/sessions/{sessionId}/messages | 查询某个会话下的消息详情。|
|[**apiChatSessionsSessionIdMessagesPost**](#apichatsessionssessionidmessagespost) | **POST** /api/chat/sessions/{sessionId}/messages | 同步问答接口。|
|[**apiChatSessionsSessionIdMessagesStreamPost**](#apichatsessionssessionidmessagesstreampost) | **POST** /api/chat/sessions/{sessionId}/messages/stream | 流式问答接口，基于 SSE 推送增量内容。|
|[**apiDocumentsDocumentIdDelete**](#apidocumentsdocumentiddelete) | **DELETE** /api/documents/{documentId} | 删除文档记录、本地文件和向量数据。|
|[**apiDocumentsDocumentIdGet**](#apidocumentsdocumentidget) | **GET** /api/documents/{documentId} | 查询文档详情。|
|[**apiDocumentsGet**](#apidocumentsget) | **GET** /api/documents | 查询文档上传记录。|
|[**apiKnowledgeBasesGet**](#apiknowledgebasesget) | **GET** /api/knowledge-bases | 查询知识库列表。|
|[**apiKnowledgeBasesKnowledgeBaseIdDocumentsDocumentIdDelete**](#apiknowledgebasesknowledgebaseiddocumentsdocumentiddelete) | **DELETE** /api/knowledge-bases/{knowledgeBaseId}/documents/{documentId} | 删除知识库下的文档及其向量数据。|
|[**apiKnowledgeBasesKnowledgeBaseIdDocumentsGet**](#apiknowledgebasesknowledgebaseiddocumentsget) | **GET** /api/knowledge-bases/{knowledgeBaseId}/documents | 查询知识库下的文档列表。|
|[**apiKnowledgeBasesKnowledgeBaseIdDocumentsUploadPost**](#apiknowledgebasesknowledgebaseiddocumentsuploadpost) | **POST** /api/knowledge-bases/{knowledgeBaseId}/documents/upload | 上传文档并同步完成索引。|
|[**apiKnowledgeBasesPost**](#apiknowledgebasespost) | **POST** /api/knowledge-bases | 新建知识库。|

# **apiChatMessagesPost**
> ApiResponseChatAnswerDto apiChatMessagesPost()



### Example

```typescript
import {
    DefaultApi,
    Configuration,
    ChatRequest
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let chatRequest: ChatRequest; // (optional)

const { status, data } = await apiInstance.apiChatMessagesPost(
    chatRequest
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **chatRequest** | **ChatRequest**|  | |


### Return type

**ApiResponseChatAnswerDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiChatMessagesStreamPost**
> SseEmitter apiChatMessagesStreamPost()



### Example

```typescript
import {
    DefaultApi,
    Configuration,
    ChatRequest
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let chatRequest: ChatRequest; // (optional)

const { status, data } = await apiInstance.apiChatMessagesStreamPost(
    chatRequest
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **chatRequest** | **ChatRequest**|  | |


### Return type

**SseEmitter**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiChatSessionsGet**
> ApiResponseListChatSessionDto apiChatSessionsGet()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

const { status, data } = await apiInstance.apiChatSessionsGet();
```

### Parameters
This endpoint does not have any parameters.


### Return type

**ApiResponseListChatSessionDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiChatSessionsPost**
> ApiResponseChatSessionDto apiChatSessionsPost()



### Example

```typescript
import {
    DefaultApi,
    Configuration,
    CreateSessionRequest
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let createSessionRequest: CreateSessionRequest; // (optional)

const { status, data } = await apiInstance.apiChatSessionsPost(
    createSessionRequest
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **createSessionRequest** | **CreateSessionRequest**|  | |


### Return type

**ApiResponseChatSessionDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiChatSessionsSessionIdDelete**
> ApiResponseVoid apiChatSessionsSessionIdDelete()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let sessionId: number; // (default to undefined)

const { status, data } = await apiInstance.apiChatSessionsSessionIdDelete(
    sessionId
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **sessionId** | [**number**] |  | defaults to undefined|


### Return type

**ApiResponseVoid**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiChatSessionsSessionIdMessagesGet**
> ApiResponseListChatMessageDto apiChatSessionsSessionIdMessagesGet()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let sessionId: number; // (default to undefined)

const { status, data } = await apiInstance.apiChatSessionsSessionIdMessagesGet(
    sessionId
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **sessionId** | [**number**] |  | defaults to undefined|


### Return type

**ApiResponseListChatMessageDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiChatSessionsSessionIdMessagesPost**
> ApiResponseChatAnswerDto apiChatSessionsSessionIdMessagesPost()



### Example

```typescript
import {
    DefaultApi,
    Configuration,
    ChatRequest
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let sessionId: number; // (default to undefined)
let chatRequest: ChatRequest; // (optional)

const { status, data } = await apiInstance.apiChatSessionsSessionIdMessagesPost(
    sessionId,
    chatRequest
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **chatRequest** | **ChatRequest**|  | |
| **sessionId** | [**number**] |  | defaults to undefined|


### Return type

**ApiResponseChatAnswerDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiChatSessionsSessionIdMessagesStreamPost**
> SseEmitter apiChatSessionsSessionIdMessagesStreamPost()



### Example

```typescript
import {
    DefaultApi,
    Configuration,
    ChatRequest
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let sessionId: number; // (default to undefined)
let chatRequest: ChatRequest; // (optional)

const { status, data } = await apiInstance.apiChatSessionsSessionIdMessagesStreamPost(
    sessionId,
    chatRequest
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **chatRequest** | **ChatRequest**|  | |
| **sessionId** | [**number**] |  | defaults to undefined|


### Return type

**SseEmitter**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiDocumentsDocumentIdDelete**
> ApiResponseVoid apiDocumentsDocumentIdDelete()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let documentId: number; // (default to undefined)

const { status, data } = await apiInstance.apiDocumentsDocumentIdDelete(
    documentId
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **documentId** | [**number**] |  | defaults to undefined|


### Return type

**ApiResponseVoid**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiDocumentsDocumentIdGet**
> ApiResponseDocumentDto apiDocumentsDocumentIdGet()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let documentId: number; // (default to undefined)

const { status, data } = await apiInstance.apiDocumentsDocumentIdGet(
    documentId
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **documentId** | [**number**] |  | defaults to undefined|


### Return type

**ApiResponseDocumentDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiDocumentsGet**
> ApiResponseListDocumentDto apiDocumentsGet()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let knowledgeBaseId: number; // (optional) (default to undefined)
let parseStatus: string; // (optional) (default to undefined)
let indexStatus: string; // (optional) (default to undefined)

const { status, data } = await apiInstance.apiDocumentsGet(
    knowledgeBaseId,
    parseStatus,
    indexStatus
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **knowledgeBaseId** | [**number**] |  | (optional) defaults to undefined|
| **parseStatus** | [**string**] |  | (optional) defaults to undefined|
| **indexStatus** | [**string**] |  | (optional) defaults to undefined|


### Return type

**ApiResponseListDocumentDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiKnowledgeBasesGet**
> ApiResponseListKnowledgeBaseDto apiKnowledgeBasesGet()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

const { status, data } = await apiInstance.apiKnowledgeBasesGet();
```

### Parameters
This endpoint does not have any parameters.


### Return type

**ApiResponseListKnowledgeBaseDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiKnowledgeBasesKnowledgeBaseIdDocumentsDocumentIdDelete**
> ApiResponseVoid apiKnowledgeBasesKnowledgeBaseIdDocumentsDocumentIdDelete()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let knowledgeBaseId: number; // (default to undefined)
let documentId: number; // (default to undefined)

const { status, data } = await apiInstance.apiKnowledgeBasesKnowledgeBaseIdDocumentsDocumentIdDelete(
    knowledgeBaseId,
    documentId
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **knowledgeBaseId** | [**number**] |  | defaults to undefined|
| **documentId** | [**number**] |  | defaults to undefined|


### Return type

**ApiResponseVoid**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiKnowledgeBasesKnowledgeBaseIdDocumentsGet**
> ApiResponseListDocumentDto apiKnowledgeBasesKnowledgeBaseIdDocumentsGet()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let knowledgeBaseId: number; // (default to undefined)

const { status, data } = await apiInstance.apiKnowledgeBasesKnowledgeBaseIdDocumentsGet(
    knowledgeBaseId
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **knowledgeBaseId** | [**number**] |  | defaults to undefined|


### Return type

**ApiResponseListDocumentDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiKnowledgeBasesKnowledgeBaseIdDocumentsUploadPost**
> ApiResponseDocumentDto apiKnowledgeBasesKnowledgeBaseIdDocumentsUploadPost()



### Example

```typescript
import {
    DefaultApi,
    Configuration
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let knowledgeBaseId: number; // (default to undefined)
let file: File; // (default to undefined)

const { status, data } = await apiInstance.apiKnowledgeBasesKnowledgeBaseIdDocumentsUploadPost(
    knowledgeBaseId,
    file
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **knowledgeBaseId** | [**number**] |  | defaults to undefined|
| **file** | [**File**] |  | defaults to undefined|


### Return type

**ApiResponseDocumentDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **apiKnowledgeBasesPost**
> ApiResponseKnowledgeBaseDto apiKnowledgeBasesPost()



### Example

```typescript
import {
    DefaultApi,
    Configuration,
    KnowledgeBaseCreateRequest
} from './api';

const configuration = new Configuration();
const apiInstance = new DefaultApi(configuration);

let knowledgeBaseCreateRequest: KnowledgeBaseCreateRequest; // (optional)

const { status, data } = await apiInstance.apiKnowledgeBasesPost(
    knowledgeBaseCreateRequest
);
```

### Parameters

|Name | Type | Description  | Notes|
|------------- | ------------- | ------------- | -------------|
| **knowledgeBaseCreateRequest** | **KnowledgeBaseCreateRequest**|  | |


### Return type

**ApiResponseKnowledgeBaseDto**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
|**200** |  |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

