<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ChatComposer from '@/components/chat/ChatComposer.vue'
import ChatMessageList from '@/components/chat/ChatMessageList.vue'
import KnowledgeBaseSidePanel from '@/components/chat/KnowledgeBaseSidePanel.vue'
import SessionSidebar from '@/components/chat/SessionSidebar.vue'
import KnowledgeBaseFormDialog from '@/components/knowledge-base/KnowledgeBaseFormDialog.vue'
import { useChatStore } from '@/stores/chat'
import { useDocumentStore } from '@/stores/document'
import { useKnowledgeBaseStore } from '@/stores/knowledge-base'
import { normalizeId, pickLatestAssistantSources } from '@/utils/format'
import { confirmAction, message } from '@/utils/message'

const route = useRoute()
const router = useRouter()
const chatStore = useChatStore()
const documentStore = useDocumentStore()
const knowledgeBaseStore = useKnowledgeBaseStore()

const creatingKnowledgeBase = ref(false)
const knowledgeBaseDialogVisible = ref(false)
const selectedSourceMessageId = ref(null)
const selectedKnowledgeBaseId = ref(null)

const composerForm = reactive({
  question: '',
  useRag: true,
  knowledgeBaseId: '',
  topK: 5,
})

const routeSessionId = computed(() => normalizeId(route.params.sessionId))
const displaySessionId = computed(() => routeSessionId.value || normalizeId(chatStore.activeSessionId))
const activeSession = computed(() =>
  chatStore.sessionList.find((item) => item.id === displaySessionId.value) || null,
)
const activeMessages = computed(() =>
  displaySessionId.value ? chatStore.messageMap[displaySessionId.value] || [] : [],
)
const selectedKnowledgeBase = computed(() =>
  knowledgeBaseStore.findById(selectedKnowledgeBaseId.value),
)
const sideDocuments = computed(() => documentStore.knowledgeBaseDocuments.slice(0, 8))

function applyKnowledgeBaseSelection(knowledgeBaseId) {
  const normalized = normalizeId(knowledgeBaseId)
  selectedKnowledgeBaseId.value = normalized
  composerForm.knowledgeBaseId = normalized || ''
}

function syncSourceSelection(messages) {
  const currentMessage = messages.find((item) => item.id === selectedSourceMessageId.value)

  if (currentMessage?.sourceChunks?.length) {
    return
  }

  const latest = pickLatestAssistantSources(messages)
  selectedSourceMessageId.value = latest.messageId
}

async function loadBaseData() {
  await Promise.allSettled([
    knowledgeBaseStore.fetchList({ silent: true }),
    chatStore.fetchSessions(),
  ])
}

async function loadMessagesIfNeeded() {
  if (!routeSessionId.value) {
    chatStore.setActiveSession(null)
    selectedSourceMessageId.value = null
    return
  }

  chatStore.setActiveSession(routeSessionId.value)
  await chatStore.fetchMessages(routeSessionId.value)

  if (activeSession.value?.knowledgeBaseId) {
    applyKnowledgeBaseSelection(activeSession.value.knowledgeBaseId)
  }

  syncSourceSelection(activeMessages.value)
}

async function loadKnowledgeBaseDocuments(knowledgeBaseId) {
  const normalized = normalizeId(knowledgeBaseId)

  if (!normalized) {
    documentStore.knowledgeBaseDocuments = []
    return
  }

  await documentStore.fetchKnowledgeBaseDocuments(normalized, { silent: true })
}

async function handleNewChat() {
  composerForm.question = ''
  selectedSourceMessageId.value = null
  chatStore.setActiveSession(null)
  await router.push('/chat')
}

async function handleCreateKnowledgeBase(payload) {
  if (!payload.name) {
    message.warning('请输入知识库名称')
    return
  }

  creatingKnowledgeBase.value = true

  try {
    const knowledgeBase = await knowledgeBaseStore.createKnowledgeBase(payload)
    knowledgeBaseDialogVisible.value = false
    applyKnowledgeBaseSelection(knowledgeBase?.id)
    message.success('知识库创建成功')
  } finally {
    creatingKnowledgeBase.value = false
  }
}

