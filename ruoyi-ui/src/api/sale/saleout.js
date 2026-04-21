import request from '@/utils/request'

// 列表
export function listSaleOut(query) {
  return request({
    url: '/basic/saleout/list',
    method: 'get',
    params: query
  })
}

// 详情（含明细与操作记录）
export function getSaleOut(outId) {
  return request({
    url: '/basic/saleout/' + outId,
    method: 'get'
  })
}

// 新增
export function addSaleOut(data) {
  return request({
    url: '/basic/saleout',
    method: 'post',
    data
  })
}

// 修改
export function updateSaleOut(data) {
  return request({
    url: '/basic/saleout',
    method: 'put',
    data
  })
}

// 删除
export function delSaleOut(outId) {
  return request({
    url: '/basic/saleout/' + outId,
    method: 'delete'
  })
}

// 提交
export function submitSaleOut(outId) {
  return request({
    url: '/basic/saleout/submit/' + outId,
    method: 'put'
  })
}

// 审核（approved=true 通过；approved=false 拒绝，reason 必填）
export function auditSaleOut(data) {
  return request({
    url: '/basic/saleout/audit',
    method: 'put',
    data
  })
}

// 商品选择弹窗：给定仓库下可用库存 > 0 的启用商品
export function listStockProducts(query) {
  return request({
    url: '/basic/saleout/stock/products',
    method: 'get',
    params: query
  })
}
