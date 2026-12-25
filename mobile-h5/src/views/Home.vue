<template>
  <div class="page">
    <div class="hero">
      <div class="hero-deco"></div>
      <div class="hero-deco d2"></div>
      <div class="hi">{{ greeting }}，{{ user?.nickName || '员工' }}</div>
      <div class="company-line">{{ companyName }}</div>
    </div>

    <!-- 今日打卡卡片 -->
    <div class="punch-card">
      <div class="punch-left">
        <div class="punch-title">今日打卡</div>
        <div class="punch-time">{{ clockIn || '--:--' }}<span class="unit">上班</span></div>
        <div class="punch-time">{{ clockOut || '--:--' }}<span class="unit">下班</span></div>
        <div class="punch-rule muted" v-if="rule">班次 {{ (rule.workStart || '').slice(0, 5) }} - {{ (rule.workEnd || '').slice(0, 5) }}</div>
      </div>
      <button class="punch-btn" :class="{ done: !!clockOut }" :disabled="punching" @click="onPunch">
        <van-icon :name="clockOut ? 'passed' : 'underway-o'" class="pb-icon" />
        <span class="pb-text">{{ punching ? '打卡中' : (clockOut ? '已打卡' : (todayRecord && todayRecord.clockIn ? '打下班卡' : '打上班卡')) }}</span>
      </button>
    </div>

    <div class="state-line" v-if="todayRecord">
      <van-tag :color="stColor" round>{{ stText }}</van-tag>
      <span class="muted" v-if="todayRecord.clockInLocation">位置 {{ todayRecord.clockInLocation }}</span>
    </div>

    <!-- 快捷入口 -->
    <div class="entries">
      <div class="entry" @click="$router.push('/leave')">
        <div class="e-icon" style="--c: #2f6bff; --bg: #e9f0ff"><van-icon name="edit" /></div>
        <span>请假</span>
      </div>
      <div class="entry" @click="$router.push('/salary')">
        <div class="e-icon" style="--c: #1fc07d; --bg: #e6f8f0"><van-icon name="balance-o" /></div>
        <span>工资条</span>
      </div>
      <div class="entry" @click="$router.push('/docs')">
        <div class="e-icon" style="--c: #ff9d4d; --bg: #fff1e6">
          <van-icon name="volume-o" />
          <i class="e-dot" v-if="unreadDocCount">{{ unreadDocCount > 99 ? '99+' : unreadDocCount }}</i>
        </div>
        <span>通知</span>
      </div>
      <div class="entry" @click="$router.push('/feedback')">
        <div class="e-icon" style="--c: #7c5cff; --bg: #f0ecff"><van-icon name="chat-o" /></div>
        <span>反馈</span>
      </div>
    </div>

    <!-- 待办 -->
    <div class="approve-strip" v-if="canApprove" @click="$router.push('/leave?tab=approval')">
      <van-icon name="manager-o" class="as-icon" />
      <span class="as-text">{{ pendingLeaveCount || 0 }} 条请假申请待审批</span>
      <van-icon name="arrow" class="as-arrow" />
    </div>

    <!-- 最新通知 -->
    <div class="oa-card notice-card">
      <div class="sec-head">
        <span class="sec-title">最新通知</span>
        <span class="more" @click="$router.push('/docs')">全部 ›</span>
      </div>
      <div v-for="doc in latestDocs" :key="doc.documentId" class="notice-item" @click="$router.push('/docs/' + doc.documentId)">
        <span class="n-dot"></span>
        <span class="n-title">{{ doc.title }}</span>
        <span class="muted n-time">{{ doc.publishTime ? doc.publishTime.slice(5, 10) : '' }}</span>
      </div>
      <div v-if="!latestDocs || latestDocs.length === 0" class="muted" style="text-align: center; padding: 14px 0 4px">暂无通知</div>
    </div>

    <TabBar />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { showToast } from 'vant'
import request from '@/utils/request'
import { getUser } from '@/utils/auth'
import { attendanceStatus } from '@/utils/dict'
import TabBar from '@/components/TabBar.vue'

const user = ref(getUser())
const companyName = ref('')
const todayRecord = ref(null)
const rule = ref(null)
const canApprove = ref(false)
const pendingLeaveCount = ref(0)
const unreadDocCount = ref(0)
const latestDocs = ref([])
const punching = ref(false)

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 9) return '早上好'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const clockIn = computed(() => (todayRecord.value && todayRecord.value.clockIn ? todayRecord.value.clockIn.slice(11, 16) : ''))
const clockOut = computed(() => (todayRecord.value && todayRecord.value.clockOut ? todayRecord.value.clockOut.slice(11, 16) : ''))
const stText = computed(() => {
  const s = todayRecord.value && todayRecord.value.status
  return attendanceStatus[s] ? attendanceStatus[s].text : '未打卡'
})
const stColor = computed(() => {
  const s = todayRecord.value && todayRecord.value.status
  return attendanceStatus[s] ? attendanceStatus[s].color : '#8a90a0'
})

