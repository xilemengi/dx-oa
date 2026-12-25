<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="员工姓名" prop="nickName">
        <el-input v-model="queryParams.nickName" placeholder="请输入员工姓名" clearable style="width: 160px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="考勤日期">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 240px"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="考勤状态" clearable style="width: 140px">
          <el-option v-for="dict in oa_attendance_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['oa:attendance:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="recordList">
      <el-table-column label="日期" align="center" prop="workDate" width="110">
        <template #default="scope">
          <span>{{ parseTime(scope.row.workDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="员工姓名" align="center" prop="nickName" width="100" />
      <el-table-column label="部门" align="center" prop="deptName" width="140" :show-overflow-tooltip="true" />
      <el-table-column label="上班打卡" align="center" prop="clockIn" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.clockIn) || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="下班打卡" align="center" prop="clockOut" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.clockOut) || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="80">
        <template #default="scope">
          <dict-tag :options="oa_attendance_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="打卡位置" align="center" :show-overflow-tooltip="true">
        <template #default="scope">
          <span>{{ scope.row.clockInLocation || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" />
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['oa:attendance:edit']">补卡/改卡</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['oa:attendance:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 补卡/改卡对话框 -->
    <el-dialog title="补卡 / 改卡" v-model="open" width="560px" append-to-body>
      <el-form ref="recordRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="员工">
          <el-input :value="form.nickName + '（' + (form.deptName || '') + '）'" disabled />
        </el-form-item>
        <el-form-item label="考勤日期" prop="workDate">
          <el-date-picker v-model="form.workDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择考勤日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="上班时间" prop="clockIn">
          <el-date-picker v-model="form.clockIn" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="上班打卡时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="下班时间" prop="clockOut">
          <el-date-picker v-model="form.clockOut" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="下班打卡时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option v-for="dict in oa_attendance_status" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="补卡原因等备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Attendance">
import { listAttendance, getAttendance, updateAttendance, delAttendance } from "@/api/oa/attendance";

const { proxy } = getCurrentInstance();
const { oa_attendance_status } = proxy.useDict("oa_attendance_status");

const recordList = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const dateRange = ref([]);
const total = ref(0);

const data = reactive({
  form: {},
  queryParams: { pageNum: 1, pageSize: 20, nickName: undefined, status: undefined },
  rules: {
    workDate: [{ required: true, message: "考勤日期不能为空", trigger: "blur" }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询打卡记录列表 */
function getList() {
  loading.value = true;
  const params = proxy.addDateRange(queryParams.value, dateRange.value, "Date");
  listAttendance(params).then(res => {
    recordList.value = res.rows;
    total.value = res.total;
    loading.value = false;
  });
}

/** 补卡/改卡 */
function handleUpdate(row) {
  getAttendance(row.recordId).then(res => {
    form.value = res.data;
    open.value = true;
  });
}

/** 提交 */
function submitForm() {
  proxy.$refs["recordRef"].validate(valid => {
    if (valid) {
      updateAttendance(form.value).then(() => {
        proxy.$modal.msgSuccess("保存成功");
        open.value = false;
        getList();
      });
    }
  });
}

/** 删除 */
function handleDelete(row) {
  proxy.$modal.confirm('是否确认删除员工"' + row.nickName + '"在 ' + parseTime(row.workDate, '{y}-{m}-{d}') + ' 的打卡记录？').then(() => {
    return delAttendance(row.recordId);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出 */
function handleExport() {
  proxy.download("oa/attendance/export", { ...proxy.addDateRange(queryParams.value, dateRange.value, "Date") }, `attendance_${new Date().getTime()}.xlsx`);
}

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

function resetQuery() {
  dateRange.value = [];
  proxy.resetForm("queryRef");
  handleQuery();
}

getList();
</script>
