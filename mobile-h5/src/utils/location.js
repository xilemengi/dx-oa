// ============================================================
// 打卡定位（三层降级链，HTTP 可用）
// 定位加载基于高德官方现成库 @amap/amap-jsapi-loader
// 参考：https://github.com/iGaoWei/Amap-location 的定位思路
//
// 1) 高德定位（推荐）：填入 AMAP_KEY 后启用，HTTP 下可用，
//    useNative=false 走高德自身 IP/WiFi 定位（不依赖浏览器接口），
//    经逆地理编码输出街道级地址，免费额度每日 30 万次
// 2) 浏览器原生定位：仅 HTTPS 或 localhost 可用
// 3) 前两者失败 → 前端传空，后端自动按 IP 归属地兜底
// ------------------------------------------------------------
// 高德 Key 申请（免费，约5分钟）：
//   1. 打开 https://lbs.amap.com 注册/登录（支付宝可登）
//   2. 控制台 → 应用管理 → 创建新应用（名称随意，如“考勤定位”）
//   3. 应用里“添加 Key”，服务平台选“Web端(JS API)”
//   4. 把生成的 Key 填到 AMAP_KEY；2021-12 后申请的 Key 还会
//      生成一个“安全密钥 jscode”，填到 AMAP_SECURITY_CODE
//   5. 重新构建 H5（npm run build）即可
// ============================================================
import AMapLoader from '@amap/amap-jsapi-loader'

const AMAP_KEY = 'caf0a6f49f9142126af53752ec693e8f'
const AMAP_SECURITY_CODE = '9f41dce948c600507fdc12a2e9fad899'
const AMAP_PLUGINS = ['AMap.Geolocation', 'AMap.Geocoder']

let amapLoading = null

/** 高德官方 loader 加载 SDK（只加载一次） */
function loadAmap() {
  if (window.AMap) return Promise.resolve()
  if (amapLoading) return amapLoading
  window._AMapSecurityConfig = { securityJsCode: AMAP_SECURITY_CODE }
  amapLoading = AMapLoader.load({
    key: AMAP_KEY,
    version: '2.0',
    plugins: AMAP_PLUGINS
  })
  return amapLoading
}

/** 高德定位 → 逆地理编码出文字地址 */
function amapLocate() {
  return new Promise(resolve => {
    try {
      // useNative=false：不走浏览器 Geolocation（HTTP 下被禁用），
      // 使用高德自身 IP/WiFi 定位能力 —— 参考 Amap-location 项目实践
      const geo = new window.AMap.Geolocation({
        useNative: false,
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
      // SDK 内部超时不回调的保险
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
