// 与后端字典同步的轻量映射（oa_business.sql）
export const leaveTypes = {
  '1': '事假', '2': '病假', '3': '年假', '4': '调休',
  '5': '婚假', '6': '产假', '7': '丧假', '8': '其他'
}

export const leaveStatus = {
  '0': { text: '待审批', color: '#ff976a' },
  '1': { text: '已通过', color: '#07c160' },
  '2': { text: '已驳回', color: '#ee0a24' },
  '3': { text: '已撤回', color: '#969799' }
}

export const attendanceStatus = {
  '0': { text: '正常', color: '#07c160' },
  '1': { text: '迟到', color: '#ee0a24' },
  '2': { text: '早退', color: '#ff976a' },
  '3': { text: '缺卡', color: '#969799' },
  '4': { text: '补卡', color: '#1989fa' }
}

export const feedbackCategory = {
  '1': '考勤申诉', '2': '薪酬疑问', '3': '工作条件', '4': '其他'
}

export const feedbackStatus = {
  '0': { text: '待处理', color: '#ff976a' },
  '1': { text: '已回复', color: '#07c160' },
  '2': { text: '已关闭', color: '#969799' }
}

export const docTypes = {
  '1': '通知', '2': '制度', '3': '文件'
}

export function formatMonth(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  return `${y}-${m}`
}

export function formatDay(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}
