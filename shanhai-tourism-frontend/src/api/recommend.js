import request from '@/utils/request'

/**
 * 获取个性化推荐
 */
export function getPersonalizedRecommendations(limit = 10) {
  return request({
    url: '/recommend/personalized',
    method: 'get',
    params: { limit }
  })
}

/**
 * 基于浏览历史推荐
 */
export function getHistoryBasedRecommendations(limit = 10) {
  return request({
    url: '/recommend/history-based',
    method: 'get',
    params: { limit }
  })
}

/**
 * 基于收藏推荐
 */
export function getCollectionBasedRecommendations(limit = 10) {
  return request({
    url: '/recommend/collection-based',
    method: 'get',
    params: { limit }
  })
}

/**
 * 热门推荐
 */
export function getHotRecommendations(limit = 10) {
  return request({
    url: '/recommend/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 协同过滤推荐
 */
export function getCollaborativeRecommendations(limit = 10) {
  return request({
    url: '/recommend/collaborative',
    method: 'get',
    params: { limit }
  })
}

/**
 * 相似景点推荐
 */
export function getSimilarAttractions(attractionId, limit = 6) {
  return request({
    url: `/recommend/similar/${attractionId}`,
    method: 'get',
    params: { limit }
  })
}
