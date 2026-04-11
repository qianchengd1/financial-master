import request from './request'

// 优惠券列表
export function getCouponList(params) {
  return request({
    url: '/api/coupon/list',
    method: 'get',
    params: {
      current: params.pageNo,
      size: params.pageSize,
      name: params.name,
      type: params.type,
      status: params.status
    }
  })
}

// 添加优惠券
export function addCoupon(data) {
  return request({
    url: '/api/coupon',
    method: 'post',
    data
  })
}

// 修改优惠券
export function updateCoupon(data) {
  return request({
    url: '/api/coupon',
    method: 'put',
    data
  })
}

// 删除优惠券
export function deleteCoupon(id) {
  return request({
    url: `/api/coupon/${id}`,
    method: 'delete'
  })
}

// 启用/停用
export function updateCouponStatus(id, data) {
  return request({
    url: `/api/coupon/${id}/status`,
    method: 'put',
    data
  })
}
