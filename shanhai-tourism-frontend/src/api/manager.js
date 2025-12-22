import request from '@/utils/request'

// ==================== 我的景点管理 ====================

/**
 * 获取我的景点列表
 */
export function getMyAttractions(params) {
  return request({
    url: '/manager/attractions',
    method: 'get',
    params
  })
}

/**
 * 创建景点
 */
export function createAttraction(data) {
  return request({
    url: '/manager/attractions',
    method: 'post',
    data
  })
}

/**
 * 更新景点
 */
export function updateAttraction(attractionId, data) {
  return request({
    url: `/manager/attractions/${attractionId}`,
    method: 'put',
    data
  })
}

/**
 * 删除景点
 */
export function deleteAttraction(attractionId) {
  return request({
    url: `/manager/attractions/${attractionId}`,
    method: 'delete'
  })
}

/**
 * 提交景点审核
 */
export function submitAttractionForAudit(attractionId) {
  return request({
    url: `/manager/attractions/${attractionId}/submit`,
    method: 'post'
  })
}

// ==================== 景点评论管理 ====================

/**
 * 获取景点评论列表
 */
export function getMyAttractionComments(params) {
  return request({
    url: '/manager/comments',
    method: 'get',
    params
  })
}

/**
 * 删除评论
 */
export function deleteComment(commentId) {
  return request({
    url: `/manager/comments/${commentId}`,
    method: 'delete'
  })
}

/**
 * 回复评论
 */
export function replyComment(commentId, content) {
  return request({
    url: `/manager/comments/${commentId}/reply`,
    method: 'post',
    params: { content }
  })
}

// ==================== 话题活动发布 ====================

/**
 * 发布话题活动
 */
export function publishTopic(data) {
  return request({
    url: '/manager/topics',
    method: 'post',
    data
  })
}

/**
 * 获取我的话题列表
 */
export function getMyTopics(params) {
  return request({
    url: '/manager/topics',
    method: 'get',
    params
  })
}

/**
 * 更新话题
 */
export function updateTopic(topicId, data) {
  return request({
    url: `/manager/topics/${topicId}`,
    method: 'put',
    data
  })
}

/**
 * 删除话题
 */
export function deleteTopic(topicId) {
  return request({
    url: `/manager/topics/${topicId}`,
    method: 'delete'
  })
}
