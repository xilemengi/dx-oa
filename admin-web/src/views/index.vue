<template>
  <div class="app-container home">
    <!-- 欢迎卡片 -->
    <el-card shadow="never" class="welcome-card">
      <div class="welcome">
        <div>
          <div class="hello">{{ greeting }}，{{ user.nickName || '管理员' }}</div>
          <div class="muted">欢迎回到{{ companyName }} · {{ today }}</div>
        </div>
        <div class="quick-btns">
          <el-button type="primary" plain icon="User" @click="$router.push('/oa/employee')">员工管理</el-button>
          <el-button type="success" plain icon="Promotion" @click="$router.push('/oa/leave')">请假审批</el-button>
          <el-button type="warning" plain icon="Money" @click="$router.push('/oa/salary')">薪酬管理</el-button>
          <el-button type="info" plain icon="Documentation" @click="$router.push('/oa/document')">发通知</el-button>
        </div>
      </div>
    </el-card>

    <!-- 待办统计 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card" @click="$router.push('/oa/employee')">
          <div class="stat-num">{{ stat.employeeTotal }}</div>
          <div class="stat-label">在职员工</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card warn" @click="$router.push('/oa/leave')">
          <div class="stat-num">{{ stat.pendingLeave }}</div>
          <div class="stat-label">待审批请假</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card danger" @click="$router.push('/oa/feedback')">
          <div class="stat-num">{{ stat.pendingFeedback }}</div>
          <div class="stat-label">待处理反馈</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card info" @click="$router.push('/oa/document')">
          <div class="stat-num">{{ stat.publishedDocs }}</div>
          <div class="stat-label">已发布通知</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新通知 -->
    <el-card shadow="never" class="mt16">
      <template #header>
        <div class="card-head">
          <span>最新通知</span>
          <el-button link type="primary" @click="$router.push('/oa/document')">全部</el-button>
        </div>
      </template>
      <el-empty v-if="notices.length === 0" description="暂无通知" :image-size="60" />
      <div v-for="n in notices" :key="n.documentId" class="notice-item" @click="$router.push('/oa/document')">
        <el-tag size="small" type="primary">{{ docTypeText(n.docType) }}</el-tag>
        <span class="notice-title">{{ n.title }}</span>
        <span class="muted">{{ (n.publishTime || '').slice(0, 16) }}</span>
      </div>
    </el-card>
  </div>
</template>

<script setup name="Index">
import { listEmployee } from "@/api/oa/employee";
import { listLeave } from "@/api/oa/leave";
import { listFeedback } from "@/api/oa/feedback";
import { listDocument } from "@/api/oa/document";
import { getConfigKey } from "@/api/system/config";
import useUserStore from "@/store/modules/user";

const userStore = useUserStore();
const user = computed(() => ({ nickName: userStore.nickName }));
const companyName = ref("");
const notices = ref([]);
const stat = reactive({ employeeTotal: 0, pendingLeave: 0, pendingFeedback: 0, publishedDocs: 0 });

const greeting = computed(() => {
  const h = new Date().getHours();
  if (h < 6) return "凌晨好";
  if (h < 9) return "早上好";
  if (h < 12) return "上午好";
  if (h < 14) return "中午好";
  if (h < 18) return "下午好";
  return "晚上好";
});
const today = computed(() => {
  const d = new Date();
  return d.getFullYear() + "年" + (d.getMonth() + 1) + "月" + d.getDate() + "日 星期" + "日一二三四五六"[d.getDay()];
});

function docTypeText(t) {
  return { "1": "通知", "2": "制度", "3": "文件" }[t] || "通知";
}

onMounted(() => {
  listEmployee({ pageNum: 1, pageSize: 1 }).then(res => { stat.employeeTotal = res.total; }).catch(() => {});
  listLeave({ pageNum: 1, pageSize: 1, status: "0" }).then(res => { stat.pendingLeave = res.total; }).catch(() => {});
  listFeedback({ pageNum: 1, pageSize: 1, status: "0" }).then(res => { stat.pendingFeedback = res.total; }).catch(() => {});
  listDocument({ pageNum: 1, pageSize: 5, status: "1" }).then(res => {
    stat.publishedDocs = res.total;
    notices.value = res.rows;
  }).catch(() => {});
  getConfigKey("oa.company.name").then(res => {
    // configKey 接口的值在 msg 字段（AjaxResult.success(String) 重载），data 为空
    companyName.value = res.msg || res.data || "";
  }).catch(() => {});
});
</script>

<style scoped lang="scss">
.home {
  .welcome-card {
    .welcome {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 12px;
      .hello {
        font-size: 22px;
        font-weight: bold;
        margin-bottom: 6px;
      }
    }
  }
  .stat-row {
    margin-top: 16px;
    .stat-card {
      cursor: pointer;
      text-align: center;
      .stat-num {
        font-size: 32px;
        font-weight: bold;
        color: #1f6fff;
      }
      &.warn .stat-num { color: #ff976a; }
      &.danger .stat-num { color: #f56c6c; }
      &.info .stat-num { color: #909399; }
      .stat-label {
        color: #999;
        margin-top: 4px;
      }
    }
  }
  .mt16 {
    margin-top: 16px;
  }
  .card-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .notice-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 10px 4px;
    border-bottom: 1px solid #f2f3f5;
    cursor: pointer;
    .notice-title {
      flex: 1;
    }
    &:hover {
      background: #f7f8fa;
    }
  }
}
.muted {
  color: #999;
  font-size: 13px;
}
</style>
