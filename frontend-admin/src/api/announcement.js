import request from './request'

export function getAnnouncements(params) {
  return request.get('/announcements', { params })
}

export function getAnnouncementById(id) {
  return request.get(`/announcements/${id}`)
}

export function createAnnouncement(data) {
  return request.post('/announcements', data)
}

export function updateAnnouncement(id, data) {
  return request.put(`/announcements/${id}`, data)
}

export function deleteAnnouncement(id) {
  return request.delete(`/announcements/${id}`)
}

export function publishAnnouncement(id, publish) {
  return request.put(`/announcements/${id}/publish`, null, { params: { publish } })
}

export function toggleTop(id) {
  return request.put(`/announcements/${id}/top`)
}
