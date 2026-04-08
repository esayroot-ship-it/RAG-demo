<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import KnowledgeBaseFormDialog from '@/components/knowledge-base/KnowledgeBaseFormDialog.vue'
import PageContainer from '@/components/common/PageContainer.vue'
import { useKnowledgeBaseStore } from '@/stores/knowledge-base'
import { formatDateTime } from '@/utils/format'
import { message } from '@/utils/message'

const router = useRouter()
const knowledgeBaseStore = useKnowledgeBaseStore()
const dialogVisible = ref(false)
const submitting = ref(false)

async function loadList() {
  await knowledgeBaseStore.fetchList()
}

async function handleCreate(payload) {
  if (!payload.name) {
    message.warning('请输入知识库名称')
    return
  }

  submitting.value = true

  try {
    await knowledgeBaseStore.createKnowledgeBase(payload)
    message.success('知识库创建成功')
    dialogVisible.value = false
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadList()
})
</script>

<template>
  <PageContainer title="知识库列表" description="查看知识库、创建新条目，并进入详情与文档管理页面。">
    <el-alert
      title="当前 api 文档未提供删除知识库接口，列表页会保留删除按钮占位但不可联调。"
      type="info"
      :closable="false"
    />

    <div class="app-card list-card">
      <div class="table-toolbar list-toolbar">
        <div>
          <h3>知识库管理</h3>
          <p>所有列表数据严格基于 `api` 目录中的接口文档设计。</p>
        </div>
        <el-button type="primary" @click="dialogVisible = true">新建知识库</el-button>
      </div>

      <el-table :data="knowledgeBaseStore.list" :loading="knowledgeBaseStore.loading" stripe>
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="name" label="名称" min-width="220" />
        <el-table-column prop="description" label="描述" min-width="280" show-overflow-tooltip />
        <el-table-column prop="documentCount" label="文档数" width="100" />
        <el-table-column label="创建时间" min-width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <div class="actions">
              <el-button link type="primary" @click="router.push(`/knowledge-bases/${row.id}`)">详情</el-button>
              <el-button link type="success" @click="router.push(`/knowledge-bases/${row.id}/documents`)">
                文档管理
              </el-button>
              <el-button link @click="router.push(`/chat?knowledgeBaseId=${row.id}`)">进入对话</el-button>
              <el-tooltip content="当前 api 文档未提供删除知识库接口">
                <span>
                  <el-button link type="danger" disabled>删除</el-button>
                </span>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <KnowledgeBaseFormDialog
      v-model="dialogVisible"
      :submitting="submitting"
      @submit="handleCreate"
    />
  </PageContainer>
</template>

<style scoped>
.list-card {
  padding: 20px;
}

.list-toolbar {
  margin-bottom: 16px;
}

.list-toolbar h3 {
  margin: 0 0 6px;
}

.list-toolbar p {
  margin: 0;
  color: var(--soft-text);
}

.actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
