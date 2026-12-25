<template>
  <div class="page">
    <van-nav-bar title="意见反馈" left-arrow @click-left="goBack" />
    <van-pull-refresh v-model="refreshing" @refresh="load">
      <div class="card" v-for="item in list" :key="item.feedbackId">
        <div class="card-head">
          <span class="cat">{{ feedbackCategory[item.category] || '其他' }}</span>
          <van-tag :color="stColor(item.status)">{{ stText(item.status) }}</van-tag>
        </div>
        <div class="title">{{ item.title }}</div>
        <div class="content text-pre">{{ item.content }}</div>
        <div class="imgs" v-if="item.images">
          <img v-for="(img, i) in item.images.split(',').filter(Boolean)" :key="i" :src="img" @click="preview(item.images)" />
        </div>
        <div class="reply" v-if="item.replyContent">
          <div class="reply-head">回复 · {{ item.replyBy }} {{ item.replyTime ? item.replyTime.slice(0, 16) : '' }}</div>
          <div class="text-pre">{{ item.replyContent }}</div>
        </div>
        <div class="muted" style="margin-top: 8px">提交于 {{ fmt(item.createTime) }}</div>
      </div>
      <van-empty v-if="!refreshing && list.length === 0" description="暂无反馈记录" />
    </van-pull-refresh>

    <div class="fab">
      <van-button round type="primary" icon="plus" class="grad" @click="$router.push('/feedback/add')">提交反馈</van-button>
    </div>
    <TabBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showImagePreview } from 'vant'
import request from '@/utils/request'
import { feedbackCategory, feedbackStatus } from '@/utils/dict'
import TabBar from '@/components/TabBar.vue'

const router = useRouter()
const list = ref([])
const refreshing = ref(false)

function goBack() {
  // vue-router 维护的应用内历史；无上一页（如直接输入网址进入）时回首页
  const h = router.options.history
  if (h && h.state && h.state.back) router.back()
  else router.replace('/')
}

function stText(s) { return feedbackStatus[s] ? feedbackStatus[s].text : '—' }
function stColor(s) { return feedbackStatus[s] ? feedbackStatus[s].color : '#969799' }
function fmt(t) { return t ? t.slice(0, 16).replace('T', ' ') : '—' }

function preview(images) {
  showImagePreview(images.split(',').filter(Boolean))
}

function load() {
  request({ url: '/mobile/feedback/list', method: 'get' }).then(res => {
    list.value = res.data || []
    refreshing.value = false
  }).catch(() => {
    refreshing.value = false
  })
}

onMounted(load)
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
.cat {
  font-weight: 700;
  color: var(--oa-brand);
  font-size: 14px;
}
.title {
  font-weight: 700;
  margin-top: 9px;
  color: #262d3d;
  font-size: 15px;
}
.content {
  font-size: 14px;
  color: #5b6373;
  margin-top: 5px;
}
.imgs {
  display: flex;
  gap: 8px;
  margin-top: 9px;
}
.imgs img {
  width: 74px;
  height: 74px;
  border-radius: 10px;
  object-fit: cover;
}
.reply {
  background: #f3faf6;
  border-left: 3px solid var(--oa-green);
  border-radius: 10px;
  padding: 10px 12px;
  margin-top: 11px;
  font-size: 14px;
  color: #3a4356;
}
.reply-head {
  color: var(--oa-green);
  font-weight: 700;
  margin-bottom: 5px;
  font-size: 13px;
}
.fab {
  position: fixed;
  right: 18px;
  bottom: calc(80px + env(safe-area-inset-bottom));
  z-index: 10;
}
</style>
