import request from './request'

export function getDashboardData() {
  return request.get('/statistics/dashboard')
}

export function getRepairTrend() {
  return request.get('/statistics/repair-trend')
}

export function getSatisfactionStats() {
  return request.get('/statistics/satisfaction')
}

export function getAssetUsageStats() {
  return request.get('/statistics/asset-usage')
}

export function getDormOccupancy() {
  return request.get('/statistics/dorm-occupancy')
}
