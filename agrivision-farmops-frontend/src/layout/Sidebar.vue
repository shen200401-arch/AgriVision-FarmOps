<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Camera,
  Collection,
  Crop,
  DataBoard,
  Document,
  FirstAidKit,
  Grid,
  House,
  Key,
  List,
  OfficeBuilding,
  Setting,
  Stamp,
  User,
  UserFilled,
  Grape,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const menuItems = [{ path: '/dashboard', title: '工作台', icon: DataBoard }]

const systemMenus = [
  { path: '/system/users', title: '用户管理', icon: User },
  { path: '/system/roles', title: '角色管理', icon: UserFilled },
  { path: '/system/permissions', title: '权限管理', icon: Key },
  { path: '/system/login-logs', title: '登录日志', icon: List },
  { path: '/system/operation-logs', title: '操作日志', icon: Document },
]

const farmMenus = [
  { path: '/farm/bases', title: '农场基地管理', icon: OfficeBuilding },
  { path: '/farm/greenhouses', title: '温室管理', icon: House },
  { path: '/farm/plots', title: '地块管理', icon: Grid },
  { path: '/farm/crop-batches', title: '作物批次管理', icon: Grape },
]

const diagnosisMenus = [
  { path: '/diagnosis/diseases', title: '病害类别管理', icon: Collection },
  { path: '/diagnosis/upload', title: '图片上传诊断', icon: Camera },
  { path: '/diagnosis/records', title: '诊断记录管理', icon: Document },
  { path: '/diagnosis/reviews', title: '专家审核管理', icon: Stamp },
]

const workOrderMenus = [
  { path: '/workorders/orders', title: '农事工单管理', icon: Document },
]

const knowledgeMenus = [
  { path: '/knowledge/articles', title: '病害知识库', icon: Collection },
]

const activeMenu = computed(() => route.path)
const openedMenus = computed(() => {
  const menus: string[] = []
  if (route.path.startsWith('/system')) menus.push('system')
  if (route.path.startsWith('/farm')) menus.push('farm')
  if (route.path.startsWith('/diagnosis')) menus.push('diagnosis')
  if (route.path.startsWith('/workorders')) menus.push('workorder')
  if (route.path.startsWith('/knowledge')) menus.push('knowledge')
  return menus
})

function handleSelect(path: string) {
  router.push(path)
}
</script>

<template>
  <aside class="sidebar">
    <div class="sidebar-logo">
      <el-icon :size="22"><Crop /></el-icon>
      <div class="logo-text">
        <strong>AgriVision</strong>
        <span>FarmOps</span>
      </div>
    </div>

    <el-menu
      :default-active="activeMenu"
      :default-openeds="openedMenus"
      background-color="transparent"
      text-color="var(--av-sidebar-text)"
      active-text-color="#ffffff"
      class="sidebar-menu"
      @select="handleSelect"
    >
      <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path">
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.title }}</span>
      </el-menu-item>

      <el-sub-menu index="farm">
        <template #title>
          <el-icon><Crop /></el-icon>
          <span>农业生产管理</span>
        </template>
        <el-menu-item v-for="item in farmMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="diagnosis">
        <template #title>
          <el-icon><FirstAidKit /></el-icon>
          <span>病害诊断管理</span>
        </template>
        <el-menu-item v-for="item in diagnosisMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="workorder">
        <template #title>
          <el-icon><List /></el-icon>
          <span>农事协同管理</span>
        </template>
        <el-menu-item v-for="item in workOrderMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="knowledge">
        <template #title>
          <el-icon><Collection /></el-icon>
          <span>知识库管理</span>
        </template>
        <el-menu-item v-for="item in knowledgeMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="system">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统管理</span>
        </template>
        <el-menu-item v-for="item in systemMenus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-sub-menu>
    </el-menu>
  </aside>
</template>

<style scoped lang="scss">
.sidebar {
  width: 220px;
  background: linear-gradient(180deg, var(--av-sidebar-bg) 0%, #163728 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;

  strong {
    font-size: 16px;
  }

  span {
    font-size: 12px;
    opacity: 0.75;
  }
}

.sidebar-menu {
  border-right: none;
  padding: 12px 8px;

  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    border-radius: 8px;
    margin-bottom: 4px;
  }

  :deep(.el-menu-item.is-active) {
    background: rgba(81, 207, 102, 0.18) !important;
  }

  :deep(.el-sub-menu .el-menu-item) {
    padding-left: 44px !important;
  }
}
</style>
