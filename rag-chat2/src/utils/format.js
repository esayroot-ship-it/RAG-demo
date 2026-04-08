export function formatDateTime(value) {
  if (!value) {
    return '-'
  }

  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }

  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false,
  }).format(date)
}

export function formatFileSize(size) {
  const normalizedSize = Number(size)

  if (!Number.isFinite(normalizedSize)) {
    return '-'
  }

  if (normalizedSize < 1024) {
    return `${normalizedSize} B`
  }

  const units = ['KB', 'MB', 'GB', 'TB']
  let value = normalizedSize
  let unitIndex = -1

  while (value >= 1024 && unitIndex < units.length - 1) {
    value /= 1024
    unitIndex += 1
  }

  return `${value.toFixed(value >= 10 ? 1 : 2)} ${units[unitIndex]}`
}

export function truncateText(value, length = 48) {
  if (!value) {
    return '-'
  }

  if (value.length <= length) {
    return value
  }

  return `${value.slice(0, length)}...`
}

export function normalizeId(value) {
  if (value === null || value === undefined) {
    return null
  }

  if (typeof value === 'string') {
    const trimmed = value.trim()
    return trimmed ? trimmed : null
  }

  if (typeof value === 'number') {
    return Number.isFinite(value) ? String(value) : null
  }

  if (typeof value === 'bigint') {
    return value.toString()
  }

  return String(value)
}

export function buildKnowledgeBaseMap(items = []) {
  return items.reduce((map, item) => {
    const id = normalizeId(item?.id)
    if (id) {
      map[id] = item.name || `知识库 #${id}`
    }
    return map
  }, {})
}

export function pickLatestAssistantSources(messages = []) {
  for (let index = messages.length - 1; index >= 0; index -= 1) {
    const message = messages[index]
    if (message?.role === 'assistant' && Array.isArray(message.sourceChunks) && message.sourceChunks.length > 0) {
      return {
        messageId: message.id,
        sources: message.sourceChunks,
      }
    }
  }

  return {
    messageId: null,
    sources: [],
  }
}
