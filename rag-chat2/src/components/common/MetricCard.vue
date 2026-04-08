<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: {
    type: String,
    default: '',
  },
  value: {
    type: [String, Number],
    default: '-',
  },
  description: {
    type: String,
    default: '',
  },
  tone: {
    type: String,
    default: 'primary',
  },
})

const toneClass = computed(() => `tone-${props.tone}`)
</script>

<template>
  <div class="metric-card app-card" :class="toneClass">
    <span class="metric-title">{{ title }}</span>
    <strong class="metric-value">{{ value }}</strong>
    <p class="metric-description">{{ description }}</p>
  </div>
</template>

<style scoped>
.metric-card {
  padding: 22px;
  min-height: 154px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  position: relative;
  overflow: hidden;
}

.metric-card::after {
  content: '';
  position: absolute;
  top: -32px;
  right: -24px;
  width: 96px;
  height: 96px;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.4);
  transform: rotate(15deg);
}

.metric-title {
  color: var(--soft-text);
  font-size: 14px;
}

.metric-value {
  font-size: 34px;
  line-height: 1.1;
  color: #1b2a45;
}

.metric-description {
  margin: 0;
  color: #54637d;
}

.tone-primary {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.16), rgba(255, 255, 255, 0.96));
}

.tone-success {
  background: linear-gradient(135deg, rgba(22, 163, 74, 0.14), rgba(255, 255, 255, 0.96));
}

.tone-warning {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.14), rgba(255, 255, 255, 0.96));
}

.tone-info {
  background: linear-gradient(135deg, rgba(71, 85, 105, 0.12), rgba(255, 255, 255, 0.96));
}
</style>
