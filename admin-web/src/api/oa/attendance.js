import request from '@/utils/request'

// 查询打卡记录列表
export function listAttendance(query) {
  return request({
    url: '/oa/attendance/list',
    method: 'get',
    params: query
  })
}

// 查询打卡记录详细
export function getAttendance(recordId) {
  return request({
    url: '/oa/attendance/' + recordId,
    method: 'get'
  })
}

// 修改打卡记录（补卡/改卡）
export function updateAttendance(data) {
  return request({
    url: '/oa/attendance',
    method: 'put',
    data: data
  })
}

// 删除打卡记录
export function delAttendance(recordIds) {
  return request({
    url: '/oa/attendance/' + recordIds,
    method: 'delete'
  })
}

// 查询启用中的考勤规则
export function getRule() {
  return request({
    url: '/oa/attendance/rule',
    method: 'get'
  })
}

// 修改考勤规则
export function updateRule(data) {
  return request({
    url: '/oa/attendance/rule',
    method: 'put',
    data: data
  })
}
