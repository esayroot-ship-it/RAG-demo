import axios from 'axios'
import { message } from '@/utils/message'
import { parseJsonSafely } from '@/utils/json'

function normalizeUrl(baseURL, path) {
  if (!baseURL) {
    return path
  }

  if (baseURL.endsWith('/api') && path.startsWith('/api/')) {
    return path.slice(4)
  }

  return path
}

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 30000,
  transformResponse: [(data) => parseJsonSafely(data)],
})

http.interceptors.request.use((config) => {
  config.url = normalizeUrl(config.baseURL || '', config.url || '')
  return config
})

http.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const silentError = error?.config?.silentError
    const errorMessage =
      error?.response?.data?.message ||
      error?.response?.data?.error ||
      error?.message ||
      '请求失败'

    if (!silentError) {
      message.error(errorMessage)
    }

    return Promise.reject(error)
  },
)

export function unwrapResponse(response, defaultValue = null) {
  if (response && typeof response === 'object' && 'data' in response) {
    return response.data ?? defaultValue
  }

  return response ?? defaultValue
}

export function buildApiPath(path) {
  const baseURL = import.meta.env.VITE_API_BASE_URL || ''
  const normalizedPath = normalizeUrl(baseURL, path)

  if (!baseURL) {
    return normalizedPath
  }

  if (/^https?:\/\//i.test(baseURL)) {
    return new URL(normalizedPath, baseURL).toString()
  }

  return `${baseURL}${normalizedPath}`
}
