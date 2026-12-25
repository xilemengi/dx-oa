import request from '@/utils/request'

// 查询员工列表
export function listEmployee(query) {
  return request({
    url: '/oa/employee/list',
    method: 'get',
    params: query
  })
}

// 查询员工详细
export function getEmployee(userId) {
  return request({
    url: '/oa/employee/' + userId,
    method: 'get'
  })
}

// 新增员工
export function addEmployee(data) {
  return request({
    url: '/oa/employee',
    method: 'post',
    data: data
  })
}

// 修改员工
export function updateEmployee(data) {
  return request({
    url: '/oa/employee',
    method: 'put',
    data: data
  })
}

// 删除员工
export function delEmployee(userIds) {
  return request({
    url: '/oa/employee/' + userIds,
    method: 'delete'
  })
}
