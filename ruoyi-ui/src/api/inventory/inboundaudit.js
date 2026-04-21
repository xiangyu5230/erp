import request from '@/utils/request'

// 列表
export function listInboundAudit(query) {
  return request({
    url: '/basic/inboundaudit/list',
    method: 'get',
    params: query
  })
}

// 登录用户的数据范围（viewAll 标识 + 仓库ID）
export function getInboundAuditScope() {
  return request({
    url: '/basic/inboundaudit/scope',
    method: 'get'
  })
}

// 详情（含明细与操作记录）
export function getInboundAudit(bizType, docId) {
  return request({
    url: '/basic/inboundaudit/' + bizType + '/' + docId,
    method: 'get'
  })
}

// 审核（approved=true 通过；approved=false 拒绝，reason 必填）
export function auditInboundAudit(data) {
  return request({
    url: '/basic/inboundaudit/audit',
    method: 'put',
    data
  })
}
