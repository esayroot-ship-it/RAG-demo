import { http, unwrapResponse } from '@/api/http'

export function getKnowledgeBaseList() {
  return http.get('/api/knowledge-bases').then((response) => unwrapResponse(response, []))
}

export function createKnowledgeBase(payload) {
  return http.post('/api/knowledge-bases', payload).then((response) => unwrapResponse(response))
}

export function deleteKnowledgeBase() {
  return Promise.reject(new Error('当前 api 文档未提供删除知识库接口'))
}
