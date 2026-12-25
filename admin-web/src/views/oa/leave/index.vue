<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="申请人" prop="nickName">
        <el-input v-model="queryParams.nickName" placeholder="请输入申请人姓名" clearable style="width: 160px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="请假类型" prop="leaveType">
        <el-select v-model="queryParams.leaveType" placeholder="请假类型" clearable style="width: 140px">
          <el-option v-for="dict in oa_leave_type" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="审批状态" clearable style="width: 140px">
          <el-option v-for="dict in oa_leave_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="leaveList">
      <el-table-column label="申请人" align="center" prop="nickName" width="90" />
      <el-table-column label="部门" align="center" prop="deptName" width="130" :show-overflow-tooltip="true" />
      <el-table-column label="类型" align="center" width="80">
        <template #default="scope">
          <dict-tag :options="oa_leave_type" :value="scope.row.leaveType" />
        </template>
      </el-table-column>
      <el-table-column label="开始时间" align="center" prop="startTime" width="140">
        <template #default="scope">
          <span>{{ parseTime(scope.row.startTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="结束时间" align="center" prop="endTime" width="140">
        <template #default="scope">
          <span>{{ parseTime(scope.row.endTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="时长(天)" align="center" prop="duration" width="80" />
      <el-table-column label="事由" align="center" prop="reason" :show-overflow-tooltip="true" />
      <el-table-column label="附件" align="center" width="70">
        <template #default="scope">
          <el-link v-if="scope.row.attachment" type="primary" :href="scope.row.attachment" target="_blank">查看</el-link>
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="90">
        <template #default="scope">
          <dict-tag :options="oa_leave_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="审批人" align="center" prop="approverName" width="90" />
      <el-table-column label="申请时间" align="center" prop="createTime" width="140">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="170" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button v-if="scope.row.status === '0'" link type="primary" icon="Edit" @click="handleApprove(scope.row)" v-hasPermi="['oa:leave:approve']">审批</el-button>
          <el-button link type="primary" icon="View" @click="handleView(scope.row)" v-hasPermi="['oa:leave:query']">详情</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['oa:leave:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 审批对话框 -->
    <el-dialog title="请假审批" v-model="approveOpen" width="520px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="申请人">{{ current.nickName }}（{{ current.deptName }}）</el-form-item>
        <el-form-item label="请假时间">
          {{ parseTime(current.startTime, '{y}-{m}-{d} {h}:{i}') }} 至 {{ parseTime(current.endTime, '{y}-{m}-{d} {h}:{i}') }}，共 {{ current.duration }} 天
        </el-form-item>
        <el-form-item label="事由">{{ current.reason }}</el-form-item>
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveForm.status">
            <el-radio value="1">通过</el-radio>
            <el-radio value="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.approveComment" type="textarea" :rows="3" placeholder="审批意见（驳回时建议说明原因）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitApprove">提 交</el-button>
          <el-button @click="approveOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="请假详情" v-model="viewOpen" width="520px" append-to-body>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="申请人">{{ viewRow.nickName }}</el-descriptions-item>
        <el-descriptions-item label="类型">
          <dict-tag :options="oa_leave_type" :value="viewRow.leaveType" />
        </el-descriptions-item>
        <el-descriptions-item label="请假时间">{{ parseTime(viewRow.startTime, '{y}-{m}-{d} {h}:{i}') }} 至 {{ parseTime(viewRow.endTime, '{y}-{m}-{d} {h}:{i}') }}（{{ viewRow.duration }} 天）</el-descriptions-item>
        <el-descriptions-item label="事由">{{ viewRow.reason }}</el-descriptions-item>
        <el-descriptions-item label="附件">
          <el-link v-if="viewRow.attachment" type="primary" :href="viewRow.attachment" target="_blank">查看附件</el-link>
          <span v-else>无</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <dict-tag :options="oa_leave_status" :value="viewRow.status" />
        </el-descriptions-item>
        <el-descriptions-item label="审批人">{{ viewRow.approverName || '—' }}</el-descriptions-item>
        <el-descriptions-item label="审批意见">{{ viewRow.approveComment || '—' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup name="Leave">
import { listLeave, getLeave, approveLeave, delLeave } from "@/api/oa/leave";

const { proxy } = getCurrentInstance();
const { oa_leave_type, oa_leave_status } = proxy.useDict("oa_leave_type", "oa_leave_status");

const leaveList = ref([]);
const open = ref(false);
const approveOpen = ref(false);
const viewOpen = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const current = ref({});
const viewRow = ref({});
const approveForm = reactive({ status: "1", approveComment: "" });

const data = reactive({
  queryParams: { pageNum: 1, pageSize: 20, nickName: undefined, leaveType: undefined, status: undefined }
});

const { queryParams } = toRefs(data);

/** 查询请假列表 */
function getList() {
  loading.value = true;
  listLeave(queryParams.value).then(res => {
    leaveList.value = res.rows;
    total.value = res.total;
    loading.value = false;
  });
}

/** 审批 */
function handleApprove(row) {
  current.value = row;
  approveForm.status = "1";
  approveForm.approveComment = "";
  approveOpen.value = true;
}

function submitApprove() {
  approveLeave({ leaveId: current.value.leaveId, status: approveForm.status, approveComment: approveForm.approveComment }).then(() => {
    proxy.$modal.msgSuccess(approveForm.status === "1" ? "已通过" : "已驳回");
    approveOpen.value = false;
    getList();
  });
}

/** 详情 */
function handleView(row) {
  getLeave(row.leaveId).then(res => {
    viewRow.value = res.data;
    viewOpen.value = true;
  });
}

/** 删除 */
function handleDelete(row) {
  proxy.$modal.confirm('是否确认删除该请假申请？').then(() => {
    return delLeave(row.leaveId);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

getList();
</script>
