<template>
  <div class="page">
    <van-nav-bar title="详情" left-arrow @click-left="$router.back()" />
    <div class="doc-card" v-if="doc">
      <h2 class="doc-title">{{ doc.title }}</h2>
      <div class="muted">发布时间：{{ doc.publishTime || '—' }}</div>
      <van-divider />
      <div class="doc-content text-pre">{{ doc.content || '（无正文内容）' }}</div>
      <template v-if="doc.fileUrl">
        <van-divider>附件</van-divider>
        <van-cell>
          <template #title>
            <span>{{ doc.fileName || '附件下载' }}</span>
            <span class="muted" style="margin-left: 8px">{{ sizeText(doc.fileSize) }}</span>
          </template>
          <template #value>
            <van-button size="small" type="primary" plain :loading="downloading" @click="onDownload">下载</van-button>
          </template>
        </van-cell>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { showToast } from 'vant'
import request, { baseURL } from '@/utils/request'

const route = useRoute()
const doc = ref(null)
const downloading = ref(false)

function sizeText(bytes) {
  if (!bytes) return ''
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(0) + 'KB'
  return (bytes / 1024 / 1024).toFixed(1) + 'MB'
}

function onDownload() {
  downloading.value = true
  request({ url: '/mobile/doc/download/' + route.params.id, method: 'post' }).then(res => {
    showToast('开始下载')
    window.open(baseURL + res.fileUrl, '_blank')
  }).catch(() => {}).finally(() => {
    downloading.value = false
  })
}

onMounted(() => {
  request({ url: '/mobile/doc/' + route.params.id, method: 'get' }).then(res => {
    doc.value = res.data
  })
})
</script>

<style scoped>
.doc-card {
  background: #fff;
  margin: 12px 16px;
  border-radius: 12px;
  padding: 18px;
}
.doc-title {
  font-size: 18px;
  margin: 0 0 6px;
}
.doc-content {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
}
</style>
