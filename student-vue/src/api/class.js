import request from './request'

export function getClasses(params) {
  return request.get('/classes', {
    params
  })
}

export function addClass(data) {
  return request.post('/classes', data)
}

export function deleteClass(id) {
  return request.delete(`/classes/${id}`)
}

export function updateClass(id, data) {
  return request.put(`/classes/${id}`, data)
}

// 分页获取班级列表
export function getClassesByPage(params) {
  return request.get('/classes/page', {
    params
  })
}

// 获取班级统计信息
export function getClassStatistics() {
  return request.get('/classes/statistics')
}