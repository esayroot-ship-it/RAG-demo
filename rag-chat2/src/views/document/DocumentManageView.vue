<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import DocumentDetailDrawer from '@/components/document/DocumentDetailDrawer.vue'
import DocumentTable from '@/components/document/DocumentTable.vue'
import DocumentUploadPanel from '@/components/document/DocumentUploadPanel.vue'
import PageContainer from '@/components/common/PageContainer.vue'
import { useAppStore } from '@/stores/app'
import { useDocumentStore } from '@/stores/document'
import { useKnowledgeBaseStore } from '@/stores/knowledge-base'
import { confirmAction, message } from '@/utils/message'
import { normalizeId } from '@/utils/format'

const route = useRoute()
const appStore = useAppStore()
const knowledgeBaseStore = useKnowledgeBaseStore()
const documentStore = useDocumentStore()

const drawerVisible = ref(false)
const localFilters = reactive({
  parseStatus: '',
  indexStatus: '',
})

const knowledgeBaseId = computed(() => normalizeId(route.params.id))
const knowledgeBase = computed(() => knowledgeBaseStore.findById(knowledgeBaseId.value))

const filteredDocuments = computed(() =>
  documentStore.knowledgeBaseDocuments.filter((item) => {
    if (localFilters.parseStatus && item.parseStatus !== localFilters.parseStatus) {
      return false
    }
    if (localFilters.indexStatus && item.indexStatus !== localFilters.indexStatus) {
      return false
    }
    return true
  }),
)

async function loadData() {
  await knowledgeBaseStore.fetchList({ silent: true })
  if (knowledgeBaseId.value) {
    await documentStore.fetchKnowledgeBaseDocuments(knowledgeBaseId.value)
  }
}

async function handleUpload(file) {
  if (!knowledgeBaseId.value) {
    return
  }

  await documentStore.uploadDocument(knowledgeBaseId.value, file)
  message.success('文档上传成功')
  await documentStore.fetchKnowledgeBaseDocuments(knowledgeBaseId.value, { silent: true })
}

async function handleView(row) {
  drawerVisible.value = true
  await documentStore.fetchDocumentDetail(row.id)
}

async function handleDelete(row) {
  await confirmAction(`确认删除文档「${row.originalFileName || row.fileName}」吗？`)
  await documentStore.removeDocument({
    documentId: row.id,
    knowledgeBaseId: knowledgeBaseId.value,
  })
  message.success('文档删除成功')
  await documentStore.fetchKnowledgeBaseDocuments(knowledgeBaseId.value, { silent: true })
}

function handleUnsupportedReindex() {
  message.info('当前 api 文档未提供重建索引接口')
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <PageContainer
    :title="knowledgeBase ? `${knowledgeBase.name} · 文档管理` : '文档管理'"
    description="针对单个知识库上传、查看、删除文档，并查看解析和索引状态。"
  >
    <el-alert
      title="当前 api 文档未提供重建索引接口，页面保留了按钮位置和交互提示。"
      type="warning"
      :closable="false"
    />

    <DocumentUploadPanel
      :knowledge-base-name="knowledgeBase?.name"
      :uploading="documentStore.uploading"
      @submit="handleUpload"
    />

    <div class="app-card toolbar-card">
      <div class="filter-inline">
        <el-select v-model="localFilters.parseStatus" placeholder="解析状态" clearable style="width: 180px">
          <el-option
            v-for="item in appStore.parseStatusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>

        <el-select v-model="localFilters.indexStatus" placeholder="索引状态" clearable style="width: 180px">
          <el-option
            v-for="item in appStore.indexStatusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </div>

      <el-button @click="handleUnsupportedReindex">批量重建索引</el-button>
    </div>

    <DocumentTable
      :documents="filteredDocuments"
      :loading="documentStore.listLoading"
      :knowledge-base-map="knowledgeBaseStore.knowledgeBaseMap"
      :show-knowledge-base="false"
      :show-reindex-action="true"
      @view="handleView"
      @delete="handleDelete"
      @reindex="handleUnsupportedReindex"
    />

    <DocumentDetailDrawer
      v-model="drawerVisible"
      :document="documentStore.currentDocument"
      :knowledge-base-name="knowledgeBase?.name"
      :loading="documentStore.detailLoading"
    />
  </PageContainer>
</template>

<style scoped>
.toolbar-card {
  padding: 18px 20px;
}

.filter-inline {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
