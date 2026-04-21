import request from '@/utils/request'

// 列表
export function listSaleReturn(query) {
  return request({
    url: '/basic/salereturn/list',
    method: 'get',
    params: query
  })
}

// 详情（含明细与操作记录，明细含 returnableQty）
export function getSaleReturn(returnId) {
  return request({
    url: '/basic/salereturn/' + returnId,
    method: 'get'
  })
}

// 根据销售出库单号反查关联数据（新增/修改弹窗使用）
export function findOutboundForReturn(outNo, excludeReturnId) {
  return request({
    url: '/basic/salereturn/outbound',
    method: 'get',
    params: { outNo, excludeReturnId }
  })
}

// 新增
export function addSaleReturn(data) {
  return request({
    url: '/basic/salereturn',
    method: 'post',
    data
  })
}

// 修改
export function updateSaleReturn(data) {
  return request({
    url: '/basic/salereturn',
    method: 'put',
    data
  })
}

// 删除
export function delSaleReturn(returnId) {
  return request({
    url: '/basic/salereturn/' + returnId,
    method: 'delete'
  })
}

// 提交
export function submitSaleReturn(returnId) {
  return request({
    url: '/basic/salereturn/submit/' + returnId,
    method: 'put'
  })
}

// 审核（approved=true 通过；approved=false 拒绝，reason 必填）
export function auditSaleReturn(data) {
  return request({
    url: '/basic/salereturn/audit',
    method: 'put',
    data
  })
}
