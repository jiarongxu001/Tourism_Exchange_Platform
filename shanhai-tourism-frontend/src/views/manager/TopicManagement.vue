<template>
  <div class="topic-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>话题活动管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            发布话题
          </el-button>
        </div>
      </template>

      <!-- 话题列表 -->
      <el-table :data="topicList" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="话题标题" width="250" />
        <el-table-column label="内容预览" width="300">
          <template #default="{ row }">
            <div class="content-preview">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column label="统计" width="150">
          <template #default="{ row }">
            <div>浏览: {{ row.viewCount || 0 }}</div>
            <div>点赞: {{ row.likeCount || 0 }}</div>
            <div>评论: {{ row.commentCount || 0 }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              删除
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
        @size-change="loadTopicList"
        @current-change="loadTopicList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="topicForm" ref="formRef" label-width="100px">
        <el-form-item label="话题标题" prop="title" required>
          <el-input v-model="topicForm.title" placeholder="请输入话题标题" />
        </el-form-item>
        <el-form-item label="话题内容" prop="content" required>
          <el-input
            v-model="topicForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入话题内容，可以是活动介绍、景区资讯等"
          />
        </el-form-item>
        <el-form-item label="关联景点" prop="attractionId">
          <el-input-number v-model="topicForm.attractionId" :min="0" placeholder="可选，输入景点ID" />
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-input v-model="topicForm.tags" placeholder="多个标签用逗号分隔，如：活动,优惠" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyTopics, publishTopic, updateTopic, deleteTopic } from '@/api/manager'

const loading = ref(false)
const topicList = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('发布话题')
const isEdit = ref(false)
const formRef = ref(null)
const topicForm = reactive({
  id: null,
  title: '',
  content: '',
  attractionId: null,
  tags: ''
})

const loadTopicList = async () => {
  loading.value = true
  try {
    const res = await getMyTopics({
      current: pagination.current,
      size: pagination.size
    })

    if (res.code === 200 && res.data) {
      topicList.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载话题列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  topicForm.id = null
  topicForm.title = ''
  topicForm.content = ''
  topicForm.attractionId = null
  topicForm.tags = ''
}

const handleCreate = () => {
  resetForm()
  dialogTitle.value = '发布话题'
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(topicForm, row)
  dialogTitle.value = '编辑话题'
  isEdit.value = true
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!topicForm.title.trim() || !topicForm.content.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }

  try {
    const api = isEdit.value ? updateTopic : publishTopic
    const params = isEdit.value ? [topicForm.id, topicForm] : [topicForm]

    const res = await api(...params)
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '发布成功')
      dialogVisible.value = false
      loadTopicList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除话题 "${row.title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteTopic(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadTopicList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadTopicList()
})
</script>

<style scoped>
.topic-management {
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
</style>
