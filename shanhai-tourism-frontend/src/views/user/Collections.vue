<template>
  <div class="collections-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>我的收藏</h2>
        </div>
      </template>

      <!-- 分类标签 -->
      <el-tabs v-model="activeType" @tab-change="handleTypeChange">
        <el-tab-pane label="全部" :name="null"></el-tab-pane>
        <el-tab-pane label="帖子" :name="1"></el-tab-pane>
        <el-tab-pane label="景点" :name="2"></el-tab-pane>
      </el-tabs>

      <!-- 收藏列表 -->
      <div class="collection-list" v-loading="loading">
        <el-row :gutter="20">
          <el-col
            :span="6"
            v-for="item in collectionList"
            :key="item.id"
          >
            <el-card
              :body-style="{ padding: '0px' }"
              shadow="hover"
              class="collection-card"
              @click="toDetail(item)"
            >
              <div class="collection-image">
                <img
                  :src="getFirstImage(item.targetImages) || 'https://via.placeholder.com/300x200'"
                  alt="收藏图片"
                />
                <div class="collection-type">
                  <el-tag :type="item.targetType === 1 ? 'success' : 'primary'" size="small">
                    {{ item.targetType === 1 ? '帖子' : '景点' }}
                  </el-tag>
                </div>
              </div>

              <div class="collection-info">
                <h4>{{ item.targetTitle }}</h4>
                <p class="description">{{ truncate(item.targetDescription, 60) }}</p>

                <div class="collection-meta">
                  <span class="author">{{ item.targetAuthor }}</span>
                  <span class="stats">
                    <el-icon><View /></el-icon> {{ item.targetViewCount }}
                  </span>
                </div>

                <div class="collection-footer">
                  <span class="time">{{ formatTime(item.createTime) }}</span>
                  <el-button
                    type="danger"
                    size="small"
                    text
                    @click.stop="handleRemoveCollection(item)"
                  >
                    <el-icon><Delete /></el-icon>
                    取消收藏
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 空状态 -->
        <el-empty v-if="!loading && collectionList.length === 0" description="暂无收藏" />
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 36, 48]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="loadCollections"
          @current-change="loadCollections"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCollections, removeCollection } from '@/api/collection'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const collectionList = ref([])
const total = ref(0)

const activeType = ref(null)
const pageNum = ref(1)
const pageSize = ref(12)

// 加载收藏列表
const loadCollections = async () => {
  loading.value = true
  try {
    const params = {
      targetType: activeType.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }

    const res = await getCollections(params)
    if (res.code === 200 && res.data) {
      collectionList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    ElMessage.error('加载收藏列表失败')
  } finally {
    loading.value = false
  }
}

// 类型切换
const handleTypeChange = () => {
  pageNum.value = 1
  loadCollections()
}

// 取消收藏
const handleRemoveCollection = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await removeCollection(item.targetType, item.targetId)
    ElMessage.success('取消收藏成功')
    loadCollections()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

// 跳转到详情页
const toDetail = (item) => {
  if (item.targetType === 1) {
    // 帖子
    router.push(`/posts/${item.targetId}`)
  } else if (item.targetType === 2) {
    // 景点
    router.push(`/attractions/${item.targetId}`)
  }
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

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString()
}

onMounted(() => {
  loadCollections()
})
</script>

<style scoped lang="scss">
.collections-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  h2 {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
  }
}

.collection-list {
  min-height: 400px;
  margin-top: 20px;
}

.collection-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }
}

.collection-image {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .collection-type {
    position: absolute;
    top: 10px;
    right: 10px;
  }
}

.collection-info {
  padding: 14px;

  h4 {
    margin: 0 0 10px 0;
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
  }

  .collection-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
    font-size: 13px;
    color: #909399;

    .author {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .stats {
      display: flex;
      align-items: center;
      gap: 3px;
    }
  }

  .collection-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 10px;
    border-top: 1px solid #eee;

    .time {
      font-size: 12px;
      color: #909399;
    }
  }
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
