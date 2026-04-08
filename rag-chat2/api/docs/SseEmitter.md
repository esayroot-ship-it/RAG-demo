# SseEmitter


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**timeout** | **number** |  | [optional] [default to undefined]
**handler** | **object** |  | [optional] [default to undefined]
**earlySendAttempts** | [**Array&lt;DataWithMediaType&gt;**](DataWithMediaType.md) |  | [optional] [default to undefined]
**complete** | **boolean** |  | [optional] [default to undefined]
**failure** | [**Throwable**](Throwable.md) |  | [optional] [default to undefined]
**timeoutCallback** | [**DefaultCallback**](DefaultCallback.md) |  | [optional] [default to undefined]
**errorCallback** | **object** |  | [optional] [default to undefined]
**completionCallback** | [**DefaultCallback**](DefaultCallback.md) |  | [optional] [default to undefined]

## Example

```typescript
import { SseEmitter } from './api';

const instance: SseEmitter = {
    timeout,
    handler,
    earlySendAttempts,
    complete,
    failure,
    timeoutCallback,
    errorCallback,
    completionCallback,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
