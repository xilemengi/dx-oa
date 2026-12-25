import request from '@/utils/request'

// 查询反馈列表
export function listFeedback(query) {
  return request({
    url: '/oa/feedback/list',
    method: 'get',
    params: query
  })
}

// 查询反馈详细
export function getFeedback(feedbackId) {
  return request({
    url: '/oa/feedback/' + feedbackId,
    method: 'get'
  })
}

// 回复反馈
export function replyFeedback(data) {
  return request({
    url: '/oa/feedback/reply',
    method: 'put',
    data: data
  })
}

// 关闭反馈
export function closeFeedback(feedbackId) {
  return request({
    url: '/oa/feedback/close/' + feedbackId,
    method: 'put'
  })
}

// 删除反馈
export function delFeedback(feedbackIds) {
  return request({
    url: '/oa/feedback/' + feedbackIds,
    method: 'delete'
  })
}
