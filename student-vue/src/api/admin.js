import request from './request'

export function getAdmins(params) {
  return request.get('/accounts', { params })
}

export function addAdmin(data) {
  return request.post('/accounts', data)
}

export function deleteAdmin(id) {
  return request.delete(`/accounts/${id}`)
}

export function updateAdmin(id, data) {
  return request.put(`/accounts/${id}`, data)
}

export function getAdminsByPage(params) {
  return request.get('/accounts/page', { params })
}
