<script setup>
import { message } from '@/utils/message'

const props = defineProps({
  modelValue: {
    type: Object,
    required: true,
  },
  knowledgeBaseName: {
    type: String,
    default: '',
  },
  sending: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue', 'submit'])

function updateField(field, value) {
  emit('update:modelValue', {
    ...props.modelValue,
    [field]: value,
  })
}

function handleSubmit() {
  if (!props.modelValue.question?.trim()) {
    message.warning('请输入问题内容')
    return
  }

  emit('submit')
}
</script>

<template>
  <div class="composer app-card">
    <div class="composer-head">
      <div class="composer-meta">
        <span>当前知识库</span>
        <strong>{{ props.knowledgeBaseName || '未选择' }}</strong>
      </div>
      <el-tag :type="props.modelValue.useRag ? 'primary' : 'info'" effect="light" round>
        {{ props.modelValue.useRag ? 'RAG 检索增强' : '直连问答' }}
      </el-tag>
    </div>

    <el-input
      :model-value="props.modelValue.question"
      type="textarea"
      :rows="3"
      maxlength="2000"
      show-word-limit
      resize="none"
      placeholder="输入问题，回车发送，Shift + 回车换行。"
      @update:model-value="updateField('question', $event)"
      @keydown.enter.exact.prevent="handleSubmit"
    />

    <div class="composer-toolbar">
      <div class="composer-options">
        <el-switch
          :model-value="props.modelValue.useRag"
          inline-prompt
          active-text="RAG"
          inactive-text="直答"
          @update:model-value="updateField('useRag', $event)"
        />

        <div class="topk-inline">
          <span>TopK</span>
          <el-input-number
            :model-value="props.modelValue.topK"
            :min="1"
            :max="20"
            controls-position="right"
            @update:model-value="updateField('topK', $event)"
          />
        </div>
      </div>

      <el-button type="primary" :loading="props.sending" @click="handleSubmit">发送</el-button>
    </div>
  </div>
</template>

<style scoped>
.composer {
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.composer-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.composer-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.composer-meta span {
  font-size: 12px;
  color: var(--soft-text);
}

.composer-meta strong {
  font-size: 14px;
}

.composer-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.composer-options {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.topk-inline {
  display: flex;
  align-items: center;
  gap: 8px;
}

.topk-inline span {
  color: var(--soft-text);
  font-size: 13px;
}

:deep(.el-textarea__inner) {
  min-height: 92px !important;
}
</style>
