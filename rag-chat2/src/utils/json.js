import JSONbigFactory from 'json-bigint'

const JSONbig = JSONbigFactory({ storeAsString: true })

export function parseJsonSafely(value) {
  if (typeof value !== 'string') {
    return value
  }

  const trimmed = value.trim()
  if (!trimmed) {
    return value
  }

  if (!trimmed.startsWith('{') && !trimmed.startsWith('[')) {
    return value
  }

  try {
    return JSONbig.parse(trimmed)
  } catch {
    return value
  }
}
