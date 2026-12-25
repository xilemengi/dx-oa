<template>
  <router-view />
</template>

<script setup>
</script>

<style>
/* ===== 全局设计规范 ===== */
:root {
  --oa-brand: #2f6bff;
  --oa-brand-2: #6f9dff;
  --oa-grad: linear-gradient(135deg, #2f6bff, #5c8cff 55%, #7fb0ff);
  --oa-green: #1fc07d;
  --oa-orange: #ff9d4d;
  --oa-red: #f25c5c;
  --oa-purple: #7c5cff;
  --oa-gray: #8a90a0;
  --oa-bg: #f4f6fb;
  --oa-radius: 16px;
  --oa-shadow: 0 8px 24px rgba(47, 107, 255, 0.08);

  /* Vant 主题变量 */
  --van-primary-color: #2f6bff;
  --van-nav-bar-title-font-weight: 600;
  --van-nav-bar-title-text-color: #1a2233;
  --van-cell-vertical-padding: 13px;
}
* {
  box-sizing: border-box;
}
body {
  margin: 0;
  background: var(--oa-bg);
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
}
.page {
  padding-bottom: calc(72px + env(safe-area-inset-bottom));
  min-height: 100vh;
}
.text-pre {
  white-space: pre-wrap;
  word-break: break-all;
}
.muted {
  color: var(--oa-gray);
  font-size: 12px;
}

/* 统一白色卡片 */
.oa-card {
  background: #fff;
  border-radius: var(--oa-radius);
  box-shadow: var(--oa-shadow);
  margin: 12px 16px 0;
  padding: 16px;
}

/* 渐变主按钮（加在 type=primary 的 van-button 上） */
.van-button--primary.grad {
  background: var(--oa-grad);
  border: none;
  box-shadow: 0 8px 18px rgba(47, 107, 255, 0.28);
}

/* 导航栏 */
.van-nav-bar .van-nav-bar__title {
  font-weight: 600;
}

/* 底部标签栏 */
.van-tabbar {
  box-shadow: 0 -6px 20px rgba(15, 34, 74, 0.06);
}
.van-tabbar-item--active {
  color: var(--oa-brand);
  font-weight: 600;
}

/* 圆角单元组 */
.van-cell-group--inset {
  border-radius: var(--oa-radius);
  overflow: hidden;
  box-shadow: var(--oa-shadow);
}
</style>
