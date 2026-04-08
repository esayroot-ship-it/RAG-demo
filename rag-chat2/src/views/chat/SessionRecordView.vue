<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import PageContainer from '@/components/common/PageContainer.vue'
import SessionHistoryDrawer from '@/components/chat/SessionHistoryDrawer.vue'
import { useChatStore } from '@/stores/chat'
import { useKnowledgeBaseStore } from '@/stores/knowledge-base'
import { confirmAction, message } from '@/utils/message'
import { formatDateTime, truncateText } from '@/utils/format'

const router = useRouter()
const chatStore = useChatStore()
const knowledgeBaseStore = useKnowledgeBaseStore()

const drawerVisible = ref(false)
const currentSession = ref(null)

const drawerMessages = computed(() =>
  currentSession.value ? chatStore.messageMap[currentSession.value.id] || [] : [],
)

async function loadData() {
  await Promise.allSettled([
    knowledgeBaseStore.fetchList({ silent: true }),
    chatStore.fetchSessions(),
  ])
}

async function handleViewHistory(row) {
  currentSession.value = row
  drawerVisible.value = true
  await chatStore.fetchMessages(row.id)
}

async function handleDelete(row) {
  await confirmAction(`确认删除会话「${row.title || `#${row.id}`}」吗？`)
  await chatStore.removeSession(row.id)
  message.success('会话删除成功')
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <PageContainer title="会话记录" description="查看所有会话记录，查看历史消息或进入会话继续提问。">
    <div class="app-card list-card">
      <el-table :data="chatStore.sessionList" :loading="chatStore.sessionLoading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column label="知识库" min-width="180">
          <template #default="{ row }">
            {{ knowledgeBaseStore.knowledgeBaseMap[row.knowledgeBaseId] || '未绑定知识库' }}
          </template>
        </el-table-column>
        <el-table-column prop="messageCount" label="消息数" width="90" />
        <el-table-column label="最近消息" min-width="240">
          <template #default="{ row }">
            {{ truncateText(row.lastMessagePreview || '暂无消息', 32) }}
          </template>
        </el-table-column>
        <el-table-column label="最近时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.lastMessageTime || row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <div class="actions">
              <el-button link type="primary" @click="router.push(`/chat/${row.id}`)">进入对话</el-button>
              <el-button link @click="handleViewHistory(row)">消息历史</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <SessionHistoryDrawer
      v-model="drawerVisible"
      :session="currentSession"
      :messages="drawerMessages"
      :loading="chatStore.messageLoading"
      :knowledge-base-map="knowledgeBaseStore.knowledgeBaseMap"
    />
  </PageContainer>
</template>

<style scoped>
.list-card {
  padding: 20px;
}

.actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
