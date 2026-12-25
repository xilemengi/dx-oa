<template>
  <div class="page">
    <div class="home-head">
      <div class="hi">{{ greeting }}，{{ user?.nickName || '员工' }}</div>
      <div class="company-line">{{ companyName }}</div>
    </div>

    <!-- 今日打卡卡片 -->
    <div class="punch-card">
      <div class="punch-left">
        <div class="punch-title">今日打卡</div>
        <div class="punch-time">{{ clockIn || '--:--' }} <span class="muted-light">上班</span></div>
        <div class="punch-time">{{ clockOut || '--:--' }} <span class="muted-light">下班</span></div>
        <div class="punch-rule muted" v-if="rule">班次 {{ (rule.workStart || '').slice(0, 5) }} - {{ (rule.workEnd || '').slice(0, 5) }}</div>
      </div>
      <van-button round type="primary" class="punch-btn" :loading="punching" loading-text="打卡中" @click="onPunch">
        {{ todayRecord && !todayRecord.clockOut ? '打下班卡' : '打上班卡' }}
      </van-button>
    </div>
    <div v-if="todayRecord" class="punch-state muted" style="padding: 4px 20px">
      今日状态：{{ statusText }}<span v-if="todayRecord.clockInLocation"> · 位置 {{ todayRecord.clockInLocation }}</span>
    </div>

    <!-- 快捷入口 -->
    <van-cell-group inset class="mt12">
      <van-grid :border="false" :column-num="4">
        <van-grid-item icon="edit" text="请假" to="/leave" />
        <van-grid-item icon="balance-o" text="工资条" to="/salary" />
        <van-grid-item icon="volume-o" text="通知" to="/docs" :badge="unreadDocCount || ''" />
        <van-grid-item icon="chat-o" text="反馈" to="/feedback" />
      </van-grid>
    </van-cell-group>

    <!-- 待办 -->
    <van-cell-group inset class="mt12" v-if="canApprove">
      <van-cell title="待我审批的请假" :value="(pendingLeaveCount || 0) + ' 件'" is-link to="/leave?tab=approval" />
    </van-cell-group>

    <!-- 最新通知 -->
    <van-cell-group inset class="mt12" title="最新通知">
      <van-cell
        v-for="doc in latestDocs"
        :key="doc.documentId"
        :title="doc.title"
        :label="doc.publishTime ? doc.publishTime.slice(0, 10) : ''"
        is-link
        :to="'/docs/' + doc.documentId"
      />
      <van-cell v-if="!latestDocs || latestDocs.length === 0" title="暂无通知" />
    </van-cell-group>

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
const statusText = computed(() => {
  const s = todayRecord.value && todayRecord.value.status
  return attendanceStatus[s] ? attendanceStatus[s].text : '—'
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
.home-head {
  padding: 18px 20px 8px;
}
.hi {
  font-size: 20px;
  font-weight: bold;
}
.company-line {
  color: #666;
  font-size: 13px;
  margin-top: 4px;
}
.punch-card {
  margin: 12px 16px;
  background: #fff;
  border-radius: 12px;
  padding: 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.punch-title {
  font-weight: bold;
  margin-bottom: 8px;
}
.punch-time {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}
.punch-time .muted-light {
  font-size: 12px;
  font-weight: normal;
  color: #999;
  margin-left: 4px;
}
.punch-rule {
  margin-top: 6px;
}
.punch-btn {
  width: 96px;
  height: 96px;
  font-size: 15px;
}
.punch-state {
  margin-top: -6px;
}
.mt12 {
  margin-top: 12px;
}
</style>
