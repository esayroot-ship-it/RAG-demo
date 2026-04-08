<script setup>
import { RouterView } from 'vue-router'
</script>

<template>
  <div class="app-shell">
    <RouterView />
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  padding: 12px;
}

@media (max-width: 768px) {
  .app-shell {
    padding: 8px;
  }
}
</style>
