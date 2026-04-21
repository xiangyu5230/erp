import request from '@/utils/request'

export function listProduct(query) {
  return request({
    url: '/basic/product/list',
    method: 'get',
    params: query
  })
}

export function getProduct(productId) {
  return request({
    url: '/basic/product/' + productId,
    method: 'get'
  })
}

export function addProduct(data) {
  return request({
    url: '/basic/product',
    method: 'post',
    data: data
  })
}

export function updateProduct(data) {
  return request({
    url: '/basic/product',
    method: 'put',
    data: data
  })
}

export function changeProductStatus(productId, status) {
  return request({
    url: '/basic/product/changeStatus',
    method: 'put',
    data: { productId, status }
  })
}
