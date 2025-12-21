<template>
  <div class="attraction-audit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>景点审核</span>
          <el-tag type="warning">待审核：{{ pagination.total }}</el-tag>
        </div>
      </template>

      <!-- 景点列表 -->
      <el-table :data="attractionList" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="景点名称" width="200" />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="level" label="等级" width="100" />
        <el-table-column label="位置" width="250">
          <template #default="{ row }">
            {{ row.province }} {{ row.city }} {{ row.district }}
          </template>
        </el-table-column>
        <el-table-column label="门票价格" width="120">
          <template #default="{ row }">
            ¥{{ row.ticketPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">
              查看详情
            </el-button>
            <el-button type="success" size="small" @click="handleApprove(row)">
              通过
            </el-button>
            <el-button type="danger" size="small" @click="handleReject(row)">
              拒绝
            </el-button>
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="景点详情" width="800px">
      <el-descriptions v-if="currentAttraction" :column="2" border>
        <el-descriptions-item label="景点名称" :span="2">{{ currentAttraction.name }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ currentAttraction.category }}</el-descriptions-item>
        <el-descriptions-item label="等级">{{ currentAttraction.level }}</el-descriptions-item>
        <el-descriptions-item label="省份">{{ currentAttraction.province }}</el-descriptions-item>
        <el-descriptions-item label="城市">{{ currentAttraction.city }}</el-descriptions-item>
        <el-descriptions-item label="区县">{{ currentAttraction.district }}</el-descriptions-item>
        <el-descriptions-item label="详细地址" :span="1">{{ currentAttraction.address }}</el-descriptions-item>
        <el-descriptions-item label="门票价格">¥{{ currentAttraction.ticketPrice }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentAttraction.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="开放时间" :span="2">{{ currentAttraction.openingHours }}</el-descriptions-item>
        <el-descriptions-item label="景点描述" :span="2">
          <div style="max-height: 200px; overflow-y: auto;">{{ currentAttraction.description }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="景点图片" :span="2">
          <div class="image-list">
            <el-image
              v-for="(img, index) in parseImages(currentAttraction.images)"
              :key="index"
              :src="img"
              :preview-src-list="parseImages(currentAttraction.images)"
              fit="cover"
              style="width: 100px; height: 100px; margin-right: 10px;"
            />
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审核对话框 -->
    <el-dialog v-model="auditVisible" :title="auditType === 1 ? '通过审核' : '拒绝审核'" width="500px">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="审核备注">
          <el-input
            v-model="auditForm.remark"
            type="textarea"
            :rows="4"
            :placeholder="auditType === 1 ? '可选填通过原因' : '请填写拒绝原因'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingAttractions, auditAttraction } from '@/api/admin'

const loading = ref(false)
const attractionList = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentAttraction = ref(null)

const auditVisible = ref(false)
const auditType = ref(1) // 1-通过，2-拒绝
const auditForm = reactive({
  remark: ''
})

const loadAttractionList = async () => {
  loading.value = true
  try {
    const res = await getPendingAttractions({
      current: pagination.current,
      size: pagination.size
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

const parseImages = (images) => {
  if (!images) return []
  try {
    return JSON.parse(images)
  } catch {
    return []
  }
}

const handleView = (row) => {
  currentAttraction.value = row
  detailVisible.value = true
}

const handleApprove = (row) => {
  currentAttraction.value = row
  auditType.value = 1
  auditForm.remark = ''
  auditVisible.value = true
}

const handleReject = (row) => {
  currentAttraction.value = row
  auditType.value = 2
  auditForm.remark = ''
  auditVisible.value = true
}

const submitAudit = async () => {
  try {
    const res = await auditAttraction(currentAttraction.value.id, {
      status: auditType.value,
      remark: auditForm.remark
    })

    if (res.code === 200) {
      ElMessage.success(auditType.value === 1 ? '审核通过' : '已拒绝')
      auditVisible.value = false
      loadAttractionList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadAttractionList()
})
</script>

<style scoped>
.attraction-audit {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
