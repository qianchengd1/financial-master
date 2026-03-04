import request from './request'

export function getBillinList(params) {
  return request({
    url: '/billin/list',
    method: 'get',
    params
  })
}

export function addBillin(data) {
  return request({
    url: '/billin',
    method: 'post',
    data
  })
}

export function updateBillin(data) {
  return request({
    url: '/billin',
    method: 'put',
    data
  })
}

export function deleteBillin(id) {
  return request({
    url: `/billin/${id}`,
    method: 'delete'
  })
}
