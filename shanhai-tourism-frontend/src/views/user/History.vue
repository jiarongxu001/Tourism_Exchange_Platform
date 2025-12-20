<template>
  <div class="history-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>浏览历史</h2>
          <el-button type="danger" @click="handleClearAll">清空全部</el-button>
        </div>
      </template>

      <!-- 分类标签 -->
      <el-tabs v-model="activeType" @tab-change="handleTypeChange">
        <el-tab-pane label="全部" :name="null"></el-tab-pane>
        <el-tab-pane label="帖子" :name="1"></el-tab-pane>
        <el-tab-pane label="景点" :name="2"></el-tab-pane>
      </el-tabs>

      <!-- 历史列表 -->
      <div class="history-list" v-loading="loading">
        <div
          v-for="item in historyList"
          :key="item.id"
          class="history-item"
          @click="toDetail(item)"
        >
          <div class="history-image">
            <img
              :src="getFirstImage(item.targetImages) || 'https://via.placeholder.com/150x100'"
              alt="历史图片"
            />
          </div>

          <div class="history-info">
            <div class="history-header">
              <h4>{{ item.targetTitle }}</h4>
              <el-tag :type="item.targetType === 1 ? 'success' : 'primary'" size="small">
                {{ item.targetType === 1 ? '帖子' : '景点' }}
              </el-tag>
            </div>

            <p class="description">{{ truncate(item.targetDescription, 100) }}</p>

            <div class="history-meta">
              <span class="author">作者：{{ item.targetAuthor }}</span>
              <span class="stats">
                <el-icon><View /></el-icon> {{ item.targetViewCount }}
                <el-icon><Star /></el-icon> {{ item.targetLikeCount }}
              </span>
              <span class="time">浏览于 {{ formatTime(item.browseTime) }}</span>
            </div>
          </div>

          <div class="history-actions">
            <el-button
              type="danger"
              size="small"
              text
              @click.stop="handleDeleteHistory(item.id)"
            >
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="!loading && historyList.length === 0" description="暂无浏览历史" />
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="loadHistory"
          @current-change="loadHistory"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBrowseHistory, clearHistory, deleteHistory } from '@/api/history'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const historyList = ref([])
const total = ref(0)

const activeType = ref(null)
const pageNum = ref(1)
const pageSize = ref(10)

// 加载浏览历史
const loadHistory = async () => {
  loading.value = true
  try {
    const params = {
      targetType: activeType.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }

    const res = await getBrowseHistory(params)
    if (res.code === 200 && res.data) {
      historyList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载浏览历史失败:', error)
    ElMessage.error('加载浏览历史失败')
  } finally {
    loading.value = false
  }
}

// 类型切换
const handleTypeChange = () => {
  pageNum.value = 1
  loadHistory()
}

// 清空全部历史
const handleClearAll = async () => {
  try {
    await ElMessageBox.confirm(
      activeType.value ? '确定要清空该类型的浏览历史吗？' : '确定要清空全部浏览历史吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await clearHistory(activeType.value)
    ElMessage.success('清空成功')
    loadHistory()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空历史失败:', error)
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  }
}

// 删除单条历史
const handleDeleteHistory = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条浏览历史吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteHistory(id)
    ElMessage.success('删除成功')
    loadHistory()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除历史失败:', error)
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
  return date.toLocaleString()
}

onMounted(() => {
  loadHistory()
})
</script>

<style scoped lang="scss">
.history-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  h2 {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
  }
}

.history-list {
  min-height: 400px;
  margin-top: 20px;
}

.history-item {
  display: flex;
  gap: 15px;
  padding: 15px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
  transition: background-color 0.2s;

  &:hover {
    background-color: #f5f7fa;
  }

  &:last-child {
    border-bottom: none;
  }
}

.history-image {
  width: 150px;
  height: 100px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.history-info {
  flex: 1;
  min-width: 0;

  .history-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;

    h4 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      flex: 1;
    }
  }

  .description {
    color: #606266;
    font-size: 14px;
    line-height: 1.5;
    margin: 0 0 10px 0;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }

  .history-meta {
    display: flex;
    gap: 20px;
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
      gap: 10px;

      .el-icon {
        margin-right: 3px;
      }
    }

    .time {
      margin-left: auto;
    }
  }
}

.history-actions {
  display: flex;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
