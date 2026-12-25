<template>
  <div class="login-page">
    <div class="blob b1"></div>
    <div class="blob b2"></div>

    <div class="login-head">
      <div class="logo">HR</div>
      <div class="company">{{ companyName }}</div>
      <div class="subtitle">员工自助服务平台</div>
    </div>

    <div class="login-card">
      <van-form @submit="onSubmit">
        <van-field
          v-model="form.username"
          name="账号"
          label="账号"
          left-icon="user-o"
          placeholder="请输入登录账号"
          :rules="[{ required: true, message: '请输入账号' }]"
        />
        <van-field
          v-model="form.password"
          type="password"
          name="密码"
          label="密码"
          left-icon="lock"
          placeholder="请输入密码"
          :rules="[{ required: true, message: '请输入密码' }]"
        />
        <van-field
          v-if="captchaEnabled"
          v-model="form.code"
          center
          clearable
          label="验证码"
          left-icon="shield-o"
          placeholder="请输入验证码"
        >
          <template #button>
            <img class="captcha-img" :src="captchaImg" alt="验证码" @click="getCaptcha" />
          </template>
        </van-field>
        <van-button round block type="primary" native-type="submit" class="grad login-btn" :loading="loading">登 录</van-button>
      </van-form>
    </div>
    <div class="login-tip">首次登录请使用管理员下发的初始密码，登录后请及时修改</div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import request from '@/utils/request'
import { setToken, setUser, removeToken } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const companyName = ref('员工服务平台')
const captchaEnabled = ref(false)
const captchaImg = ref('')
const form = reactive({ username: '', password: '', code: '', uuid: '' })

function getCaptcha() {
  request({ url: '/captchaImage', method: 'get' }).then(res => {
    captchaEnabled.value = res.captchaEnabled !== false
    captchaImg.value = 'data:image/gif;base64,' + res.img
    form.uuid = res.uuid
  })
}

function onSubmit() {
  loading.value = true
  request({
    url: '/login',
    method: 'post',
    data: { username: form.username, password: form.password, code: form.code, uuid: form.uuid }
  }).then(res => {
    setToken(res.token)
    return request({ url: '/getInfo', method: 'get' })
  }).then(res => {
    setUser(res.user)
    showToast('登录成功')
    const redirect = route.query.redirect || '/'
    router.replace(redirect)
  }).catch(() => {
    loading.value = false
    if (captchaEnabled.value) getCaptcha()
  })
}

onMounted(() => {
  removeToken()
  request({ url: '/mobile/company', method: 'get' }).then(res => {
    if (res.data) companyName.value = res.data
  }).catch(() => {})
  getCaptcha()
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(160deg, #2f6bff, #4f80ff 45%, #6f9dff);
  padding: 68px 24px 0;
  position: relative;
  overflow: hidden;
}
.blob {
  position: absolute;
  border-radius: 50%;
  background: #fff;
  opacity: 0.12;
}
.b1 {
  width: 240px;
  height: 240px;
  top: -70px;
  right: -50px;
}
.b2 {
  width: 150px;
  height: 150px;
  bottom: 140px;
  left: -60px;
}
.login-head {
  text-align: center;
  color: #fff;
  margin-bottom: 34px;
  position: relative;
}
.logo {
  width: 68px;
  height: 68px;
  margin: 0 auto 14px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.22);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.35);
  color: #fff;
  font-size: 26px;
  font-weight: 800;
  line-height: 68px;
  letter-spacing: 1px;
}
.company {
  font-size: 19px;
  font-weight: 700;
  letter-spacing: 0.5px;
}
.subtitle {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 6px;
  letter-spacing: 3px;
}
.login-card {
  position: relative;
  background: #fff;
  border-radius: 20px;
  padding: 22px 16px 18px;
  box-shadow: 0 18px 40px rgba(15, 45, 110, 0.22);
}
.login-card .van-cell {
  background: #f5f7fb;
  border-radius: 12px;
  margin-bottom: 10px;
  padding: 10px 12px;
  overflow: hidden;
}
.login-card .van-cell::after {
  display: none;
}
.login-card .van-button.login-btn {
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 8px;
}
.login-tip {
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  padding: 16px 24px 0;
  position: relative;
}
.captcha-img {
  height: 30px;
  border-radius: 4px;
}
</style>
