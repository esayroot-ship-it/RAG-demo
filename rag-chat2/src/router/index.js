import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '@/layouts/AdminLayout.vue'

const routes = [
  {
    path: '/',
    component: AdminLayout,
    children: [
      {
        path: '',
        redirect: '/chat',
      },
      {
        path: 'chat',
        name: 'chat',
        component: () => import('@/views/chat/ChatView.vue'),
      },
      {
        path: 'chat/:sessionId',
        name: 'chat-session',
        component: () => import('@/views/chat/ChatView.vue'),
      },
      {
        path: 'knowledge-bases/:id/documents',
        name: 'knowledge-base-documents',
        component: () => import('@/views/document/DocumentManageView.vue'),
      },
      {
        path: 'documents',
        name: 'document-records',
        component: () => import('@/views/document/DocumentRecordView.vue'),
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

export default router
