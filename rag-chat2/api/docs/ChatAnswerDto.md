# ChatAnswerDto


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**sessionId** | **number** |  | [optional] [default to undefined]
**assistantMessageId** | **number** |  | [optional] [default to undefined]
**ragEnabled** | **boolean** |  | [optional] [default to undefined]
**answer** | **string** |  | [optional] [default to undefined]
**sources** | [**Array&lt;SourceChunkDto&gt;**](SourceChunkDto.md) |  | [optional] [default to undefined]

## Example

```typescript
import { ChatAnswerDto } from './api';

const instance: ChatAnswerDto = {
    sessionId,
    assistantMessageId,
    ragEnabled,
    answer,
    sources,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
