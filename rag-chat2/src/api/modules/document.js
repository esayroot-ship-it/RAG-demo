import { http, unwrapResponse } from '@/api/http'

export function getDocumentRecords(params = {}) {
  return http
    .get('/api/documents', { params })
    .then((response) => unwrapResponse(response, []))
}

export function getDocumentDetail(documentId) {
  return http
    .get(`/api/documents/${documentId}`)
    .then((response) => unwrapResponse(response))
}

export function getKnowledgeBaseDocuments(knowledgeBaseId) {
  return http
    .get(`/api/knowledge-bases/${knowledgeBaseId}/documents`)
    .then((response) => unwrapResponse(response, []))
}

export function uploadKnowledgeBaseDocument(knowledgeBaseId, file) {
  const formData = new FormData()
  formData.append('file', file)

  return http
    .post(`/api/knowledge-bases/${knowledgeBaseId}/documents/upload`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    })
    .then((response) => unwrapResponse(response))
}

export function deleteDocument(documentId) {
  return http.delete(`/api/documents/${documentId}`).then((response) => unwrapResponse(response))
}

export function deleteKnowledgeBaseDocument(knowledgeBaseId, documentId) {
  return http
    .delete(`/api/knowledge-bases/${knowledgeBaseId}/documents/${documentId}`)
    .then((response) => unwrapResponse(response))
}

export function rebuildDocumentIndex() {
  return Promise.reject(new Error('当前 api 文档未提供重建索引接口'))
}
