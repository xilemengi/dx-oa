<template>
  <div class="page">
    <van-nav-bar title="考勤打卡" />

    <div class="punch-panel">
      <div class="now-time">{{ nowTime }}</div>
      <div class="now-date">{{ nowDate }} · {{ weekday }}</div>
      <van-button
        round
        type="primary"
        size="large"
        class="punch-btn"
        :loading="punching"
        loading-text="打卡中"
        @click="onPunch"
      >{{ todayRecord && !todayRecord.clockOut ? '打 下 班 卡' : '打 上 班 卡' }}</van-button>
      <div class="rule-line muted" v-if="rule">
        班次 {{ (rule.workStart || '').slice(0, 5) }} - {{ (rule.workEnd || '').slice(0, 5) }}
        （超过上班时间 {{ rule.lateGraceMinutes }} 分钟记为迟到）
      </div>
      <div class="punch-result" v-if="todayRecord">
        <span>上班 {{ todayRecord.clockIn ? todayRecord.clockIn.slice(11, 16) : '--:--' }}</span>
        <span style="margin-left: 16px">下班 {{ todayRecord.clockOut ? todayRecord.clockOut.slice(11, 16) : '--:--' }}</span>
        <van-tag :color="st.color" style="margin-left: 12px">{{ st.text }}</van-tag>
      </div>
    </div>

    <!-- 月度统计 -->
    <div class="stats-row">
      <div class="stat-item"><span class="num ok">{{ stats['0'] || 0 }}</span><span class="lbl">正常</span></div>
      <div class="stat-item"><span class="num bad">{{ stats['1'] || 0 }}</span><span class="lbl">迟到</span></div>
      <div class="stat-item"><span class="num warn">{{ stats['2'] || 0 }}</span><span class="lbl">早退</span></div>
      <div class="stat-item"><span class="num gray">{{ stats['3'] || 0 }}</span><span class="lbl">缺卡</span></div>
    </div>

    <!-- 月历 -->
    <div class="calendar-card">
      <div class="cal-head">
        <van-icon name="arrow-left" @click="changeMonth(-1)" />
        <span class="cal-title">{{ ym }}</span>
        <van-icon name="arrow" @click="changeMonth(1)" />
      </div>
      <div class="cal-grid cal-week">
        <span v-for="w in ['日', '一', '二', '三', '四', '五', '六']" :key="w">{{ w }}</span>
      </div>
      <div class="cal-grid">
        <div v-for="(cell, i) in cells" :key="i" class="cal-cell">
          <template v-if="cell.day">
            <div class="cal-day" :class="[cell.cls, { today: cell.isToday }]">{{ cell.day }}</div>
            <div class="cal-dot" :style="{ background: cell.dot }" v-if="cell.dot"></div>
          </template>
        </div>
      </div>
    </div>

    <TabBar />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { showToast } from 'vant'
import request from '@/utils/request'
import { attendanceStatus, formatMonth, formatDay } from '@/utils/dict'
import TabBar from '@/components/TabBar.vue'

const now = ref(new Date())
const todayRecord = ref(null)
const rule = ref(null)
const punching = ref(false)
const records = ref({})
const stats = ref({})
const ym = ref(formatMonth(new Date()))
let timer = null

const nowTime = computed(() => now.value.toTimeString().slice(0, 8))
const nowDate = computed(() => formatDay(now.value))
const weekday = computed(() => '周' + '日一二三四五六'[now.value.getDay()])
const st = computed(() => attendanceStatus[todayRecord.value && todayRecord.value.status] || { text: '未打卡', color: '#969799' })

/** 月历单元格 */
const cells = computed(() => {
  const [y, m] = ym.value.split('-').map(Number)
  const first = new Date(y, m - 1, 1)
  const days = new Date(y, m, 0).getDate()
  const list = []
  for (let i = 0; i < first.getDay(); i++) list.push({ day: null })
  for (let d = 1; d <= days; d++) {
    const ds = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    const rec = records.value[ds]
    const status = rec ? rec.status : null
    const cfg = status != null ? attendanceStatus[status] : null
    list.push({
      day: d,
      isToday: ds === formatDay(new Date()),
      cls: cfg ? 's-' + status : '',
      dot: status != null ? cfg.color : (isWeekend(ds) ? '#dcdee0' : null)
    })
  }
  return list
})

