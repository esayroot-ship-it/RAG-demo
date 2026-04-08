<script setup>
import { computed } from 'vue'
import { formatDateTime } from '@/utils/format'
import StatusTag from '@/components/common/StatusTag.vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  session: {
    type: Object,
    default: null,
  },
  messages: {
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
})

const emit = defineEmits(['update:modelValue'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value),
})
</script>

<template>
  <el-drawer v-model="visible" size="560px" title="会话历史">
    <div class="history-head app-card">
      <h3>{{ props.session?.title || '未命名会话' }}</h3>
      <p>
        {{ props.knowledgeBaseMap[props.session?.knowledgeBaseId] || '未绑定知识库' }} ·
        {{ formatDateTime(props.session?.createdAt) }}
      </p>
    </div>

    <div class="history-list" v-loading="props.loading">
      <article v-for="message in props.messages" :key="message.id" class="history-item app-card">
        <div class="history-item-head">
          <div class="status-stack">
            <StatusTag :value="message.role" type="role" />
            <span class="muted-text">{{ formatDateTime(message.createdAt) }}</span>
          </div>
          <el-tag v-if="message.ragEnabled" type="primary" effect="light" round>RAG</el-tag>
        </div>
        <p class="message-markdown">{{ message.content || '-' }}</p>
      </article>

      <el-empty v-if="!props.loading && !props.messages.length" description="当前会话没有历史消息" />
    </div>
  </el-drawer>
</template>

<style scoped>
.history-head {
  padding: 16px;
  margin-bottom: 16px;
}

.history-head h3 {
  margin: 0 0 6px;
}

.history-head p {
  margin: 0;
  color: var(--soft-text);
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  padding: 14px 16px;
}

.history-item-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.history-item p {
  margin: 0;
}
</style>
