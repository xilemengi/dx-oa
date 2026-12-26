// ============================================================
// 打卡定位（三层降级链，全部 HTTP 可用）
// 1) 高德 JS 定位（推荐）：本文件填入 AMAP_KEY 后启用，
//    HTTP 下可用 WiFi/IP 混合定位，精度可达街道级，免费
// 2) 浏览器原生定位：仅 HTTPS 或 localhost 可用
// 3) 前两者都失败 → 前端传空，后端自动用 IP 归属地兜底
// ------------------------------------------------------------
// 高德 Key 申请（免费，约5分钟）：
//   1. 打开 https://lbs.amap.com 注册/登录（支付宝可登）
//   2. 控制台 → 应用管理 → 创建新应用（名称随意，如“考勤定位”）
//   3. 应用里“添加 Key”，服务平台选“Web端(JS API)”
//   4. 把生成的 Key 填到 AMAP_KEY；2021-12 后申请的 Key 还会
//      生成一个“安全密钥 jscode”，填到 AMAP_SECURITY_CODE
//   5. 重新构建 H5（npm run build）即可
// ============================================================
const AMAP_KEY = ''
const AMAP_SECURITY_CODE = ''

let amapLoading = null

/** 动态加载高德 JS SDK（只加载一次） */
function loadAmap() {
  if (window.AMap) return Promise.resolve()
  if (amapLoading) return amapLoading
  window._AMapSecurityConfig = { securityJsCode: AMAP_SECURITY_CODE }
  amapLoading = new Promise((resolve, reject) => {
    const s = document.createElement('script')
    s.src = 'https://webapi.amap.com/maps?v=2.0&key=' + AMAP_KEY + '&plugin=AMap.Geolocation,AMap.Geocoder'
    s.onload = () => resolve()
    s.onerror = () => reject(new Error('amap load failed'))
    document.head.appendChild(s)
  })
  return amapLoading
}

/** 高德定位 → 逆地理编码出文字地址 */
function amapLocate() {
  return new Promise(resolve => {
    try {
      const geo = new window.AMap.Geolocation({
        useNative: false,        // 不依赖浏览器定位（HTTP 关键）
        enableHighAccuracy: true,
        timeout: 6000
      })
      geo.getCurrentPosition((status, result) => {
        if (status !== 'complete' || !result.position) {
          resolve('')
          return
        }
        const lnglat = [result.position.lng, result.position.lat]
        const geocoder = new window.AMap.Geocoder()
        geocoder.getAddress(lnglat, (st, res) => {
          if (st === 'complete' && res.regeocode && res.regeocode.formattedAddress) {
            resolve(res.regeocode.formattedAddress)
          } else {
            resolve(lnglat[0].toFixed(5) + ',' + lnglat[1].toFixed(5))
          }
        })
      })
      // 高德 SDK 内部超时不回调的保险
      setTimeout(() => resolve(''), 8000)
    } catch (e) {
      resolve('')
    }
  })
}

/** 浏览器原生定位（HTTPS/localhost 下可用） */
function nativeLocate() {
  return new Promise(resolve => {
    if (!navigator.geolocation) {
      resolve('')
      return
    }
    navigator.geolocation.getCurrentPosition(
      pos => {
        const p = pos.coords
        resolve(p.latitude.toFixed(6) + ',' + p.longitude.toFixed(6))
      },
      () => resolve(''),
      { timeout: 3000 }
    )
  })
}

/**
 * 打卡定位入口：高德 → 原生 → 空（后端IP归属地兜底）
 * @returns {Promise<string>} 位置文本，可能为空串
 */
export function getLocation() {
  return new Promise(resolve => {
    const done = v => resolve(v || '')
    if (AMAP_KEY) {
      loadAmap()
        .then(amapLocate)
        .then(v => { if (v) done(v); else return nativeLocate().then(done) })
        .catch(() => nativeLocate().then(done))
    } else {
      nativeLocate().then(done)
    }
  })
}
