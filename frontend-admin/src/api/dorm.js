import request from './request'

export function getBuildings() {
  return request.get('/dorms/buildings')
}

export function getRooms(params) {
  return request.get('/dorms/rooms', { params })
}

export function getRoomById(id) {
  return request.get(`/dorms/rooms/${id}`)
}

export function getAvailableRooms() {
  return request.get('/dorms/rooms/available')
}

export function createRoom(data) {
  return request.post('/dorms/rooms', data)
}

export function updateRoom(id, data) {
  return request.put(`/dorms/rooms/${id}`, data)
}

export function getApplications(params) {
  return request.get('/dorms/applications', { params })
}

export function getApplicationById(id) {
  return request.get(`/dorms/applications/${id}`)
}

export function createApplication(data) {
  return request.post('/dorms/applications', data)
}

export function approveApplication(id, approved, remark) {
  return request.put(`/dorms/applications/${id}/approve`, null, { params: { approved, remark } })
}

export function getMyDormInfo() {
  return request.get('/dorms/my-info')
}

export function getOccupancyStats() {
  return request.get('/dorms/statistics/occupancy')
}
