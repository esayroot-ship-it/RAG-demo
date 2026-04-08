<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import EmptyState from '@/components/common/EmptyState.vue'
import MetricCard from '@/components/common/MetricCard.vue'
import PageContainer from '@/components/common/PageContainer.vue'
import DocumentTable from '@/components/document/DocumentTable.vue'
import { useDocumentStore } from '@/stores/document'
import { useKnowledgeBaseStore } from '@/stores/knowledge-base'
import { formatDateTime, normalizeId } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const knowledgeBaseStore = useKnowledgeBaseStore()
const documentStore = useDocumentStore()

const knowledgeBaseId = computed(() => normalizeId(route.params.id))
const knowledgeBase = computed(() => knowledgeBaseStore.findById(knowledgeBaseId.value))
const recentDocuments = computed(() => documentStore.knowledgeBaseDocuments.slice(0, 6))

async function loadData() {
  await knowledgeBaseStore.fetchList()
  if (knowledgeBaseId.value) {
    await documentStore.fetchKnowledgeBaseDocuments(knowledgeBaseId.value)
  }
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <PageContainer
    title="知识库详情"
    description="查看当前知识库的基础信息、文档数量和快捷联调入口。"
  >
    <template #extra>
      <el-button @click="router.push('/knowledge-bases')">返回列表</el-button>
      <el-button type="primary" @click="router.push(`/knowledge-bases/${knowledgeBaseId}/documents`)">
        文档管理
      </el-button>
      <el-button @click="router.push(`/chat?knowledgeBaseId=${knowledgeBaseId}`)">进入对话</el-button>
    </template>

    <EmptyState
      v-if="!knowledgeBase"
      title="未找到知识库"
      description="请检查路由参数是否正确，或者先返回列表刷新数据。"
    />

    <template v-else>
      <div class="detail-grid">
        <div class="app-card detail-card">
          <div class="detail-head">
            <h3>{{ knowledgeBase.name }}</h3>
            <el-tag type="primary" effect="light" round>ID {{ knowledgeBase.id }}</el-tag>
          </div>
          <p class="detail-description">{{ knowledgeBase.description || '暂无描述' }}</p>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="文档数量">
              {{ knowledgeBase.documentCount ?? documentStore.knowledgeBaseDocuments.length }}
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">
              {{ formatDateTime(knowledgeBase.createdAt) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <MetricCard
          title="文档总数"
          :value="knowledgeBase.documentCount ?? documentStore.knowledgeBaseDocuments.length"
          description="当前知识库下文档总量。"
          tone="primary"
        />
        <MetricCard
          title="索引成功"
          :value="documentStore.knowledgeBaseDocuments.filter((item) => item.indexStatus === 'SUCCESS').length"
          description="已经完成索引，可参与检索增强。"
          tone="success"
        />
      </div>

      <div class="app-card detail-card">
        <div class="table-toolbar detail-toolbar">
          <div>
            <h3>最近文档</h3>
            <p>这里展示当前知识库下最新的文档记录。</p>
          </div>
          <el-button type="primary" @click="router.push(`/knowledge-bases/${knowledgeBaseId}/documents`)">
            查看全部文档
          </el-button>
        </div>

        <DocumentTable
          :documents="recentDocuments"
          :loading="documentStore.listLoading"
          :knowledge-base-map="knowledgeBaseStore.knowledgeBaseMap"
          :show-knowledge-base="false"
          :show-operations="false"
        />
      </div>
    </template>
  </PageContainer>
</template>

<style scoped>
.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 2fr) minmax(0, 1fr) minmax(0, 1fr);
  gap: 18px;
}

.detail-card {
  padding: 20px;
}

.detail-head,
.detail-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.detail-head {
  margin-bottom: 14px;
}

.detail-head h3,
.detail-toolbar h3 {
  margin: 0;
}

.detail-description,
.detail-toolbar p {
  margin: 0 0 16px;
  color: var(--soft-text);
}

.detail-toolbar {
  margin-bottom: 16px;
}

@media (max-width: 1200px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
