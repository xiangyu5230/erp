import request from '@/utils/request'

// 列表
export function listStockTransfer(query) {
  return request({
    url: '/basic/stocktransfer/list',
    method: 'get',
    params: query
  })
}

// 详情（含明细与操作记录，明细含 availableQty）
export function getStockTransfer(transferId) {
  return request({
    url: '/basic/stocktransfer/' + transferId,
    method: 'get'
  })
}

// 按调出仓库列出可用库存 > 0 的商品
export function listStockProducts(params) {
  return request({
    url: '/basic/stocktransfer/stockProducts',
    method: 'get',
    params
  })
}

// 新增
export function addStockTransfer(data) {
  return request({
    url: '/basic/stocktransfer',
    method: 'post',
    data
  })
}

// 修改
export function updateStockTransfer(data) {
  return request({
    url: '/basic/stocktransfer',
    method: 'put',
    data
  })
}

// 删除
export function delStockTransfer(transferId) {
  return request({
    url: '/basic/stocktransfer/' + transferId,
    method: 'delete'
  })
}

// 提交
export function submitStockTransfer(transferId) {
  return request({
    url: '/basic/stocktransfer/submit/' + transferId,
    method: 'put'
  })
}

// 审核（approved=true 通过；approved=false 拒绝，reason 必填）
export function auditStockTransfer(data) {
  return request({
    url: '/basic/stocktransfer/audit',
    method: 'put',
    data
  })
}
