import request from './request'

export function getBilloutList(params) {
  return request({
    url: '/billout/list',
    method: 'get',
    params
  })
}

export function addBillout(data) {
  return request({
    url: '/billout',
    method: 'post',
    data
  })
}

export function updateBillout(data) {
  return request({
    url: '/billout',
    method: 'put',
    data
  })
}

export function deleteBillout(id) {
  return request({
    url: `/billout/${id}`,
    method: 'delete'
  })
}
