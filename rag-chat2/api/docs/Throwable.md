# Throwable


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**detailMessage** | **string** | Specific details about the Throwable.  For example, for {@code FileNotFoundException}, this contains the name of the file that could not be found. | [optional] [default to undefined]
**cause** | [**Throwable**](Throwable.md) |  | [optional] [default to undefined]
**stackTrace** | [**Array&lt;StackTraceElement&gt;**](StackTraceElement.md) | The stack trace, as returned by{@link #getStackTrace()}.  The field is initialized to a zero-length array.  A{@code     * null} value of this field indicates subsequent calls to{@link     * #setStackTrace(StackTraceElement[])} and{@link     * #fillInStackTrace()} will be no-ops. | [optional] [default to undefined]
**suppressedExceptions** | [**Array&lt;Throwable&gt;**](Throwable.md) | The list of suppressed exceptions, as returned by{@link     * #getSuppressed()}.  The list is initialized to a zero-element unmodifiable sentinel list.  When a serialized Throwable is read in, if the{@code suppressedExceptions} field points to a zero-element list, the field is reset to the sentinel value. | [optional] [default to undefined]

## Example

```typescript
import { Throwable } from './api';

const instance: Throwable = {
    detailMessage,
    cause,
    stackTrace,
    suppressedExceptions,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
