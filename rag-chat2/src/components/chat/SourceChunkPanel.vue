<script setup>
defineProps({
  sources: {
    type: Array,
    default: () => [],
  },
})
</script>

<template>
  <div class="source-panel app-card">
    <div class="source-panel-head">
      <h3>命中参考片段</h3>
      <p>展示当前选中 AI 回复关联的来源文档与切片内容。</p>
    </div>

    <div v-if="sources.length" class="source-list">
      <article v-for="(source, index) in sources" :key="`${source.documentId}-${index}`" class="source-item">
        <div class="source-meta">
          <strong>{{ source.fileName || `文档 #${source.documentId || '-'}` }}</strong>
          <span>
            段落 {{ source.paragraphNo ?? '-' }} · 切片 {{ source.chunkNo ?? '-' }} · 分数
            {{ typeof source.score === 'number' ? source.score.toFixed(4) : '-' }}
          </span>
        </div>
        <p class="message-markdown">{{ source.chunkText || '-' }}</p>
      </article>
    </div>

    <el-empty v-else description="当前没有可展示的来源片段" />
  </div>
</template>

<style scoped>
.source-panel {
  height: 100%;
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.source-panel-head h3 {
  margin: 0 0 6px;
}

.source-panel-head p {
  margin: 0;
  color: var(--soft-text);
}

.source-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.source-item {
  border: 1px solid rgba(215, 224, 238, 0.8);
  border-radius: 14px;
  padding: 14px;
  background: #fbfcff;
}

.source-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 8px;
}

.source-meta span {
  color: var(--soft-text);
  font-size: 12px;
}

.source-item p {
  margin: 0;
}
</style>
