<template>
  <div class="post-detail-container" v-loading="loading">
    <el-card v-if="post" class="post-card">
      <!-- 帖子头部 -->
      <div class="post-header">
        <div class="author-section">
          <el-avatar :src="post.userAvatar || 'https://via.placeholder.com/60'" :size="60" />
          <div class="author-info">
            <div class="username">{{ post.username }}</div>
            <div class="post-meta">
              <span>{{ formatTime(post.createTime) }}</span>
              <el-tag :type="getTypeTag(post.type).type" size="small">
                {{ getTypeTag(post.type).label }}
              </el-tag>
            </div>
          </div>
        </div>

        <div class="post-badges">
          <el-tag v-if="post.isTop === 1" type="danger" size="small">置顶</el-tag>
          <el-tag v-if="post.isEssence === 1" type="warning" size="small">精华</el-tag>
        </div>
      </div>

      <!-- 帖子标题 -->
      <h1 class="post-title">{{ post.title }}</h1>

      <!-- 关联景点 -->
      <div v-if="post.attractionName" class="attraction-link">
        <el-icon><Location /></el-icon>
        相关景点：<a href="#" @click.prevent="toAttraction(post.attractionId)">{{ post.attractionName }}</a>
      </div>

      <!-- 帖子内容 -->
      <div class="post-content" v-html="post.content"></div>

      <!-- 帖子图片 -->
      <div v-if="images.length > 0" class="post-images">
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

      <!-- 帖子标签 -->
      <div v-if="tags.length > 0" class="post-tags">
        <el-tag v-for="tag in tags" :key="tag" size="small" class="tag-item">{{ tag }}</el-tag>
      </div>

      <!-- 帖子交互 -->
      <div class="post-actions">
        <div class="action-buttons">
          <el-button :type="post.isLiked ? 'primary' : 'default'" @click="handleLike">
            <el-icon><Star /></el-icon>
            {{ post.isLiked ? '已点赞' : '点赞' }} ({{ post.likeCount }})
          </el-button>
          <el-button>
            <el-icon><ChatDotRound /></el-icon>
            评论 ({{ post.commentCount }})
          </el-button>
          <el-button>
            <el-icon><View /></el-icon>
            浏览 ({{ post.viewCount }})
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 评论区 -->
    <el-card class="comment-card" v-if="post">
      <div class="comment-header">
        <h3>全部评论 ({{ post.commentCount }})</h3>
      </div>

      <!-- 发表评论 -->
      <div class="comment-input" v-if="userStore.token">
        <el-avatar :src="userStore.userInfo?.avatar || 'https://via.placeholder.com/40'" :size="40" />
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          placeholder="写下你的评论..."
          maxlength="500"
          show-word-limit
        />
        <el-button type="primary" @click="handleAddComment" :loading="submittingComment">发表评论</el-button>
      </div>
      <div v-else class="login-tip">
        <el-link type="primary" @click="toLogin">登录后发表评论</el-link>
      </div>

      <!-- 评论列表 -->
      <div class="comment-list" v-loading="loadingComments">
        <div v-if="comments.length === 0" class="empty-comment">
          <el-empty description="暂无评论，快来抢沙发吧！" />
        </div>
        <CommentItem
          v-for="comment in comments"
          :key="comment.id"
          :comment="comment"
          @reply="handleReply"
          @delete="handleDeleteComment"
        />
      </div>
    </el-card>

    <!-- 回复对话框 -->
    <el-dialog v-model="replyDialogVisible" title="回复评论" width="600px">
      <div class="reply-to">
        回复给：<strong>{{ replyTo?.username }}</strong>
      </div>
      <el-input
        v-model="replyContent"
        type="textarea"
        :rows="4"
        placeholder="写下你的回复..."
        maxlength="500"
        show-word-limit
      />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitReply" :loading="submittingReply">发表</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getPostDetail } from '@/api/post'
import { getCommentTree, addComment, deleteComment } from '@/api/comment'
import { like, unlike } from '@/api/like'
import { ElMessage, ElMessageBox } from 'element-plus'
import CommentItem from './components/CommentItem.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const loadingComments = ref(false)
const post = ref(null)
const comments = ref([])

// 评论相关
const commentContent = ref('')
const submittingComment = ref(false)

// 回复相关
const replyDialogVisible = ref(false)
const replyTo = ref(null)
const replyContent = ref('')
const submittingReply = ref(false)

// 计算属性
const images = computed(() => {
  if (!post.value?.images) return []
  try {
    return JSON.parse(post.value.images)
  } catch {
    return []
  }
})

const tags = computed(() => {
  if (!post.value?.tags) return []
  return post.value.tags.split(',').filter(tag => tag.trim())
})

// 加载帖子详情
const loadPost = async () => {
  loading.value = true
  try {
    const res = await getPostDetail(route.params.id)
    if (res.code === 200 && res.data) {
      post.value = res.data
    }
  } catch (error) {
    console.error('加载帖子详情失败:', error)
    ElMessage.error('加载帖子详情失败')
  } finally {
    loading.value = false
  }
}

