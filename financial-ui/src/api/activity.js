import request from './request'

// 活动列表
export function getActivityList(params) {
  return request({
    url: '/api/activity/list',
    method: 'get',
    params: {
      current: params.pageNo,
      size: params.pageSize,
      title: params.title,
      status: params.status
    }
  })
}

// 添加活动
export function addActivity(data) {
  return request({
    url: '/api/activity',
    method: 'post',
    data
  })
}

// 修改活动
export function updateActivity(data) {
  return request({
    url: '/api/activity',
    method: 'put',
    data
  })
}

// 删除活动
export function deleteActivity(id) {
  return request({
    url: `/api/activity/${id}`,
    method: 'delete'
  })
}

// 上架/下架
export function updateActivityStatus(id, data) {
  return request({
    url: `/api/activity/${id}/status`,
    method: 'put',
    data
  })
}
