import request from '@/utils/request'

/**
 * 获取景点列表（分页）
 * @param {Object} params - 查询参数
 */
export function getAttractionList(params) {
  return request({
    url: '/attractions',
    method: 'get',
    params
  })
}

/**
 * 获取景点详情
 * @param {Number} id - 景点ID
 */
export function getAttractionDetail(id) {
  return request({
    url: `/attractions/${id}`,
    method: 'get'
  })
}

/**
 * 新增景点
 * @param {Object} data - 景点信息
 */
export function createAttraction(data) {
  return request({
    url: '/attractions',
    method: 'post',
    data
  })
}

/**
 * 更新景点
 * @param {Number} id - 景点ID
 * @param {Object} data - 景点信息
 */
export function updateAttraction(id, data) {
  return request({
    url: `/attractions/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除景点
 * @param {Number} id - 景点ID
 */
export function deleteAttraction(id) {
  return request({
    url: `/attractions/${id}`,
    method: 'delete'
  })
}

/**
 * 审核景点
 * @param {Object} data - 审核信息
 */
export function auditAttraction(data) {
  return request({
    url: '/attractions/audit',
    method: 'post',
    data
  })
}

/**
 * 获取热门景点
 * @param {Number} limit - 数量
 */
export function getHotAttractions(limit = 10) {
  return request({
    url: '/attractions/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取推荐景点
 * @param {Number} limit - 数量
 */
export function getRecommendAttractions(limit = 10) {
  return request({
    url: '/attractions/recommend',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取景点分类列表
 */
export function getCategories() {
  return request({
    url: '/categories',
    method: 'get'
  })
}

/**
 * 获取景点等级列表
 */
export function getLevels() {
  return request({
    url: '/categories/levels',
    method: 'get'
  })
}

/**
 * 获取热门标签
 */
export function getTags() {
  return request({
    url: '/categories/tags',
    method: 'get'
  })
}

/**
 * 获取省份列表
 */
export function getProvinces() {
  return request({
    url: '/categories/provinces',
    method: 'get'
  })
}

/**
 * 获取所有字典数据
 */
export function getAllDictionaries() {
  return request({
    url: '/categories/all',
    method: 'get'
  })
}
