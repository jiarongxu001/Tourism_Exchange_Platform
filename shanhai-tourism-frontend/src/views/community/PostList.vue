<template>
  <div class="community-container">
    <!-- 顶部导航 -->
    <div class="top-bar">
      <h2>社区广场</h2>
      <el-button type="primary" @click="toCreatePost" v-if="userStore.token">
        <el-icon><EditPen /></el-icon>
        发布帖子
      </el-button>
    </div>

    <!-- 分类标签 -->
    <el-card class="filter-card" shadow="never">
      <el-tabs v-model="activeType" @tab-change="handleTypeChange">
        <el-tab-pane label="全部" :name="null"></el-tab-pane>
        <el-tab-pane label="游记" :name="1"></el-tab-pane>
        <el-tab-pane label="攻略" :name="2"></el-tab-pane>
        <el-tab-pane label="问答" :name="3"></el-tab-pane>
        <el-tab-pane label="其他" :name="4"></el-tab-pane>
      </el-tabs>

      <div class="filter-options">
        <el-radio-group v-model="orderBy" @change="handleSearch">
          <el-radio-button label="createTime">最新</el-radio-button>
          <el-radio-button label="viewCount">最热</el-radio-button>
          <el-radio-button label="likeCount">最赞</el-radio-button>
        </el-radio-group>
        <el-checkbox v-model="onlyEssence" @change="handleSearch" style="margin-left: 20px">
          只看精华
        </el-checkbox>
      </div>
    </el-card>

    <!-- 帖子列表 -->
    <div class="post-list" v-loading="loading">
      <el-card
        v-for="post in postList"
        :key="post.id"
        class="post-card"
        shadow="hover"
        @click="toPostDetail(post.id)"
      >
        <!-- 精华和置顶标签 -->
        <div class="post-badges">
          <el-tag v-if="post.isTop === 1" type="danger" size="small">置顶</el-tag>
          <el-tag v-if="post.isEssence === 1" type="warning" size="small">精华</el-tag>
        </div>

        <div class="post-content">
          <!-- 左侧内容 -->
          <div class="post-info">
            <div class="post-header">
              <el-avatar :src="post.userAvatar || 'https://via.placeholder.com/40'" :size="40" />
              <div class="author-info">
                <div class="username">{{ post.username }}</div>
                <div class="post-meta">
                  <span>{{ formatTime(post.createTime) }}</span>
                  <el-tag :type="getTypeTag(post.type).type" size="small">
                    {{ getTypeTag(post.type).label }}
                  </el-tag>
                </div>
              </div>
            </div>

            <h3 class="post-title">{{ post.title }}</h3>
            <p class="post-summary">{{ truncate(post.content, 150) }}</p>

            <!-- 关联景点 -->
            <div v-if="post.attractionName" class="attraction-tag">
              <el-icon><Location /></el-icon>
              {{ post.attractionName }}
            </div>

            <!-- 帖子统计 -->
            <div class="post-stats">
              <span><el-icon><View /></el-icon> {{ post.viewCount }}</span>
              <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
              <span><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
            </div>
          </div>

          <!-- 右侧图片 -->
          <div class="post-images" v-if="getFirstImage(post.images)">
            <img :src="getFirstImage(post.images)" alt="帖子图片" />
          </div>
        </div>
      </el-card>

      <!-- 空状态 -->
      <el-empty v-if="!loading && postList.length === 0" description="暂无帖子" />
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSearch"
        @current-change="handleSearch"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getPostList } from '@/api/post'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const postList = ref([])
const total = ref(0)

// 筛选条件
const activeType = ref(null)
const orderBy = ref('createTime')
const onlyEssence = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)

// 加载帖子列表
const loadPosts = async () => {
  loading.value = true
  try {
    const params = {
      type: activeType.value,
      orderBy: orderBy.value,
      order: 'desc',
      status: 1, // 只查询正常状态的帖子
      isEssence: onlyEssence.value ? 1 : null,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }

    const res = await getPostList(params)
    if (res.code === 200 && res.data) {
      postList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载帖子列表失败:', error)
    ElMessage.error('加载帖子列表失败')
  } finally {
    loading.value = false
  }
}

// 类型切换
const handleTypeChange = () => {
  pageNum.value = 1
  loadPosts()
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  loadPosts()
}

// 跳转到帖子详情
const toPostDetail = (id) => {
  router.push(`/posts/${id}`)
}

// 跳转到发帖页
const toCreatePost = () => {
  router.push('/posts/create')
}

// 获取类型标签
const getTypeTag = (type) => {
  const typeMap = {
    1: { label: '游记', type: 'success' },
    2: { label: '攻略', type: 'primary' },
    3: { label: '问答', type: 'warning' },
    4: { label: '其他', type: 'info' }
  }
  return typeMap[type] || { label: '未知', type: 'info' }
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
  const plainText = text.replace(/<[^>]*>/g, '') // 移除HTML标签
  return plainText.length > length ? plainText.substring(0, length) + '...' : plainText
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  } else {
    return date.toLocaleDateString()
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped lang="scss">
.community-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h2 {
    margin: 0;
    font-size: 24px;
    font-weight: 600;
  }
}

.filter-card {
  margin-bottom: 20px;

  .filter-options {
    margin-top: 15px;
    display: flex;
    align-items: center;
  }
}

.post-list {
  min-height: 400px;
}

.post-card {
  margin-bottom: 15px;
  cursor: pointer;
  transition: transform 0.2s;
  position: relative;

  &:hover {
    transform: translateY(-2px);
  }
}

.post-badges {
  position: absolute;
  top: 15px;
  right: 15px;
  display: flex;
  gap: 5px;
  z-index: 1;
}

.post-content {
  display: flex;
  gap: 20px;
}

.post-info {
  flex: 1;
}

.post-header {
  display: flex;
  gap: 12px;
  margin-bottom: 15px;

  .author-info {
    flex: 1;

    .username {
      font-weight: 600;
      font-size: 15px;
      margin-bottom: 4px;
    }

    .post-meta {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 13px;
      color: #909399;
    }
  }
}

.post-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 10px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.post-summary {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.attraction-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #409eff;
  font-size: 13px;
  margin-bottom: 10px;
}

.post-stats {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 13px;

  span {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.post-images {
  width: 200px;
  height: 150px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
