<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="部门" prop="deptId">
        <el-tree-select
          v-model="queryParams.deptId"
          :data="deptOptions"
          :props="{ value: 'id', label: 'label', children: 'children' }"
          value-key="id"
          placeholder="请选择部门"
          check-strictly
          style="width: 200px"
        />
      </el-form-item>
      <el-form-item label="姓名" prop="nickName">
        <el-input v-model="queryParams.nickName" placeholder="请输入员工姓名" clearable style="width: 160px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="账号" prop="userName">
        <el-input v-model="queryParams.userName" placeholder="请输入登录账号" clearable style="width: 160px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="员工状态" clearable style="width: 140px">
          <el-option v-for="dict in sys_normal_disable" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['oa:employee:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="Sort" @click="toggleExpandAll">展开/折叠</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['oa:employee:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-if="refreshTable" v-loading="loading" :data="employeeList" row-key="userId" :default-expand-all="isExpandAll" :tree-props="{ children: 'children', hasChildren: 'hasChildren' }">
      <el-table-column label="工号" align="center" prop="jobNo" width="100" />
      <el-table-column label="姓名" align="center" prop="nickName" width="100" :show-overflow-tooltip="true" />
      <el-table-column label="登录账号" align="center" prop="userName" width="110" :show-overflow-tooltip="true" />
      <el-table-column label="部门" align="center" prop="dept.deptName" width="140" :show-overflow-tooltip="true" />
      <el-table-column label="岗位" align="center" prop="positionName" width="110" />
      <el-table-column label="用工类型" align="center" width="90">
        <template #default="scope">
          <dict-tag :options="oa_employment_type" :value="scope.row.employmentType" />
        </template>
      </el-table-column>
      <el-table-column label="入职日期" align="center" prop="hireDate" width="110">
        <template #default="scope">
          <span>{{ parseTime(scope.row.hireDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="手机号" align="center" prop="phonenumber" width="120" />
      <el-table-column label="状态" align="center" width="80">
        <template #default="scope">
          <dict-tag :options="sys_normal_disable" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="120">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['oa:employee:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['oa:employee:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加或修改员工对话框 -->
    <el-dialog :title="title" v-model="open" width="700px" append-to-body>
      <el-form ref="employeeRef" :model="form" :rules="rules" label-width="90px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="工号" prop="jobNo">
              <el-input v-model="form.jobNo" placeholder="请输入工号" maxlength="30" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属部门" prop="deptId">
              <el-tree-select v-model="form.deptId" :data="deptOptions" :props="{ value: 'id', label: 'label', children: 'children' }" value-key="id" placeholder="请选择所属部门" check-strictly style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="登录账号" prop="userName">
              <el-input v-model="form.userName" placeholder="请输入登录账号（手机端使用）" maxlength="30" :disabled="form.userId != null" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="员工姓名" prop="nickName">
              <el-input v-model="form.nickName" placeholder="请输入员工姓名" maxlength="30" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phonenumber">
              <el-input v-model="form.phonenumber" placeholder="请输入手机号" maxlength="11" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位" prop="positionName">
              <el-input v-model="form.positionName" placeholder="请输入岗位" maxlength="50" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="用工类型" prop="employmentType">
              <el-select v-model="form.employmentType" placeholder="请选择用工类型" style="width: 100%">
                <el-option v-for="dict in oa_employment_type" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期" prop="hireDate">
              <el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择入职日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="性别" prop="sex">
              <el-select v-model="form.sex" placeholder="请选择性别" style="width: 100%">
                <el-option v-for="dict in sys_user_sex" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio v-for="dict in sys_normal_disable" :key="dict.value" :value="dict.value">{{ dict.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="角色" prop="roleIds">
              <el-select v-model="form.roleIds" multiple placeholder="默认为外包员工" style="width: 100%">
                <el-option v-for="item in roleOptions" :key="item.roleId" :label="item.roleName" :value="item.roleId" :disabled="item.status == '1'" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.userId == null">
          <el-col :span="24">
            <el-form-item label="初始密码">
              <el-input value="123456" disabled placeholder="默认初始密码 123456，员工可在手机端修改" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Employee">
import { listEmployee, getEmployee, addEmployee, updateEmployee, delEmployee } from "@/api/oa/employee";
import { deptTreeSelect } from "@/api/system/user";
import { listRole } from "@/api/system/role";
import { parseTime } from "@/utils/ruoyi";

const { proxy } = getCurrentInstance();
const { sys_normal_disable, sys_user_sex, oa_employment_type } = proxy.useDict("sys_normal_disable", "sys_user_sex", "oa_employment_type");

const employeeList = ref([]);
const deptOptions = ref([]);
const roleOptions = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const title = ref("");
const isExpandAll = ref(true);
const refreshTable = ref(true);

const data = reactive({
  form: {},
  queryParams: { pageNum: 1, pageSize: 100, userName: undefined, nickName: undefined, status: undefined, deptId: undefined },
  rules: {
    userName: [{ required: true, message: "登录账号不能为空", trigger: "blur" }],
    nickName: [{ required: true, message: "员工姓名不能为空", trigger: "blur" }],
    jobNo: [{ required: true, message: "工号不能为空", trigger: "blur" }],
    deptId: [{ required: true, message: "所属部门不能为空", trigger: "blur" }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** 查询员工列表（树形按部门展示） */
function getList() {
  loading.value = true;
  listEmployee(queryParams.value).then(res => {
    employeeList.value = proxy.handleTree(res.rows, "userId");
    loading.value = false;
  });
}

/** 查询部门下拉树结构 */
function getDeptTree() {
  deptTreeSelect().then(res => {
    deptOptions.value = res.data;
  });
}

/** 查询角色列表（供表单选择） */
function getRoles() {
  listRole({ pageNum: 1, pageSize: 100 }).then(res => {
    roleOptions.value = res.rows;
  });
}

function toggleExpandAll() {
  refreshTable.value = false;
  isExpandAll.value = !isExpandAll.value;
  nextTick(() => { refreshTable.value = true; });
}

/** 表单重置 */
function reset() {
  form.value = {
    userId: null, jobNo: null, deptId: null, userName: null, nickName: null,
    phonenumber: null, positionName: null, employmentType: "1", hireDate: null,
    sex: "0", status: "0", roleIds: [], remark: null
  };
  proxy.resetForm("employeeRef");
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "新增员工";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  getEmployee(row.userId).then(res => {
    const data = res.data || {};
    form.value = {
      userId: data.userId,
      jobNo: data.jobNo,
      deptId: data.deptId,
      userName: data.userName,
      nickName: data.nickName,
      phonenumber: data.phonenumber,
      positionName: data.positionName,
      employmentType: data.employmentType || "1",
      hireDate: data.hireDate,
      sex: data.sex,
      status: data.status,
      roleIds: (data.roles || []).map(r => r.roleId),
      remark: data.remark
    };
    open.value = true;
    title.value = "修改员工";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["employeeRef"].validate(valid => {
    if (valid) {
      if (form.value.userId != null) {
        updateEmployee(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          getList();
        });
      } else {
        addEmployee(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功，初始密码为 123456");
          open.value = false;
          getList();
        });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const userIds = row.userId;
  proxy.$modal.confirm('是否确认删除员工"' + row.nickName + '"？删除后其手机端账号同时失效').then(() => {
    return delEmployee(userIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess("删除成功");
  }).catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download("oa/employee/export", { ...queryParams.value }, `employee_${new Date().getTime()}.xlsx`);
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
getRoles();
getList();
</script>
