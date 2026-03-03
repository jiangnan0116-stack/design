import request from './request'

export function getCourses(params) {
  return request.get('/courses', { params })
}

export function addCourse(data) {
  return request.post('/courses', data)
}

export function deleteCourse(id) {
  return request.delete(`/courses/${id}`)
}

export function updateCourse(id, data) {
  return request.put(`/courses/${id}`, data)
}

export function getCoursesByPage(params) {
  return request.get('/courses/page', { params })
}
