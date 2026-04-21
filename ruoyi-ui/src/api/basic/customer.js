import request from '@/utils/request'

export function listCustomer(query) {
  return request({
    url: '/basic/customer/list',
    method: 'get',
    params: query
  })
}

export function getCustomer(customerId) {
  return request({
    url: '/basic/customer/' + customerId,
    method: 'get'
  })
}

export function addCustomer(data) {
  return request({
    url: '/basic/customer',
    method: 'post',
    data: data
  })
}

export function updateCustomer(data) {
  return request({
    url: '/basic/customer',
    method: 'put',
    data: data
  })
}

export function changeCustomerStatus(customerId, status) {
  return request({
    url: '/basic/customer/changeStatus',
    method: 'put',
    data: { customerId, status }
  })
}
