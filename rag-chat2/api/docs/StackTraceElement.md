# StackTraceElement


## Properties

Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**classLoaderName** | **string** | The name of the class loader. | [optional] [default to undefined]
**moduleName** | **string** | The module name. | [optional] [default to undefined]
**moduleVersion** | **string** | The module version. | [optional] [default to undefined]
**declaringClass** | **string** | The declaring class. | [optional] [default to undefined]
**methodName** | **string** | The method name. | [optional] [default to undefined]
**fileName** | **string** | The source file name. | [optional] [default to undefined]
**lineNumber** | **number** | The source line number. | [optional] [default to undefined]
**format** | **number** | Control to show full or partial module, package, and class names. | [optional] [default to 0]

## Example

```typescript
import { StackTraceElement } from './api';

const instance: StackTraceElement = {
    classLoaderName,
    moduleName,
    moduleVersion,
    declaringClass,
    methodName,
    fileName,
    lineNumber,
    format,
};
```

[[Back to Model list]](../README.md#documentation-for-models) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to README]](../README.md)
