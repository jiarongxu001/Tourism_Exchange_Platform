<template>
  <div class="comment-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>评论管理</span>
        </div>
      </template>

      <!-- 评论列表 -->
      <el-table :data="commentList" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="评论内容" width="300">
          <template #default="{ row }">
            <div class="comment-content">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column label="所属景点" width="150">
          <template #default="{ row }">
            景点ID: {{ row.targetId }}
          </template>
        </el-table-column>
        <el-table-column label="评论用户" width="120">
          <template #default="{ row }">
            用户ID: {{ row.userId }}
          </template>
        </el-table-column>
        <el-table-column prop="likeCount" label="点赞数" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="评论时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleReply(row)">
              回复
            </el-button>
            <el-button v-if="row.status === 1" type="danger" size="small" @click="handleDelete(row)">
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
        @size-change="loadCommentList"
        @current-change="loadCommentList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 回复对话框 -->
    <el-dialog v-model="replyVisible" title="回复评论" width="500px">
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="原评论">
          <div class="original-comment">{{ currentComment?.content }}</div>
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input
            v-model="replyForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入回复内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyAttractionComments, deleteComment, replyComment } from '@/api/manager'

const loading = ref(false)
const commentList = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const replyVisible = ref(false)
const currentComment = ref(null)
const replyForm = reactive({
  content: ''
})

const loadCommentList = async () => {
  loading.value = true
  try {
    const res = await getMyAttractionComments({
      current: pagination.current,
      size: pagination.size
    })

    if (res.code === 200 && res.data) {
      commentList.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载评论列表失败')
  } finally {
    loading.value = false
  }
}

const handleReply = (row) => {
  currentComment.value = row
  replyForm.content = ''
  replyVisible.value = true
}

const submitReply = async () => {
  if (!replyForm.content.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  try {
    const res = await replyComment(currentComment.value.id, replyForm.content)
    if (res.code === 200) {
      ElMessage.success('回复成功')
      replyVisible.value = false
      loadCommentList()
    }
  } catch (error) {
    ElMessage.error('回复失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteComment(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadCommentList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadCommentList()
})
</script>

<style scoped>
.comment-management {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-content {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.original-comment {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
  color: #606266;
}
</style>
