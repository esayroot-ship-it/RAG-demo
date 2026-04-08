import { ElMessage, ElMessageBox } from 'element-plus'

export const message = {
  success(text) {
    ElMessage.success(text)
  },
  warning(text) {
    ElMessage.warning(text)
  },
  error(text) {
    ElMessage.error(text)
  },
  info(text) {
    ElMessage.info(text)
  },
}

export function confirmAction(text, title = '提示') {
  return ElMessageBox.confirm(text, title, {
    type: 'warning',
    confirmButtonText: '确认',
    cancelButtonText: '取消',
  })
}
