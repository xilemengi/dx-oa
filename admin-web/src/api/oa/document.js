import request from '@/utils/request'

// 查询文件通知列表
export function listDocument(query) {
  return request({
    url: '/oa/document/list',
    method: 'get',
    params: query
  })
}

// 查询文件通知详细
export function getDocument(documentId) {
  return request({
    url: '/oa/document/' + documentId,
    method: 'get'
  })
}

// 新增文件通知（status=0草稿 1发布）
export function addDocument(data) {
  return request({
    url: '/oa/document',
    method: 'post',
    data: data
  })
}

// 修改文件通知
export function updateDocument(data) {
  return request({
    url: '/oa/document',
    method: 'put',
    data: data
  })
}

// 发布
export function publishDocument(documentIds) {
  return request({
    url: '/oa/document/publish',
    method: 'post',
    data: documentIds
  })
}

// 撤回
export function withdrawDocument(documentIds) {
  return request({
    url: '/oa/document/withdraw',
    method: 'post',
    data: documentIds
  })
}

// 删除文件通知
export function delDocument(documentIds) {
  return request({
    url: '/oa/document/' + documentIds,
    method: 'delete'
  })
}

// 已读人员列表
export function listReadUsers(query) {
  return request({
    url: '/oa/document/readUsers',
    method: 'get',
    params: query
  })
}
