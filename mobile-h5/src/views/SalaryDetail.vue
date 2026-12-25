<template>
  <div class="page">
    <van-nav-bar title="工资明细" left-arrow @click-left="$router.back()" />

    <div class="head" v-if="detail">
      <div class="muted-light">{{ detail.salaryMonth }} 工资条</div>
      <div class="net">¥{{ detail.netPay }}</div>
      <div class="muted-light">实发工资（元）</div>
    </div>

    <van-cell-group inset class="mt12" title="应发项目（元）" v-if="detail">
      <van-cell title="基本工资" :value="money(detail.baseSalary)" />
      <van-cell title="岗位工资" :value="money(detail.postSalary)" />
      <van-cell title="加班费" :value="money(detail.overtimePay)" />
      <van-cell title="奖金" :value="money(detail.bonus)" />
      <van-cell title="补贴" :value="money(detail.allowance)" />
      <van-cell title="其他应发" :value="money(detail.otherAdd)" />
      <van-cell title="应发合计" :value="money(gross)" class="sum-row" />
    </van-cell-group>

    <van-cell-group inset class="mt12" title="扣款项目（元）" v-if="detail">
      <van-cell title="个人社保" :value="money(detail.socialInsurance)" />
      <van-cell title="个人公积金" :value="money(detail.housingFund)" />
      <van-cell title="个人所得税" :value="money(detail.tax)" />
      <van-cell title="其他扣款" :value="money(detail.otherDeduction)" />
      <van-cell v-if="detail.deductionNote" title="扣款说明" :value="detail.deductionNote" />
      <van-cell title="扣款合计" :value="money(deduct)" class="sum-row" />
    </van-cell-group>

    <div v-if="detail && detail.remark" class="remark muted" style="padding: 10px 20px">备注：{{ detail.remark }}</div>
    <div class="tip muted" style="padding: 8px 20px" v-if="detail">实发工资 = 应发合计 − 扣款合计。如对明细有疑问，请在“意见反馈”中提交薪酬疑问。</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const detail = ref(null)

const gross = computed(() => detail.value ? (Number(detail.value.baseSalary) || 0) + (Number(detail.value.postSalary) || 0) + (Number(detail.value.overtimePay) || 0) + (Number(detail.value.bonus) || 0) + (Number(detail.value.allowance) || 0) + (Number(detail.value.otherAdd) || 0) : 0)
const deduct = computed(() => detail.value ? (Number(detail.value.socialInsurance) || 0) + (Number(detail.value.housingFund) || 0) + (Number(detail.value.tax) || 0) + (Number(detail.value.otherDeduction) || 0) : 0)

function money(v) {
  return '¥' + (Number(v) || 0).toFixed(2)
}

onMounted(() => {
  request({ url: '/mobile/salary/' + route.params.id, method: 'get' }).then(res => {
    detail.value = res.data
  })
})
</script>

<style scoped>
.head {
  position: relative;
  overflow: hidden;
  background: var(--oa-grad);
  color: #fff;
  text-align: center;
  padding: 30px 0 26px;
  border-radius: 0 0 28px 28px;
}
.head::after {
  content: '';
  position: absolute;
  width: 180px;
  height: 180px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  top: -70px;
  right: -50px;
}
.net {
  font-size: 42px;
  font-weight: 700;
  margin: 8px 0;
  position: relative;
  letter-spacing: 1px;
}
.muted-light {
  opacity: 0.85;
  font-size: 13px;
  position: relative;
}
.mt12 {
  margin-top: 14px;
}
.sum-row {
  font-weight: 700;
  color: var(--oa-brand);
}
</style>
