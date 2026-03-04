import request from './request'

export function getCardList(params) {
  return request({
    url: '/card/list',
    method: 'get',
    params
  })
}

export function addCard(data) {
  return request({
    url: '/card',
    method: 'post',
    data
  })
}

export function updateCard(data) {
  return request({
    url: '/card',
    method: 'put',
    data
  })
}

export function deleteCard(id) {
  return request({
    url: `/card/${id}`,
    method: 'delete'
  })
}
