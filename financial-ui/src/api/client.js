import request from './request'

// 获取首页数据
export function getHomeData() {
  return request({
    url: '/client/home',
    method: 'get'
  })
}

// 获取水果列表（分页）
export function getClientFruitList(params) {
  return request({
    url: '/client/fruit/list',
    method: 'get',
    params
  })
}

// 获取活动列表（分页）
export function getClientActivityList(params) {
  return request({
    url: '/client/activity/list',
    method: 'get',
    params
  })
}

// 获取可预约日期
export function getAvailableSchedule() {
  return request({
    url: '/client/schedule/available',
    method: 'get'
  })
}

// 提交预约订单
export function submitOrder(data) {
  return request({
    url: '/client/order/submit',
    method: 'post',
    data
  })
}

// 获取我的订单
export function getMyOrders(params) {
  return request({
    url: '/client/order/my',
    method: 'get',
    params
  })
}

// 提交评价
export function submitComment(data) {
  return request({
    url: '/client/comment/submit',
    method: 'post',
    data
  })
}

// 支付订单
export function payOrder(data) {
  return request({
    url: '/client/order/pay',
    method: 'post',
    data
  })
}

// 获取可用优惠券
export function getAvailableCoupons(orderAmount) {
  return request({
    url: '/client/coupon/available',
    method: 'get',
    params: { orderAmount }
  })
}
