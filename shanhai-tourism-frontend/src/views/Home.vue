<template>
  <div class="home-container">
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-content">
          <div class="logo">
            <h1>山海旅游交流平台</h1>
          </div>
          <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            class="nav-menu"
            router
          >
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/attractions">景点</el-menu-item>
            <el-menu-item index="/community">社区</el-menu-item>
          </el-menu>
          <div class="user-actions">
            <template v-if="userStore.isLoggedIn">
              <el-dropdown>
                <div class="user-info">
                  <el-avatar :src="userStore.avatar" />
                  <span>{{ userStore.nickname || userStore.username }}</span>
                </div>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="toProfile">个人中心</el-dropdown-item>
                    <el-dropdown-item @click="toCollections">我的收藏</el-dropdown-item>
                    <el-dropdown-item @click="toHistory">浏览历史</el-dropdown-item>
                    <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button @click="toLogin">登录</el-button>
              <el-button type="primary" @click="toRegister">注册</el-button>
            </template>
          </div>
        </div>
      </el-header>

      <!-- 主体内容 -->
      <el-main class="main-content">
        <div class="banner">
          <h2>探索山海，分享旅程</h2>
          <p>发现中国最美的风景，记录你的旅行故事</p>
        </div>

        <!-- 个性化推荐区 -->
        <div class="section" v-if="userStore.isLoggedIn && recommendedAttractions.length > 0">
          <div class="section-header">
            <h3 class="section-title">为你推荐</h3>
            <el-button text @click="refreshRecommendations">
              <el-icon><Refresh /></el-icon>
              换一批
            </el-button>
          </div>
          <el-row :gutter="20" v-loading="loadingRecommendations">
            <el-col :span="6" v-for="attraction in recommendedAttractions" :key="attraction.id">
              <el-card
                :body-style="{ padding: '0px' }"
                shadow="hover"
                class="attraction-card"
                @click="toAttractionDetail(attraction.id)"
              >
                <div class="attraction-image">
                  <img
                    :src="getFirstImage(attraction.images) || 'https://via.placeholder.com/300x200'"
                    :alt="attraction.name"
                  />
                  <div class="recommend-badge">
                    <el-tag type="warning" size="small">{{ attraction.reason }}</el-tag>
                  </div>
                </div>
                <div style="padding: 14px">
                  <h4>{{ attraction.name }}</h4>
                  <p class="attraction-desc">{{ truncate(attraction.description, 40) }}</p>
                  <div class="card-footer">
                    <span class="location">📍 {{ attraction.province }} {{ attraction.city }}</span>
                    <span class="rating">⭐ {{ attraction.rating || '5.0' }}</span>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <!-- 热门景点 -->
        <div class="section">
          <h3 class="section-title">热门景点</h3>
          <el-row :gutter="20" v-loading="loadingHot">
            <el-col :span="6" v-for="attraction in hotAttractions" :key="attraction.id">
              <el-card
                :body-style="{ padding: '0px' }"
                shadow="hover"
                class="attraction-card"
                @click="toAttractionDetail(attraction.id)"
              >
                <div class="attraction-image">
                  <img
                    :src="getFirstImage(attraction.images) || 'https://via.placeholder.com/300x200'"
                    :alt="attraction.name"
                  />
                </div>
                <div style="padding: 14px">
                  <h4>{{ attraction.name }}</h4>
                  <p class="attraction-desc">{{ truncate(attraction.description, 40) }}</p>
                  <div class="card-footer">
                    <span class="location">📍 {{ attraction.province }} {{ attraction.city }}</span>
                    <span class="rating">⭐ {{ attraction.rating || '5.0' }}</span>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-main>

      <!-- 底部 -->
      <el-footer class="footer">
        <p>&copy; 2024 山海旅游交流平台. All rights reserved.</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getPersonalizedRecommendations, getHotRecommendations } from '@/api/recommend'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const activeMenu = ref('/')

// 推荐数据
const recommendedAttractions = ref([])
const hotAttractions = ref([])
const loadingRecommendations = ref(false)
const loadingHot = ref(false)

// 加载个性化推荐
const loadRecommendations = async () => {
  if (!userStore.isLoggedIn) return

  loadingRecommendations.value = true
  try {
    const res = await getPersonalizedRecommendations(8)
    if (res.code === 200 && res.data) {
      recommendedAttractions.value = res.data
    }
  } catch (error) {
    console.error('加载推荐失败:', error)
  } finally {
    loadingRecommendations.value = false
  }
}

// 加载热门景点
const loadHotAttractions = async () => {
  loadingHot.value = true
  try {
    const res = await getHotRecommendations(8)
    if (res.code === 200 && res.data) {
      hotAttractions.value = res.data
    }
  } catch (error) {
    console.error('加载热门景点失败:', error)
  } finally {
    loadingHot.value = false
  }
}

// 刷新推荐
const refreshRecommendations = () => {
  loadRecommendations()
}

// 跳转到景点详情
const toAttractionDetail = (id) => {
  router.push(`/attractions/${id}`)
}

// 获取第一张图片
const getFirstImage = (images) => {
  if (!images) return null
  try {
    const imageList = JSON.parse(images)
    return imageList && imageList.length > 0 ? imageList[0] : null
  } catch {
    return null
  }
}

// 截断文本
const truncate = (text, length) => {
  if (!text) return ''
  const plainText = text.replace(/<[^>]*>/g, '')
  return plainText.length > length ? plainText.substring(0, length) + '...' : plainText
}

const toLogin = () => router.push('/login')
const toRegister = () => router.push('/register')
const toProfile = () => router.push('/user/profile')
const toCollections = () => router.push('/user/collections')
const toHistory = () => router.push('/user/history')

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(() => {
  loadRecommendations()
  loadHotAttractions()
})
</script>

<style scoped lang="scss">
.home-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    height: 100%;
    padding: 0 20px;
  }

  .logo {
    margin-right: 40px;

    h1 {
      margin: 0;
      font-size: 20px;
      color: #409eff;
    }
  }

  .nav-menu {
    flex: 1;
    border-bottom: none;
  }

  .user-actions {
    display: flex;
    gap: 10px;
    align-items: center;

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
    }
  }
}

.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  text-align: center;
  padding: 80px 20px;
  border-radius: 8px;
  margin-bottom: 40px;

  h2 {
    font-size: 36px;
    margin: 0 0 10px 0;
  }

  p {
    font-size: 18px;
    margin: 0;
  }
}

.section {
  margin-bottom: 40px;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }

  .section-title {
    font-size: 24px;
    margin: 0;
    color: #303133;
  }
}

.attraction-card {
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }
}

.attraction-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  position: relative;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .recommend-badge {
    position: absolute;
    top: 10px;
    right: 10px;
  }
}

.attraction-desc {
  color: #606266;
  font-size: 14px;
  margin: 10px 0;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  color: #909399;
  font-size: 14px;
}

.post-excerpt {
  color: #606266;
  font-size: 14px;
  margin: 10px 0;
}

.post-meta {
  display: flex;
  gap: 15px;
  color: #909399;
  font-size: 14px;
}

.footer {
  background-color: #fff;
  text-align: center;
  color: #909399;
  border-top: 1px solid #e4e7ed;
}
</style>
