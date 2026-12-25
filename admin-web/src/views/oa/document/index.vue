<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入标题" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="类型" prop="docType">
        <el-select v-model="queryParams.docType" placeholder="类型" clearable style="width: 140px">
          <el-option v-for="dict in oa_document_type" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px">
          <el-option v-for="dict in oa_document_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['oa:document:add']">新增</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="documentList">
      <el-table-column label="标题" align="center" prop="title" :show-overflow-tooltip="true" />
      <el-table-column label="类型" align="center" width="80">
        <template #default="scope">
          <dict-tag :options="oa_document_type" :value="scope.row.docType" />
        </template>
      </el-table-column>
      <el-table-column label="可见范围" align="center" width="100">
        <template #default="scope">
          <span>{{ scope.row.scope === '0' ? '全员' : '指定部门' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="附件" align="center" width="160">
        <template #default="scope">
          <el-link v-if="scope.row.fileUrl" type="primary" :href="scope.row.fileUrl" target="_blank" :download="scope.row.fileName">{{ scope.row.fileName || '下载' }}</el-link>
          <span v-else>—</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="85">
        <template #default="scope">
          <dict-tag :options="oa_document_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="已读" align="center" prop="readCount" width="70" />
      <el-table-column label="下载" align="center" prop="downloadCount" width="70" />
      <el-table-column label="发布人" align="center" prop="publishNickName" width="90" />
      <el-table-column label="发布时间" align="center" prop="publishTime" width="150">
        <template #default="scope">
          <span>{{ parseTime(scope.row.publishTime) || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="230" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button v-if="scope.row.status !== '1'" link type="primary" icon="Promotion" @click="handlePublish(scope.row)" v-hasPermi="['oa:document:edit']">发布</el-button>
          <el-button v-if="scope.row.status === '1'" link type="warning" icon="BottomLeft" @click="handleWithdraw(scope.row)" v-hasPermi="['oa:document:edit']">撤回</el-button>
          <el-button link type="primary" icon="User" @click="handleReadUsers(scope.row)" v-hasPermi="['oa:document:list']">已读</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['oa:document:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['oa:document:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改对话框 -->
    <el-dialog :title="title" v-model="open" width="720px" append-to-body>
      <el-form ref="documentRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="类型" prop="docType">
          <el-select v-model="form.docType" placeholder="请选择类型" style="width: 200px">
            <el-option v-for="dict in oa_document_type" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="可见范围" prop="scope">
          <el-radio-group v-model="form.scope">
            <el-radio value="0">全员</el-radio>
            <el-radio value="1">指定部门</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.scope === '1'" label="选择部门" prop="deptIds">
          <el-tree-select
            v-model="form.deptIdList"
            :data="deptOptions"
            multiple
            show-checkbox
            :props="{ value: 'id', label: 'label', children: 'children' }"
            value-key="id"
            placeholder="请选择可见部门"
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="附件" prop="fileUrl">
          <file-upload v-model="form.fileUrl" :limit="1" :file-size="20" />
          <div style="color: #999; font-size: 12px">支持常规格式，单个文件不超过 20MB</div>
        </el-form-item>
        <el-form-item label="正文内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入正文内容（员工手机端阅读）" maxlength="5000" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="submitForm('0')">存草稿</el-button>
          <el-button type="primary" @click="submitForm('1')">保存并发布</el-button>
          <el-button @click="open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 已读人员对话框 -->
    <el-dialog :title="'已读人员 - ' + readRow.title" v-model="readOpen" width="560px" append-to-body>
      <el-table v-loading="readLoading" :data="readUsers" height="360">
        <el-table-column label="姓名" align="center" prop="nickName" />
        <el-table-column label="部门" align="center" prop="deptName" />
        <el-table-column label="阅读时间" align="center" prop="readTime" width="180">
          <template #default="scope">
            <span>{{ parseTime(scope.row.readTime) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup name="Document">
import { listDocument, getDocument, addDocument, updateDocument, publishDocument, withdrawDocument, delDocument, listReadUsers } from "@/api/oa/document";
import { deptTreeSelect } from "@/api/system/user";

const { proxy } = getCurrentInstance();
const { oa_document_type, oa_document_status } = proxy.useDict("oa_document_type", "oa_document_status");

const documentList = ref([]);
const deptOptions = ref([]);
const readUsers = ref([]);
const readRow = ref({});
const readOpen = ref(false);
const readLoading = ref(false);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const title = ref("");

const data = reactive({
  form: {},
  queryParams: { pageNum: 1, pageSize: 20, title: undefined, docType: undefined, status: undefined },
  rules: {
    title: [{ required: true, message: "标题不能为空", trigger: "blur" }]
  }
});

const { queryParams, form, rules } = toRefs(data);

function getList() {
  loading.value = true;
  listDocument(queryParams.value).then(res => {
    documentList.value = res.rows;
    total.value = res.total;
    loading.value = false;
  });
}

function getDeptTree() {
  deptTreeSelect().then(res => {
    deptOptions.value = res.data;
  });
}

function reset() {
  form.value = {
    documentId: null, title: null, docType: "1", content: null, fileUrl: null,
    fileName: null, fileSize: null, scope: "0", deptIdList: [], status: "0"
  };
  proxy.resetForm("documentRef");
}

function handleAdd() {
  reset();
  open.value = true;
  title.value = "新增文件通知";
}

function handleUpdate(row) {
  reset();
  getDocument(row.documentId).then(res => {
    const d = res.data;
    form.value = {
      documentId: d.documentId,
      title: d.title,
      docType: d.docType,
      content: d.content,
      fileUrl: d.fileUrl || null,
      scope: d.scope || "0",
      deptIdList: d.deptIds ? d.deptIds.split(",").map(Number) : [],
      status: d.status
    };
    open.value = true;
    title.value = "修改文件通知";
  });
}

function submitForm(status) {
  proxy.$refs["documentRef"].validate(valid => {
    if (valid) {
      form.value.status = status;
      form.value.deptIds = form.value.scope === "1" ? (form.value.deptIdList || []).join(",") : null;
      if (form.value.documentId != null) {
        updateDocument(form.value).then(() => {
          proxy.$modal.msgSuccess(status === "1" ? "已发布" : "已保存草稿");
          open.value = false;
          getList();
        });
      } else {
        addDocument(form.value).then(() => {
          proxy.$modal.msgSuccess(status === "1" ? "发布成功，员工手机端已可见" : "已保存草稿");
          open.value = false;
          getList();
        });
      }
    }
  });
}

function handlePublish(row) {
  proxy.$modal.confirm("确认发布\"" + row.title + "\"？发布后员工手机端可见").then(() => {
    return publishDocument([row.documentId]);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("发布成功");
  }).catch(() => {});
}

function handleWithdraw(row) {
  proxy.$modal.confirm("确认撤回\"" + row.title + "\"？撤回后员工手机端不可见").then(() => {
    return withdrawDocument([row.documentId]);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("已撤回");
  }).catch(() => {});
}

function handleDelete(row) {
  proxy.$modal.confirm('是否确认删除"' + row.title + '"？').then(() => {
    return delDocument(row.documentId);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

function handleReadUsers(row) {
  readRow.value = row;
  readOpen.value = true;
  readLoading.value = true;
  listReadUsers({ documentId: row.documentId }).then(res => {
    readUsers.value = res.rows;
    readLoading.value = false;
  });
}

function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

getDeptTree();
getList();
</script>
