import request from '@/utils/request'

/**
 * 点赞
 */
export function like(targetType, targetId) {
  return request({
    url: '/likes',
    method: 'post',
    params: { targetType, targetId }
  })
}

/**
 * 取消点赞
 */
export function unlike(targetType, targetId) {
  return request({
    url: '/likes',
    method: 'delete',
    params: { targetType, targetId }
  })
}

/**
 * 检查是否已点赞
 */
export function checkLiked(targetType, targetId) {
  return request({
    url: '/likes/check',
    method: 'get',
    params: { targetType, targetId }
  })
}
