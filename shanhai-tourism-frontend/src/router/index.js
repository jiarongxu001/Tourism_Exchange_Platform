import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/attractions',
    name: 'Attractions',
    component: () => import('@/views/attraction/AttractionList.vue'),
    meta: { title: '景点列表' }
  },
  {
    path: '/attractions/:id',
    name: 'AttractionDetail',
    component: () => import('@/views/attraction/AttractionDetail.vue'),
    meta: { title: '景点详情' }
  },
  {
    path: '/community',
    name: 'Community',
    component: () => import('@/views/community/PostList.vue'),
    meta: { title: '社区' }
  },
  {
    path: '/posts/:id',
    name: 'PostDetail',
    component: () => import('@/views/community/PostDetail.vue'),
    meta: { title: '帖子详情' }
  },
  {
    path: '/user/profile',
    name: 'UserProfile',
    component: () => import('@/views/user/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/user/collections',
    name: 'Collections',
    component: () => import('@/views/user/Collections.vue'),
    meta: { title: '我的收藏', requiresAuth: true }
  },
  {
    path: '/user/history',
    name: 'History',
    component: () => import('@/views/user/History.vue'),
    meta: { title: '浏览历史', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 山海旅游` : '山海旅游交流平台'

  // 检查是否需要登录
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (!token) {
      next({ name: 'Login', query: { redirect: to.fullPath } })
      return
    }
  }

  next()
})

export default router
