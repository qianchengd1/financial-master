import request from './request'

// 获取统计数据
export function getDashboardStats() {
  return request({
    url: '/api/dashboard/stats',
    method: 'get'
  })
}

// 获取本周订单趋势
export function getWeeklyTrend() {
  return request({
    url: '/api/dashboard/weekly-trend',
    method: 'get'
  })
}

// 获取水果销量排行
export function getFruitRanking() {
  return request({
    url: '/api/dashboard/fruit-ranking',
    method: 'get'
  })
}

// 获取最新订单
export function getRecentOrders() {
  return request({
    url: '/api/dashboard/recent-orders',
    method: 'get'
  })
}

// 获取最新评论
export function getRecentComments() {
  return request({
    url: '/api/dashboard/recent-comments',
    method: 'get'
  })
}

// 营收统计
export function getRevenue(params) {
  return request({
    url: '/api/report/revenue',
    method: 'get',
    params
  })
}

// 订单统计
export function getOrderStats(params) {
  return request({
    url: '/api/report/order',
    method: 'get',
    params
  })
}
