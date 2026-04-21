import request from '@/utils/request'

export function listSupplier(query) {
  return request({
    url: '/basic/supplier/list',
    method: 'get',
    params: query
  })
}

export function getSupplier(supplierId) {
  return request({
    url: '/basic/supplier/' + supplierId,
    method: 'get'
  })
}

export function addSupplier(data) {
  return request({
    url: '/basic/supplier',
    method: 'post',
    data: data
  })
}

export function updateSupplier(data) {
  return request({
    url: '/basic/supplier',
    method: 'put',
    data: data
  })
}

export function changeSupplierStatus(supplierId, status) {
  return request({
    url: '/basic/supplier/changeStatus',
    method: 'put',
    data: { supplierId, status }
  })
}
