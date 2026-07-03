<script setup lang="ts">
import AppHeader from './Header.vue'
import AppSidebar from './Sidebar.vue'
</script>

<template>
  <div class="layout">
    <AppSidebar />
    <div class="layout-main">
      <AppHeader />
      <main class="layout-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped lang="scss">
.layout {
  display: flex;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.layout-content {
  flex: 1;
  padding: 20px 24px;
  overflow: auto;
  background:
    radial-gradient(circle at top right, rgba(81, 207, 102, 0.08), transparent 28%),
    var(--av-bg);
}
</style>
