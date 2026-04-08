import { defineStore } from 'pinia'
import { createKnowledgeBase, getKnowledgeBaseList } from '@/api/modules/knowledge-base'
import { normalizeId } from '@/utils/format'

export const useKnowledgeBaseStore = defineStore('knowledge-base', {
  state: () => ({
    list: [],
    loading: false,
  }),
  getters: {
    knowledgeBaseMap(state) {
      return state.list.reduce((map, item) => {
        const id = normalizeId(item?.id)
        if (id) {
          map[id] = item.name || `知识库 #${id}`
        }
        return map
      }, {})
    },
  },
  actions: {
    async fetchList(options = {}) {
      if (!options.silent) {
        this.loading = true
      }

      try {
        this.list = await getKnowledgeBaseList()
        return this.list
      } finally {
        this.loading = false
      }
    },
    async createKnowledgeBase(payload) {
      const item = await createKnowledgeBase(payload)
      await this.fetchList({ silent: true })
      return item
    },
    findById(id) {
      const normalizedId = normalizeId(id)
      return this.list.find((item) => normalizeId(item?.id) === normalizedId) || null
    },
  },
})
