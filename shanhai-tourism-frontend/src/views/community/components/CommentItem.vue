<template>
  <div class="comment-item">
    <el-avatar :src="comment.userAvatar || 'https://via.placeholder.com/40'" :size="40" />
    <div class="comment-content">
      <div class="comment-header">
        <span class="username">{{ comment.username }}</span>
        <span v-if="comment.replyToUsername" class="reply-to">
          回复 <span class="reply-username">@{{ comment.replyToUsername }}</span>
        </span>
        <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
      </div>

      <div class="comment-text">{{ comment.content }}</div>

      <!-- 评论图片 -->
      <div v-if="images.length > 0" class="comment-images">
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

      <div class="comment-actions">
        <el-button text @click="handleLike">
          <el-icon><Star /></el-icon>
          {{ comment.isLiked ? '已赞' : '点赞' }} ({{ comment.likeCount || 0 }})
        </el-button>
        <el-button text @click="$emit('reply', comment)">
          <el-icon><ChatDotRound /></el-icon>
          回复
        </el-button>
        <el-button text type="danger" @click="$emit('delete', comment.id)" v-if="canDelete">
          <el-icon><Delete /></el-icon>
          删除
        </el-button>
      </div>

      <!-- 子评论 -->
      <div v-if="comment.children && comment.children.length > 0" class="children-comments">
        <CommentItem
          v-for="child in comment.children"
          :key="child.id"
          :comment="child"
          @reply="$emit('reply', $event)"
          @delete="$emit('delete', $event)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'
import { like, unlike } from '@/api/like'
import { ElMessage } from 'element-plus'

const props = defineProps({
  comment: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['reply', 'delete'])

const userStore = useUserStore()

// 计算属性
const images = computed(() => {
  if (!props.comment.images) return []
  try {
    return JSON.parse(props.comment.images)
  } catch {
    return []
  }
})

const canDelete = computed(() => {
  // 管理员或评论作者可以删除
  return userStore.userInfo?.roleId === 1 || userStore.userId === props.comment.userId
})

// 点赞/取消点赞评论
const handleLike = async () => {
  if (!userStore.token) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    if (props.comment.isLiked) {
      await unlike(3, props.comment.id)
      props.comment.isLiked = false
      props.comment.likeCount--
      ElMessage.success('取消点赞成功')
    } else {
      await like(3, props.comment.id)
      props.comment.isLiked = true
      props.comment.likeCount++
      ElMessage.success('点赞成功')
    }
  } catch (error) {
    console.error('点赞操作失败:', error)
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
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
</script>

<style scoped lang="scss">
.comment-item {
  display: flex;
  gap: 12px;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }

  .comment-content {
    flex: 1;
    min-width: 0;

    .comment-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
      flex-wrap: wrap;

      .username {
        font-weight: 600;
        color: #303133;
        font-size: 14px;
      }

      .reply-to {
        font-size: 13px;
        color: #909399;

        .reply-username {
          color: #409eff;
        }
      }

      .comment-time {
        font-size: 13px;
        color: #909399;
        margin-left: auto;
      }
    }

    .comment-text {
      color: #606266;
      font-size: 14px;
      line-height: 1.6;
      word-wrap: break-word;
      margin-bottom: 10px;
    }

    .comment-images {
      display: flex;
      gap: 8px;
      margin-bottom: 10px;

      .image-item {
        width: 100px;
        height: 100px;
        border-radius: 4px;
        cursor: pointer;
      }
    }

    .comment-actions {
      display: flex;
      gap: 15px;

      .el-button {
        padding: 0;
        height: auto;
        font-size: 13px;
        color: #909399;

        &:hover {
          color: #409eff;
        }
      }
    }

    .children-comments {
      margin-top: 15px;
      padding-left: 20px;
      border-left: 2px solid #f0f0f0;

      .comment-item {
        padding: 12px 0;

        &:first-child {
          padding-top: 0;
        }
      }
    }
  }
}
</style>
