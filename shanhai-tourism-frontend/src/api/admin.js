import request from '@/utils/request'

// ==================== 用户管理 ====================

/**
 * 获取用户列表
 */
export function getUserList(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

/**
 * 获取用户详情
 */
export function getUserDetail(userId) {
  return request({
    url: `/admin/users/${userId}`,
    method: 'get'
  })
}

/**
 * 更新用户状态
 */
export function updateUserStatus(userId, status) {
  return request({
    url: `/admin/users/${userId}/status`,
    method: 'put',
    params: { status }
  })
}

// ==================== 景点审核 ====================

/**
 * 获取待审核景点列表
 */
export function getPendingAttractions(params) {
  return request({
    url: '/admin/attractions/pending',
    method: 'get',
    params
  })
}

/**
 * 审核景点
 */
export function auditAttraction(attractionId, data) {
  return request({
    url: `/admin/attractions/${attractionId}/audit`,
    method: 'post',
    data
  })
}

// ==================== 帖子审核 ====================

/**
 * 获取待审核帖子列表
 */
export function getPendingPosts(params) {
  return request({
    url: '/admin/posts/pending',
    method: 'get',
    params
  })
}

/**
 * 审核帖子
 */
export function auditPost(postId, data) {
  return request({
    url: `/admin/posts/${postId}/audit`,
    method: 'post',
    data
  })
}

// ==================== 数据统计 ====================

/**
 * 获取系统统计数据
 */
export function getSystemStatistics() {
  return request({
    url: '/admin/statistics/system',
    method: 'get'
  })
}

/**
 * 获取用户统计数据
 */
export function getUserStatistics() {
  return request({
    url: '/admin/statistics/users',
    method: 'get'
  })
}

/**
 * 获取景点统计数据
 */
export function getAttractionStatistics() {
  return request({
    url: '/admin/statistics/attractions',
    method: 'get'
  })
}

/**
 * 获取帖子统计数据
 */
export function getPostStatistics() {
  return request({
    url: '/admin/statistics/posts',
    method: 'get'
  })
}

/**
 * 获取访问趋势数据
 */
export function getVisitTrend(days = 7) {
  return request({
    url: '/admin/statistics/visit-trend',
    method: 'get',
    params: { days }
  })
}

// ==================== 分类管理 ====================

/**
 * 获取分类列表
 */
export function getCategoryList(params) {
  return request({
    url: '/admin/categories',
    method: 'get',
    params
  })
}

/**
 * 获取所有启用的分类
 */
export function getAllEnabledCategories() {
  return request({
    url: '/admin/categories/enabled',
    method: 'get'
  })
}

/**
 * 创建分类
 */
export function createCategory(data) {
  return request({
    url: '/admin/categories',
    method: 'post',
    data
  })
}

/**
 * 更新分类
 */
export function updateCategory(categoryId, data) {
  return request({
    url: `/admin/categories/${categoryId}`,
    method: 'put',
    data
  })
}

/**
 * 删除分类
 */
export function deleteCategory(categoryId) {
  return request({
    url: `/admin/categories/${categoryId}`,
    method: 'delete'
  })
}
