<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="薪酬月份">
        <el-date-picker v-model="queryParams.salaryMonth" type="month" value-format="YYYY-MM" placeholder="选择月份" clearable style="width: 160px" />
      </el-form-item>
      <el-form-item label="员工姓名" prop="nickName">
        <el-input v-model="queryParams.nickName" placeholder="请输入员工姓名" clearable style="width: 160px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="发布状态" clearable style="width: 140px">
          <el-option v-for="dict in oa_salary_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['oa:salary:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Upload" @click="importOpen = true" v-hasPermi="['oa:salary:import']">Excel导入</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Promotion" :disabled="multiple" @click="handlePublish(ids)" v-hasPermi="['oa:salary:publish']">发布选中</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Promotion" :disabled="!queryParams.salaryMonth" @click="handlePublishMonth" v-hasPermi="['oa:salary:publish']">发布当月全部</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Download" @click="handleExport" v-hasPermi="['oa:salary:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="salaryList" @selection-change="handleSelectionChange" show-summary :summary-method="getSummaries">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="月份" align="center" prop="salaryMonth" width="90" />
      <el-table-column label="工号" align="center" prop="jobNo" width="90" />
      <el-table-column label="姓名" align="center" prop="nickName" width="90" />
      <el-table-column label="部门" align="center" prop="deptName" width="120" :show-overflow-tooltip="true" />
      <el-table-column label="基本工资" align="center" prop="baseSalary" width="95" />
      <el-table-column label="岗位工资" align="center" prop="postSalary" width="95" />
      <el-table-column label="加班费" align="center" prop="overtimePay" width="90" />
      <el-table-column label="奖金" align="center" prop="bonus" width="85" />
      <el-table-column label="补贴" align="center" prop="allowance" width="85" />
      <el-table-column label="社保" align="center" prop="socialInsurance" width="90" />
      <el-table-column label="公积金" align="center" prop="housingFund" width="90" />
      <el-table-column label="个税" align="center" prop="tax" width="85" />
      <el-table-column label="其他扣款" align="center" prop="otherDeduction" width="90" />
      <el-table-column label="实发工资" align="center" prop="netPay" width="100">
        <template #default="scope">
          <span style="font-weight: bold">{{ scope.row.netPay }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="85">
        <template #default="scope">
          <dict-tag :options="oa_salary_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['oa:salary:edit']">修改</el-button>
          <el-button v-if="scope.row.status === '1'" link type="warning" icon="BottomLeft" @click="handleUnpublish(scope.row)" v-hasPermi="['oa:salary:publish']">撤回</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['oa:salary:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <!-- 添加或修改薪酬对话框 -->
    <el-dialog :title="title" v-model="open" width="800px" append-to-body>
      <el-form ref="salaryRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="员工工号" prop="jobNo">
              <el-input v-model="form.jobNo" placeholder="请输入员工工号" :disabled="form.salaryId != null" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="员工姓名">
              <el-input v-model="form.nickName" placeholder="保存后自动带出" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="薪酬月份" prop="salaryMonth">
              <el-date-picker v-model="form.salaryMonth" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 100%" :disabled="form.salaryId != null" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="基本工资" prop="baseSalary">
              <el-input-number v-model="form.baseSalary" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="岗位工资" prop="postSalary">
              <el-input-number v-model="form.postSalary" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="加班费" prop="overtimePay">
              <el-input-number v-model="form.overtimePay" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="奖金" prop="bonus">
              <el-input-number v-model="form.bonus" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="补贴" prop="allowance">
              <el-input-number v-model="form.allowance" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="其他应发" prop="otherAdd">
              <el-input-number v-model="form.otherAdd" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="个人社保" prop="socialInsurance">
              <el-input-number v-model="form.socialInsurance" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="个人公积金" prop="housingFund">
              <el-input-number v-model="form.housingFund" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="个人所得税" prop="tax">
              <el-input-number v-model="form.tax" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="其他扣款" prop="otherDeduction">
              <el-input-number v-model="form.otherDeduction" :min="0" :precision="2" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-form-item label="扣款说明" prop="deductionNote">
              <el-input v-model="form.deductionNote" placeholder="扣款说明" maxlength="200" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="实发工资">
              <span style="font-size: 18px; font-weight: bold">{{ netPreview }}</span>
              <span style="color: #999; margin-left: 8px">（自动计算：应发合计 - 扣款合计）</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" placeholder="备注（员工端可见）" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="open = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog title="薪酬Excel导入" v-model="importOpen" width="480px" append-to-body>
      <el-form label-width="90px">
        <el-form-item label="薪酬月份">
          <el-date-picker v-model="importMonth" type="month" value-format="YYYY-MM" placeholder="选择导入月份" style="width: 100%" />
        </el-form-item>
        <el-form-item label="Excel文件">
          <input type="file" accept=".xlsx,.xls" ref="importFileRef" />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" plain icon="Download" @click="handleImportTemplate">下载导入模板</el-button>
          <span style="color: #999; margin-left: 8px">模板按“工号”匹配员工，同月同员工重复导入将覆盖</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="importLoading" @click="handleImport">开始导入</el-button>
          <el-button @click="importOpen = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Salary">
import { listSalary, getSalary, addSalary, updateSalary, delSalary, publishSalary, publishSalaryMonth, unpublishSalary } from "@/api/oa/salary";
import request from "@/utils/request";

const { proxy } = getCurrentInstance();
const { oa_salary_status } = proxy.useDict("oa_salary_status");

const salaryList = ref([]);
const open = ref(false);
const importOpen = ref(false);
const importMonth = ref(null);
const importLoading = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const ids = ref([]);
const multiple = ref(true);
const currentUserName = ref("");

const salaryFields = ["baseSalary", "postSalary", "overtimePay", "bonus", "allowance", "otherAdd", "socialInsurance", "housingFund", "tax", "otherDeduction", "netPay"];

const data = reactive({
  form: {},
  queryParams: { pageNum: 1, pageSize: 20, salaryMonth: undefined, nickName: undefined, status: undefined },
  rules: {
    salaryMonth: [{ required: true, message: "薪酬月份不能为空", trigger: "blur" }],
    jobNo: [{ required: true, message: "员工工号不能为空", trigger: "blur" }]
  }
});

const { queryParams, form, rules } = toRefs(data);


/** 实发工资预览 */
const netPreview = computed(() => {
  const n = k => Number(form.value[k]) || 0;
  const gross = n("baseSalary") + n("postSalary") + n("overtimePay") + n("bonus") + n("allowance") + n("otherAdd");
  const deduct = n("socialInsurance") + n("housingFund") + n("tax") + n("otherDeduction");
  return Math.round((gross - deduct) * 100) / 100;
});

/** 表格合计行 */
function getSummaries(param) {
  const { columns } = param;
  const sums = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = "合计";
      return;
    }
    if (salaryFields.includes(column.property)) {
      const values = param.data.map(item => Number(item[column.property]) || 0);
      sums[index] = Math.round(values.reduce((prev, curr) => prev + curr, 0) * 100) / 100;
    } else {
      sums[index] = "";
    }
  });
  return sums;
}

