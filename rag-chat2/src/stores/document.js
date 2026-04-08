import { defineStore } from 'pinia'
import {
  deleteDocument,
  deleteKnowledgeBaseDocument,
  getDocumentDetail,
  getDocumentRecords,
  getKnowledgeBaseDocuments,
  uploadKnowledgeBaseDocument,
} from '@/api/modules/document'

export const useDocumentStore = defineStore('document', {
  state: () => ({
    documentRecords: [],
    knowledgeBaseDocuments: [],
    currentDocument: null,
    listLoading: false,
    detailLoading: false,
    uploading: false,
    filters: {
      knowledgeBaseId: '',
      parseStatus: '',
      indexStatus: '',
    },
  }),
  actions: {
    async fetchDocumentRecords(params = {}, options = {}) {
      if (!options.silent) {
        this.listLoading = true
      }

      this.filters = {
        ...this.filters,
        ...params,
      }

      try {
        this.documentRecords = await getDocumentRecords({
          knowledgeBaseId: this.filters.knowledgeBaseId || undefined,
          parseStatus: this.filters.parseStatus || undefined,
          indexStatus: this.filters.indexStatus || undefined,
        })
        return this.documentRecords
      } finally {
        this.listLoading = false
      }
    },
    async fetchKnowledgeBaseDocuments(knowledgeBaseId, options = {}) {
      if (!options.silent) {
        this.listLoading = true
      }

      try {
        this.knowledgeBaseDocuments = await getKnowledgeBaseDocuments(knowledgeBaseId)
        return this.knowledgeBaseDocuments
      } finally {
        this.listLoading = false
      }
    },
    async fetchDocumentDetail(documentId, options = {}) {
      if (!options.silent) {
        this.detailLoading = true
      }

      try {
        this.currentDocument = await getDocumentDetail(documentId)
        return this.currentDocument
      } finally {
        this.detailLoading = false
      }
    },
    async uploadDocument(knowledgeBaseId, file) {
      this.uploading = true

      try {
        return await uploadKnowledgeBaseDocument(knowledgeBaseId, file)
      } finally {
        this.uploading = false
      }
    },
    async removeDocument(payload) {
      const { documentId, knowledgeBaseId } = payload

      if (knowledgeBaseId) {
        await deleteKnowledgeBaseDocument(knowledgeBaseId, documentId)
      } else {
        await deleteDocument(documentId)
      }
    },
    clearCurrentDocument() {
      this.currentDocument = null
    },
    resetFilters() {
      this.filters = {
        knowledgeBaseId: '',
        parseStatus: '',
        indexStatus: '',
      }
    },
  },
})
