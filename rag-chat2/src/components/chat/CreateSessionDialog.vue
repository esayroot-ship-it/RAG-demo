<script setup>
import { reactive, watch } from 'vue'
import { message } from '@/utils/message'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  knowledgeBaseOptions: {
    type: Array,
    default: () => [],
  },
  submitting: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue', 'submit'])

const form = reactive({
  title: '',
  knowledgeBaseId: '',
})

watch(
  () => props.modelValue,
  (value) => {
    if (!value) {
      form.title = ''
      form.knowledgeBaseId = ''
    }
  },
)

function closeDialog() {
  emit('update:modelValue', false)
}

function handleSubmit() {
  if (!form.knowledgeBaseId) {
    message.warning('请先选择知识库')
    return
  }

  emit('submit', {
    title: form.title.trim(),
    knowledgeBaseId: form.knowledgeBaseId,
  })
}
</script>

<template>
  <el-dialog
    :model-value="props.modelValue"
    title="新建会话"
    width="520px"
    destroy-on-close
    @close="closeDialog"
  >
    <el-form label-position="top">
      <el-form-item label="会话标题">
        <el-input v-model="form.title" maxlength="80" placeholder="不填则使用默认标题" />
      </el-form-item>
      <el-form-item label="绑定知识库" required>
        <el-select v-model="form.knowledgeBaseId" class="w-full" filterable placeholder="请选择知识库">
          <el-option
            v-for="item in props.knowledgeBaseOptions"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" :loading="props.submitting" @click="handleSubmit">创建会话</el-button>
    </template>
  </el-dialog>
</template>
