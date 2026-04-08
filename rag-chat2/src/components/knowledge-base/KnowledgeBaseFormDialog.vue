<script setup>
import { reactive, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  submitting: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['update:modelValue', 'submit'])

const form = reactive({
  name: '',
  description: '',
})

watch(
  () => props.modelValue,
  (value) => {
    if (!value) {
      form.name = ''
      form.description = ''
    }
  },
)

function closeDialog() {
  emit('update:modelValue', false)
}

function handleSubmit() {
  emit('submit', {
    name: form.name.trim(),
    description: form.description.trim(),
  })
}
</script>

<template>
  <el-dialog
    :model-value="props.modelValue"
    title="新建知识库"
    width="520px"
    destroy-on-close
    @close="closeDialog"
  >
    <el-form label-position="top">
      <el-form-item label="知识库名称" required>
        <el-input v-model="form.name" maxlength="60" placeholder="例如：产品手册、FAQ、项目资料" />
      </el-form-item>

      <el-form-item label="描述">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          maxlength="240"
          show-word-limit
          placeholder="补充知识库用途、数据来源和适用范围。"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" :loading="props.submitting" @click="handleSubmit">创建</el-button>
    </template>
  </el-dialog>
</template>