/** 查询薪酬列表 */
function getList() {
  loading.value = true;
  listSalary(queryParams.value).then(res => {
    salaryList.value = res.rows;
    total.value = res.total;
    loading.value = false;
  });
}

function reset() {
  form.value = {
    salaryId: null, userId: null, nickName: "", salaryMonth: queryParams.value.salaryMonth,
    baseSalary: 0, postSalary: 0, overtimePay: 0, bonus: 0, allowance: 0, otherAdd: 0,
    socialInsurance: 0, housingFund: 0, tax: 0, otherDeduction: 0, deductionNote: null, remark: null
  };
  proxy.resetForm("salaryRef");
}

function handleAdd() {
  reset();
  open.value = true;
  title.value = "新增薪酬";
}

function handleUpdate(row) {
  reset();
  getSalary(row.salaryId).then(res => {
    form.value = res.data;
    open.value = true;
    title.value = "修改薪酬";
  });
}

function submitForm() {
  proxy.$refs["salaryRef"].validate(valid => {
    if (valid) {
      if (form.value.salaryId != null) {
        updateSalary(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addSalary(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功");
          open.value = false;
          getList();
        });
      }
    }
  });
}

function handlePublish(salaryIds) {
  proxy.$modal.confirm("确认发布选中的 " + salaryIds.length + " 条薪酬记录？发布后员工手机端即可查看").then(() => {
    return publishSalary(salaryIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("发布成功");
  }).catch(() => {});
}

function handlePublishMonth() {
  proxy.$modal.confirm("确认发布 " + queryParams.value.salaryMonth + " 月全部薪酬记录？").then(() => {
    return publishSalaryMonth(queryParams.value.salaryMonth);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("发布成功");
  }).catch(() => {});
}

function handleDelete(row) {
  proxy.$modal.confirm("是否确认删除该薪酬记录？").then(() => {
    return delSalary(row.salaryId);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

function handleExport() {
  proxy.download("oa/salary/export", { ...queryParams.value }, `salary_${new Date().getTime()}.xlsx`);
}

function handleImportTemplate() {
  proxy.download("oa/salary/importTemplate", {}, `salary_template_${new Date().getTime()}.xlsx`);
}

function handleImport() {
  if (!importMonth.value) {
    proxy.$modal.msgWarning("请先选择薪酬月份");
    return;
  }
  const fileEl = proxy.$refs["importFileRef"];
  if (!fileEl || !fileEl.files || !fileEl.files[0]) {
    proxy.$modal.msgWarning("请选择 Excel 文件");
    return;
  }
  const formData = new FormData();
  formData.append("file", fileEl.files[0]);
  formData.append("salaryMonth", importMonth.value);
  importLoading.value = true;
  request({
    url: "/oa/salary/importData",
    method: "post",
    data: formData,
    headers: { "Content-Type": "multipart/form-data" }
  }).then(res => {
    const d = res.data;
    importLoading.value = false;
    if (d.fail > 0) {
      proxy.$alert("成功 " + d.success + " 条，失败 " + d.fail + " 条。" + d.message, "导入结果", { dangerouslyUseHTMLString: true });
    } else {
      proxy.$modal.msgSuccess("导入成功 " + d.success + " 条");
    }
    importOpen.value = false;
    getList();
  }).catch(() => {
    importLoading.value = false;
  });
}

/** 撤回发布 */
function handleUnpublish(row) {
  proxy.$modal.confirm("确认撤回 " + row.nickName + " " + row.salaryMonth + " 的工资条？撤回后员工端不可见").then(() => {
    return unpublishSalary([row.salaryId]);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("已撤回");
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

/** 多选 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.salaryId);
  multiple.value = !selection.length;
}

const title = ref("");

getList();
</script>
