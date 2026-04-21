import request from '@/utils/request'

// 列表
export function listIncomeSettlement(query) {
  return request({
    url: '/basic/income/list',
    method: 'get',
    params: query
  })
}

// 详情
export function getIncomeSettlement(settlementId) {
  return request({
    url: '/basic/income/' + settlementId,
    method: 'get'
  })
}
