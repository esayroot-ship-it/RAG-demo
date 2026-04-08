<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ChatMessageItem from '@/components/chat/ChatMessageItem.vue'

const props = defineProps({
  messages: {
    type: Array,
    default: () => [],
  },
  loading: {
    type: Boolean,
    default: false,
  },
  selectedMessageId: {
    type: [String, Number],
    default: null,
  },
})

const emit = defineEmits(['select-sources'])
const scrollRef = ref()

const lastMessageSignature = computed(() => {
  const lastMessage = props.messages[props.messages.length - 1]
  if (!lastMessage) {
    return ''
  }
  return `${lastMessage.id}-${lastMessage.content?.length || 0}`
})

async function scrollToBottom() {
  await nextTick()
  const wrap = scrollRef.value?.wrapRef
  if (wrap) {
    wrap.scrollTop = wrap.scrollHeight
  }
}

watch(
  () => [props.messages.length, lastMessageSignature.value],
  () => {
    scrollToBottom()
  },
  { immediate: true },
)
</script>

<template>
  <div class="message-list app-card" v-loading="props.loading">
    <el-scrollbar ref="scrollRef" class="message-scroll">
      <div v-if="props.messages.length" class="message-stack">
        <ChatMessageItem
          v-for="message in props.messages"
          :key="message.id"
          :message="message"
          :selected="message.id === props.selectedMessageId"
          @select-sources="emit('select-sources', $event)"
        />
      </div>

      <EmptyState
        v-else
        title="还没有消息"
        description="先创建一个会话，或者在当前会话里发送第一条问题。"
      />
    </el-scrollbar>
  </div>
</template>

<style scoped>
.message-list {
  height: 100%;
  min-height: 0;
  padding: 6px;
}

.message-scroll {
  height: 100%;
}

.message-stack {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 8px;
}
</style>
