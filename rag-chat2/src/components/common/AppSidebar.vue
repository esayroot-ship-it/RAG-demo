<script setup>
import {
  ChatDotSquare,
  Collection,
  Document,
  Files,
  Grid,
  Histogram,
} from '@element-plus/icons-vue'
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const props = defineProps({
  collapsed: {
    type: Boolean,
    default: false,
  },
})

const route = useRoute()

const menuItems = [
  { label: '首页', path: '/dashboard', icon: Grid },
  { label: '知识库', path: '/knowledge-bases', icon: Collection },
  { label: '文档管理', path: '/documents', icon: Document },
  { label: 'RAG 对话', path: '/chat', icon: ChatDotSquare },
  { label: '会话记录', path: '/sessions', icon: Histogram },
]

const activePath = computed(() => {
  if (route.path.startsWith('/knowledge-bases')) {
    return '/knowledge-bases'
  }

  if (route.path.startsWith('/documents')) {
    return '/documents'
  }

  if (route.path.startsWith('/chat')) {
    return '/chat'
  }

  if (route.path.startsWith('/sessions')) {
    return '/sessions'
  }

  return '/dashboard'
})
</script>

<template>
  <div class="sidebar app-card" :class="{ collapsed: props.collapsed }">
    <div class="brand">
      <div class="brand-mark">
        <el-icon><Files /></el-icon>
      </div>
      <div v-if="!props.collapsed" class="brand-copy">
        <strong>RAG Console</strong>
        <span>Spring Boot 联调前端</span>
      </div>
    </div>

    <el-menu
      class="sidebar-menu"
      :collapse="props.collapsed"
      :default-active="activePath"
      :collapse-transition="false"
      router
    >
      <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
        <el-icon><component :is="item.icon" /></el-icon>
        <template #title>{{ item.label }}</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<style scoped>
.sidebar {
  height: calc(100vh - 32px);
  padding: 18px 14px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.collapsed {
  padding-inline: 10px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 8px 12px;
}

.brand-mark {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #2563eb, #0f4cc7);
  color: #fff;
  font-size: 20px;
  box-shadow: 0 12px 20px rgba(37, 99, 235, 0.25);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.brand-copy strong {
  font-size: 16px;
}

.brand-copy span {
  color: var(--soft-text);
  font-size: 12px;
}

.sidebar-menu {
  border-right: none;
  background: transparent;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 48px;
  margin-bottom: 6px;
  border-radius: 14px;
  color: #51627f;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(37, 99, 235, 0.16), rgba(37, 99, 235, 0.06));
  color: #1d4ed8;
  font-weight: 600;
}
</style>
