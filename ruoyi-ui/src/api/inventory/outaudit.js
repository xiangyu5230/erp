import request from '@/utils/request'

// 列表
export function listOutboundAudit(query) {
  return request({
    url: '/basic/outbound/list',
    method: 'get',
    params: query
  })
}

// 登录用户的数据范围（viewAll 标识 + 仓库ID）
export function getOutboundAuditScope() {
  return request({
    url: '/basic/outbound/scope',
    method: 'get'
  })
}

// 详情（含明细与操作记录）
export function getOutboundAudit(outboundId) {
  return request({
    url: '/basic/outbound/' + outboundId,
    method: 'get'
  })
}

// 审核（approved=true 通过；approved=false 拒绝，reason 必填）
export function auditOutboundAudit(data) {
  return request({
    url: '/basic/outbound/audit',
    method: 'put',
    data
  })
}
