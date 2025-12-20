import request from '@/utils/request'

/**
 * 发布帖子
 */
export function createPost(data) {
  return request({
    url: '/posts',
    method: 'post',
    data
  })
}

/**
 * 更新帖子
 */
export function updatePost(id, data) {
  return request({
    url: `/posts/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除帖子
 */
export function deletePost(id) {
  return request({
    url: `/posts/${id}`,
    method: 'delete'
  })
}

/**
 * 获取帖子详情
 */
export function getPostDetail(id) {
  return request({
    url: `/posts/${id}`,
    method: 'get'
  })
}

/**
 * 分页查询帖子列表
 */
export function getPostList(params) {
  return request({
    url: '/posts',
    method: 'get',
    params
  })
}

/**
 * 审核帖子
 */
export function auditPost(data) {
  return request({
    url: '/posts/audit',
    method: 'post',
    data
  })
}

/**
 * 获取热门帖子
 */
export function getHotPosts(limit = 10) {
  return request({
    url: '/posts/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取推荐帖子
 */
export function getRecommendPosts(limit = 10) {
  return request({
    url: '/posts/recommend',
    method: 'get',
    params: { limit }
  })
}

/**
 * 置顶帖子
 */
export function topPost(id, isTop) {
  return request({
    url: `/posts/${id}/top`,
    method: 'post',
    params: { isTop }
  })
}

/**
 * 设为精华
 */
export function essencePost(id, isEssence) {
  return request({
    url: `/posts/${id}/essence`,
    method: 'post',
    params: { isEssence }
  })
}
