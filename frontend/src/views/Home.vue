<template>
  <div class="home-container">
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <h2>旅游交流平台</h2>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="36" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
              <span class="username">{{ userStore.userInfo?.username }}</span>
              <el-icon><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <div class="user-detail">
                    <p><strong>用户名：</strong>{{ userStore.userInfo?.username }}</p>
                    <p><strong>邮箱：</strong>{{ userStore.userInfo?.email }}</p>
                    <p><strong>角色：</strong>{{ getRoleLabel(userStore.userInfo?.role) }}</p>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <el-card class="welcome-card">
          <template #header>
            <div class="card-header">
              <span>欢迎使用旅游交流平台</span>
            </div>
          </template>
          <div class="welcome-content">
            <el-icon :size="80" color="#409EFF"><LocationInformation /></el-icon>
            <h3>您好，{{ userStore.userInfo?.realName || userStore.userInfo?.username }}！</h3>
            <p>您的角色是：{{ getRoleLabel(userStore.userInfo?.role) }}</p>
            <el-divider />
            <div class="info-grid">
              <div class="info-item">
                <el-icon :size="24" color="#67C23A"><User /></el-icon>
                <div>
                  <p class="label">用户名</p>
                  <p class="value">{{ userStore.userInfo?.username }}</p>
                </div>
              </div>
              <div class="info-item">
                <el-icon :size="24" color="#E6A23C"><Message /></el-icon>
                <div>
                  <p class="label">邮箱</p>
                  <p class="value">{{ userStore.userInfo?.email }}</p>
                </div>
              </div>
              <div class="info-item" v-if="userStore.userInfo?.phone">
                <el-icon :size="24" color="#409EFF"><Phone /></el-icon>
                <div>
                  <p class="label">手机号</p>
                  <p class="value">{{ userStore.userInfo?.phone }}</p>
                </div>
              </div>
              <div class="info-item">
                <el-icon :size="24" color="#F56C6C"><Calendar /></el-icon>
                <div>
                  <p class="label">注册时间</p>
                  <p class="value">{{ formatDate(userStore.userInfo?.createdAt) }}</p>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import {
  CaretBottom,
  SwitchButton,
  LocationInformation,
  User,
  Message,
  Phone,
  Calendar
} from '@element-plus/icons-vue'

const userStore = useUserStore()

onMounted(async () => {
  // 刷新用户信息
  if (userStore.isLoggedIn()) {
    try {
      await userStore.fetchUserInfo()
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
})

const getRoleLabel = (role) => {
  const roleMap = {
    TOURIST: '游客',
    GUIDE: '导游',
    ADMIN: '管理员'
  }
  return roleMap[role] || role
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
    }).catch(() => {})
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
}

.header-left h2 {
  color: #409EFF;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f5f5;
}

.username {
  font-size: 14px;
  color: #333;
}

.user-detail {
  padding: 10px;
  min-width: 200px;
}

.user-detail p {
  margin: 8px 0;
  font-size: 14px;
  color: #666;
}

.main {
  padding: 20px;
}

.welcome-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.welcome-content {
  text-align: center;
  padding: 20px;
}

.welcome-content h3 {
  margin: 20px 0 10px;
  font-size: 24px;
  color: #333;
}

.welcome-content > p {
  color: #666;
  margin-bottom: 30px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 30px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
  text-align: left;
}

.info-item .label {
  font-size: 12px;
  color: #999;
  margin: 0 0 5px 0;
}

.info-item .value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
  margin: 0;
}
</style>
