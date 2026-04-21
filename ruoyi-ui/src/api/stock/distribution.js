import request from '@/utils/request'

export function listStockDistribution(query) {
  return request({
    url: '/stock/distribution/list',
    method: 'get',
    params: query
  })
}

export function listStockWarehouse(productId) {
  return request({
    url: '/stock/distribution/warehouse/' + productId,
    method: 'get'
  })
}

export function getStockFilterOptions() {
  return request({
    url: '/stock/distribution/filterOptions',
    method: 'get'
  })
}
