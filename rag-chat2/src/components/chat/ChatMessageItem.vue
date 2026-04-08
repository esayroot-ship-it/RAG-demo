<script setup>
import { ChatDotSquare, User } from '@element-plus/icons-vue'
import StatusTag from '@/components/common/StatusTag.vue'
import { formatDateTime } from '@/utils/format'

const props = defineProps({
  message: {
    type: Object,
    required: true,
  },
  selected: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['select-sources'])
</script>

<template>
  <div class="message-row" :class="[`role-${props.message.role}`, { selected: props.selected }]">
    <div class="message-avatar">
      <el-icon><component :is="props.message.role === 'assistant' ? ChatDotSquare : User" /></el-icon>
    </div>

    <div class="message-card app-card">
      <div class="message-head">
        <div class="status-stack">
          <strong>{{ props.message.role === 'assistant' ? 'AI 助手' : '用户' }}</strong>
          <StatusTag :value="props.message.role" type="role" />
          <el-tag v-if="props.message.ragEnabled" effect="light" type="primary" round>RAG</el-tag>
        </div>
        <small>{{ formatDateTime(props.message.createdAt) }}</small>
      </div>

      <div class="message-markdown" :class="{ 'danger-text': props.message.error }">
        {{ props.message.content || (props.message.streaming ? '正在生成回答...' : '-') }}
      </div>

      <div class="message-foot">
        <span v-if="props.message.modelName" class="muted-text">模型：{{ props.message.modelName }}</span>
        <div class="status-stack">
          <el-tag v-if="props.message.streaming" effect="plain" type="warning" round>生成中</el-tag>
          <el-button
            v-if="props.message.role === 'assistant' && props.message.sourceChunks?.length"
            link
            type="primary"
            @click="emit('select-sources', props.message)"
          >
            {{ props.selected ? '收起参考片段' : `参考片段 ${props.message.sourceChunks.length}` }}
          </el-button>
        </div>
      </div>

      <div
        v-if="props.message.role === 'assistant' && props.message.sourceChunks?.length && props.selected"
        class="source-block"
      >
        <article
          v-for="(source, index) in props.message.sourceChunks"
          :key="`${source.documentId}-${index}`"
          class="source-item"
        >
          <div class="source-head">
            <strong>{{ source.fileName || `文档 #${source.documentId || '-'}` }}</strong>
            <span>
              段落 {{ source.paragraphNo ?? '-' }} · 切片 {{ source.chunkNo ?? '-' }} · 分数
              {{ typeof source.score === 'number' ? source.score.toFixed(4) : '-' }}
            </span>
          </div>
          <p class="message-markdown">{{ source.chunkText || '-' }}</p>
        </article>
      </div>
    </div>
  </div>
</template>

<style scoped>
.message-row {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  justify-content: flex-start;
}

.message-row.role-user {
  flex-direction: row-reverse;
  justify-content: flex-end;
}

.message-row.selected .message-card {
  border-color: rgba(37, 99, 235, 0.34);
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  color: #fff;
  background: linear-gradient(135deg, #334155, #1e293b);
}

.role-assistant .message-avatar {
  background: linear-gradient(135deg, #2563eb, #0f4cc7);
}

.message-card {
  width: min(720px, 88%);
  padding: 12px 14px;
}

.message-head,
.message-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.message-head {
  margin-bottom: 10px;
}

.message-foot {
  margin-top: 10px;
  flex-wrap: wrap;
}

.message-head strong {
  font-size: 14px;
}

.message-head small {
  color: var(--soft-text);
}

.source-block {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.source-item {
  border: 1px solid rgba(215, 224, 238, 0.9);
  border-radius: 12px;
  background: #f9fbff;
  padding: 10px 12px;
}

.source-head {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
}

.source-head span {
  color: var(--soft-text);
  font-size: 12px;
}

.source-item p {
  margin: 0;
}
</style>
