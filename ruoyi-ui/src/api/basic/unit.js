import request from '@/utils/request'

export function listUnit(query) {
  return request({
    url: '/basic/unit/list',
    method: 'get',
    params: query
  })
}

export function getUnit(unitId) {
  return request({
    url: '/basic/unit/' + unitId,
    method: 'get'
  })
}

export function addUnit(data) {
  return request({
    url: '/basic/unit',
    method: 'post',
    data: data
  })
}

export function updateUnit(data) {
  return request({
    url: '/basic/unit',
    method: 'put',
    data: data
  })
}

export function changeUnitStatus(unitId, status) {
  return request({
    url: '/basic/unit/changeStatus',
    method: 'put',
    data: { unitId, status }
  })
}
