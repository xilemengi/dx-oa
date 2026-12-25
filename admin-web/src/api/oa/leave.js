import request from '@/utils/request'

// 查询请假申请列表
export function listLeave(query) {
  return request({
    url: '/oa/leave/list',
    method: 'get',
    params: query
  })
}

// 查询请假申请详细
export function getLeave(leaveId) {
  return request({
    url: '/oa/leave/' + leaveId,
    method: 'get'
  })
}

// 审批（通过/驳回）
export function approveLeave(data) {
  return request({
    url: '/oa/leave/approve',
    method: 'put',
    data: data
  })
}

// 删除请假申请
export function delLeave(leaveIds) {
  return request({
    url: '/oa/leave/' + leaveIds,
    method: 'delete'
  })
}
