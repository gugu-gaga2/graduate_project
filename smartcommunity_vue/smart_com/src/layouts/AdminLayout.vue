<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="logo">
        <span v-if="!isCollapsed">智慧社区管理</span>
        <span v-else>智</span>
      </div>
      <nav class="menu">
        <router-link to="/admin" class="menu-item" exact-active-class="active">
          <span class="icon">📊</span>
          <span v-if="!isCollapsed" class="text">首页</span>
        </router-link>
        <router-link to="/admin/customer" class="menu-item" active-class="active">
          <span class="icon">👥</span>
          <span v-if="!isCollapsed" class="text">客户管理</span>
        </router-link>
        <router-link to="/admin/repair" class="menu-item" active-class="active">
          <span class="icon">🔧</span>
          <span v-if="!isCollapsed" class="text">报修管理</span>
        </router-link>
        <div class="menu-group">
          <div class="menu-title" @click="toggleSubmenu('parking')">
            <span class="icon">🚗</span>
            <span v-if="!isCollapsed" class="text">车位管理</span>
            <span v-if="!isCollapsed" class="arrow" :class="{ open: submenus.parking }">▼</span>
          </div>
          <div v-if="submenus.parking && !isCollapsed" class="submenu">
            <router-link to="/admin/parking/space" class="submenu-item" active-class="active">车位信息</router-link>
            <router-link to="/admin/parking/rental" class="submenu-item" active-class="active">车位租买</router-link>
          </div>
        </div>
        <div class="menu-group">
          <div class="menu-title" @click="toggleSubmenu('property')">
            <span class="icon">🏢</span>
            <span v-if="!isCollapsed" class="text">房产管理</span>
            <span v-if="!isCollapsed" class="arrow" :class="{ open: submenus.property }">▼</span>
          </div>
          <div v-if="submenus.property && !isCollapsed" class="submenu">
            <router-link to="/admin/community" class="submenu-item" active-class="active">社区管理</router-link>
            <router-link to="/admin/building" class="submenu-item" active-class="active">楼栋管理</router-link>
            <router-link to="/admin/unit" class="submenu-item" active-class="active">单元管理</router-link>
            <router-link to="/admin/house" class="submenu-item" active-class="active">房屋管理</router-link>
            <router-link to="/admin/house-rental" class="submenu-item" active-class="active">房屋租买</router-link>
            <router-link to="/admin/resident" class="submenu-item" active-class="active">居民档案</router-link>
          </div>
        </div>
        <router-link to="/admin/service/category" class="menu-item" active-class="active">
          <span class="icon">📂</span>
          <span v-if="!isCollapsed" class="text">服务分类</span>
        </router-link>
        <router-link to="/admin/merchant" class="menu-item" active-class="active">
          <span class="icon">🏪</span>
          <span v-if="!isCollapsed" class="text">商户管理</span>
        </router-link>
        <router-link to="/admin/survey" class="menu-item" active-class="active">
          <span class="icon">📝</span>
          <span v-if="!isCollapsed" class="text">问卷调查</span>
        </router-link>
        <router-link to="/admin/notice" class="menu-item" active-class="active">
          <span class="icon">📢</span>
          <span v-if="!isCollapsed" class="text">通知公告</span>
        </router-link>
        <router-link to="/admin/profile" class="menu-item" active-class="active">
          <span class="icon">👤</span>
          <span v-if="!isCollapsed" class="text">个人信息</span>
        </router-link>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部导航 -->
      <header class="header">
        <div class="left">
          <button class="toggle-btn" @click="isCollapsed = !isCollapsed">
            {{ isCollapsed ? '☰' : '✕' }}
          </button>
          <span class="page-title">{{ currentPageTitle }}</span>
        </div>
        <div class="right">
          <span class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.userName }}</span>
          <span class="user-type admin">管理员</span>
          <button class="logout-btn" @click="handleLogout">退出登录</button>
        </div>
      </header>

      <!-- 页面内容 -->
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapsed = ref(false)
const submenus = reactive({
  parking: true,
  property: true
})

const currentPageTitle = computed(() => route.meta?.title || '首页')

function toggleSubmenu(key) {
  submenus[key] = !submenus[key]
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1a1f3c 0%, #2d3561 100%);
  color: #fff;
  transition: width 0.3s;
  overflow: hidden;
}

.sidebar.collapsed {
  width: 60px;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: bold;
  background: rgba(0, 0, 0, 0.1);
  white-space: nowrap;
}

.menu {
  padding: 10px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: #b8c7e0;
  text-decoration: none;
  transition: all 0.3s;
  cursor: pointer;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.menu-item.active {
  background: linear-gradient(90deg, #667eea 0%, transparent 100%);
  color: #fff;
  border-left: 3px solid #667eea;
}

.menu-group .menu-title {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: #b8c7e0;
  cursor: pointer;
}

.menu-group .menu-title:hover {
  background: rgba(255, 255, 255, 0.05);
}

.menu-group .arrow {
  margin-left: auto;
  font-size: 10px;
  transition: transform 0.3s;
}

.menu-group .arrow.open {
  transform: rotate(180deg);
}

.submenu {
  background: rgba(0, 0, 0, 0.15);
}

.submenu-item {
  display: block;
  padding: 10px 20px 10px 50px;
  color: #8a9cc0;
  text-decoration: none;
  font-size: 14px;
}

.submenu-item:hover {
  color: #fff;
}

.submenu-item.active {
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
}

.icon {
  width: 24px;
  text-align: center;
  margin-right: 10px;
}

.sidebar.collapsed .icon {
  margin-right: 0;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.header .left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.toggle-btn {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #666;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.header .right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-name {
  color: #333;
  font-weight: 500;
}

.user-type.admin {
  padding: 4px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 12px;
  font-size: 12px;
}

.logout-btn {
  padding: 6px 16px;
  background: #ff4757;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}

.logout-btn:hover {
  background: #ff3344;
}

.content {
  flex: 1;
  padding: 20px;
  overflow: auto;
}
</style>
