import request from '@/utils/request'

/**
 * 添加浏览历史
 */
export function addBrowseHistory(targetType, targetId) {
  return request({
    url: '/history',
    method: 'post',
    params: { targetType, targetId }
  })
}

/**
 * 获取浏览历史（分页）
 */
export function getBrowseHistory(params) {
  return request({
    url: '/history',
    method: 'get',
    params
  })
}

/**
 * 获取浏览历史（不分页）
 */
export function getBrowseHistoryList(targetType) {
  return request({
    url: '/history/list',
    method: 'get',
    params: { targetType }
  })
}

/**
 * 清除浏览历史
 */
export function clearHistory(targetType) {
  return request({
    url: '/history/clear',
    method: 'delete',
    params: { targetType }
  })
}

/**
 * 删除单条浏览历史
 */
export function deleteHistory(id) {
  return request({
    url: `/history/${id}`,
    method: 'delete'
  })
}
