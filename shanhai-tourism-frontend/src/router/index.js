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
  },
  // 管理员路由
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresRole: 3 }, // roleId=3是管理员
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'attractions',
        name: 'AdminAttractions',
        component: () => import('@/views/admin/AttractionAudit.vue'),
        meta: { title: '景点审核' }
      },
      {
        path: 'posts',
        name: 'AdminPosts',
        component: () => import('@/views/admin/PostAudit.vue'),
        meta: { title: '帖子审核' }
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/CategoryManagement.vue'),
        meta: { title: '分类管理' }
      }
    ]
  },
  // 景区负责人路由
  {
    path: '/manager',
    component: () => import('@/layouts/ManagerLayout.vue'),
    meta: { requiresAuth: true, requiresRole: 2 }, // roleId=2是景区负责人
    children: [
      {
        path: 'attractions',
        name: 'ManagerAttractions',
        component: () => import('@/views/manager/AttractionManagement.vue'),
        meta: { title: '我的景点' }
      },
      {
        path: 'comments',
        name: 'ManagerComments',
        component: () => import('@/views/manager/CommentManagement.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: 'topics',
        name: 'ManagerTopics',
        component: () => import('@/views/manager/TopicManagement.vue'),
        meta: { title: '话题活动' }
      }
    ]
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
      // 检查是否有角色权限要求
      if (to.meta.requiresRole) {
        const userRole = userStore.user?.roleId
        if (userRole !== to.meta.requiresRole) {
          ElMessage.error('您没有权限访问该页面')
          next({ path: '/' })
          return
        }
      }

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
