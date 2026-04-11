import request from './request'

// 订单列表
export function getOrderList(params) {
  return request({
    url: '/api/order/list',
    method: 'get',
    params: {
      current: params.pageNo,
      size: params.pageSize,
      orderNo: params.orderNo,
      contactName: params.contactName,
      status: params.status,
      pickingDate: params.pickingDate
    }
  })
}

// 订单详情
export function getOrderDetail(id) {
  return request({
    url: `/api/order/${id}`,
    method: 'get'
  })
}

// 确认订单
export function confirmOrder(id) {
  return request({
    url: `/api/order/${id}/confirm`,
    method: 'put'
  })
}

// 完成订单
export function completeOrder(id) {
  return request({
    url: `/api/order/${id}/complete`,
    method: 'put'
  })
}

// 审核退款
export function refundOrder(id, data) {
  return request({
    url: `/api/order/${id}/refund`,
    method: 'put',
    data
  })
}

// 取消订单
export function cancelOrder(id, data) {
  return request({
    url: `/api/order/${id}/cancel`,
    method: 'put',
    data
  })
}
