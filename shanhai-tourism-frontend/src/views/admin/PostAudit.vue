<template>
  <div class="post-audit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>帖子审核</span>
          <el-tag type="warning">待审核：{{ pagination.total }}</el-tag>
        </div>
      </template>

      <!-- 帖子列表 -->
      <el-table :data="postList" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="帖子标题" width="250" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.type === 1" type="success">游记</el-tag>
            <el-tag v-else-if="row.type === 2" type="primary">攻略</el-tag>
            <el-tag v-else-if="row.type === 3" type="warning">问答</el-tag>
            <el-tag v-else type="info">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" width="150" />
        <el-table-column label="内容预览" width="300">
          <template #default="{ row }">
            <div class="content-preview">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180" />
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
        @size-change="loadPostList"
        @current-change="loadPostList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="帖子详情" width="800px">
      <el-descriptions v-if="currentPost" :column="2" border>
        <el-descriptions-item label="帖子标题" :span="2">{{ currentPost.title }}</el-descriptions-item>
        <el-descriptions-item label="帖子类型">
          <el-tag v-if="currentPost.type === 1" type="success">游记</el-tag>
          <el-tag v-else-if="currentPost.type === 2" type="primary">攻略</el-tag>
          <el-tag v-else-if="currentPost.type === 3" type="warning">问答</el-tag>
          <el-tag v-else type="info">其他</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标签">{{ currentPost.tags }}</el-descriptions-item>
        <el-descriptions-item label="帖子内容" :span="2">
          <div style="max-height: 300px; overflow-y: auto; white-space: pre-wrap;">{{ currentPost.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="图片" :span="2">
          <div class="image-list">
            <el-image
              v-for="(img, index) in parseImages(currentPost.images)"
              :key="index"
              :src="img"
              :preview-src-list="parseImages(currentPost.images)"
              fit="cover"
              style="width: 100px; height: 100px; margin-right: 10px;"
            />
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentPost.createTime }}</el-descriptions-item>
        <el-descriptions-item label="浏览次数">{{ currentPost.viewCount }}</el-descriptions-item>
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
import { getPendingPosts, auditPost } from '@/api/admin'

const loading = ref(false)
const postList = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentPost = ref(null)

const auditVisible = ref(false)
const auditType = ref(1) // 1-通过，2-拒绝
const auditForm = reactive({
  remark: ''
})

const loadPostList = async () => {
  loading.value = true
  try {
    const res = await getPendingPosts({
      current: pagination.current,
      size: pagination.size
    })

    if (res.code === 200 && res.data) {
      postList.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载帖子列表失败')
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
  currentPost.value = row
  detailVisible.value = true
}

const handleApprove = (row) => {
  currentPost.value = row
  auditType.value = 1
  auditForm.remark = ''
  auditVisible.value = true
}

const handleReject = (row) => {
  currentPost.value = row
  auditType.value = 2
  auditForm.remark = ''
  auditVisible.value = true
}

const submitAudit = async () => {
  try {
    const res = await auditPost(currentPost.value.id, {
      status: auditType.value,
      remark: auditForm.remark
    })

    if (res.code === 200) {
      ElMessage.success(auditType.value === 1 ? '审核通过' : '已拒绝')
      auditVisible.value = false
      loadPostList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadPostList()
})
</script>

<style scoped>
.post-audit {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.content-preview {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
