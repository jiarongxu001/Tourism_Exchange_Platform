<template>
  <el-container class="manager-layout">
    <el-aside width="200px" class="manager-aside">
      <div class="logo">
        <h2>景区管理</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="manager-menu"
        router
        background-color="#1890ff"
        text-color="#e6f7ff"
        active-text-color="#fff"
      >
        <el-menu-item index="/manager/attractions">
          <el-icon><Location /></el-icon>
          <span>我的景点</span>
        </el-menu-item>
        <el-menu-item index="/manager/comments">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        <el-menu-item index="/manager/topics">
          <el-icon><Promotion /></el-icon>
          <span>话题活动</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="manager-header">
        <div class="header-left">
          <span class="welcome">欢迎，{{ userStore.user?.nickname }}</span>
        </div>
        <div class="header-right">
          <el-button text @click="goHome">
            <el-icon><HomeFilled /></el-icon>
            返回首页
          </el-button>
          <el-button text @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出登录
          </el-button>
        </div>
      </el-header>

      <el-main class="manager-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { Location, ChatDotRound, Promotion, HomeFilled, SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const goHome = () => {
  router.push('/')
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出登录成功')
  router.push('/login')
}
</script>

<style scoped>
.manager-layout {
  height: 100vh;
}

.manager-aside {
  background-color: #1890ff;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #096dd9;
}

.logo h2 {
  color: #fff;
  margin: 0;
  font-size: 20px;
}

.manager-menu {
  border-right: none;
}

.manager-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left .welcome {
  font-size: 14px;
  color: #606266;
}

.header-right {
  display: flex;
  gap: 10px;
}

.manager-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
