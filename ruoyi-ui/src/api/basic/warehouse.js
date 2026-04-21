import request from '@/utils/request'

export function listWarehouse(query) {
  return request({
    url: '/basic/warehouse/list',
    method: 'get',
    params: query
  })
}

export function getWarehouse(warehouseId) {
  return request({
    url: '/basic/warehouse/' + warehouseId,
    method: 'get'
  })
}

export function listKeeperOptions(excludeWarehouseId) {
  return request({
    url: '/basic/warehouse/keeperOptions',
    method: 'get',
    params: excludeWarehouseId ? { excludeWarehouseId } : {}
  })
}

export function addWarehouse(data) {
  return request({
    url: '/basic/warehouse',
    method: 'post',
    data: data
  })
}

export function updateWarehouse(data) {
  return request({
    url: '/basic/warehouse',
    method: 'put',
    data: data
  })
}

export function changeWarehouseStatus(warehouseId, status) {
  return request({
    url: '/basic/warehouse/changeStatus',
    method: 'put',
    data: { warehouseId, status }
  })
}
