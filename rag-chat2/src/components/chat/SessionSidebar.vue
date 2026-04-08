<script setup>
import { Delete, EditPen, RefreshRight } from '@element-plus/icons-vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { formatDateTime, truncateText } from '@/utils/format'

const props = defineProps({
  sessions: {
    type: Array,
    default: () => [],
  },
  activeSessionId: {
    type: [String, Number],
    default: null,
  },
  knowledgeBaseMap: {
    type: Object,
    default: () => ({}),
  },
  loading: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['select', 'create', 'delete', 'refresh'])
</script>

<template>
  <div class="session-sidebar app-card">
    <div class="session-sidebar-head">
      <div>
        <h3>对话列表</h3>
        <p>只展示已经产生真实消息的会话。</p>
      </div>

      <div class="session-sidebar-actions">
        <el-button circle plain @click="emit('refresh')">
          <el-icon><RefreshRight /></el-icon>
        </el-button>
        <el-button type="primary" @click="emit('create')">
          <el-icon><EditPen /></el-icon>
          新对话
        </el-button>
      </div>
    </div>

    <el-scrollbar class="session-scroll">
      <div v-loading="props.loading" class="session-list">
        <EmptyState
          v-if="!props.loading && !props.sessions.length"
          title="还没有历史会话"
          description="发送第一条消息后，会话会自动出现在这里。"
        />

        <div
          v-for="session in props.sessions"
          :key="session.id"
          class="session-item"
          :class="{ active: session.id === props.activeSessionId }"
          @click="emit('select', session)"
        >
          <div class="session-item-main">
            <strong>{{ session.title || `会话 #${session.id}` }}</strong>
            <span>{{ props.knowledgeBaseMap[session.knowledgeBaseId] || '未绑定知识库' }}</span>
            <p>{{ truncateText(session.lastMessagePreview || '暂无摘要', 42) }}</p>
          </div>

          <div class="session-item-meta">
            <small>{{ formatDateTime(session.lastMessageTime || session.createdAt) }}</small>
            <span>{{ session.messageCount || 0 }} 条</span>
          </div>

          <el-button
            class="delete-button"
            circle
            text
            type="danger"
            @click.stop="emit('delete', session)"
          >
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
      </div>
    </el-scrollbar>
  </div>
</template>

<style scoped>
.session-sidebar {
  height: 100%;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.session-sidebar-head {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.session-sidebar-head h3 {
  margin: 0 0 6px;
  font-size: 18px;
}

.session-sidebar-head p {
  margin: 0;
  color: var(--soft-text);
}

.session-sidebar-actions {
  display: flex;
  gap: 8px;
}

.session-scroll {
  flex: 1;
}

.session-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.session-item {
  position: relative;
  border: 1px solid rgba(215, 224, 238, 0.9);
  border-radius: 14px;
  background: #f9fbff;
  text-align: left;
  padding: 12px 14px;
  transition:
    border-color 0.2s ease,
    transform 0.2s ease,
    box-shadow 0.2s ease;
  cursor: pointer;
}

.session-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 24px rgba(24, 67, 145, 0.1);
}

.session-item.active {
  border-color: rgba(37, 99, 235, 0.42);
  background: linear-gradient(180deg, #f4f8ff, #eef4ff);
}

.session-item-main {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.session-item-main strong {
  padding-right: 38px;
  line-height: 1.4;
}

.session-item-main span,
.session-item-main p,
.session-item-meta {
  color: var(--soft-text);
}

.session-item-main p {
  margin: 4px 0 0;
  line-height: 1.4;
}

.session-item-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 12px;
}

.delete-button {
  position: absolute;
  top: 12px;
  right: 10px;
}
</style>
