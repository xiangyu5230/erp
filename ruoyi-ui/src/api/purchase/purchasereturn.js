import request from '@/utils/request'

// 列表
export function listPurchaseReturn(query) {
  return request({
    url: '/basic/purchasereturn/list',
    method: 'get',
    params: query
  })
}

// 详情（含明细与操作记录，明细含 availableQty/returnableQty）
export function getPurchaseReturn(returnId) {
  return request({
    url: '/basic/purchasereturn/' + returnId,
    method: 'get'
  })
}

// 根据采购入库单号反查关联数据（新增/修改弹窗使用）
export function findInboundForReturn(inNo, excludeReturnId) {
  return request({
    url: '/basic/purchasereturn/inbound',
    method: 'get',
    params: { inNo, excludeReturnId }
  })
}

// 新增
export function addPurchaseReturn(data) {
  return request({
    url: '/basic/purchasereturn',
    method: 'post',
    data
  })
}

// 修改
export function updatePurchaseReturn(data) {
  return request({
    url: '/basic/purchasereturn',
    method: 'put',
    data
  })
}

// 删除
export function delPurchaseReturn(returnId) {
  return request({
    url: '/basic/purchasereturn/' + returnId,
    method: 'delete'
  })
}

// 提交
export function submitPurchaseReturn(returnId) {
  return request({
    url: '/basic/purchasereturn/submit/' + returnId,
    method: 'put'
  })
}

// 审核（approved=true 通过；approved=false 拒绝，reason 必填）
export function auditPurchaseReturn(data) {
  return request({
    url: '/basic/purchasereturn/audit',
    method: 'put',
    data
  })
}