async function handleSend() {
  const question = composerForm.question.trim()
  if (!question) {
    return
  }

  if (composerForm.useRag && !selectedKnowledgeBaseId.value) {
    message.warning('启用 RAG 时请先选择知识库')
    return
  }

  const result = await chatStore.sendQuestion(routeSessionId.value, {
    question,
    useRag: composerForm.useRag,
    knowledgeBaseId: selectedKnowledgeBaseId.value || undefined,
    topK: composerForm.topK || undefined,
  })

  composerForm.question = ''

  const actualSessionId = normalizeId(result?.sessionId)
  if (actualSessionId && actualSessionId !== routeSessionId.value) {
    await router.push(`/chat/${actualSessionId}`)
    return
  }

  if (actualSessionId) {
    syncSourceSelection(chatStore.messageMap[actualSessionId] || [])
  }
}

async function handleDeleteSession(session) {
  await confirmAction(`确认删除会话「${session.title || `#${session.id}`}」吗？`)
  await chatStore.removeSession(session.id)
  message.success('会话删除成功')

  if (routeSessionId.value === session.id) {
    await router.push('/chat')
  }
}

function handleSelectSources(messageItem) {
  if (selectedSourceMessageId.value === messageItem.id) {
    selectedSourceMessageId.value = null
    return
  }

  selectedSourceMessageId.value = messageItem.id
}

function handleKnowledgeBaseSelect(item) {
  const nextKnowledgeBaseId = normalizeId(item?.id)

  if (nextKnowledgeBaseId && nextKnowledgeBaseId === selectedKnowledgeBaseId.value) {
    applyKnowledgeBaseSelection(null)
    return
  }

  applyKnowledgeBaseSelection(nextKnowledgeBaseId)
}

async function handleUploadDocument(file) {
  if (!selectedKnowledgeBaseId.value) {
    message.warning('请先选择知识库')
    return
  }

  await documentStore.uploadDocument(selectedKnowledgeBaseId.value, file)
  message.success('文档上传成功')

  await Promise.allSettled([
    loadKnowledgeBaseDocuments(selectedKnowledgeBaseId.value),
    knowledgeBaseStore.fetchList({ silent: true }),
  ])
}

async function handleDeleteDocument(document) {
  await confirmAction(`确认删除文档「${document.originalFileName || document.fileName}」吗？`)
  await documentStore.removeDocument({
    documentId: document.id,
    knowledgeBaseId: selectedKnowledgeBaseId.value,
  })
  message.success('文档删除成功')

  await Promise.allSettled([
    loadKnowledgeBaseDocuments(selectedKnowledgeBaseId.value),
    knowledgeBaseStore.fetchList({ silent: true }),
  ])
}

function handleOpenDocumentPage(item) {
  if (!item?.id) {
    return
  }

  router.push(`/knowledge-bases/${item.id}/documents`)
}

onMounted(async () => {
  await loadBaseData()

  const queryKnowledgeBaseId = normalizeId(route.query.knowledgeBaseId)
  if (queryKnowledgeBaseId) {
    applyKnowledgeBaseSelection(queryKnowledgeBaseId)
  }

  await loadMessagesIfNeeded()
})

watch(
  () => route.params.sessionId,
  async () => {
    await loadMessagesIfNeeded()
  },
)

watch(
  activeMessages,
  (messages) => {
    syncSourceSelection(messages)
  },
  { deep: true },
)

watch(
  selectedKnowledgeBaseId,
  async (knowledgeBaseId) => {
    composerForm.knowledgeBaseId = knowledgeBaseId || ''

    if (knowledgeBaseId) {
      await loadKnowledgeBaseDocuments(knowledgeBaseId)
    } else {
      documentStore.knowledgeBaseDocuments = []
    }
  },
)
</script>

<template>
  <section class="chat-page">
    <aside class="chat-page-sidebar">
      <SessionSidebar
        :sessions="chatStore.sessionList"
        :active-session-id="displaySessionId"
        :knowledge-base-map="knowledgeBaseStore.knowledgeBaseMap"
        :loading="chatStore.sessionLoading"
        @select="router.push(`/chat/${$event.id}`)"
        @create="handleNewChat"
        @delete="handleDeleteSession"
        @refresh="chatStore.fetchSessions()"
      />
    </aside>

    <main class="chat-page-main">
      <div class="chat-main-head app-card">
        <div>
          <h1>{{ activeSession?.title || '新对话' }}</h1>
          <p>
            {{ selectedKnowledgeBase?.name || '未选择知识库' }}
            <span v-if="activeSession?.messageCount"> · {{ activeSession.messageCount }} 条消息</span>
          </p>
        </div>

        <div class="chat-main-actions">
          <el-button @click="handleNewChat">新对话</el-button>
          <el-button
            v-if="selectedKnowledgeBaseId"
            @click="handleOpenDocumentPage({ id: selectedKnowledgeBaseId })"
          >
            管理文档
          </el-button>
        </div>
      </div>

      <ChatMessageList
        :messages="activeMessages"
        :loading="chatStore.messageLoading"
        :selected-message-id="selectedSourceMessageId"
        @select-sources="handleSelectSources"
      />

      <ChatComposer
        :model-value="composerForm"
        :knowledge-base-name="selectedKnowledgeBase?.name"
        :sending="chatStore.sending"
        @update:model-value="Object.assign(composerForm, $event)"
        @submit="handleSend"
      />
    </main>

    <aside class="chat-page-knowledge-base">
      <KnowledgeBaseSidePanel
        :knowledge-bases="knowledgeBaseStore.list"
        :selected-knowledge-base-id="selectedKnowledgeBaseId"
        :selected-knowledge-base="selectedKnowledgeBase"
        :documents="sideDocuments"
        :knowledge-base-loading="knowledgeBaseStore.loading"
        :document-loading="documentStore.listLoading"
        :uploading="documentStore.uploading"
        @select="handleKnowledgeBaseSelect"
        @create="knowledgeBaseDialogVisible = true"
        @refresh-knowledge-bases="knowledgeBaseStore.fetchList()"
        @refresh-documents="loadKnowledgeBaseDocuments(selectedKnowledgeBaseId)"
        @upload="handleUploadDocument"
        @open-documents="handleOpenDocumentPage"
        @delete-document="handleDeleteDocument"
      />
    </aside>

    <KnowledgeBaseFormDialog
      v-model="knowledgeBaseDialogVisible"
      :submitting="creatingKnowledgeBase"
      @submit="handleCreateKnowledgeBase"
    />
  </section>
</template>

<style scoped>
.chat-page {
  display: grid;
  grid-template-columns: clamp(220px, 16vw, 252px) minmax(0, 1fr) clamp(260px, 20vw, 312px);
  gap: 12px;
  min-height: calc(100vh - 24px);
  height: calc(100vh - 24px);
}

.chat-page-sidebar,
.chat-page-main,
.chat-page-knowledge-base {
  min-height: 0;
  height: 100%;
}

.chat-page-main {
  display: grid;
  grid-template-rows: auto minmax(0, 1fr) auto;
  gap: 12px;
}

.chat-main-head {
  padding: 14px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.chat-main-head h1 {
  margin: 0 0 4px;
  font-size: 20px;
  line-height: 1.2;
}

.chat-main-head p {
  margin: 0;
  color: var(--soft-text);
  font-size: 13px;
}

.chat-main-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

@media (max-width: 1440px) {
  .chat-page {
    grid-template-columns: 228px minmax(0, 1fr) 288px;
  }
}

@media (max-width: 1280px) {
  .chat-page {
    grid-template-columns: 214px minmax(0, 1fr) 272px;
  }
}

@media (max-width: 1180px) {
  .chat-page {
    grid-template-columns: 1fr;
    min-height: auto;
    height: auto;
  }
}
</style>
