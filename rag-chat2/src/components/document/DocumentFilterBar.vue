<script setup>
import { reactive, watch } from 'vue'

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({}),
  },
  knowledgeBaseOptions: {
    type: Array,
    default: () => [],
  },
  parseStatusOptions: {
    type: Array,
    default: () => [],
  },
  indexStatusOptions: {
    type: Array,
    default: () => [],
  },
  showKnowledgeBase: {
    type: Boolean,
    default: true,
  },
})

const emit = defineEmits(['update:modelValue', 'search', 'reset'])

const localFilters = reactive({
  knowledgeBaseId: '',
  parseStatus: '',
  indexStatus: '',
})

watch(
  () => props.modelValue,
  (value) => {
    localFilters.knowledgeBaseId = value?.knowledgeBaseId ?? ''
    localFilters.parseStatus = value?.parseStatus ?? ''
    localFilters.indexStatus = value?.indexStatus ?? ''
  },
  { immediate: true, deep: true },
)

function emitChange() {
  emit('update:modelValue', {
    knowledgeBaseId: localFilters.knowledgeBaseId,
    parseStatus: localFilters.parseStatus,
    indexStatus: localFilters.indexStatus,
  })
}

function handleSearch() {
  emitChange()
  emit('search')
}

function handleReset() {
  localFilters.knowledgeBaseId = ''
  localFilters.parseStatus = ''
  localFilters.indexStatus = ''
  emitChange()
  emit('reset')
}
</script>

<template>
  <div class="filter-bar app-card">
    <el-form inline label-position="top" class="filter-form">
      <el-form-item v-if="props.showKnowledgeBase" label="知识库">
        <el-select v-model="localFilters.knowledgeBaseId" placeholder="全部知识库" clearable>
          <el-option
            v-for="item in props.knowledgeBaseOptions"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="解析状态">
        <el-select v-model="localFilters.parseStatus" placeholder="全部解析状态" clearable>
          <el-option
            v-for="item in props.parseStatusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="索引状态">
        <el-select v-model="localFilters.indexStatus" placeholder="全部索引状态" clearable>
          <el-option
            v-for="item in props.indexStatusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
    </el-form>

    <div class="filter-actions">
      <el-button @click="handleReset">重置</el-button>
      <el-button type="primary" @click="handleSearch">查询</el-button>
    </div>
  </div>
</template>

<style scoped>
.filter-bar {
  padding: 18px 20px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 10px;
}

.filter-actions {
  display: flex;
  gap: 10px;
}
</style>
