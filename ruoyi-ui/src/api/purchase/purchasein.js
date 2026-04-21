import request from '@/utils/request'

// 列表
export function listPurchaseIn(query) {
  return request({
    url: '/basic/purchasein/list',
    method: 'get',
    params: query
  })
}

// 详情（含明细与操作记录）
export function getPurchaseIn(inId) {
  return request({
    url: '/basic/purchasein/' + inId,
    method: 'get'
  })
}

// 新增
export function addPurchaseIn(data) {
  return request({
    url: '/basic/purchasein',
    method: 'post',
    data
  })
}

// 修改
export function updatePurchaseIn(data) {
  return request({
    url: '/basic/purchasein',
    method: 'put',
    data
  })
}

// 删除
export function delPurchaseIn(inId) {
  return request({
    url: '/basic/purchasein/' + inId,
    method: 'delete'
  })
}

// 提交
export function submitPurchaseIn(inId) {
  return request({
    url: '/basic/purchasein/submit/' + inId,
    method: 'put'
  })
}

// 审核（approved=true 通过；approved=false 拒绝，reason 必填）
export function auditPurchaseIn(data) {
  return request({
    url: '/basic/purchasein/audit',
    method: 'put',
    data
  })
}
