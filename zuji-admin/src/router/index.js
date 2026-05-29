import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('../views/LoginView.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../components/LayoutShell.vue'),
    children: [
      { path: '',            redirect: '/checkin' },
      { path: 'checkin',     component: () => import('../views/CheckinAuditView.vue') },
      { path: 'comment',     component: () => import('../views/CommentManageView.vue') },
      { path: 'reservation', component: () => import('../views/ReservationManageView.vue') },
      { path: 'user-manage', component: () => import('../views/UserManageView.vue') },
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

router.beforeEach((to) => {
  const token = localStorage.getItem('admin_token')
  if (!to.meta.public && !token) return '/login'
})

export default router
