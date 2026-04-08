<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import MetricCard from '@/components/common/MetricCard.vue'
import PageContainer from '@/components/common/PageContainer.vue'
import { useChatStore } from '@/stores/chat'
import { useDocumentStore } from '@/stores/document'
import { useKnowledgeBaseStore } from '@/stores/knowledge-base'
import { formatDateTime, truncateText } from '@/utils/format'

const router = useRouter()
const knowledgeBaseStore = useKnowledgeBaseStore()
const documentStore = useDocumentStore()
const chatStore = useChatStore()

const metrics = computed(() => {
  const documents = documentStore.documentRecords
  return [
    {
      title: '知识库总数',
      value: knowledgeBaseStore.list.length,
      description: '用于管理不同数据源和业务域的知识集合。',
      tone: 'primary',
    },
    {
      title: '文档记录数',
      value: documents.length,
      description: '包含全局文档上传记录及解析索引状态。',
      tone: 'success',
    },
    {
      title: '会话总数',
      value: chatStore.sessionList.length,
      description: '可直接进入会话继续提问与联调流式回答。',
      tone: 'warning',
    },
    {
      title: '索引成功数',
      value: documents.filter((item) => item.indexStatus === 'SUCCESS').length,
      description: '已完成向量化和索引构建的文档数量。',
      tone: 'info',
    },
  ]
})

const recentKnowledgeBases = computed(() => knowledgeBaseStore.list.slice(0, 5))
const recentDocuments = computed(() => documentStore.documentRecords.slice(0, 6))
const recentSessions = computed(() => chatStore.sessionList.slice(0, 6))

async function loadData() {
  await Promise.allSettled([
    knowledgeBaseStore.fetchList(),
    documentStore.fetchDocumentRecords(),
    chatStore.fetchSessions(),
  ])
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <PageContainer
    title="系统概览"
    description="聚合知识库、文档和会话的当前情况，方便快速进入联调操作。"
  >
    <div class="dashboard-grid">
      <MetricCard
        v-for="item in metrics"
        :key="item.title"
        :title="item.title"
        :value="item.value"
        :description="item.description"
        :tone="item.tone"
      />
    </div>

    <div class="quick-actions app-card">
      <div>
        <h3>快捷操作</h3>
        <p>从这里进入最常用的知识库、文档和聊天页面。</p>
      </div>
      <div class="quick-actions-buttons">
        <el-button type="primary" @click="router.push('/knowledge-bases')">进入知识库管理</el-button>
        <el-button @click="router.push('/documents')">查看文档记录</el-button>
        <el-button @click="router.push('/chat')">开始一轮对话</el-button>
      </div>
    </div>

    <div class="table-grid">
      <div class="app-card section-card">
        <div class="table-toolbar section-head">
          <div>
            <h3>最近知识库</h3>
            <p>快速定位常用知识库和文档规模。</p>
          </div>
          <el-button link type="primary" @click="router.push('/knowledge-bases')">查看全部</el-button>
        </div>
        <el-table :data="recentKnowledgeBases" stripe>
          <el-table-column prop="name" label="名称" min-width="180" />
          <el-table-column prop="documentCount" label="文档数" width="100" />
          <el-table-column label="创建时间" min-width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="app-card section-card">
        <div class="table-toolbar section-head">
          <div>
            <h3>最近会话</h3>
            <p>可继续追问或查看历史消息。</p>
          </div>
          <el-button link type="primary" @click="router.push('/sessions')">查看全部</el-button>
        </div>
        <el-table :data="recentSessions" stripe>
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column label="最近内容" min-width="200">
            <template #default="{ row }">
              {{ truncateText(row.lastMessagePreview || '暂无消息', 24) }}
            </template>
          </el-table-column>
          <el-table-column label="最近时间" min-width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.lastMessageTime || row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <div class="app-card section-card">
      <div class="table-toolbar section-head">
        <div>
          <h3>最近文档记录</h3>
          <p>关注上传文档的解析和索引状态。</p>
        </div>
        <el-button link type="primary" @click="router.push('/documents')">查看全部</el-button>
      </div>
      <el-table :data="recentDocuments" stripe>
        <el-table-column prop="originalFileName" label="文件名" min-width="280" />
        <el-table-column label="知识库" min-width="160">
          <template #default="{ row }">
            {{ knowledgeBaseStore.knowledgeBaseMap[row.knowledgeBaseId] || `知识库 #${row.knowledgeBaseId || '-'}` }}
          </template>
        </el-table-column>
        <el-table-column prop="parseStatus" label="解析状态" width="110" />
        <el-table-column prop="indexStatus" label="索引状态" width="110" />
        <el-table-column label="上传时间" min-width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
    </div>
  </PageContainer>
</template>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.table-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.quick-actions,
.section-card {
  padding: 20px;
}

.quick-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.quick-actions h3,
.section-head h3 {
  margin: 0 0 6px;
}

.quick-actions p,
.section-head p {
  margin: 0;
  color: var(--soft-text);
}

.quick-actions-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.section-head {
  margin-bottom: 16px;
}

@media (max-width: 1200px) {
  .dashboard-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .table-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
