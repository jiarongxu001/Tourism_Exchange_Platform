<template>
  <div class="attraction-detail-container" v-loading="loading">
    <el-card v-if="attraction" class="detail-card">
      <!-- 景点头部 -->
      <div class="attraction-header">
        <h1>{{ attraction.name }}</h1>
        <div class="attraction-badges">
          <el-tag v-if="attraction.level" type="primary" size="large">{{ attraction.level }}</el-tag>
          <el-tag v-if="attraction.category" type="success" size="large">{{ attraction.category }}</el-tag>
        </div>
      </div>

      <!-- 景点图片 -->
      <div v-if="images.length > 0" class="attraction-images">
        <el-image
          v-for="(image, index) in images"
          :key="index"
          :src="image"
          :preview-src-list="images"
          :initial-index="index"
          fit="cover"
          class="image-item"
        />
      </div>

      <!-- 景点信息 -->
      <div class="attraction-info">
        <div class="info-section">
          <h3>景点介绍</h3>
          <p>{{ attraction.description }}</p>
        </div>

        <div class="info-grid">
          <div class="info-item">
            <span class="label">所在地：</span>
            <span>{{ attraction.province }} {{ attraction.city }} {{ attraction.district }}</span>
          </div>
          <div class="info-item" v-if="attraction.price">
            <span class="label">门票价格：</span>
            <span class="price">¥{{ attraction.price }}</span>
          </div>
          <div class="info-item">
            <span class="label">评分：</span>
            <span class="rating">
              <el-icon><Star /></el-icon>
              {{ attraction.rating || '5.0' }}
            </span>
          </div>
        </div>

        <!-- 标签 -->
        <div v-if="tags.length > 0" class="tags-section">
          <el-tag v-for="tag in tags" :key="tag" size="small" class="tag-item">{{ tag }}</el-tag>
        </div>

        <!-- 统计数据 -->
        <div class="stats-section">
          <div class="stat-item">
            <el-icon><View /></el-icon>
            <span>{{ attraction.viewCount }} 浏览</span>
          </div>
          <div class="stat-item">
            <el-icon><Star /></el-icon>
            <span>{{ attraction.likeCount }} 点赞</span>
          </div>
          <div class="stat-item">
            <el-icon><Collection /></el-icon>
            <span>{{ attraction.collectionCount }} 收藏</span>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 猜你喜欢 - 相似景点推荐 -->
    <el-card v-if="attraction" class="recommend-card">
      <RecommendList
        title="相似景点推荐"
        :fetch-function="fetchSimilarAttractions"
        :fetch-params="[attraction.id, 6]"
        :span="6"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import RecommendList from '@/components/RecommendList.vue'
import { getSimilarAttractions } from '@/api/recommend'
import { addBrowseHistory } from '@/api/history'

const route = useRoute()

const loading = ref(false)
const attraction = ref(null)

// 计算属性
const images = computed(() => {
  if (!attraction.value?.images) return []
  try {
    return JSON.parse(attraction.value.images)
  } catch {
    return []
  }
})

const tags = computed(() => {
  if (!attraction.value?.tags) return []
  return attraction.value.tags.split(',').filter(tag => tag.trim())
})

// 加载景点详情（这里使用模拟数据，实际应该调用API）
const loadAttraction = async () => {
  loading.value = true
  try {
    // TODO: 实际项目中应调用景点详情API
    // const res = await getAttractionDetail(route.params.id)
    // attraction.value = res.data

    // 模拟数据
    attraction.value = {
      id: route.params.id,
      name: '黄山风景区',
      category: '自然风光',
      level: '5A',
      description: '黄山位于安徽省南部黄山市境内，有72峰，主峰莲花峰海拔1864米，与光明顶、天都峰并称三大黄山主峰，为36大峰之一。黄山是安徽旅游的标志，是中国十大风景名胜唯一的山岳风光。',
      province: '安徽省',
      city: '黄山市',
      district: '黄山区',
      price: 190,
      rating: 4.8,
      viewCount: 12580,
      likeCount: 856,
      collectionCount: 432,
      images: JSON.stringify([
        'https://via.placeholder.com/800x600',
        'https://via.placeholder.com/800x600',
        'https://via.placeholder.com/800x600'
      ]),
      tags: '世界遗产,自然景观,名山大川'
    }

    // 记录浏览历史
    addBrowseHistory(2, route.params.id)
  } catch (error) {
    console.error('加载景点详情失败:', error)
    ElMessage.error('加载景点详情失败')
  } finally {
    loading.value = false
  }
}

// 获取相似景点的函数（传递给RecommendList组件）
const fetchSimilarAttractions = (attractionId, limit) => {
  return getSimilarAttractions(attractionId, limit)
}

onMounted(() => {
  loadAttraction()
})
</script>

<style scoped lang="scss">
.attraction-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.detail-card {
  margin-bottom: 20px;

  .attraction-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;

    h1 {
      font-size: 32px;
      font-weight: 700;
      margin: 0;
      color: #303133;
    }

    .attraction-badges {
      display: flex;
      gap: 10px;
    }
  }

  .attraction-images {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: 10px;
    margin-bottom: 30px;

    .image-item {
      width: 100%;
      height: 200px;
      border-radius: 8px;
      cursor: pointer;
    }
  }

  .attraction-info {
    .info-section {
      margin-bottom: 30px;

      h3 {
        font-size: 20px;
        font-weight: 600;
        margin: 0 0 15px 0;
        color: #303133;
      }

      p {
        font-size: 16px;
        line-height: 1.8;
        color: #606266;
        margin: 0;
      }
    }

    .info-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 15px;
      margin-bottom: 20px;

      .info-item {
        font-size: 15px;
        color: #606266;

        .label {
          font-weight: 600;
          color: #303133;
        }

        .price {
          color: #f56c6c;
          font-size: 18px;
          font-weight: 600;
        }

        .rating {
          display: inline-flex;
          align-items: center;
          gap: 4px;
          color: #f7ba2a;
          font-weight: 600;
        }
      }
    }

    .tags-section {
      margin-bottom: 20px;

      .tag-item {
        margin-right: 8px;
        margin-bottom: 8px;
      }
    }

    .stats-section {
      display: flex;
      gap: 30px;
      padding: 20px;
      background-color: #f5f7fa;
      border-radius: 8px;

      .stat-item {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 15px;
        color: #606266;

        .el-icon {
          font-size: 18px;
          color: #909399;
        }
      }
    }
  }
}

.recommend-card {
  padding: 20px;
}
</style>
