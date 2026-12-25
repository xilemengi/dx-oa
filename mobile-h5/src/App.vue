<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* {
  box-sizing: border-box;
}
body {
  margin: 0;
  background: #f5f6fa;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica, 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
}
.page {
  padding-bottom: 60px;
  min-height: 100vh;
}
.text-pre {
  white-space: pre-wrap;
  word-break: break-all;
}
.muted {
  color: #999;
  font-size: 12px;
}
</style>
