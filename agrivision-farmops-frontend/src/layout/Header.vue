<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { ArrowDown, SwitchButton, UserFilled } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const pageTitle = computed(() => (route.meta.title as string) || '工作台')
const displayName = computed(() => authStore.userInfo?.nickname || authStore.userInfo?.username || '用户')
const roles = computed(() => authStore.userInfo?.roles?.join(' / ') || '-')

async function handleLogout() {
  await ElMessageBox.confirm('确定要退出当前账号吗？', '退出登录', {
    type: 'warning',
    confirmButtonText: '退出',
    cancelButtonText: '取消',
  })

  await authStore.logout()
  router.push('/login')
}
</script>

<template>
  <header class="header">
    <div class="header-left">
      <h1>{{ pageTitle }}</h1>
      <span class="subtitle">智能番茄病害诊断与农事协同管理平台</span>
    </div>

    <div class="header-right">
      <el-dropdown trigger="click" @command="(cmd: string) => cmd === 'logout' && handleLogout()">
        <div class="user-info">
          <el-avatar :size="34" class="avatar">
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
          <div class="user-meta">
            <strong>{{ displayName }}</strong>
            <span>{{ roles }}</span>
          </div>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<style scoped lang="scss">
.header {
  height: 64px;
  padding: 0 24px;
  background: var(--av-header-bg);
  border-bottom: 1px solid var(--av-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  h1 {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
  }

  .subtitle {
    display: block;
    margin-top: 2px;
    font-size: 12px;
    color: var(--av-text-secondary);
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 10px;
  transition: background 0.2s;

  &:hover {
    background: #f3faf5;
  }
}

.avatar {
  background: var(--av-primary);
}

.user-meta {
  display: flex;
  flex-direction: column;
  line-height: 1.2;

  strong {
    font-size: 14px;
  }

  span {
    font-size: 12px;
    color: var(--av-text-secondary);
  }
}
</style>
