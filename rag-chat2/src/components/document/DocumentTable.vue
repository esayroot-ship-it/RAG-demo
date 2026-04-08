<script setup>
import StatusTag from '@/components/common/StatusTag.vue'
import { formatDateTime, formatFileSize } from '@/utils/format'

const props = defineProps({
  documents: {
    type: Array,
    default: () => [],
  },
  loading: {
    type: Boolean,
    default: false,
  },
  knowledgeBaseMap: {
    type: Object,
    default: () => ({}),
  },
  showKnowledgeBase: {
    type: Boolean,
    default: true,
  },
  showReindexAction: {
    type: Boolean,
    default: false,
  },
  showOperations: {
    type: Boolean,
    default: true,
  },
  reindexAvailable: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['view', 'delete', 'reindex'])
</script>

<template>
  <div class="app-card">
    <el-table :data="props.documents" :loading="props.loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="文件名" min-width="240">
        <template #default="{ row }">
          <div class="file-cell">
            <strong>{{ row.originalFileName || row.fileName || '-' }}</strong>
            <span class="muted-text">{{ row.fileType || '-' }} · {{ formatFileSize(row.fileSize) }}</span>
          </div>
        </template>
      </el-table-column>

      <el-table-column v-if="props.showKnowledgeBase" label="知识库" min-width="180">
        <template #default="{ row }">
          {{ props.knowledgeBaseMap[row.knowledgeBaseId] || `知识库 #${row.knowledgeBaseId || '-'}` }}
        </template>
      </el-table-column>

      <el-table-column label="解析状态" width="110">
        <template #default="{ row }">
          <StatusTag :value="row.parseStatus" />
        </template>
      </el-table-column>

      <el-table-column label="索引状态" width="110">
        <template #default="{ row }">
          <StatusTag :value="row.indexStatus" />
        </template>
      </el-table-column>

      <el-table-column prop="chunkCount" label="切片数" width="90" />
      <el-table-column label="上传时间" min-width="170">
        <template #default="{ row }">
          {{ formatDateTime(row.createdAt) }}
        </template>
      </el-table-column>

      <el-table-column v-if="props.showOperations" label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button link type="primary" @click="emit('view', row)">详情</el-button>
            <el-button link type="danger" @click="emit('delete', row)">删除</el-button>
            <el-tooltip
              v-if="props.showReindexAction && !props.reindexAvailable"
              content="当前 api 文档未提供重建索引接口"
            >
              <span>
                <el-button link disabled>重建索引</el-button>
              </span>
            </el-tooltip>
            <el-button
              v-else-if="props.showReindexAction"
              link
              type="warning"
              @click="emit('reindex', row)"
            >
              重建索引
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped>
.file-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.table-actions {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}
</style>
