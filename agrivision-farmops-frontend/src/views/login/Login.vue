<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { Crop, Lock, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: '123456',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await authStore.login({
      username: form.username,
      password: form.password,
    })

    const redirect = (route.query.redirect as string) || '/dashboard'
    router.push(redirect)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-panel">
      <section class="login-brand">
        <div class="brand-icon">
          <el-icon :size="36"><Crop /></el-icon>
        </div>
        <h1>AgriVision-FarmOps</h1>
        <p>智能番茄病害诊断与农事协同管理平台</p>
        <ul>
          <li>前后端分离架构</li>
          <li>JWT 安全认证</li>
          <li>RBAC 权限体系</li>
        </ul>
      </section>

      <section class="login-form-card">
        <h2>欢迎登录</h2>
        <p class="hint">默认账号：admin / 123456</p>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
              :prefix-icon="Lock"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
              登录
            </el-button>
          </el-form-item>
        </el-form>
      </section>
    </div>
  </div>
</template>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background:
    radial-gradient(circle at 20% 20%, rgba(81, 207, 102, 0.18), transparent 30%),
    radial-gradient(circle at 80% 0%, rgba(47, 158, 68, 0.12), transparent 25%),
    linear-gradient(135deg, #f8fbf9 0%, #edf7f0 100%);
}

.login-panel {
  width: min(960px, 100%);
  display: grid;
  grid-template-columns: 1.1fr 1fr;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(27, 67, 50, 0.12);
}

.login-brand {
  padding: 48px 40px;
  background: linear-gradient(160deg, #1b4332 0%, #2f9e44 100%);
  color: #fff;

  h1 {
    margin: 18px 0 8px;
    font-size: 28px;
  }

  p {
    margin: 0 0 24px;
    opacity: 0.9;
  }

  ul {
    margin: 0;
    padding-left: 18px;
    line-height: 1.9;
    opacity: 0.92;
  }
}

.brand-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  background: rgba(255, 255, 255, 0.14);
}

.login-form-card {
  padding: 48px 40px;

  h2 {
    margin: 0 0 8px;
    font-size: 24px;
  }

  .hint {
    margin: 0 0 28px;
    color: var(--av-text-secondary);
    font-size: 13px;
  }
}

.login-btn {
  width: 100%;
  height: 42px;
  background: var(--av-primary);
  border-color: var(--av-primary);

  &:hover {
    background: var(--av-primary-light);
    border-color: var(--av-primary-light);
  }
}

@media (max-width: 860px) {
  .login-panel {
    grid-template-columns: 1fr;
  }

  .login-brand {
    display: none;
  }
}
</style>
