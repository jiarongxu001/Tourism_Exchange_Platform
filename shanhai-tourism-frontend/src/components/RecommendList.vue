<template>
  <div class="recommend-list">
    <div class="recommend-header">
      <h3>{{ title }}</h3>
      <el-button v-if="showRefresh" text @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
        换一批
      </el-button>
    </div>

    <div v-loading="loading" class="recommend-content">
      <el-row :gutter="20">
        <el-col
          :span="span"
          v-for="attraction in attractions"
          :key="attraction.id"
        >
          <el-card
            :body-style="{ padding: '0px' }"
            shadow="hover"
            class="recommend-card"
            @click="toDetail(attraction.id)"
          >
            <div class="recommend-image">
              <img
                :src="getFirstImage(attraction.images) || 'https://via.placeholder.com/300x200'"
                :alt="attraction.name"
              />
              <div v-if="attraction.reason" class="reason-badge">
                <el-tag type="warning" size="small">{{ attraction.reason }}</el-tag>
              </div>
            </div>

            <div class="recommend-info">
              <h4>{{ attraction.name }}</h4>
              <p class="description">{{ truncate(attraction.description, 60) }}</p>
              <div class="meta">
                <span class="location">
                  <el-icon><Location /></el-icon>
                  {{ attraction.province }} {{ attraction.city }}
                </span>
                <span class="rating">
                  <el-icon><Star /></el-icon>
                  {{ attraction.rating || '5.0' }}
                </span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty v-if="!loading && attractions.length === 0" description="暂无推荐" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'

const props = defineProps({
  title: {
    type: String,
    default: '猜你喜欢'
  },
  // 推荐API函数
  fetchFunction: {
    type: Function,
    required: true
  },
  // 传递给API函数的参数
  fetchParams: {
    type: Array,
    default: () => [6]
  },
  // 每行显示数量 (24/span)
  span: {
    type: Number,
    default: 6 // 默认4列
  },
  // 是否显示刷新按钮
  showRefresh: {
    type: Boolean,
    default: true
  }
})

const router = useRouter()
const loading = ref(false)
const attractions = ref([])

// 加载推荐数据
const loadRecommendations = async () => {
  loading.value = true
  try {
    const res = await props.fetchFunction(...props.fetchParams)
    if (res.code === 200 && res.data) {
      attractions.value = res.data
    }
  } catch (error) {
    console.error('加载推荐失败:', error)
  } finally {
    loading.value = false
  }
}

// 刷新推荐
const handleRefresh = () => {
  loadRecommendations()
}

// 跳转到详情
const toDetail = (id) => {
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

// 监听fetchParams变化，重新加载
watch(() => props.fetchParams, () => {
  loadRecommendations()
}, { deep: true })

onMounted(() => {
  loadRecommendations()
})
</script>

<style scoped lang="scss">
.recommend-list {
  margin: 20px 0;
}

.recommend-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h3 {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    color: #303133;
  }
}

.recommend-content {
  min-height: 200px;
}

.recommend-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }
}

.recommend-image {
  width: 100%;
  height: 180px;
  overflow: hidden;
  position: relative;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .reason-badge {
    position: absolute;
    top: 10px;
    right: 10px;
  }
}

.recommend-info {
  padding: 14px;

  h4 {
    margin: 0 0 8px 0;
    font-size: 16px;
    font-weight: 600;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .description {
    color: #606266;
    font-size: 14px;
    line-height: 1.5;
    margin: 0 0 10px 0;
    height: 42px;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }

  .meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 13px;
    color: #909399;

    .location,
    .rating {
      display: flex;
      align-items: center;
      gap: 4px;
    }

    .location {
      flex: 1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }
}
</style>
