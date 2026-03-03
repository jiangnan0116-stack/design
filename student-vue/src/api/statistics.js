import request from './request'

// 获取整体统计信息
export function getOverallStatistics() {
  return request.get('/statistics/overall')
}

// 获取性别统计
export function getGenderStatistics() {
  return request.get('/statistics/gender')
}

// 获取专业统计
export function getMajorDistribution() {
  return request.get('/statistics/major-distribution')
}

// 获取班级统计
export function getClassDistribution() {
  return request.get('/statistics/class-distribution')
}