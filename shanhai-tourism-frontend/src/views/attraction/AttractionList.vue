<template>
  <div class="attraction-list-container">
    <!-- 搜索筛选区 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索景点名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="省份">
          <el-select
            v-model="searchForm.province"
            placeholder="选择省份"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="province in provinces"
              :key="province"
              :label="province"
              :value="province"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类">
          <el-select
            v-model="searchForm.category"
            placeholder="选择分类"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="category in categories"
              :key="category"
              :label="category"
              :value="category"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="等级">
          <el-select
            v-model="searchForm.level"
            placeholder="选择等级"
            clearable
            style="width: 120px"
          >
            <el-option
              v-for="level in levels"
              :key="level"
              :label="level"
              :value="level"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="loading">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 景点列表 -->
    <div class="attraction-grid">
      <el-row :gutter="20" v-loading="loading">
        <el-col :span="6" v-for="attraction in attractionList" :key="attraction.id">
          <el-card
            :body-style="{ padding: '0px' }"
            shadow="hover"
            class="attraction-card"
            @click="toDetail(attraction.id)"
          >
            <div class="attraction-image">
              <img
                :src="getFirstImage(attraction.images) || 'https://via.placeholder.com/300x200'"
                alt="景点图片"
              />
              <div class="attraction-badge" v-if="attraction.level">
                <el-tag type="warning" size="small">{{ attraction.level }}</el-tag>
              </div>
            </div>
            <div class="attraction-info">
              <h4>{{ attraction.name }}</h4>
              <p class="location">
                <el-icon><Location /></el-icon>
                {{ attraction.province }} {{ attraction.city }}
              </p>
              <p class="description">{{ truncate(attraction.description, 50) }}</p>
              <div class="attraction-footer">
                <span class="price" v-if="attraction.ticketPrice > 0">
                  ¥{{ attraction.ticketPrice }}
                </span>
                <span class="price" v-else>免费</span>
                <div class="stats">
                  <span><el-icon><View /></el-icon> {{ attraction.viewCount }}</span>
                  <span><el-icon><Star /></el-icon> {{ attraction.rating || 0 }}</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty v-if="!loading && attractionList.length === 0" description="暂无景点数据" />
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="searchForm.pageNum"
        v-model:page-size="searchForm.pageSize"
        :page-sizes="[12, 24, 36, 48]"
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
import { getAttractionList, getAllDictionaries } from '@/api/attraction'
import { ElMessage } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const attractionList = ref([])
const total = ref(0)

// 字典数据
const categories = ref([])
const levels = ref([])
const provinces = ref([])

// 搜索表单
const searchForm = ref({
  keyword: '',
  province: '',
  category: '',
  level: '',
  status: 1, // 只查询已上架的
  orderBy: 'createTime',
  order: 'desc',
  pageNum: 1,
  pageSize: 12
})

// 加载字典数据
const loadDictionaries = async () => {
  try {
    const res = await getAllDictionaries()
    if (res.code === 200 && res.data) {
      categories.value = res.data.categories || []
      levels.value = res.data.levels || []
      provinces.value = res.data.provinces || []
    }
  } catch (error) {
    console.error('加载字典数据失败:', error)
  }
}

// 加载景点列表
const loadAttractions = async () => {
  loading.value = true
  try {
    const res = await getAttractionList(searchForm.value)
    if (res.code === 200 && res.data) {
      attractionList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载景点列表失败:', error)
    ElMessage.error('加载景点列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  searchForm.value.pageNum = 1
  loadAttractions()
}

// 重置
const handleReset = () => {
  searchForm.value = {
    keyword: '',
    province: '',
    category: '',
    level: '',
    status: 1,
    orderBy: 'createTime',
    order: 'desc',
    pageNum: 1,
    pageSize: 12
  }
  loadAttractions()
}

// 跳转到详情页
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
  return text.length > length ? text.substring(0, length) + '...' : text
}

onMounted(() => {
  loadDictionaries()
  loadAttractions()
})
</script>

<style scoped lang="scss">
.attraction-list-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.attraction-grid {
  min-height: 400px;
}

.attraction-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;

  &:hover {
    transform: translateY(-5px);
  }
}

.attraction-image {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .attraction-badge {
    position: absolute;
    top: 10px;
    right: 10px;
  }
}

.attraction-info {
  padding: 14px;

  h4 {
    margin: 0 0 10px 0;
    font-size: 16px;
    font-weight: 600;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .location {
    display: flex;
    align-items: center;
    gap: 5px;
    margin: 0 0 10px 0;
    color: #909399;
    font-size: 14px;
  }

  .description {
    color: #606266;
    font-size: 14px;
    line-height: 1.5;
    margin: 0 0 10px 0;
    height: 42px;
    overflow: hidden;
  }
}

.attraction-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #eee;

  .price {
    color: #f56c6c;
    font-size: 18px;
    font-weight: bold;
  }

  .stats {
    display: flex;
    gap: 15px;
    color: #909399;
    font-size: 14px;

    span {
      display: flex;
      align-items: center;
      gap: 3px;
    }
  }
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>

