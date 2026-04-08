<script setup>
import { computed } from 'vue'

const props = defineProps({
  value: {
    type: String,
    default: '',
  },
  type: {
    type: String,
    default: 'status',
  },
})

const normalized = computed(() => String(props.value || '').toUpperCase())

const tagConfig = computed(() => {
  if (props.type === 'role') {
    if (normalized.value === 'USER') {
      return { label: '用户', type: 'info' }
    }

    if (normalized.value === 'ASSISTANT') {
      return { label: 'AI', type: 'success' }
    }
  }

  switch (normalized.value) {
    case 'PENDING':
      return { label: '待处理', type: 'warning' }
    case 'PROCESSING':
      return { label: '处理中', type: 'primary' }
    case 'SUCCESS':
      return { label: '成功', type: 'success' }
    case 'FAILED':
      return { label: '失败', type: 'danger' }
    default:
      return { label: props.value || '-', type: 'info' }
  }
})
</script>

<template>
  <el-tag :type="tagConfig.type" effect="light" round>
    {{ tagConfig.label }}
  </el-tag>
</template>
