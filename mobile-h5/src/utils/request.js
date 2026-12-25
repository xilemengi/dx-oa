import axios from 'axios'
import { showToast, Dialog } from 'vant'
import { getToken, removeToken } from './auth'
import router from '@/router'

// 生产环境走 nginx 同域代理 /prod-api；开发环境走 vite 代理 /dev-api
export const baseURL = import.meta.env.PROD ? '/prod-api' : '/dev-api'

const request = axios.create({
  baseURL,
  timeout: 20000
})

request.interceptors.request.use(config => {
  const token = getToken()
  if (token) {
    config.headers['Authorization'] = 'Bearer ' + token
  }
  return config
})

request.interceptors.response.use(
  res => {
    const code = res.data.code || 200
    if (code === 401) {
      Dialog.confirm({
        title: '提示',
        message: '登录状态已过期，请重新登录'
      }).then(() => {
        removeToken()
        router.push('/login')
      }).catch(() => {})
      return Promise.reject(new Error('无效的会话'))
    }
    if (code !== 200) {
      showToast(res.data.msg || '系统异常')
      return Promise.reject(new Error(res.data.msg))
    }
    return res.data
  },
  error => {
    let msg = '网络异常，请稍后重试'
    if (error.response && error.response.data && error.response.data.msg) {
      msg = error.response.data.msg
    }
    showToast(msg)
    return Promise.reject(error)
  }
)

export default request
