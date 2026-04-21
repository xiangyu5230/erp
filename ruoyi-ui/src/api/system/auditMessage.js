import request from '@/utils/request'

// 顶部消息（最多10条 + 未读数 + 总数 + hasMore）
export function listAuditMessageTop() {
  return request({
    url: '/system/auditMessage/top',
    method: 'get'
  })
}

// 全部消息
export function listAuditMessageAll() {
  return request({
    url: '/system/auditMessage/all',
    method: 'get'
  })
}

// 标记已读（多条用逗号分隔）
export function markAuditMessageRead(ids) {
  return request({
    url: '/system/auditMessage/markRead',
    method: 'post',
    params: { ids }
  })
}

// 全部已读
export function markAuditMessageAllRead() {
  return request({
    url: '/system/auditMessage/markAllRead',
    method: 'post'
  })
}
