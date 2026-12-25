<template>
  <div class="page">
    <van-nav-bar title="请假" />
    <van-tabs v-model:active="tab">
      <van-tab title="我的申请">
        <van-pull-refresh v-model="refreshing" @refresh="loadMine">
          <van-list v-model:loading="mineLoading" :finished="mineFinished" finished-text="没有更多了" @update:page-num="loadMoreMine">
            <div class="card" v-for="item in mineList" :key="item.leaveId">
              <div class="card-head">
                <span class="type">{{ leaveTypes[item.leaveType] || '请假' }}</span>
                <van-tag :color="stColor(item.status)">{{ stText(item.status) }}</van-tag>
              </div>
              <div class="card-body">
                {{ fmt(item.startTime) }} 至 {{ fmt(item.endTime) }}（{{ item.duration }} 天）
              </div>
              <div class="card-reason text-pre">{{ item.reason }}</div>
              <div class="card-foot">
                <span class="muted">申请于 {{ fmt(item.createTime) }}</span>
                <van-button v-if="item.status === '0'" size="small" plain type="danger" @click="onCancel(item)">撤回</van-button>
              </div>
              <div class="card-approve" v-if="item.approveComment">
                <span class="muted">审批意见：</span>{{ item.approveComment }}
              </div>
            </div>
            <van-empty v-if="!mineLoading && mineList.length === 0" description="暂无请假申请" />
          </van-list>
        </van-pull-refresh>
      </van-tab>

      <van-tab v-if="canApprove" title="待我审批" :badge="pendingCount || ''">
        <van-list v-model:loading="apprLoading" :finished="apprFinished" finished-text="没有更多了">
          <div class="card" v-for="item in apprList" :key="item.leaveId">
            <div class="card-head">
              <span class="name">{{ item.nickName }}</span>
              <span class="type">{{ leaveTypes[item.leaveType] || '请假' }}</span>
            </div>
            <div class="card-body">
              {{ fmt(item.startTime) }} 至 {{ fmt(item.endTime) }}（{{ item.duration }} 天）
            </div>
            <div class="card-reason text-pre">{{ item.reason }}</div>
            <div class="card-foot">
              <span class="muted">申请于 {{ fmt(item.createTime) }}</span>
              <div>
                <van-button size="small" plain type="danger" style="margin-right: 8px" @click="onApprove(item, false)">驳回</van-button>
                <van-button size="small" plain type="success" @click="onApprove(item, true)">通过</van-button>
              </div>
            </div>
          </div>
          <van-empty v-if="!apprLoading && apprList.length === 0" description="没有待审批的申请" />
        </van-list>
      </van-tab>
    </van-tabs>

    <div class="fab">
      <van-button round type="primary" icon="plus" class="grad" @click="$router.push('/leave/apply')">发起请假</van-button>
    </div>

    <!-- 驳回意见 -->
    <van-dialog v-model:show="rejectShow" title="驳回原因" show-cancel-button @confirm="confirmReject">
      <van-field v-model="rejectComment" type="textarea" rows="3" placeholder="请输入驳回原因" style="margin: 12px 0" />
    </van-dialog>

    <TabBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import request from '@/utils/request'
import { getUser } from '@/utils/auth'
import { leaveTypes, leaveStatus } from '@/utils/dict'
import TabBar from '@/components/TabBar.vue'

const route = useRoute()
const tab = ref(route.query.tab === 'approval' && getUser() ? 1 : 0)
const mineList = ref([])
const apprList = ref([])
const mineLoading = ref(false)
const apprLoading = ref(false)
const mineFinished = ref(false)
const apprFinished = ref(false)
const refreshing = ref(false)
const canApprove = ref(false)
const pendingCount = ref(0)
const rejectShow = ref(false)
const rejectComment = ref('')
const rejectTarget = ref(null)

function stText(s) { return leaveStatus[s] ? leaveStatus[s].text : '—' }
function stColor(s) { return leaveStatus[s] ? leaveStatus[s].color : '#969799' }
function fmt(t) { return t ? t.slice(0, 16).replace('T', ' ') : '—' }

function loadHome() {
  request({ url: '/mobile/home', method: 'get' }).then(res => {
    canApprove.value = !!res.data.canApprove
    pendingCount.value = res.data.pendingLeaveCount
    // 仅审批权限用户才拉取待审批列表，避免无权限报错
    if (canApprove.value) loadApprovals()
  })
}

function loadMine() {
  mineLoading.value = true
  request({ url: '/mobile/leave/list', method: 'get', params: { status: '' } }).then(res => {
    mineList.value = res.data || []
    mineFinished.value = true
    mineLoading.value = false
    refreshing.value = false
  }).catch(() => {
    mineLoading.value = false
    refreshing.value = false
  })
}

function loadApprovals() {
  apprLoading.value = true
  request({ url: '/mobile/leave/approvals', method: 'get' }).then(res => {
    apprList.value = res.rows || []
    apprFinished.value = true
    apprLoading.value = false
  }).catch(() => {
    apprFinished.value = true
    apprLoading.value = false
  })
}

function onCancel(item) {
  showConfirmDialog({ title: '提示', message: '确认撤回该请假申请？' }).then(() => {
    return request({ url: '/mobile/leave/cancel/' + item.leaveId, method: 'post' })
  }).then(() => {
    showToast('已撤回')
    loadMine()
  }).catch(() => {})
}

function onApprove(item, approved) {
  if (approved) {
    request({
      url: '/mobile/leave/approve',
      method: 'post',
      data: { leaveId: item.leaveId, status: '1', approveComment: '' }
    }).then(() => {
      showToast('已通过')
      loadApprovals()
      loadHome()
    })
  } else {
    rejectTarget.value = item
    rejectComment.value = ''
    rejectShow.value = true
  }
}

function confirmReject() {
  request({
    url: '/mobile/leave/approve',
    method: 'post',
    data: { leaveId: rejectTarget.value.leaveId, status: '2', approveComment: rejectComment.value }
  }).then(() => {
    showToast('已驳回')
    rejectShow.value = false
    loadApprovals()
  })
}

onMounted(() => {
  loadHome()
  loadMine()
})
</script>

<style scoped>
.card {
  background: #fff;
  border-radius: var(--oa-radius);
  box-shadow: var(--oa-shadow);
  margin: 14px 16px 0;
  padding: 15px 16px;
}
.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.type {
  font-weight: 700;
  color: #262d3d;
  font-size: 15px;
}
.name {
  font-weight: 700;
  margin-right: 10px;
  font-size: 15px;
}
.card-body {
  margin: 9px 0 4px;
  font-size: 14px;
  color: #3a4356;
}
.card-reason {
  font-size: 13px;
  color: #5b6373;
}
.card-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 11px;
}
.card-approve {
  border-top: 1px dashed #e8eaf1;
  margin-top: 11px;
  padding-top: 9px;
  font-size: 13px;
  color: #5b6373;
}
.fab {
  position: fixed;
  right: 18px;
  bottom: calc(80px + env(safe-area-inset-bottom));
  z-index: 10;
}
</style>
