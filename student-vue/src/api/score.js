import request from './request'

export function getScores(params) {
  return request.get('/scores', { params })
}

export function addScore(data) {
  return request.post('/scores', data)
}

export function deleteScore(id) {
  return request.delete(`/scores/${id}`)
}

export function updateScore(id, data) {
  return request.put(`/scores/${id}`, data)
}

export function getScoresByPage(params) {
  return request.get('/scores/page', { params })
}
