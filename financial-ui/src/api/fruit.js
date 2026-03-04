import request from './request'

// 水果列表
export function getFruitList(params) {
  return request({
    url: '/api/fruit/list',
    method: 'get',
    params: {
      current: params.pageNo,
      size: params.pageSize,
      name: params.name,
      status: params.status
    }
  })
}

// 添加水果
export function addFruit(data) {
  return request({
    url: '/api/fruit',
    method: 'post',
    data
  })
}

// 修改水果
export function updateFruit(data) {
  return request({
    url: '/api/fruit',
    method: 'put',
    data
  })
}

// 删除水果
export function deleteFruit(id) {
  return request({
    url: `/api/fruit/${id}`,
    method: 'delete'
  })
}

// 更新库存
export function updateStock(data) {
  return request({
    url: '/api/fruit/stock',
    method: 'put',
    data
  })
}

// 调整价格
export function updatePrice(data) {
  return request({
    url: '/api/fruit/price',
    method: 'put',
    data
  })
}
