<template>
  <div class="attraction-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的景点</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            创建景点
          </el-button>
        </div>
      </template>

      <!-- 筛选 -->
      <el-form :inline="true" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="statusFilter" placeholder="全部" clearable @change="loadAttractionList">
            <el-option label="全部" :value="null" />
            <el-option label="下架" :value="0" />
            <el-option label="上架" :value="1" />
            <el-option label="待审核" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>

      <!-- 景点列表 -->
      <el-table :data="attractionList" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="景点名称" width="200" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="level" label="等级" width="100" />
        <el-table-column label="位置">
          <template #default="{ row }">
            {{ row.province }} {{ row.city }}
          </template>
        </el-table-column>
        <el-table-column label="统计" width="150">
          <template #default="{ row }">
            <div>浏览: {{ row.viewCount || 0 }}</div>
            <div>收藏: {{ row.collectionCount || 0 }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="danger">下架</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">上架</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">待审核</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 0" type="success" size="small" @click="handleSubmit(row)">提交审核</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadAttractionList"
        @current-change="loadAttractionList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="attractionForm" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="景点名称" prop="name" required>
              <el-input v-model="attractionForm.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="景点分类" prop="category" required>
              <el-input v-model="attractionForm.category" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="景点等级" prop="level">
              <el-input v-model="attractionForm.level" placeholder="如：5A" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="门票价格" prop="ticketPrice">
              <el-input-number v-model="attractionForm.ticketPrice" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="省份" prop="province">
              <el-input v-model="attractionForm.province" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="city">
              <el-input v-model="attractionForm.city" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县" prop="district">
              <el-input v-model="attractionForm.district" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="attractionForm.address" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="attractionForm.contactPhone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开放时间" prop="openingHours">
              <el-input v-model="attractionForm.openingHours" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="景点描述" prop="description">
              <el-input v-model="attractionForm.description" type="textarea" :rows="4" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyAttractions, createAttraction, updateAttraction, deleteAttraction, submitAttractionForAudit } from '@/api/manager'

const loading = ref(false)
const attractionList = ref([])
const statusFilter = ref(null)
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('创建景点')
const isEdit = ref(false)
const formRef = ref(null)
const attractionForm = reactive({
  id: null,
  name: '',
  category: '',
  level: '',
  province: '',
  city: '',
  district: '',
  address: '',
  ticketPrice: 0,
  contactPhone: '',
  openingHours: '',
  description: ''
})

const loadAttractionList = async () => {
  loading.value = true
  try {
    const res = await getMyAttractions({
      current: pagination.current,
      size: pagination.size,
      status: statusFilter.value
    })

    if (res.code === 200 && res.data) {
      attractionList.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载景点列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  attractionForm.id = null
  attractionForm.name = ''
  attractionForm.category = ''
  attractionForm.level = ''
  attractionForm.province = ''
  attractionForm.city = ''
  attractionForm.district = ''
  attractionForm.address = ''
  attractionForm.ticketPrice = 0
  attractionForm.contactPhone = ''
  attractionForm.openingHours = ''
  attractionForm.description = ''
}

const handleCreate = () => {
  resetForm()
  dialogTitle.value = '创建景点'
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(attractionForm, row)
  dialogTitle.value = '编辑景点'
  isEdit.value = true
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    const api = isEdit.value ? updateAttraction : createAttraction
    const params = isEdit.value ? [attractionForm.id, attractionForm] : [attractionForm]

    const res = await api(...params)
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadAttractionList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleSubmit = async (row) => {
  try {
    const res = await submitAttractionForAudit(row.id)
    if (res.code === 200) {
      ElMessage.success('提交审核成功')
      loadAttractionList()
    }
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除景点 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteAttraction(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadAttractionList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadAttractionList()
})
</script>

<style scoped>
.attraction-management {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
