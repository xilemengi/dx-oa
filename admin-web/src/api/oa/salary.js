import request from '@/utils/request'

// 查询薪酬明细列表
export function listSalary(query) {
  return request({
    url: '/oa/salary/list',
    method: 'get',
    params: query
  })
}

// 查询薪酬明细详细
export function getSalary(salaryId) {
  return request({
    url: '/oa/salary/' + salaryId,
    method: 'get'
  })
}

// 新增薪酬明细
export function addSalary(data) {
  return request({
    url: '/oa/salary',
    method: 'post',
    data: data
  })
}

// 修改薪酬明细
export function updateSalary(data) {
  return request({
    url: '/oa/salary',
    method: 'put',
    data: data
  })
}

// 删除薪酬明细
export function delSalary(salaryIds) {
  return request({
    url: '/oa/salary/' + salaryIds,
    method: 'delete'
  })
}

// 按选中记录发布
export function publishSalary(salaryIds) {
  return request({
    url: '/oa/salary/publish?salaryIds=' + salaryIds.join(','),
    method: 'post'
  })
}

// 按月份发布
export function publishSalaryMonth(salaryMonth) {
  return request({
    url: '/oa/salary/publish',
    method: 'post',
    params: { salaryMonth }
  })
}

// 撤回发布
export function unpublishSalary(salaryIds) {
  return request({
    url: '/oa/salary/unpublish?salaryIds=' + salaryIds.join(','),
    method: 'post'
  })
}
