import request from './request'

// 预约配置列表
export function getScheduleList(params) {
  return request({
    url: '/api/schedule/list',
    method: 'get',
    params: {
      current: params.pageNo,
      size: params.pageSize,
      startDate: params.startDate,
      endDate: params.endDate,
      status: params.status
    }
  })
}

// 添加预约配置
export function addSchedule(data) {
  return request({
    url: '/api/schedule',
    method: 'post',
    data
  })
}

// 修改预约配置
export function updateSchedule(data) {
  return request({
    url: '/api/schedule',
    method: 'put',
    data
  })
}

// 设置不可预约
export function disableSchedule(data) {
  return request({
    url: '/api/schedule/disable',
    method: 'put',
    data
  })
}

// 删除预约配置
export function deleteSchedule(id) {
  return request({
    url: `/api/schedule/${id}`,
    method: 'delete'
  })
}
