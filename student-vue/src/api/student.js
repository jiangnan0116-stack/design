import request from './request'

export function getStudents(params) {
    return request.get('/students', {
      params
    })
  }

export function addStudent(data) {
  return request.post('/students', data)
}

export function deleteStudent(id) {
    return request.delete(`/students/${id}`)
  }

export function updateStudent(id, data) {
  return request.put(`/students/${id}`, data)
}

// 分页获取学生列表
export function getStudentsByPage(params) {
  return request.get('/students/page', {
    params
  })
}