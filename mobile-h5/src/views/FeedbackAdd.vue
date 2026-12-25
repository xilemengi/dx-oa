<template>
  <div class="page">
    <van-nav-bar title="提交反馈" left-arrow @click-left="$router.back()" />
    <van-form class="mt12" @submit="onSubmit">
      <van-cell-group inset>
        <van-field label="反馈分类" required>
          <template #input>
            <div class="chips">
              <span
                v-for="(label, val) in feedbackCategory"
                :key="val"
                class="chip"
                :class="{ active: form.category === val }"
                @click="form.category = val"
              >{{ label }}</span>
            </div>
          </template>
        </van-field>
        <van-field
          v-model="form.title"
          label="标题"
          required
          maxlength="100"
          placeholder="请简要描述问题"
          :rules="[{ required: true, message: '请填写标题' }]"
        />
        <van-field
          v-model="form.content"
          label="内容"
          type="textarea"
          rows="5"
          required
          maxlength="1000"
          show-word-limit
          placeholder="请详细描述您的诉求或疑问（如考勤异常申诉、工资疑问等）"
          :rules="[{ required: true, message: '请填写内容' }]"
        />
        <van-field label="图片（选填）">
          <template #input>
            <van-uploader v-model="fileList" :max-count="3" :after-read="afterRead" />
          </template>
        </van-field>
      </van-cell-group>
      <div class="tip muted" style="padding: 8px 20px">我们会在 1-2 个工作日内回复，回复结果可在“意见反馈”中查看</div>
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
import { feedbackCategory } from '@/utils/dict'

const router = useRouter()
const submitting = ref(false)
const fileList = ref([])
const imageUrls = ref([])
const form = reactive({ category: '1', title: '', content: '' })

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
    imageUrls.value.push(res.fileName)
  }).catch(() => {
    file.status = 'failed'
    file.message = '上传失败'
  })
}

function onSubmit() {
  submitting.value = true
  request({
    url: '/mobile/feedback',
    method: 'post',
    data: {
      category: form.category,
      title: form.title,
      content: form.content,
      images: imageUrls.value.join(',')
    }
  }).then(() => {
    showToast('提交成功')
    router.replace('/feedback')
  }).catch(() => {}).finally(() => {
    submitting.value = false
  })
}
</script>

<style scoped>
.chips {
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
</style>
