<template>
  <div class="page">
    <van-nav-bar title="请假申请" left-arrow @click-left="$router.back()" />
    <van-form class="mt12" @submit="onSubmit">
      <van-cell-group inset>
        <van-field label="请假类型" required>
          <template #input>
            <div class="type-chips">
              <span
                v-for="(label, val) in leaveTypes"
                :key="val"
                class="chip"
                :class="{ active: form.leaveType === val }"
                @click="form.leaveType = val"
              >{{ label }}</span>
            </div>
          </template>
        </van-field>
        <van-field label="开始时间" required>
          <template #input>
            <input v-model="form.startTime" class="dt-input" type="datetime-local" />
          </template>
        </van-field>
        <van-field label="结束时间" required>
          <template #input>
            <input v-model="form.endTime" class="dt-input" type="datetime-local" />
          </template>
        </van-field>
        <van-field label="附件">
          <template #input>
            <van-uploader :max-count="1" :after-read="afterRead" v-model="fileList" :deletable="true">
              <van-button size="small" icon="plus" plain type="primary">上传附件</van-button>
            </van-uploader>
          </template>
        </van-field>
        <van-field
          v-model="form.reason"
          label="请假事由"
          type="textarea"
          rows="4"
          required
          maxlength="500"
          show-word-limit
          placeholder="请说明请假原因"
          :rules="[{ required: true, message: '请填写请假事由' }]"
        />
      </van-cell-group>
      <div class="tip muted" style="padding: 8px 20px">时长按每 8 小时 = 1 天自动折算，提交后由管理员审批</div>
      <div style="margin: 14px 16px">
        <van-button round block type="primary" native-type="submit" class="grad" :loading="submitting">提 交</van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import request from '@/utils/request'
import { leaveTypes } from '@/utils/dict'

const router = useRouter()
const submitting = ref(false)
const fileList = ref([])
const attachment = ref('')
const form = reactive({
  leaveType: '1',
  startTime: '',
  endTime: '',
  reason: ''
})

function afterRead(file) {
  file.status = 'uploading'
  file.message = '上传中'
  const fd = new FormData()
  fd.append('file', file.file)
  request({
    url: '/common/upload',
    method: 'post',
    data: fd,
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then(res => {
    file.status = 'done'
    attachment.value = res.fileName
  }).catch(() => {
    file.status = 'failed'
    file.message = '上传失败'
  })
}

function onSubmit() {
  if (!form.startTime || !form.endTime) {
    showToast('请选择请假起止时间')
    return
  }
  if (form.endTime <= form.startTime) {
    showToast('结束时间必须晚于开始时间')
    return
  }
  submitting.value = true
  request({
    url: '/mobile/leave/apply',
    method: 'post',
    data: {
      leaveType: form.leaveType,
      startTime: form.startTime.replace('T', ' ') + ':00',
      endTime: form.endTime.replace('T', ' ') + ':00',
      reason: form.reason,
      attachment: attachment.value
    }
  }).then(() => {
    showToast('提交成功，等待审批')
    router.replace('/leave')
  }).catch(() => {}).finally(() => {
    submitting.value = false
  })
}
</script>

<style scoped>
.type-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.chip {
  padding: 5px 13px;
  border-radius: 15px;
  background: #f2f4f9;
  color: #5b6373;
  font-size: 13px;
  cursor: pointer;
}
.chip.active {
  background: #e9f0ff;
  color: var(--oa-brand);
  font-weight: 700;
  box-shadow: inset 0 0 0 1px rgba(47, 107, 255, 0.35);
}
.dt-input {
  border: none;
  font-size: 14px;
  color: #323233;
  width: 100%;
  font-family: inherit;
}
</style>
