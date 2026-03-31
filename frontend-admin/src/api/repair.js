import request from './request'

export function getRepairOrders(params) {
  return request.get('/repairs', { params })
}

export function getRepairOrderById(id) {
  return request.get(`/repairs/${id}`)
}

export function createRepairOrder(data) {
  return request.post('/repairs', data)
}

export function assignRepairOrder(id, handlerId) {
  return request.put(`/repairs/${id}/assign`, null, { params: { handlerId } })
}

export function completeRepairOrder(id) {
  return request.put(`/repairs/${id}/complete`)
}

export function cancelRepairOrder(id) {
  return request.put(`/repairs/${id}/cancel`)
}

export function submitFeedback(id, data) {
  return request.post(`/repairs/${id}/feedback`, data)
}

export function getRepairTypes() {
  return request.get('/repairs/types')
}

export function getRepairTrend() {
  return request.get('/repairs/statistics/trend')
}

export function getTypeDistribution() {
  return request.get('/repairs/statistics/type-distribution')
}

export function getRatingDistribution() {
  return request.get('/repairs/statistics/rating')
}
