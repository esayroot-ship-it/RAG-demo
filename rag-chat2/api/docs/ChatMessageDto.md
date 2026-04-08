# ChatMessageDto


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**id** | **number** |  | [optional] [default to undefined]
**sessionId** | **number** |  | [optional] [default to undefined]
**role** | **string** |  | [optional] [default to undefined]
**content** | **string** |  | [optional] [default to undefined]
**ragEnabled** | **boolean** |  | [optional] [default to undefined]
**modelName** | **string** |  | [optional] [default to undefined]
**sourceChunks** | [**Array&lt;SourceChunkDto&gt;**](SourceChunkDto.md) |  | [optional] [default to undefined]
**createdAt** | **string** |  | [optional] [default to undefined]

## Example

```typescript
import { ChatMessageDto } from './api';

const instance: ChatMessageDto = {
    id,
    sessionId,
    role,
    content,
    ragEnabled,
    modelName,
    sourceChunks,
    createdAt,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