function isWeekend(ds) {
  const d = new Date(ds + 'T00:00:00').getDay()
  return d === 0 || d === 6
}

function loadMonth() {
  request({ url: '/mobile/attendance/month', method: 'get', params: { ym: ym.value } }).then(res => {
    const d = res.data
    rule.value = d.rule
    stats.value = d.stats || {}
    records.value = {}
    ;(d.records || []).forEach(r => {
      records.value[(r.workDate || '').slice(0, 10)] = r
    })
    loadToday()
  })
}

function loadToday() {
  request({ url: '/mobile/attendance/month', method: 'get', params: { ym: formatMonth(new Date()) } }).then(res => {
    const today = formatDay(new Date())
    const hit = (res.data.records || []).find(r => (r.workDate || '').slice(0, 10) === today)
    todayRecord.value = hit || null
  })
}

function changeMonth(delta) {
  const [y, m] = ym.value.split('-').map(Number)
  const d = new Date(y, m - 1 + delta, 1)
  ym.value = formatMonth(d)
  loadMonth()
}

function onPunch() {
  punching.value = true
  getLocation().then(location => {
    return request({ url: '/mobile/punch', method: 'post', data: { location } })
  }).then(res => {
    todayRecord.value = res.data
    showToast('打卡成功')
    loadMonth()
  }).catch(() => {}).finally(() => {
    punching.value = false
  })
}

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

onMounted(() => {
  loadMonth()
  timer = setInterval(() => { now.value = new Date() }, 1000)
})

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.punch-panel {
  background: linear-gradient(180deg, #1f6fff, #3a8bff);
  border-radius: 0 0 20px 20px;
  padding: 24px 24px 20px;
  text-align: center;
  color: #fff;
}
.now-time {
  font-size: 40px;
  font-weight: bold;
  letter-spacing: 2px;
}
.now-date {
  opacity: 0.85;
  margin: 4px 0 20px;
}
.punch-btn {
  width: 70%;
  height: 48px;
  font-size: 17px;
  letter-spacing: 2px;
  border: none;
  color: #1f6fff;
  font-weight: bold;
}
.rule-line {
  margin-top: 12px;
  color: rgba(255, 255, 255, 0.85);
}
.punch-result {
  margin-top: 10px;
  font-size: 14px;
}
.stats-row {
  display: flex;
  margin: 12px 16px;
  background: #fff;
  border-radius: 12px;
  padding: 14px 0;
}
.stat-item {
  flex: 1;
  text-align: center;
}
.stat-item .num {
  font-size: 20px;
  font-weight: bold;
  display: block;
}
.stat-item .lbl {
  font-size: 12px;
  color: #999;
}
.ok { color: #07c160; }
.bad { color: #ee0a24; }
.warn { color: #ff976a; }
.gray { color: #969799; }
.calendar-card {
  margin: 12px 16px;
  background: #fff;
  border-radius: 12px;
  padding: 14px;
}
.cal-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 12px;
  font-weight: bold;
}
.cal-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  margin-top: 10px;
}
.cal-week {
  color: #999;
  font-size: 12px;
}
.cal-cell {
  padding: 4px 0;
}
.cal-day {
  width: 32px;
  height: 32px;
  line-height: 32px;
  border-radius: 50%;
  margin: 0 auto;
  font-size: 14px;
}
.cal-day.today {
  border: 1px solid #1f6fff;
}
.cal-day.s-0 { background: #e8f9ef; color: #07c160; font-weight: bold; }
.cal-day.s-1 { background: #ffECEC; color: #ee0a24; font-weight: bold; }
.cal-day.s-2 { background: #fff3e8; color: #ff976a; font-weight: bold; }
.cal-day.s-3 { background: #f2f3f5; color: #969799; }
.cal-day.s-4 { background: #e8f1ff; color: #1989fa; font-weight: bold; }
.cal-dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  margin: 2px auto 0;
}
</style>
