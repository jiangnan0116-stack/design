import request from './request'

export function getMajors(params) {
  return request.get('/majors', {
    params
  })
}

export function addMajor(data) {
  return request.post('/majors', data)
}

export function deleteMajor(id) {
  return request.delete(`/majors/${id}`)
}

export function updateMajor(id, data) {
  return request.put(`/majors/${id}`, data)
}

// 分页获取专业列表
export function getMajorsByPage(params) {
  return request.get('/majors/page', {
    params
  })
}

// 获取专业统计信息
export function getMajorStatistics() {
  return request.get('/majors/statistics')
}