function loadHome() {
  request({ url: '/mobile/home', method: 'get' }).then(res => {
    const d = res.data
    companyName.value = d.companyName || ''
    todayRecord.value = d.todayRecord
    rule.value = d.rule
    canApprove.value = !!d.canApprove
    pendingLeaveCount.value = d.pendingLeaveCount
    unreadDocCount.value = d.unreadDocCount
    latestDocs.value = d.latestDocs || []
  })
}

function onPunch() {
  punching.value = true
  getLocation().then(location => {
    return request({ url: '/mobile/punch', method: 'post', data: { location } })
  }).then(res => {
    todayRecord.value = res.data
    showToast('打卡成功')
  }).catch(() => {}).finally(() => {
    punching.value = false
  })
}

// HTTPS 环境下尝试获取定位，失败不阻塞打卡
function getLocation() {
  return new Promise(resolve => {
    if (!navigator.geolocation) {
      resolve('')
      return
    }
    navigator.geolocation.getCurrentPosition(
      pos => resolve(pos.coords.latitude.toFixed(6) + ',' + pos.coords.longitude.toFixed(6)),
      () => resolve(''),
      { timeout: 3000 }
    )
  })
}

onMounted(loadHome)
</script>

<style scoped>
.hero {
  position: relative;
  overflow: hidden;
  background: var(--oa-grad);
  padding: 28px 20px 58px;
  border-radius: 0 0 28px 28px;
  color: #fff;
}
.hero-deco {
  position: absolute;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  top: -80px;
  right: -50px;
}
.hero-deco.d2 {
  width: 120px;
  height: 120px;
  top: 30px;
  right: 120px;
  opacity: 0.6;
}
.hi {
  font-size: 21px;
  font-weight: 700;
  position: relative;
}
.company-line {
  color: rgba(255, 255, 255, 0.88);
  font-size: 13px;
  margin-top: 6px;
  position: relative;
}
.punch-card {
  margin: -38px 16px 0;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 12px 28px rgba(47, 107, 255, 0.14);
  padding: 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
}
.punch-title {
  font-weight: 700;
  font-size: 15px;
  margin-bottom: 10px;
}
.punch-time {
  font-size: 20px;
  font-weight: 700;
  color: #262d3d;
  line-height: 1.5;
}
.punch-time .unit {
  font-size: 11px;
  font-weight: normal;
  color: var(--oa-gray);
  background: #f2f4f9;
  border-radius: 4px;
  padding: 1px 6px;
  margin-left: 8px;
}
.punch-rule {
  margin-top: 8px;
}
.punch-btn {
  width: 98px;
  height: 98px;
  border-radius: 50%;
  border: none;
  background: var(--oa-grad);
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  font-family: inherit;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  box-shadow: 0 10px 24px rgba(47, 107, 255, 0.35);
  cursor: pointer;
}
.punch-btn:active {
  transform: scale(0.95);
}
.punch-btn.done {
  background: #eef1f7;
  color: var(--oa-gray);
  box-shadow: none;
}
.punch-btn:disabled {
  opacity: 0.75;
}
.pb-icon {
  font-size: 22px;
}
.pb-text {
  letter-spacing: 1px;
}
.state-line {
  display: flex;
  gap: 8px;
  align-items: center;
  padding: 10px 24px 0;
}
.entries {
  display: flex;
  margin: 14px 16px 0;
  background: #fff;
  border-radius: var(--oa-radius);
  box-shadow: var(--oa-shadow);
  padding: 16px 0 14px;
}
.entry {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  font-size: 12px;
  color: #454c5c;
  cursor: pointer;
}
.e-icon {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: var(--bg);
  color: var(--c);
  font-size: 21px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}
.e-dot {
  position: absolute;
  top: -7px;
  right: -11px;
  background: var(--oa-red);
  color: #fff;
  font-size: 10px;
  line-height: 1;
  padding: 3px 5px;
  border-radius: 9px;
  font-style: normal;
}
.approve-strip {
  margin: 12px 16px 0;
  background: linear-gradient(90deg, #fff7ec, #fffdf9);
  border: 1px solid #ffe3c2;
  color: #b26a2b;
  border-radius: 12px;
  padding: 12px 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.as-text {
  flex: 1;
  font-size: 13px;
  font-weight: 600;
}
.as-arrow {
  font-size: 13px;
}
.notice-card {
  margin-top: 16px;
}
.sec-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.sec-title {
  font-weight: 700;
  font-size: 15px;
  color: #262d3d;
}
.more {
  color: var(--oa-gray);
  font-size: 12px;
  cursor: pointer;
}
.notice-item {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 11px 0;
  border-bottom: 1px solid #f4f5f9;
  cursor: pointer;
}
.notice-item:last-child {
  border-bottom: none;
}
.n-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--oa-brand);
  flex: none;
}
.n-title {
  flex: 1;
  font-size: 14px;
  color: #333c4f;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
