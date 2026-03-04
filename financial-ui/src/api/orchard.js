import request from './request'

// 获取果园信息
export function getOrchard() {
  return request({
    url: '/api/orchard',
    method: 'get'
  })
}

// 更新果园信息
export function updateOrchard(data) {
  return request({
    url: '/api/orchard',
    method: 'put',
    data
  })
}
