import { http, unwrapResponse } from '@/api/http'
import { streamPost } from '@/api/stream'

export function getSessionList() {
  return http.get('/api/chat/sessions').then((response) => unwrapResponse(response, []))
}

export function createSession(payload) {
  return http.post('/api/chat/sessions', payload).then((response) => unwrapResponse(response))
}

export function deleteSession(sessionId) {
  return http.delete(`/api/chat/sessions/${sessionId}`).then((response) => unwrapResponse(response))
}

export function getSessionMessages(sessionId) {
  return http
    .get(`/api/chat/sessions/${sessionId}/messages`)
    .then((response) => unwrapResponse(response, []))
}

export function sendMessage(sessionId, payload) {
  const url =
    sessionId == null ? '/api/chat/messages' : `/api/chat/sessions/${sessionId}/messages`

  return http.post(url, payload).then((response) => unwrapResponse(response))
}

export function sendStreamMessage(sessionId, payload, handlers) {
  const url =
    sessionId == null ? '/api/chat/messages/stream' : `/api/chat/sessions/${sessionId}/messages/stream`

  return streamPost(url, payload, handlers)
}
