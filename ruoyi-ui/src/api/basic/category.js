import request from '@/utils/request'

export function listCategory(query) {
  return request({
    url: '/basic/category/list',
    method: 'get',
    params: query
  })
}

export function getCategory(categoryId) {
  return request({
    url: '/basic/category/' + categoryId,
    method: 'get'
  })
}

export function addCategory(data) {
  return request({
    url: '/basic/category',
    method: 'post',
    data: data
  })
}

export function updateCategory(data) {
  return request({
    url: '/basic/category',
    method: 'put',
    data: data
  })
}

export function changeCategoryStatus(categoryId, status) {
  return request({
    url: '/basic/category/changeStatus',
    method: 'put',
    data: { categoryId, status }
  })
}