// 加载评论列表
const loadComments = async () => {
  loadingComments.value = true
  try {
    const res = await getCommentTree(1, route.params.id)
    if (res.code === 200 && res.data) {
      comments.value = res.data
    }
  } catch (error) {
    console.error('加载评论失败:', error)
  } finally {
    loadingComments.value = false
  }
}

// 点赞/取消点赞
const handleLike = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    if (post.value.isLiked) {
      await unlike(1, post.value.id)
      post.value.isLiked = false
      post.value.likeCount--
      ElMessage.success('取消点赞成功')
    } else {
      await like(1, post.value.id)
      post.value.isLiked = true
      post.value.likeCount++
      ElMessage.success('点赞成功')
    }
  } catch (error) {
    console.error('点赞操作失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

// 发表评论
const handleAddComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  submittingComment.value = true
  try {
    const data = {
      targetType: 1,
      targetId: post.value.id,
      parentId: 0,
      content: commentContent.value
    }

    await addComment(data)
    ElMessage.success('评论成功')
    commentContent.value = ''
    post.value.commentCount++
    // 重新加载评论列表
    loadComments()
  } catch (error) {
    console.error('评论失败:', error)
    ElMessage.error(error.response?.data?.message || '评论失败')
  } finally {
    submittingComment.value = false
  }
}

// 回复评论
const handleReply = (comment) => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  replyTo.value = comment
  replyDialogVisible.value = true
}

// 提交回复
const handleSubmitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submittingReply.value = true
  try {
    const data = {
      targetType: 1,
      targetId: post.value.id,
      parentId: replyTo.value.parentId === 0 ? replyTo.value.id : replyTo.value.parentId,
      replyToUserId: replyTo.value.userId,
      content: replyContent.value
    }

    await addComment(data)
    ElMessage.success('回复成功')
    replyContent.value = ''
    replyDialogVisible.value = false
    post.value.commentCount++
    // 重新加载评论列表
    loadComments()
  } catch (error) {
    console.error('回复失败:', error)
    ElMessage.error(error.response?.data?.message || '回复失败')
  } finally {
    submittingReply.value = false
  }
}

// 删除评论
const handleDeleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteComment(commentId)
    ElMessage.success('删除成功')
    post.value.commentCount--
    // 重新加载评论列表
    loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

// 跳转到景点详情
const toAttraction = (id) => {
  router.push(`/attractions/${id}`)
}

// 跳转到登录页
const toLogin = () => {
  router.push('/login')
}

// 获取类型标签
const getTypeTag = (type) => {
  const typeMap = {
    1: { label: '游记', type: 'success' },
    2: { label: '攻略', type: 'primary' },
    3: { label: '问答', type: 'warning' },
    4: { label: '其他', type: 'info' }
  }
  return typeMap[type] || { label: '未知', type: 'info' }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  } else {
    return date.toLocaleDateString()
  }
}

onMounted(() => {
  loadPost()
  loadComments()
})
</script>

<style scoped lang="scss">
.post-detail-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.post-card {
  margin-bottom: 20px;

  .post-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;

    .author-section {
      display: flex;
      gap: 15px;

      .author-info {
        .username {
          font-size: 18px;
          font-weight: 600;
          margin-bottom: 8px;
        }

        .post-meta {
          display: flex;
          align-items: center;
          gap: 12px;
          font-size: 14px;
          color: #909399;
        }
      }
    }

    .post-badges {
      display: flex;
      gap: 8px;
    }
  }

  .post-title {
    font-size: 28px;
    font-weight: 700;
    margin: 0 0 15px 0;
    color: #303133;
    line-height: 1.4;
  }

  .attraction-link {
    display: flex;
    align-items: center;
    gap: 5px;
    margin-bottom: 20px;
    color: #409eff;
    font-size: 14px;

    a {
      color: #409eff;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }
  }

  .post-content {
    font-size: 16px;
    line-height: 1.8;
    color: #606266;
    margin-bottom: 20px;
    word-wrap: break-word;
  }

  .post-images {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 10px;
    margin-bottom: 20px;

    .image-item {
      width: 100%;
      height: 200px;
      border-radius: 4px;
      cursor: pointer;
    }
  }

  .post-tags {
    margin-bottom: 20px;

    .tag-item {
      margin-right: 8px;
      margin-bottom: 8px;
    }
  }

  .post-actions {
    padding-top: 20px;
    border-top: 1px solid #eee;

    .action-buttons {
      display: flex;
      gap: 15px;
    }
  }
}

.comment-card {
  .comment-header {
    margin-bottom: 20px;

    h3 {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
    }
  }

  .comment-input {
    display: flex;
    gap: 12px;
    margin-bottom: 30px;
    align-items: flex-start;

    .el-textarea {
      flex: 1;
    }
  }

  .login-tip {
    text-align: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 4px;
    margin-bottom: 30px;
  }

  .comment-list {
    .empty-comment {
      padding: 40px 0;
    }
  }
}

.reply-to {
  margin-bottom: 15px;
  font-size: 14px;
  color: #606266;

  strong {
    color: #409eff;
  }
}
</style>
