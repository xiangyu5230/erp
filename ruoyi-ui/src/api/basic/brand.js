import request from '@/utils/request'

export function listBrand(query) {
  return request({
    url: '/basic/brand/list',
    method: 'get',
    params: query
  })
}

export function getBrand(brandId) {
  return request({
    url: '/basic/brand/' + brandId,
    method: 'get'
  })
}

export function addBrand(data) {
  return request({
    url: '/basic/brand',
    method: 'post',
    data: data
  })
}

export function updateBrand(data) {
  return request({
    url: '/basic/brand',
    method: 'put',
    data: data
  })
}

export function changeBrandStatus(brandId, status) {
  return request({
    url: '/basic/brand/changeStatus',
    method: 'put',
    data: { brandId, status }
  })
}
