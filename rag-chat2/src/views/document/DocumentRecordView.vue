<script setup>
import { onMounted, reactive, ref } from 'vue'
import DocumentDetailDrawer from '@/components/document/DocumentDetailDrawer.vue'
import DocumentFilterBar from '@/components/document/DocumentFilterBar.vue'
import DocumentTable from '@/components/document/DocumentTable.vue'
import PageContainer from '@/components/common/PageContainer.vue'
import { useAppStore } from '@/stores/app'
import { useDocumentStore } from '@/stores/document'
import { useKnowledgeBaseStore } from '@/stores/knowledge-base'
import { confirmAction, message } from '@/utils/message'

const appStore = useAppStore()
const knowledgeBaseStore = useKnowledgeBaseStore()
const documentStore = useDocumentStore()

const filterValues = reactive({
  knowledgeBaseId: '',
  parseStatus: '',
  indexStatus: '',
})

const drawerVisible = ref(false)

async function loadData() {
  await knowledgeBaseStore.fetchList({ silent: true })
  await documentStore.fetchDocumentRecords(filterValues)
}

async function handleSearch() {
  await documentStore.fetchDocumentRecords(filterValues)
}

async function handleReset() {
  filterValues.knowledgeBaseId = ''
  filterValues.parseStatus = ''
  filterValues.indexStatus = ''
  documentStore.resetFilters()
  await documentStore.fetchDocumentRecords(filterValues)
}

async function handleView(row) {
  drawerVisible.value = true
  await documentStore.fetchDocumentDetail(row.id)
}

async function handleDelete(row) {
  await confirmAction(`确认删除文档「${row.originalFileName || row.fileName}」吗？`)
  await documentStore.removeDocument({ documentId: row.id })
  message.success('文档删除成功')
  await documentStore.fetchDocumentRecords(filterValues, { silent: true })
}

onMounted(() => {
  loadData()
})
</script>

<template>
  <PageContainer title="文档记录" description="查看全局上传文档记录，并按状态和知识库筛选。">
    <DocumentFilterBar
      :model-value="filterValues"
      :knowledge-base-options="knowledgeBaseStore.list"
      :parse-status-options="appStore.parseStatusOptions"
      :index-status-options="appStore.indexStatusOptions"
      @update:model-value="Object.assign(filterValues, $event)"
      @search="handleSearch"
      @reset="handleReset"
    />

    <DocumentTable
      :documents="documentStore.documentRecords"
      :loading="documentStore.listLoading"
      :knowledge-base-map="knowledgeBaseStore.knowledgeBaseMap"
      @view="handleView"
      @delete="handleDelete"
    />

    <DocumentDetailDrawer
      v-model="drawerVisible"
      :document="documentStore.currentDocument"
      :knowledge-base-name="knowledgeBaseStore.knowledgeBaseMap[documentStore.currentDocument?.knowledgeBaseId] || '-'"
      :loading="documentStore.detailLoading"
    />
  </PageContainer>
</template>
