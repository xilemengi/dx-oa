<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="反馈人" prop="nickName">
        <el-input v-model="queryParams.nickName" placeholder="请输入反馈人姓名" clearable style="width: 160px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="queryParams.category" placeholder="分类" clearable style="width: 140px">
          <el-option v-for="dict in oa_feedback_category" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px">
          <el-option v-for="dict in oa_feedback_status" :key="dict.value" :label="dict.label" :value="dict.value" />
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

    <el-table v-loading="loading" :data="feedbackList">
      <el-table-column label="反馈人" align="center" prop="nickName" width="90" />
      <el-table-column label="部门" align="center" prop="deptName" width="130" :show-overflow-tooltip="true" />
      <el-table-column label="分类" align="center" width="90">
        <template #default="scope">
          <dict-tag :options="oa_feedback_category" :value="scope.row.category" />
        </template>
      </el-table-column>
      <el-table-column label="标题" align="center" prop="title" width="200" :show-overflow-tooltip="true" />
      <el-table-column label="内容" align="center" prop="content" :show-overflow-tooltip="true" />
      <el-table-column label="图片" align="center" width="120">
        <template #default="scope">
          <el-image v-if="scope.row.images" :src="scope.row.images.split(',')[0]" :preview-src-list="scope.row.images.split(',')" preview-teleported fit="cover" style="width: 60px; height: 40px" />
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="85">
        <template #default="scope">
          <dict-tag :options="oa_feedback_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="提交时间" align="center" prop="createTime" width="150">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button v-if="scope.row.status === '0'" link type="primary" icon="ChatDotRound" @click="handleReply(scope.row)" v-hasPermi="['oa:feedback:reply']">回复</el-button>
          <el-button v-if="scope.row.status === '1'" link type="primary" icon="CircleClose" @click="handleClose(scope.row)" v-hasPermi="['oa:feedback:reply']">关闭</el-button>
          <el-button link type="primary" icon="View" @click="handleView(scope.row)" v-hasPermi="['oa:feedback:query']">详情</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['oa:feedback:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 回复对话框 -->
    <el-dialog title="回复反馈" v-model="replyOpen" width="560px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="反馈内容">
          <div style="white-space: pre-wrap">{{ current.content }}</div>
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容（员工手机端可见）" maxlength="1000" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitReply">提 交</el-button>
          <el-button @click="replyOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="反馈详情" v-model="viewOpen" width="600px" append-to-body>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="反馈人">{{ viewRow.nickName }}（{{ viewRow.deptName }}）</el-descriptions-item>
        <el-descriptions-item label="分类">
          <dict-tag :options="oa_feedback_category" :value="viewRow.category" />
        </el-descriptions-item>
        <el-descriptions-item label="标题">{{ viewRow.title }}</el-descriptions-item>
        <el-descriptions-item label="内容">
          <div style="white-space: pre-wrap">{{ viewRow.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="图片">
          <el-image v-for="(img, i) in (viewRow.images || '').split(',').filter(Boolean)" :key="i" :src="img" :preview-src-list="(viewRow.images || '').split(',').filter(Boolean)" preview-teleported fit="cover" style="width: 80px; height: 60px; margin-right: 8px" />
          <span v-if="!viewRow.images">无</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <dict-tag :options="oa_feedback_status" :value="viewRow.status" />
        </el-descriptions-item>
        <el-descriptions-item label="回复">
          <div style="white-space: pre-wrap">{{ viewRow.replyContent || '—' }}</div>
          <div v-if="viewRow.replyTime" style="color: #999; font-size: 12px">{{ viewRow.replyBy }} · {{ parseTime(viewRow.replyTime) }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup name="Feedback">
import { listFeedback, getFeedback, replyFeedback, closeFeedback, delFeedback } from "@/api/oa/feedback";

const { proxy } = getCurrentInstance();
const { oa_feedback_category, oa_feedback_status } = proxy.useDict("oa_feedback_category", "oa_feedback_status");

const feedbackList = ref([]);
const replyOpen = ref(false);
const viewOpen = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const current = ref({});
const viewRow = ref({});
const replyContent = ref("");

const data = reactive({
  queryParams: { pageNum: 1, pageSize: 20, nickName: undefined, category: undefined, status: undefined }
});

const { queryParams } = toRefs(data);

function getList() {
  loading.value = true;
  listFeedback(queryParams.value).then(res => {
    feedbackList.value = res.rows;
    total.value = res.total;
    loading.value = false;
  });
}

function handleReply(row) {
  current.value = row;
  replyContent.value = "";
  replyOpen.value = true;
}

function submitReply() {
  if (!replyContent.value) {
    proxy.$modal.msgWarning("回复内容不能为空");
    return;
  }
  replyFeedback({ feedbackId: current.value.feedbackId, replyContent: replyContent.value }).then(() => {
    proxy.$modal.msgSuccess("回复成功");
    replyOpen.value = false;
    getList();
  });
}

function handleClose(row) {
  proxy.$modal.confirm("确认关闭该反馈？").then(() => {
    return closeFeedback(row.feedbackId);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("已关闭");
  }).catch(() => {});
}

function handleView(row) {
  getFeedback(row.feedbackId).then(res => {
    viewRow.value = res.data;
    viewOpen.value = true;
  });
}

function handleDelete(row) {
  proxy.$modal.confirm("是否确认删除该反馈？").then(() => {
    return delFeedback(row.feedbackId);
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
