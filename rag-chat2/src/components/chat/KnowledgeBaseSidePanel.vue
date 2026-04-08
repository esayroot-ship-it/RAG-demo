<script setup>
import { Delete, FolderOpened, Plus, RefreshRight, Upload } from '@element-plus/icons-vue'
import { computed, ref } from 'vue'
import EmptyState from '@/components/common/EmptyState.vue'
import StatusTag from '@/components/common/StatusTag.vue'
import { formatDateTime } from '@/utils/format'
import { message } from '@/utils/message'

const props = defineProps({
  knowledgeBases: {
    type: Array,
    default: () => [],
  },
  selectedKnowledgeBaseId: {
    type: [String, Number],
    default: null,
  },
  selectedKnowledgeBase: {
    type: Object,
    default: null,
  },
  documents: {
    type: Array,
    default: () => [],
  },
  knowledgeBaseLoading: {
    type: Boolean,
    default: false,
  },
  documentLoading: {
    type: Boolean,
    default: false,
  },
  uploading: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits([
  'select',
  'create',
  'refresh-knowledge-bases',
  'refresh-documents',
  'upload',
  'open-documents',
  'delete-document',
])

const uploadRef = ref()
const selectedFile = ref(null)

const selectedDocumentCount = computed(() => props.documents.length)

function handleChange(uploadFile) {
  selectedFile.value = uploadFile.raw || null
}

function handleRemove() {
  selectedFile.value = null
}

function handleUpload() {
  if (!props.selectedKnowledgeBase) {
    message.warning('请先选择一个知识库')
    return
  }

  if (!selectedFile.value) {
    message.warning('请先选择文件')
    return
  }

  emit('upload', selectedFile.value)
  uploadRef.value?.clearFiles()
  selectedFile.value = null
}
</script>

<template>
  <div class="knowledge-base-panel app-card">
    <div class="panel-head">
      <div>
        <h3>知识库</h3>
        <p>右侧直接维护知识库与文档，聊天请求严格按接口传 `knowledgeBaseId`。</p>
      </div>

      <div class="panel-actions">
        <el-button circle plain @click="emit('refresh-knowledge-bases')">
          <el-icon><RefreshRight /></el-icon>
        </el-button>
        <el-button type="primary" @click="emit('create')">
          <el-icon><Plus /></el-icon>
          新建
        </el-button>
      </div>
    </div>

    <div class="knowledge-base-list" v-loading="props.knowledgeBaseLoading">
      <EmptyState
        v-if="!props.knowledgeBaseLoading && !props.knowledgeBases.length"
        title="还没有知识库"
        description="先在这里创建一个知识库，再上传文档并发起对话。"
      />

      <button
        v-for="item in props.knowledgeBases"
        :key="item.id"
        type="button"
        class="knowledge-base-item"
        :class="{ active: item.id === props.selectedKnowledgeBaseId }"
        @click="emit('select', item)"
      >
        <strong>{{ item.name || `知识库 #${item.id}` }}</strong>
        <span>{{ item.documentCount || 0 }} 篇文档</span>
        <p>{{ item.description || '暂无描述' }}</p>
      </button>
    </div>

    <div class="panel-section app-card inner-card">
      <div class="panel-section-head">
        <div>
          <h4>当前知识库</h4>
          <p>{{ props.selectedKnowledgeBase?.name || '未选择知识库' }}</p>
        </div>
        <el-button
          v-if="props.selectedKnowledgeBase"
          link
          type="primary"
          @click="emit('open-documents', props.selectedKnowledgeBase)"
        >
          <el-icon><FolderOpened /></el-icon>
          文档页
        </el-button>
      </div>

      <p class="selected-description">
        {{ props.selectedKnowledgeBase?.description || '选择后可以直接上传文档，并将该知识库用于当前聊天。' }}
      </p>

      <div class="upload-inline">
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :limit="1"
          :show-file-list="true"
          :on-change="handleChange"
          :on-remove="handleRemove"
        >
          <template #trigger>
            <el-button>
              <el-icon><Upload /></el-icon>
              选择文件
            </el-button>
          </template>
        </el-upload>

        <el-button type="primary" :loading="props.uploading" @click="handleUpload">上传到当前知识库</el-button>
      </div>
    </div>

    <div class="panel-section app-card inner-card">
      <div class="panel-section-head">
        <div>
          <h4>文档列表</h4>
          <p>{{ selectedDocumentCount }} 条记录</p>
        </div>
        <el-button
          :disabled="!props.selectedKnowledgeBase"
          link
          type="primary"
          @click="emit('refresh-documents')"
        >
          刷新
        </el-button>
      </div>

      <div class="document-list" v-loading="props.documentLoading">
        <EmptyState
          v-if="!props.documentLoading && !props.documents.length"
          title="当前没有文档"
          description="上传文件后，这里会展示解析状态和索引状态。"
        />

        <article v-for="item in props.documents" :key="item.id" class="document-item">
          <div class="document-main">
            <strong>{{ item.originalFileName || item.fileName || `文档 #${item.id}` }}</strong>
            <span>{{ formatDateTime(item.createdAt) }}</span>
          </div>

          <div class="document-status">
            <StatusTag :value="item.parseStatus" />
            <StatusTag :value="item.indexStatus" />
          </div>

          <div class="document-actions">
            <el-button link type="danger" @click="emit('delete-document', item)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </article>
      </div>
    </div>
  </div>
</template>

<style scoped>
.knowledge-base-panel {
  height: 100%;
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.panel-head,
.panel-section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.panel-head h3,
.panel-section-head h4 {
  margin: 0 0 6px;
}

.panel-head p,
.panel-section-head p,
.selected-description {
  margin: 0;
  color: var(--soft-text);
}

.panel-actions {
  display: flex;
  gap: 8px;
}

.knowledge-base-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow: auto;
}

.knowledge-base-item {
  border: 1px solid rgba(215, 224, 238, 0.9);
  border-radius: 12px;
  background: #f9fbff;
  text-align: left;
  padding: 12px;
  cursor: pointer;
}

.knowledge-base-item.active {
  border-color: rgba(37, 99, 235, 0.42);
  background: linear-gradient(180deg, #f4f8ff, #eef4ff);
}

.knowledge-base-item strong,
.document-main strong {
  display: block;
  margin-bottom: 4px;
}

.knowledge-base-item span,
.knowledge-base-item p,
.document-main span {
  color: var(--soft-text);
}

.knowledge-base-item p {
  margin: 4px 0 0;
  line-height: 1.4;
}

.inner-card {
  padding: 12px;
  box-shadow: none;
  background: rgba(250, 252, 255, 0.92);
}

.upload-inline {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.document-list {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 240px;
  overflow: auto;
}

.document-item {
  border: 1px solid rgba(215, 224, 238, 0.9);
  border-radius: 12px;
  background: #ffffff;
  padding: 10px 12px;
}

.document-main {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.document-status {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 8px;
}

.document-actions {
  margin-top: 8px;
}
</style>
