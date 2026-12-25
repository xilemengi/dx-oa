<template>
  <div class="login-page">
    <div class="login-head">
      <div class="logo">HR</div>
      <div class="company">{{ companyName }}</div>
      <div class="subtitle">员工自助服务平台</div>
    </div>

    <van-form class="login-form" @submit="onSubmit">
      <van-cell-group inset>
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
      </van-cell-group>
      <div class="login-btn">
        <van-button round block type="primary" native-type="submit" :loading="loading">登 录</van-button>
      </div>
    </van-form>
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
  background: linear-gradient(180deg, #1f6fff 0%, #3a8bff 32%, #f5f6fa 32.1%);
  padding-top: 64px;
}
.login-head {
  text-align: center;
  color: #fff;
  margin-bottom: 48px;
}
.logo {
  width: 64px;
  height: 64px;
  margin: 0 auto 12px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
  font-size: 26px;
  font-weight: bold;
  line-height: 64px;
}
.company {
  font-size: 18px;
  font-weight: bold;
}
.subtitle {
  font-size: 13px;
  opacity: 0.85;
  margin-top: 6px;
}
.login-btn {
  margin: 24px 16px;
}
.login-tip {
  text-align: center;
  color: #999;
  font-size: 12px;
  padding: 0 32px;
}
.captcha-img {
  height: 30px;
  border-radius: 4px;
}
</style>
