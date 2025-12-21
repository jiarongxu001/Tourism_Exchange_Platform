<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon user-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-data">
              <div class="stat-label">总用户数</div>
              <div class="stat-value">{{ userStats?.totalUsers || 0 }}</div>
              <div class="stat-desc">今日新增 {{ userStats?.todayNewUsers || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon attraction-icon">
              <el-icon><Location /></el-icon>
            </div>
            <div class="stat-data">
              <div class="stat-label">总景点数</div>
              <div class="stat-value">{{ attractionStats?.totalAttractions || 0 }}</div>
              <div class="stat-desc">待审核 {{ attractionStats?.pendingAttractions || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon post-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-data">
              <div class="stat-label">总帖子数</div>
              <div class="stat-value">{{ postStats?.totalPosts || 0 }}</div>
              <div class="stat-desc">待审核 {{ postStats?.pendingPosts || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon active-icon">
              <el-icon><View /></el-icon>
            </div>
            <div class="stat-data">
              <div class="stat-label">活跃用户</div>
              <div class="stat-value">{{ userStats?.activeUsers || 0 }}</div>
              <div class="stat-desc">近7天</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 访问趋势图表 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>访问趋势</span>
              <el-radio-group v-model="trendDays" @change="loadVisitTrend">
                <el-radio-button :label="7">近7天</el-radio-button>
                <el-radio-button :label="14">近14天</el-radio-button>
                <el-radio-button :label="30">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="chartContainer" style="height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细统计 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>用户统计</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="总用户数">{{ userStats?.totalUsers || 0 }}</el-descriptions-item>
            <el-descriptions-item label="活跃用户">{{ userStats?.activeUsers || 0 }}</el-descriptions-item>
            <el-descriptions-item label="本月新增">{{ userStats?.monthNewUsers || 0 }}</el-descriptions-item>
            <el-descriptions-item label="增长率">
              <el-tag :type="userStats?.growthRate >= 0 ? 'success' : 'danger'">
                {{ userStats?.growthRate || 0 }}%
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="普通用户">{{ userStats?.normalUsers || 0 }}</el-descriptions-item>
            <el-descriptions-item label="景区负责人">{{ userStats?.managerUsers || 0 }}</el-descriptions-item>
            <el-descriptions-item label="管理员">{{ userStats?.adminUsers || 0 }}</el-descriptions-item>
            <el-descriptions-item label="禁用用户">{{ userStats?.bannedUsers || 0 }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>内容统计</span>
          </template>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="景点总数">{{ attractionStats?.totalAttractions || 0 }}</el-descriptions-item>
            <el-descriptions-item label="待审核">{{ attractionStats?.pendingAttractions || 0 }}</el-descriptions-item>
            <el-descriptions-item label="帖子总数">{{ postStats?.totalPosts || 0 }}</el-descriptions-item>
            <el-descriptions-item label="待审核">{{ postStats?.pendingPosts || 0 }}</el-descriptions-item>
            <el-descriptions-item label="景点浏览">{{ attractionStats?.totalViews || 0 }}</el-descriptions-item>
            <el-descriptions-item label="景点收藏">{{ attractionStats?.totalCollections || 0 }}</el-descriptions-item>
            <el-descriptions-item label="帖子评论">{{ postStats?.totalComments || 0 }}</el-descriptions-item>
            <el-descriptions-item label="帖子点赞">{{ postStats?.totalLikes || 0 }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { User, Location, Document, View } from '@element-plus/icons-vue'
import { getUserStatistics, getAttractionStatistics, getPostStatistics, getVisitTrend } from '@/api/admin'
import * as echarts from 'echarts'

const userStats = ref(null)
const attractionStats = ref(null)
const postStats = ref(null)
const trendDays = ref(7)
const chartContainer = ref(null)
let chartInstance = null

const loadStatistics = async () => {
  try {
    const [userRes, attractionRes, postRes] = await Promise.all([
      getUserStatistics(),
      getAttractionStatistics(),
      getPostStatistics()
    ])

    if (userRes.code === 200) {
      userStats.value = userRes.data
    }
    if (attractionRes.code === 200) {
      attractionStats.value = attractionRes.data
    }
    if (postRes.code === 200) {
      postStats.value = postRes.data
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadVisitTrend = async () => {
  try {
    const res = await getVisitTrend(trendDays.value)
    if (res.code === 200 && res.data) {
      renderChart(res.data)
    }
  } catch (error) {
    console.error('加载访问趋势失败:', error)
  }
}

const renderChart = (data) => {
  if (!chartContainer.value) return

  if (!chartInstance) {
    chartInstance = echarts.init(chartContainer.value)
  }

  const dates = data.map(item => item.date)
  const visits = data.map(item => item.visits)
  const newUsers = data.map(item => item.newUsers)
  const activeUsers = data.map(item => item.activeUsers)

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['访问量', '新增用户', '活跃用户']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '访问量',
        type: 'line',
        data: visits,
        smooth: true
      },
      {
        name: '新增用户',
        type: 'line',
        data: newUsers,
        smooth: true
      },
      {
        name: '活跃用户',
        type: 'line',
        data: activeUsers,
        smooth: true
      }
    ]
  }

  chartInstance.setOption(option)
}

onMounted(() => {
  loadStatistics()
  loadVisitTrend()

  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
})

onUnmounted(() => {
  chartInstance?.dispose()
})
</script>

<style scoped>
.dashboard {
  width: 100%;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
}

.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.attraction-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.post-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.active-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-data {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.stat-desc {
  font-size: 12px;
  color: #909399;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
