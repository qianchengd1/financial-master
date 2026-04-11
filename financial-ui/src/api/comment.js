import request from './request'

// 评价列表
export function getCommentList(params) {
  return request({
    url: '/api/comment/list',
    method: 'get',
    params: {
      current: params.pageNo,
      size: params.pageSize,
      userName: params.userName,
      rating: params.rating,
      status: params.status
    }
  })
}

// 审核评价
export function auditComment(id, data) {
  return request({
    url: `/api/comment/${id}/audit`,
    method: 'put',
    data
  })
}

// 通过评价
export function approveComment(id) {
  return request({
    url: `/api/comment/${id}/audit`,
    method: 'put',
    data: { status: 1 }
  })
}

// 拒绝评价
export function rejectComment(id) {
  return request({
    url: `/api/comment/${id}/audit`,
    method: 'put',
    data: { status: 2 }
  })
}

// 回复评价
export function replyComment(id, data) {
  return request({
    url: `/api/comment/${id}/reply`,
    method: 'put',
    data
  })
}

// 删除评价
export function deleteComment(id) {
  return request({
    url: `/api/comment/${id}`,
    method: 'delete'
  })
}
