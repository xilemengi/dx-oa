<template>
  <div class="page">
    <van-nav-bar title="工资条" />
    <van-pull-refresh v-model="refreshing" @refresh="load">
      <div class="sal-card" v-for="item in list" :key="item.salaryId" @click="$router.push('/salary/' + item.salaryId)">
        <div class="sal-month">{{ item.salaryMonth }}</div>
        <div class="sal-right">
          <div class="sal-net">¥{{ item.netPay }}</div>
          <div class="muted">实发工资 · 点击查看明细</div>
        </div>
      </div>
      <van-empty v-if="!refreshing && list.length === 0" description="暂无已发布的工资条" />
    </van-pull-refresh>
    <TabBar />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import TabBar from '@/components/TabBar.vue'

const list = ref([])
const refreshing = ref(false)

function load() {
  request({ url: '/mobile/salary/list', method: 'get' }).then(res => {
    list.value = res.data || []
    refreshing.value = false
  }).catch(() => {
    refreshing.value = false
  })
}

onMounted(load)
</script>

<style scoped>
.sal-card {
  background: #fff;
  border-radius: 12px;
  margin: 12px 16px 0;
  padding: 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.sal-month {
  font-size: 18px;
  font-weight: bold;
}
.sal-net {
  font-size: 18px;
  font-weight: bold;
  color: #07c160;
  text-align: right;
}
</style>
