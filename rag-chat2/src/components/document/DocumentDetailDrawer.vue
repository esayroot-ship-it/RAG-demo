<script setup>
import { computed } from 'vue'
import { formatDateTime, formatFileSize } from '@/utils/format'
import StatusTag from '@/components/common/StatusTag.vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  document: {
    type: Object,
    default: null,
  },
  knowledgeBaseName: {
    type: String,
    default: '-',
  },
  loading: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value),
})
</script>

<template>
  <el-drawer v-model="visible" title="文档详情" size="480px">
    <el-skeleton :loading="props.loading" animated>
      <template #template>
        <el-skeleton-item variant="text" style="width: 80%; margin-bottom: 12px" />
        <el-skeleton-item variant="text" style="width: 60%; margin-bottom: 12px" />
        <el-skeleton-item variant="rect" style="width: 100%; height: 220px" />
      </template>

      <template #default>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="文档 ID">
            <span class="mono-text">{{ props.document?.id || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="原始文件名">
            {{ props.document?.originalFileName || props.document?.fileName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="知识库">
            {{ props.knowledgeBaseName }}
          </el-descriptions-item>
          <el-descriptions-item label="文件类型">
            {{ props.document?.fileType || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="文件大小">
            {{ formatFileSize(props.document?.fileSize) }}
          </el-descriptions-item>
          <el-descriptions-item label="解析状态">
            <StatusTag :value="props.document?.parseStatus" />
          </el-descriptions-item>
          <el-descriptions-item label="索引状态">
            <StatusTag :value="props.document?.indexStatus" />
          </el-descriptions-item>
          <el-descriptions-item label="切片数">
            {{ props.document?.chunkCount ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="上传时间">
            {{ formatDateTime(props.document?.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="错误信息">
            <span class="message-markdown">{{ props.document?.errorMessage || '-' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </template>
    </el-skeleton>
  </el-drawer>
</template>
