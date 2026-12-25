<template>
  <div class="page">
    <van-nav-bar title="我的" left-arrow @click-left="goBack" />

    <div class="profile-card" v-if="profile">
      <div class="avatar">{{ (profile.nickName || '?').slice(0, 1) }}</div>
      <div class="info">
        <div class="name">{{ profile.nickName }}</div>
        <div class="muted-light">{{ profile.dept ? profile.dept.deptName : '' }} {{ profile.positionName ? '· ' + profile.positionName : '' }}</div>
        <div class="muted-light">工号 {{ profile.jobNo || '—' }} · {{ typeName(profile.employmentType) }} · 入职 {{ profile.hireDate ? String(profile.hireDate).slice(0, 10) : '—' }}</div>
      </div>
    </div>

    <van-cell-group inset class="mt12">
      <van-cell title="修改密码" icon="lock" is-link @click="pwdOpen = true" />
      <van-cell title="我的反馈" icon="chat-o" is-link to="/feedback" />
      <van-cell title="服务电话" icon="phone-o" :value="hotline" />
    </van-cell-group>

    <div style="margin: 16px">
      <van-button round block type="danger" icon="swap-left" class="grad-danger" @click="onLogout">退出登录</van-button>
    </div>
    <div class="muted" style="text-align: center; padding-bottom: 24px">{{ companyName }}</div>

    <!-- 修改密码 -->
    <van-dialog v-model:show="pwdOpen" title="修改密码" show-cancel-button @confirm="onChangePwd">
      <van-cell-group inset style="margin: 12px 0">
        <van-field v-model="pwdForm.oldPassword" type="password" label="原密码" placeholder="请输入原密码" />
        <van-field v-model="pwdForm.newPassword" type="password" label="新密码" placeholder="请输入新密码（5-20位）" />
        <van-field v-model="pwdForm.confirm" type="password" label="确认密码" placeholder="请再次输入新密码" />
      </van-cell-group>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '@/utils/request'
import { getUser, removeToken } from '@/utils/auth'
import TabBar from '@/components/TabBar.vue'

const router = useRouter()
const profile = ref(getUser())
const companyName = ref('')
const hotline = ref('详见公司通讯录')
const pwdOpen = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })

function typeName(t) {
  return { '1': '全职外包', '2': '实习', '3': '兼职' }[t] || '全职外包'
}

function onLogout() {
  removeToken()
  router.replace('/login')
}

function goBack() {
  // vue-router 维护的应用内历史；无上一页（如直接输入网址进入）时回首页
  const h = router.options.history
  if (h && h.state && h.state.back) router.back()
  else router.replace('/')
}

function onChangePwd() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    showToast('请填写完整')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirm) {
    showToast('两次输入的新密码不一致')
    return
  }
  request({
    url: '/system/user/profile/updatePwd',
    method: 'put',
    data: { oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword }
  }).then(() => {
    showToast('修改成功，请重新登录')
    pwdOpen.value = false
    removeToken()
    setTimeout(() => router.replace('/login'), 800)
  })
}

onMounted(() => {
  // 拉取完整档案（含工号/岗位/入职日期）
  request({ url: '/mobile/profile', method: 'get' }).then(res => {
    if (res.data) {
      profile.value = res.data
    }
  })
  request({ url: '/mobile/company', method: 'get' }).then(res => {
    if (res.data) companyName.value = res.data
  })
})
</script>

<style scoped>
.profile-card {
  position: relative;
  overflow: hidden;
  background: var(--oa-grad);
  margin: 14px 16px;
  border-radius: 18px;
  padding: 22px 20px;
  display: flex;
  align-items: center;
  color: #fff;
  box-shadow: 0 12px 28px rgba(47, 107, 255, 0.25);
}
.profile-card::after {
  content: '';
  position: absolute;
  width: 160px;
  height: 160px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  top: -60px;
  right: -40px;
}
.avatar {
  width: 58px;
  height: 58px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.3);
  font-size: 24px;
  font-weight: 700;
  text-align: center;
  line-height: 58px;
  margin-right: 14px;
  flex: none;
  position: relative;
}
.name {
  font-size: 18px;
  font-weight: 700;
  position: relative;
}
.muted-light {
  opacity: 0.9;
  font-size: 12px;
  margin-top: 3px;
  position: relative;
}
.mt12 {
  margin-top: 14px;
}
.grad-danger {
  background: linear-gradient(135deg, #f25c5c, #ff8080);
  border: none;
  font-weight: 700;
  letter-spacing: 2px;
  height: 44px;
  box-shadow: 0 8px 18px rgba(242, 92, 92, 0.3);
}
</style>
