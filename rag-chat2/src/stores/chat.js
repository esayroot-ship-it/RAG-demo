import { defineStore } from 'pinia'
import {
  createSession,
  deleteSession,
  getSessionList,
  getSessionMessages,
  sendMessage,
  sendStreamMessage,
} from '@/api/modules/chat'
import { normalizeId } from '@/utils/format'

function toCount(value) {
  const normalized = Number(value)
  return Number.isFinite(normalized) ? normalized : 0
}

function toTime(value) {
  if (!value) {
    return 0
  }

  const timestamp = new Date(value).getTime()
  return Number.isFinite(timestamp) ? timestamp : 0
}

function normalizeSessionList(items = []) {
  const sessionMap = new Map()

  items.forEach((item) => {
    const id = normalizeId(item?.id)
    if (!id) {
      return
    }

    const normalized = {
      ...item,
      id,
      knowledgeBaseId: normalizeId(item?.knowledgeBaseId),
      messageCount: toCount(item?.messageCount),
      title: item?.title || '',
      lastMessagePreview: item?.lastMessagePreview || '',
    }

    const hasContent =
      normalized.messageCount > 0 ||
      Boolean(normalized.lastMessagePreview) ||
      Boolean(normalized.lastMessageTime)

    if (!hasContent) {
      return
    }

    const previous = sessionMap.get(id)
    const currentTime = toTime(normalized.lastMessageTime || normalized.createdAt)
    const previousTime = toTime(previous?.lastMessageTime || previous?.createdAt)

    if (!previous || currentTime >= previousTime) {
      sessionMap.set(id, normalized)
    }
  })

  return [...sessionMap.values()].sort((left, right) => {
    const rightTime = toTime(right.lastMessageTime || right.createdAt)
    const leftTime = toTime(left.lastMessageTime || left.createdAt)
    return rightTime - leftTime
  })
}

function normalizeMessageList(items = [], sessionId) {
  const messageMap = new Map()

  items.forEach((item, index) => {
    const id = normalizeId(item?.id) || `${sessionId}-${item?.role || 'message'}-${index}`
    const sortSeed = `${toTime(item?.createdAt)}-${index}`

    messageMap.set(id, {
      ...item,
      id,
      sessionId: normalizeId(item?.sessionId) || sessionId,
      sourceChunks: Array.isArray(item?.sourceChunks) ? item.sourceChunks : [],
      sortSeed,
    })
  })

  return [...messageMap.values()]
    .sort((left, right) => {
      if (left.sortSeed === right.sortSeed) {
        return String(left.id).localeCompare(String(right.id))
      }

      return left.sortSeed.localeCompare(right.sortSeed)
    })
    .map(({ sortSeed, ...item }) => item)
}

function createTempMessage(sessionId, role, content = '', extra = {}) {
  return {
    id: `${role}-${Date.now()}-${Math.random().toString(16).slice(2, 8)}`,
    sessionId,
    role,
    content,
    createdAt: new Date().toISOString(),
    sourceChunks: [],
    ...extra,
  }
}

function upsertMessage(list, nextMessage) {
  const index = list.findIndex((item) => item.id === nextMessage.id)

  if (index === -1) {
    list.push(nextMessage)
  } else {
    list.splice(index, 1, nextMessage)
  }
}

function mergeStreamText(currentText, incomingText) {
  if (!incomingText) {
    return currentText || ''
  }

  if (!currentText) {
    return incomingText
  }

  if (currentText === incomingText) {
    return currentText
  }

  if (incomingText.startsWith(currentText)) {
    return incomingText
  }

  if (currentText.startsWith(incomingText)) {
    return currentText
  }

  const maxOverlap = Math.min(currentText.length, incomingText.length)

  for (let size = maxOverlap; size > 0; size -= 1) {
    if (currentText.slice(-size) === incomingText.slice(0, size)) {
      return currentText + incomingText.slice(size)
    }
  }

  return currentText + incomingText
}

function applyAssistantChunk(message, chunk) {
  if (chunk.answer && message.content && chunk.answer.startsWith(message.content)) {
    message.content = chunk.answer
  } else if (chunk.delta) {
    message.content = mergeStreamText(message.content, chunk.delta)
  } else if (chunk.answer) {
    message.content = mergeStreamText(message.content, chunk.answer)
  }

  if (Array.isArray(chunk.sources) && chunk.sources.length > 0) {
    message.sourceChunks = chunk.sources
  }

  if (chunk.assistantMessageId != null) {
    message.serverMessageId = normalizeId(chunk.assistantMessageId)
  }
}

