import request from '@/utils/request'

// 列表
export function listPaymentSettle(query) {
  return request({
    url: '/basic/paymentsettle/list',
    method: 'get',
    params: query
  })
}

// 详情
export function getPaymentSettle(settleId) {
  return request({
    url: '/basic/paymentsettle/' + settleId,
    method: 'get'
  })
}
