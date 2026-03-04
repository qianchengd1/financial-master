import request from './request'

// Goal
export function getGoalList(params) {
  return request({
    url: '/goal/list',
    method: 'get',
    params
  })
}

export function addGoal(data) {
  return request({
    url: '/goal',
    method: 'post',
    data
  })
}

export function updateGoal(data) {
  return request({
    url: '/goal',
    method: 'put',
    data
  })
}

export function deleteGoal(id) {
  return request({
    url: `/goal/${id}`,
    method: 'delete'
  })
}

// Note
export function getNoteList(params) {
  return request({
    url: '/note/list',
    method: 'get',
    params
  })
}

export function addNote(data) {
  return request({
    url: '/note',
    method: 'post',
    data
  })
}

export function updateNote(data) {
  return request({
    url: '/note',
    method: 'put',
    data
  })
}

export function deleteNote(id) {
  return request({
    url: `/note/${id}`,
    method: 'delete'
  })
}