export const useChatStore = defineStore('chat', {
  state: () => ({
    sessionList: [],
    messageMap: {},
    activeSessionId: null,
    sessionLoading: false,
    messageLoading: false,
    sending: false,
  }),
  getters: {
    activeSession(state) {
      return state.sessionList.find((item) => item.id === state.activeSessionId) || null
    },
    activeMessages(state) {
      return state.messageMap[state.activeSessionId] || []
    },
  },
  actions: {
    async fetchSessions(options = {}) {
      if (!options.silent) {
        this.sessionLoading = true
      }

      try {
        const sessions = await getSessionList()
        this.sessionList = normalizeSessionList(Array.isArray(sessions) ? sessions : [])
        return this.sessionList
      } finally {
        this.sessionLoading = false
      }
    },
    async createSession(payload = {}) {
      const session = await createSession(payload)
      await this.fetchSessions({ silent: true })
      return session
    },
    setActiveSession(sessionId) {
      this.activeSessionId = normalizeId(sessionId)
    },
    async fetchMessages(sessionId, options = {}) {
      const normalizedSessionId = normalizeId(sessionId)
      if (!normalizedSessionId) {
        return []
      }

      if (!options.silent) {
        this.messageLoading = true
      }

      try {
        const messages = await getSessionMessages(normalizedSessionId)
        this.messageMap = {
          ...this.messageMap,
          [normalizedSessionId]: normalizeMessageList(
            Array.isArray(messages) ? messages : [],
            normalizedSessionId,
          ),
        }
        return this.messageMap[normalizedSessionId]
      } finally {
        this.messageLoading = false
      }
    },
    async removeSession(sessionId) {
      const normalizedSessionId = normalizeId(sessionId)
      if (!normalizedSessionId) {
        return
      }

      await deleteSession(normalizedSessionId)

      const nextMap = { ...this.messageMap }
      delete nextMap[normalizedSessionId]
      this.messageMap = nextMap

      if (this.activeSessionId === normalizedSessionId) {
        this.activeSessionId = null
      }

      await this.fetchSessions({ silent: true })
    },
    async sendQuestion(sessionId, payload, options = {}) {
      this.sending = true

      const requestedSessionId = normalizeId(sessionId)
      const draftKey = requestedSessionId || `draft-${Date.now()}`

      const userMessage = createTempMessage(draftKey, 'user', payload.question, {
        ragEnabled: payload.useRag,
      })
      const assistantMessage = createTempMessage(draftKey, 'assistant', '', {
        ragEnabled: payload.useRag,
        streaming: true,
      })

      let currentKey = draftKey
      let actualSessionId = requestedSessionId
      const baseMessages = [...(this.messageMap[currentKey] || [])]
      upsertMessage(baseMessages, userMessage)
      upsertMessage(baseMessages, assistantMessage)

      this.messageMap = {
        ...this.messageMap,
        [currentKey]: baseMessages,
      }
      this.activeSessionId = currentKey

      const migrateMessages = (nextSessionId) => {
        const normalizedSessionId = normalizeId(nextSessionId)
        if (!normalizedSessionId || normalizedSessionId === currentKey) {
          if (normalizedSessionId) {
            actualSessionId = normalizedSessionId
            this.activeSessionId = normalizedSessionId
          }
          return
        }

        const currentMessages = [...(this.messageMap[currentKey] || [])].map((item) => ({
          ...item,
          sessionId: normalizedSessionId,
        }))

        const nextMap = { ...this.messageMap }
        delete nextMap[currentKey]
        nextMap[normalizedSessionId] = currentMessages
        this.messageMap = nextMap

        currentKey = normalizedSessionId
        actualSessionId = normalizedSessionId
        this.activeSessionId = normalizedSessionId
      }

      let streamReceivedContent = false
      let lastError = null

      try {
        if (options.stream !== false) {
          try {
            await sendStreamMessage(requestedSessionId, payload, {
              onMessage: (chunk) => {
                if (chunk.sessionId != null) {
                  migrateMessages(chunk.sessionId)
                }

                const currentMessages = [...(this.messageMap[currentKey] || [])]
                const currentAssistant =
                  currentMessages.find((item) => item.id === assistantMessage.id) || assistantMessage

                applyAssistantChunk(currentAssistant, chunk)
                currentAssistant.streaming = !chunk.done

                if (currentAssistant.content) {
                  streamReceivedContent = true
                }

                upsertMessage(currentMessages, currentAssistant)
                this.messageMap = {
                  ...this.messageMap,
                  [currentKey]: currentMessages,
                }
              },
            })
          } catch (error) {
            lastError = error
          }
        }

        if (!streamReceivedContent) {
          try {
            const answer = await sendMessage(requestedSessionId, payload)

            if (answer?.sessionId != null) {
              migrateMessages(answer.sessionId)
            }

            const currentMessages = [...(this.messageMap[currentKey] || [])]
            const currentAssistant =
              currentMessages.find((item) => item.id === assistantMessage.id) || assistantMessage

            currentAssistant.content = answer?.answer || ''
            currentAssistant.sourceChunks = Array.isArray(answer?.sources) ? answer.sources : []
            currentAssistant.streaming = false
            currentAssistant.serverMessageId = normalizeId(answer?.assistantMessageId)

            upsertMessage(currentMessages, currentAssistant)
            this.messageMap = {
              ...this.messageMap,
              [currentKey]: currentMessages,
            }

            lastError = null
          } catch (error) {
            lastError = error
          }
        }

        if (lastError) {
          throw lastError
        }

        if (actualSessionId) {
          await this.fetchMessages(actualSessionId, { silent: true })
        }
        await this.fetchSessions({ silent: true })

        return {
          sessionId: actualSessionId,
        }
      } catch (error) {
        const currentMessages = [...(this.messageMap[currentKey] || [])]
        const currentAssistant =
          currentMessages.find((item) => item.id === assistantMessage.id) || assistantMessage

        currentAssistant.streaming = false
        currentAssistant.error = true
        currentAssistant.content =
          currentAssistant.content || '消息发送失败，请检查后端服务或接口格式。'

        upsertMessage(currentMessages, currentAssistant)
        this.messageMap = {
          ...this.messageMap,
          [currentKey]: currentMessages,
        }

        throw error
      } finally {
        this.sending = false
      }
    },
  },
})
