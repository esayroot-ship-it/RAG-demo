import { buildApiPath } from '@/api/http'
import { parseJsonSafely } from '@/utils/json'

function createSseParser(onEvent) {
  let buffer = ''

  function flushEvent(rawEvent) {
    const normalizedEvent = rawEvent.replace(/\r/g, '').trim()
    if (!normalizedEvent) {
      return
    }

    const lines = normalizedEvent.split('\n')
    const event = {
      event: 'message',
      data: '',
    }
    const dataLines = []

    lines.forEach((line) => {
      if (line.startsWith('event:')) {
        event.event = line.slice(6).trim() || 'message'
      } else if (line.startsWith('data:')) {
        dataLines.push(line.slice(5).trimStart())
      }
    })

    event.data = dataLines.join('\n')
    onEvent(event)
  }

  return {
    push(chunk) {
      buffer += chunk.replace(/\r\n/g, '\n')
      let splitIndex = buffer.indexOf('\n\n')

      while (splitIndex !== -1) {
        const rawEvent = buffer.slice(0, splitIndex)
        buffer = buffer.slice(splitIndex + 2)
        flushEvent(rawEvent)
        splitIndex = buffer.indexOf('\n\n')
      }
    },
    end() {
      if (buffer.trim()) {
        flushEvent(buffer)
      }
      buffer = ''
    },
  }
}

function normalizeChunk(event) {
  const raw = event?.data ?? ''

  if (!raw) {
    return {
      done: event?.event === 'done',
      event: event?.event || 'message',
      delta: '',
      answer: '',
      sessionId: null,
      assistantMessageId: null,
      sources: [],
      raw,
      parsed: null,
    }
  }

  if (raw === '[DONE]') {
    return {
      done: true,
      event: 'done',
      delta: '',
      answer: '',
      sessionId: null,
      assistantMessageId: null,
      sources: [],
      raw,
      parsed: null,
    }
  }

  const parsed = parseJsonSafely(raw)

  if (typeof parsed === 'string') {
    return {
      done: event?.event === 'done',
      event: event?.event || 'message',
      delta: parsed,
      answer: parsed,
      sessionId: null,
      assistantMessageId: null,
      sources: [],
      raw,
      parsed,
    }
  }

  const nestedData = parsed?.data && typeof parsed.data === 'object' ? parsed.data : null
  const choice = Array.isArray(parsed?.choices) ? parsed.choices[0] : null
  const choiceDelta = choice?.delta ?? null
  const choiceMessage = choice?.message ?? null
  const finishReason = choice?.finish_reason ?? choice?.finishReason ?? null

  function normalizeTextValue(value) {
    if (value == null) {
      return ''
    }

    if (typeof value === 'string') {
      return value
    }

    if (typeof value === 'number' || typeof value === 'boolean') {
      return String(value)
    }

    if (Array.isArray(value)) {
      return value.map((item) => normalizeTextValue(item)).join('')
    }

    if (typeof value === 'object') {
      if (typeof value.text === 'string') {
        return value.text
      }

      if (typeof value.answer === 'string') {
        return value.answer
      }

      if (typeof value.content === 'string') {
        return value.content
      }

      if (Array.isArray(value.content)) {
        return normalizeTextValue(value.content)
      }

      if (typeof value.delta === 'string') {
        return value.delta
      }

      if (Array.isArray(value.delta)) {
        return normalizeTextValue(value.delta)
      }
    }

    return ''
  }

  function pickFirstText(...values) {
    for (const value of values) {
      const normalized = normalizeTextValue(value)
      if (normalized) {
        return normalized
      }
    }

    return ''
  }

  const sessionId = parsed?.sessionId ?? nestedData?.sessionId ?? null
  const assistantMessageId =
    parsed?.assistantMessageId ?? nestedData?.assistantMessageId ?? null
  const sources =
    parsed?.sources ||
    parsed?.sourceChunks ||
    nestedData?.sources ||
    nestedData?.sourceChunks ||
    []
  const delta = pickFirstText(
    parsed?.delta,
    nestedData?.delta,
    parsed?.token,
    nestedData?.token,
    parsed?.chunk,
    nestedData?.chunk,
    choiceDelta?.content,
    choiceDelta?.text,
    choiceDelta,
    parsed?.type === 'delta' ? parsed?.content : '',
    parsed?.type === 'delta' ? parsed?.data : '',
  )
  const answer = pickFirstText(
    parsed?.answer,
    nestedData?.answer,
    parsed?.content,
    nestedData?.content,
    parsed?.text,
    nestedData?.text,
    parsed?.message,
    nestedData?.message,
    parsed?.data,
    choiceMessage?.content,
    choiceMessage,
    choice?.text,
  )

  return {
    done: Boolean(
      parsed?.done ||
        parsed?.finish ||
        parsed?.completed ||
        finishReason ||
        parsed?.type === 'done' ||
        event?.event === 'done',
    ),
    event: event?.event || parsed?.type || 'message',
    delta,
    answer,
    sessionId,
    assistantMessageId,
    sources: Array.isArray(sources) ? sources : [],
    raw,
    parsed,
  }
}

export async function streamPost(url, payload, handlers = {}) {
  const response = await fetch(buildApiPath(url), {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'text/event-stream',
    },
    body: JSON.stringify(payload),
  })

  if (!response.ok) {
    throw new Error(`流式请求失败 (${response.status})`)
  }

  if (!response.body) {
    throw new Error('当前环境不支持流式读取')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  const parser = createSseParser((event) => {
    handlers.onMessage?.(normalizeChunk(event))
  })

  try {
    while (true) {
      const result = await reader.read()

      if (result.done) {
        break
      }

      parser.push(decoder.decode(result.value, { stream: true }))
    }

    parser.push(decoder.decode())
    parser.end()
    handlers.onComplete?.()
  } finally {
    reader.releaseLock()
  }
}
