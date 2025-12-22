import request from '@/utils/request'

/**
 * 添加评论
 */
export function addComment(data) {
  return request({
    url: '/comments',
    method: 'post',
    data
  })
}

/**
 * 删除评论
 */
export function deleteComment(id) {
  return request({
    url: `/comments/${id}`,
    method: 'delete'
  })
}

/**
 * 获取评论列表（树形）
 */
export function getCommentTree(targetType, targetId) {
  return request({
    url: '/comments/tree',
    method: 'get',
    params: { targetType, targetId }
  })
}

/**
 * 获取评论列表（平铺）
 */
export function getCommentList(targetType, targetId) {
  return request({
    url: '/comments/list',
    method: 'get',
    params: { targetType, targetId }
  })
}
