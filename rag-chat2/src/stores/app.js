import { defineStore } from 'pinia'

const parseStatusOptions = [
  { label: '全部解析状态', value: '' },
  { label: '待解析', value: 'PENDING' },
  { label: '解析中', value: 'PROCESSING' },
  { label: '解析成功', value: 'SUCCESS' },
  { label: '解析失败', value: 'FAILED' },
]

const indexStatusOptions = [
  { label: '全部索引状态', value: '' },
  { label: '待索引', value: 'PENDING' },
  { label: '索引中', value: 'PROCESSING' },
  { label: '索引成功', value: 'SUCCESS' },
  { label: '索引失败', value: 'FAILED' },
]

export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarCollapsed: false,
    pageLoading: false,
    parseStatusOptions,
    indexStatusOptions,
  }),
  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },
    setPageLoading(value) {
      this.pageLoading = value
    },
  },
})
