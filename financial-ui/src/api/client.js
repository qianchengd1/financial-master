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

// 获取水果详情
export function getClientFruitDetail(id) {
  return request({
    url: `/client/fruit/${id}`,
    method: 'get'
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

// 取消订单
export function cancelOrder(data) {
  return request({
    url: '/client/order/cancel',
    method: 'post',
    data
  })
}

// 获取我的优惠券列表
export function getMyCoupons(userId) {
  return request({
    url: '/client/coupon/my',
    method: 'get',
    params: { userId }
  })
}

// 获取可领取的优惠券列表
export function getClaimableCoupons(userId) {
  return request({
    url: '/client/coupon/claimable',
    method: 'get',
    params: { userId }
  })
}

// 领取优惠券
export function claimCoupon(data) {
  return request({
    url: '/client/coupon/claim',
    method: 'post',
    data
  })
}
