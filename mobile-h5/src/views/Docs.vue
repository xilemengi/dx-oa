<template>
  <div class="page">
    <van-nav-bar title="通知公告" left-arrow @click-left="goBack" />
    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" :immediate-check="false" finished-text="没有更多了" @load="onLoadMore">
        <van-cell-group inset class="mt12">
          <van-cell
            v-for="doc in list"
            :key="doc.documentId"
            :title="doc.title"
            :label="doc.publishTime ? doc.publishTime.slice(0, 16) : ''"
            is-link
            :to="'/docs/' + doc.documentId"
          >
            <template #value>
              <van-tag plain type="primary" style="margin-left: 8px">{{ docTypes[doc.docType] || '通知' }}</van-tag>
            </template>
          </van-cell>
        </van-cell-group>
        <van-empty v-if="!loading && list.length === 0" description="暂无通知" />
      </van-list>
    </van-pull-refresh>
    <TabBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { docTypes } from '@/utils/dict'
import TabBar from '@/components/TabBar.vue'

const router = useRouter()

function goBack() {
  // vue-router 维护的应用内历史；无上一页（如直接输入网址进入）时回首页
  const h = router.options.history
  if (h && h.state && h.state.back) router.back()
  else router.replace('/')
}

const list = ref([])
const loading = ref(false)
const refreshing = ref(false)
const finished = ref(false)
const pageNum = ref(1)
const pageSize = 15

function loadPage(reset) {
  loading.value = true
  request({
    url: '/mobile/doc/list',
    method: 'get',
    params: { pageNum: reset ? 1 : pageNum.value, pageSize }
  }).then(res => {
    const rows = res.rows || []
    if (reset) {
      list.value = rows
      pageNum.value = 2
    } else {
      list.value = list.value.concat(rows)
      pageNum.value += 1
    }
    finished.value = rows.length < pageSize
    loading.value = false
    refreshing.value = false
  }).catch(() => {
    loading.value = false
    refreshing.value = false
  })
}

function onLoadMore() {
  loadPage(false)
}

function onRefresh() {
  loadPage(true)
}

onMounted(() => loadPage(true))
</script>

<style scoped>
.mt12 {
  margin-top: 14px;
}
:deep(.van-cell__title) {
  font-weight: 600;
  color: #2a3242;
  font-size: 14.5px;
}
:deep(.van-cell__label) {
  color: var(--oa-gray);
}
</style>
