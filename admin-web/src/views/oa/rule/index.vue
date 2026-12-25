<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <span>考勤规则（全公司统一班次）</span>
      </template>
      <el-form ref="ruleRef" :model="form" :rules="rules" label-width="120px" style="max-width: 620px">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="form.ruleName" placeholder="如：标准班次" maxlength="50" />
        </el-form-item>
        <el-form-item label="上班时间" prop="workStart">
          <el-time-select v-model="form.workStart" start="06:00" end="12:00" step="00:05" placeholder="选择上班时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="下班时间" prop="workEnd">
          <el-time-select v-model="form.workEnd" start="16:00" end="23:00" step="00:05" placeholder="选择下班时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="迟到容忍分钟" prop="lateGraceMinutes">
          <el-input-number v-model="form.lateGraceMinutes" :min="0" :max="120" /> 超过上班时间该时长后打卡记为迟到
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="备注" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm" v-hasPermi="['oa:rule:edit']">保存规则</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup name="AttendanceRule">
import { getRule, updateRule } from "@/api/oa/attendance";

const { proxy } = getCurrentInstance();

const form = ref({});
const rules = {
  ruleName: [{ required: true, message: "规则名称不能为空", trigger: "blur" }],
  workStart: [{ required: true, message: "上班时间不能为空", trigger: "blur" }],
  workEnd: [{ required: true, message: "下班时间不能为空", trigger: "blur" }]
};

function getDetail() {
  getRule().then(res => {
    form.value = res.data || {};
  });
}

function submitForm() {
  proxy.$refs["ruleRef"].validate(valid => {
    if (valid) {
      updateRule(form.value).then(() => {
        proxy.$modal.msgSuccess("保存成功");
      });
    }
  });
}

getDetail();
</script>
