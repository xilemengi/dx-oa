<template>
  <div class="page">
    <div class="panel">
      <div class="panel-deco"></div>
      <div class="now-time">{{ nowTime }}</div>
      <div class="now-date">{{ nowDate }} · {{ weekday }}</div>

      <button class="punch-circle" :disabled="punching" @click="onPunch">
        <span class="pc-main">{{ punching ? '打卡中' : (todayRecord && !todayRecord.clockOut ? '打下班卡' : '打上班卡') }}</span>
        <span class="pc-sub">{{ !todayRecord || !todayRecord.clockIn ? '今日未打卡' : (todayRecord.clockOut ? '今日已完成' : '已打上班卡') }}</span>
      </button>

      <div class="day-result" v-if="todayRecord">
        <span class="chip">上班 {{ todayRecord.clockIn ? todayRecord.clockIn.slice(11, 16) : '--:--' }}</span>
        <span class="chip">下班 {{ todayRecord.clockOut ? todayRecord.clockOut.slice(11, 16) : '--:--' }}</span>
        <van-tag :color="st.color" round>{{ st.text }}</van-tag>
      </div>
      <div class="loc-line" v-if="todayRecord && (todayRecord.clockInLocation || todayRecord.clockOutLocation)">
        <van-icon name="location-o" />
        <span>{{ todayRecord.clockOutLocation || todayRecord.clockInLocation }}</span>
      </div>
      <div class="rule-line" v-if="rule">
        班次 {{ (rule.workStart || '').slice(0, 5) }} - {{ (rule.workEnd || '').slice(0, 5) }}
        （超过上班时间 {{ rule.lateGraceMinutes }} 分钟记为迟到）
      </div>
    </div>

    <!-- 月度统计 -->
    <div class="stats-card">
      <div class="stat-item"><span class="num ok">{{ stats['0'] || 0 }}</span><span class="lbl">正常</span></div>
      <div class="stat-item"><span class="num bad">{{ stats['1'] || 0 }}</span><span class="lbl">迟到</span></div>
      <div class="stat-item"><span class="num warn">{{ stats['2'] || 0 }}</span><span class="lbl">早退</span></div>
      <div class="stat-item"><span class="num gray">{{ stats['3'] || 0 }}</span><span class="lbl">缺卡</span></div>
    </div>

    <!-- 月历 -->
    <div class="oa-card calendar-card">
      <div class="cal-head">
        <van-icon name="arrow-left" class="cal-arrow" @click="changeMonth(-1)" />
        <span class="cal-title">{{ ym }}</span>
        <van-icon name="arrow" class="cal-arrow" @click="changeMonth(1)" />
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
      <div class="legend">
        <span v-for="(cfg, k) in attendanceStatus" :key="k" class="lg-item">
          <i :style="{ background: cfg.color }"></i>{{ cfg.text }}
        </span>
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
const st = computed(() => attendanceStatus[todayRecord.value && todayRecord.value.status] || { text: '未打卡', color: '#8a90a0' })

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
.panel {
  position: relative;
  overflow: hidden;
  background: var(--oa-grad);
  border-radius: 0 0 28px 28px;
  padding: 26px 24px 26px;
  text-align: center;
  color: #fff;
}
.panel-deco {
  position: absolute;
  width: 220px;
  height: 220px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  top: -90px;
  right: -70px;
}
.now-time {
  font-size: 42px;
  font-weight: 700;
  letter-spacing: 3px;
  position: relative;
}
.now-date {
  opacity: 0.88;
  margin: 6px 0 20px;
  position: relative;
}
.punch-circle {
  position: relative;
  width: 118px;
  height: 118px;
  border-radius: 50%;
  border: 6px solid rgba(255, 255, 255, 0.35);
  background: #fff;
  color: var(--oa-brand);
  font-family: inherit;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 3px;
  box-shadow: 0 12px 28px rgba(9, 45, 120, 0.28);
  cursor: pointer;
}
.punch-circle:active {
  transform: scale(0.95);
}
.punch-circle:disabled {
  opacity: 0.75;
}
.pc-main {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
}
.pc-sub {
  font-size: 10px;
  color: var(--oa-gray);
}
.day-result {
  margin-top: 16px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  position: relative;
}
.chip {
  background: rgba(255, 255, 255, 0.18);
  border-radius: 10px;
  padding: 4px 10px;
  font-size: 13px;
}
.loc-line {
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 12px;
  position: relative;
}
.rule-line {
  margin-top: 8px;
  color: rgba(255, 255, 255, 0.85);
  font-size: 12px;
  position: relative;
}
.stats-card {
  display: flex;
  margin: 14px 16px 0;
  background: #fff;
  border-radius: var(--oa-radius);
  box-shadow: var(--oa-shadow);
  padding: 15px 0;
}
.stat-item {
  flex: 1;
  text-align: center;
}
.stat-item .num {
  font-size: 22px;
  font-weight: 700;
  display: block;
  line-height: 1.3;
}
.stat-item .lbl {
  font-size: 12px;
  color: var(--oa-gray);
}
.ok { color: var(--oa-green); }
.bad { color: var(--oa-red); }
.warn { color: var(--oa-orange); }
.gray { color: var(--oa-gray); }
.calendar-card {
  padding-bottom: 12px;
}
.cal-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 10px;
  font-weight: 700;
}
.cal-arrow {
  color: var(--oa-gray);
  font-size: 15px;
  cursor: pointer;
}
.cal-title {
  font-size: 16px;
  color: #262d3d;
}
.cal-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  margin-top: 12px;
}
.cal-week {
  color: var(--oa-gray);
  font-size: 12px;
}
.cal-cell {
  padding: 4px 0;
  min-height: 42px;
}
.cal-day {
  width: 32px;
  height: 32px;
  line-height: 32px;
  border-radius: 50%;
  margin: 0 auto;
  font-size: 14px;
  color: #454c5c;
}
.cal-day.today {
  border: 1.5px solid var(--oa-brand);
  font-weight: 700;
}
.cal-day.s-0 { background: #e6f8f0; color: var(--oa-green); font-weight: 700; }
.cal-day.s-1 { background: #ffecec; color: var(--oa-red); font-weight: 700; }
.cal-day.s-2 { background: #fff1e6; color: var(--oa-orange); font-weight: 700; }
.cal-day.s-3 { background: #f2f3f7; color: var(--oa-gray); }
.cal-day.s-4 { background: #e9f0ff; color: var(--oa-brand); font-weight: 700; }
.cal-dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  margin: 2px auto 0;
}
.legend {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f4f5f9;
}
.lg-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: var(--oa-gray);
}
.lg-item i {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}
</style>
