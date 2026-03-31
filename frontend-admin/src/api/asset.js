import request from './request'

export function getAssets(params) {
  return request.get('/assets', { params })
}

export function getAssetById(id) {
  return request.get(`/assets/${id}`)
}

export function createAsset(data) {
  return request.post('/assets', data)
}

export function updateAsset(id, data) {
  return request.put(`/assets/${id}`, data)
}

export function deleteAsset(id) {
  return request.delete(`/assets/${id}`)
}

export function getCategories() {
  return request.get('/assets/categories')
}

export function getBorrows(params) {
  return request.get('/assets/borrows', { params })
}

export function getBorrowById(id) {
  return request.get(`/assets/borrows/${id}`)
}

export function createBorrow(data) {
  return request.post('/assets/borrows', data)
}

export function returnAsset(id) {
  return request.put(`/assets/borrows/${id}/return`)
}

export function getMaintenances(params) {
  return request.get('/assets/maintenances', { params })
}

export function createMaintenance(data) {
  return request.post('/assets/maintenances', data)
}

export function completeMaintenance(id) {
  return request.put(`/assets/maintenances/${id}/complete`)
}

export function getStatusDistribution() {
  return request.get('/assets/statistics/status')
}

export function getCategoryDistribution() {
  return request.get('/assets/statistics/category')
}
