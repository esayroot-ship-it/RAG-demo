<script setup>
import { Fold, Expand, Link } from '@element-plus/icons-vue'
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
const route = useRoute()

const breadcrumbList = computed(() =>
  route.matched.filter((item) => item.meta?.title).map((item) => item.meta.title),
)

const currentTitle = computed(() => route.meta?.title || 'RAG 管理后台')
const currentDescription = computed(
  () => route.meta?.description || '用于联调 Java Spring Boot RAG 系统的前端原型。',
)
const apiBaseUrl = computed(() => import.meta.env.VITE_API_BASE_URL || '同源 /api')
</script>

<template>
  <div class="header app-card">
    <div class="header-main">
      <div class="header-title">
        <el-button circle plain @click="appStore.toggleSidebar()">
          <el-icon><component :is="appStore.sidebarCollapsed ? Expand : Fold" /></el-icon>
        </el-button>

        <div>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbList" :key="item">
              {{ item }}
            </el-breadcrumb-item>
          </el-breadcrumb>
          <h1>{{ currentTitle }}</h1>
          <p>{{ currentDescription }}</p>
        </div>
      </div>

      <div class="header-badge">
        <span>接口地址</span>
        <strong class="mono-text">{{ apiBaseUrl }}</strong>
        <el-icon><Link /></el-icon>
      </div>
    </div>
  </div>
</template>

<style scoped>
.header {
  padding: 18px 20px;
}

.header-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.header-title {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.header-title h1 {
  margin: 10px 0 0;
  font-size: 28px;
  line-height: 1.2;
}

.header-title p {
  margin: 8px 0 0;
  color: var(--soft-text);
}

.header-badge {
  min-width: 220px;
  display: flex;
  align-items: center;
  gap: 10px;
  justify-content: flex-end;
  padding: 12px 14px;
  border-radius: 16px;
  background: linear-gradient(180deg, #f8fbff, #eef4ff);
  border: 1px solid rgba(37, 99, 235, 0.14);
}

.header-badge span {
  font-size: 12px;
  color: var(--soft-text);
}

.header-badge strong {
  font-size: 12px;
  color: #1d4ed8;
}

@media (max-width: 960px) {
  .header-main {
    flex-direction: column;
    align-items: stretch;
  }

  .header-badge {
    justify-content: flex-start;
  }
}
</style>
