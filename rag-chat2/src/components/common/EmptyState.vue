<script setup>
defineProps({
  title: {
    type: String,
    default: '暂无数据',
  },
  description: {
    type: String,
    default: '当前没有可展示的内容。',
  },
})
</script>

<template>
  <div class="empty-wrap app-card">
    <el-empty :description="description">
      <template #description>
        <div>
          <strong>{{ title }}</strong>
          <p>{{ description }}</p>
        </div>
      </template>
    </el-empty>
  </div>
</template>

<style scoped>
.empty-wrap {
  padding: 18px;
}

strong {
  display: block;
  margin-bottom: 6px;
  color: #1f2f49;
}

p {
  margin: 0;
  color: var(--soft-text);
}
</style>
