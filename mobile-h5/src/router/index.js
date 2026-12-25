import { createRouter, createWebHashHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
  { path: '/', name: 'home', component: () => import('@/views/Home.vue'), meta: { title: '首页' } },
  { path: '/attendance', name: 'attendance', component: () => import('@/views/Attendance.vue'), meta: { title: '考勤打卡' } },
  { path: '/leave', name: 'leave', component: () => import('@/views/Leave.vue'), meta: { title: '请假' } },
  { path: '/leave/apply', name: 'leaveApply', component: () => import('@/views/LeaveApply.vue'), meta: { title: '请假申请' } },
  { path: '/salary', name: 'salary', component: () => import('@/views/Salary.vue'), meta: { title: '工资条' } },
  { path: '/salary/:id', name: 'salaryDetail', component: () => import('@/views/SalaryDetail.vue'), meta: { title: '工资明细' } },
  { path: '/docs', name: 'docs', component: () => import('@/views/Docs.vue'), meta: { title: '通知公告' } },
  { path: '/docs/:id', name: 'docDetail', component: () => import('@/views/DocDetail.vue'), meta: { title: '通知详情' } },
  { path: '/feedback', name: 'feedback', component: () => import('@/views/Feedback.vue'), meta: { title: '意见反馈' } },
  { path: '/feedback/add', name: 'feedbackAdd', component: () => import('@/views/FeedbackAdd.vue'), meta: { title: '提交反馈' } },
  { path: '/mine', name: 'mine', component: () => import('@/views/Mine.vue'), meta: { title: '我的' } }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '员工服务平台'
  if (to.path !== '/login' && !getToken()) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
