import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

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

// 白名单：无需登录即可访问的页面
const whiteList = ['/login', '/register', '/']

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 山海旅游` : '山海旅游交流平台'

  const userStore = useUserStore()
  const hasToken = userStore.token

  if (hasToken) {
    // 已登录
    if (to.path === '/login' || to.path === '/register') {
      // 已登录状态访问登录页，重定向到首页
      next({ path: '/' })
    } else {
      // 检查是否有用户信息
      if (!userStore.userId) {
        // Token存在但用户信息不存在，可能是刷新页面，尝试重新获取用户信息
        // 这里简单处理，实际项目中可以调用API获取用户信息
        next()
      } else {
        next()
      }
    }
  } else {
    // 未登录
    if (whiteList.includes(to.path)) {
      // 在白名单中，直接放行
      next()
    } else {
      // 不在白名单中，检查是否需要登录
      if (to.meta.requiresAuth) {
        ElMessage.warning('请先登录')
        next({ path: '/login', query: { redirect: to.fullPath } })
      } else {
        // 不需要登录也可访问
        next()
      }
    }
  }
})

// 路由错误处理
router.onError((error) => {
  console.error('路由错误:', error)
  ElMessage.error('页面加载失败，请刷新重试')
})

export default router
