<script setup>
import { UploadFilled } from '@element-plus/icons-vue'
import { ref } from 'vue'
import { message } from '@/utils/message'

const props = defineProps({
  knowledgeBaseName: {
    type: String,
    default: '',
  },
  uploading: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['submit'])

const uploadRef = ref()
const selectedFile = ref(null)

function handleChange(uploadFile) {
  selectedFile.value = uploadFile.raw || null
}

function handleRemove() {
  selectedFile.value = null
}

function handleSubmit() {
  if (!selectedFile.value) {
    message.warning('请先选择一个文档文件')
    return
  }

  emit('submit', selectedFile.value)
  uploadRef.value?.clearFiles()
  selectedFile.value = null
}
</script>

<template>
  <div class="upload-panel app-card">
    <div class="upload-copy">
      <h3>上传到 {{ props.knowledgeBaseName || '当前知识库' }}</h3>
      <p>当前接口为同步上传并完成索引，适合原型联调和管理后台快速验证。</p>
    </div>

    <el-upload
      ref="uploadRef"
      class="upload-box"
      drag
      :auto-upload="false"
      :limit="1"
      :on-change="handleChange"
      :on-remove="handleRemove"
    >
      <el-icon class="upload-icon"><UploadFilled /></el-icon>
      <div class="el-upload__text">拖拽文件到此处，或 <em>点击选择文件</em></div>
      <template #tip>
        <div class="el-upload__tip">支持后端允许的文档格式，如 pdf / docx / txt / md。</div>
      </template>
    </el-upload>

    <div class="upload-actions">
      <el-button type="primary" :loading="props.uploading" @click="handleSubmit">开始上传</el-button>
    </div>
  </div>
</template>

<style scoped>
.upload-panel {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.upload-copy h3 {
  margin: 0 0 6px;
  font-size: 18px;
}

.upload-copy p {
  margin: 0;
  color: var(--soft-text);
}

.upload-box {
  width: 100%;
}

.upload-icon {
  font-size: 28px;
  color: var(--primary);
}

.upload-actions {
  display: flex;
  justify-content: flex-end;
}
</style>
