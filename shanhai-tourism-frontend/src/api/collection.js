import request from '@/utils/request'

/**
 * 添加收藏
 */
export function addCollection(data) {
  return request({
    url: '/collections',
    method: 'post',
    data
  })
}

/**
 * 取消收藏
 */
export function removeCollection(targetType, targetId) {
  return request({
    url: '/collections',
    method: 'delete',
    params: { targetType, targetId }
  })
}

/**
 * 检查是否已收藏
 */
export function checkCollected(targetType, targetId) {
  return request({
    url: '/collections/check',
    method: 'get',
    params: { targetType, targetId }
  })
}

/**
 * 获取用户收藏列表（分页）
 */
export function getCollections(params) {
  return request({
    url: '/collections',
    method: 'get',
    params
  })
}

/**
 * 获取用户收藏列表（不分页）
 */
export function getCollectionList(targetType) {
  return request({
    url: '/collections/list',
    method: 'get',
    params: { targetType }
  })
}

/**
 * 获取收藏夹列表
 */
export function getFolders() {
  return request({
    url: '/collections/folders',
    method: 'get'
  })
}
