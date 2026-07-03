<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

function goHome() {
  router.push('/dashboard')
}

function goLogin() {
  router.push('/login')
}
</script>

<template>
  <div class="not-found">
    <div class="content page-card">
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在。</p>
      <div class="actions">
        <el-button type="primary" @click="goHome">返回首页</el-button>
        <el-button @click="goLogin">返回登录</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.not-found {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background: var(--av-bg);
}

.content {
  width: min(480px, 100%);
  text-align: center;

  h1 {
    margin: 0;
    font-size: 72px;
    color: var(--av-primary);
  }

  p {
    margin: 12px 0 24px;
    color: var(--av-text-secondary);
  }
}

.actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}
</style>
