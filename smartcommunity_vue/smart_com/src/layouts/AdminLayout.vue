<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
            <polyline points="9 22 9 12 15 12 15 22"/>
          </svg>
        </div>
        <span v-if="!isCollapsed" class="logo-text">智慧社区</span>
      </div>
      <nav class="menu">
        <router-link to="/admin" class="menu-item" exact-active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="7" height="7" rx="1"/>
            <rect x="14" y="3" width="7" height="7" rx="1"/>
            <rect x="3" y="14" width="7" height="7" rx="1"/>
            <rect x="14" y="14" width="7" height="7" rx="1"/>
          </svg>
          <span v-if="!isCollapsed" class="text">控制台</span>
        </router-link>
        <router-link to="/admin/customer" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
            <circle cx="9" cy="7" r="4"/>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
          </svg>
          <span v-if="!isCollapsed" class="text">客户管理</span>
        </router-link>
        <router-link to="/admin/repair" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
          </svg>
          <span v-if="!isCollapsed" class="text">报修管理</span>
        </router-link>
        <div class="menu-group">
          <div class="menu-title" @click="toggleSubmenu('parking')">
            <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2"/>
              <circle cx="9" cy="12" r="2"/>
              <path d="M15 9h2"/>
              <path d="M15 15h2"/>
            </svg>
            <span v-if="!isCollapsed" class="text">车位管理</span>
            <svg v-if="!isCollapsed" class="arrow" :class="{ open: submenus.parking }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="6 9 12 15 18 9"/>
            </svg>
          </div>
          <div v-if="submenus.parking && !isCollapsed" class="submenu">
            <router-link to="/admin/parking/space" class="submenu-item" active-class="active">车位信息</router-link>
            <router-link to="/admin/parking/rental" class="submenu-item" active-class="active">车位租买</router-link>
          </div>
        </div>
        <div class="menu-group">
          <div class="menu-title" @click="toggleSubmenu('property')">
            <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
              <polyline points="9 22 9 12 15 12 15 22"/>
            </svg>
            <span v-if="!isCollapsed" class="text">房产管理</span>
            <svg v-if="!isCollapsed" class="arrow" :class="{ open: submenus.property }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="6 9 12 15 18 9"/>
            </svg>
          </div>
          <div v-if="submenus.property && !isCollapsed" class="submenu">
            <router-link to="/admin/community" class="submenu-item" active-class="active">社区管理</router-link>
            <router-link to="/admin/building" class="submenu-item" active-class="active">楼栋管理</router-link>
            <router-link to="/admin/house" class="submenu-item" active-class="active">房屋管理</router-link>
            <router-link to="/admin/house-rental" class="submenu-item" active-class="active">房屋租买</router-link>
            <router-link to="/admin/resident" class="submenu-item" active-class="active">居民档案</router-link>
          </div>
        </div>
        <router-link to="/admin/service/category" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>
          </svg>
          <span v-if="!isCollapsed" class="text">服务分类</span>
        </router-link>
        <router-link to="/admin/merchant" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 3h18v18H3z"/>
            <path d="M3 9h18"/>
            <path d="M9 21V9"/>
          </svg>
          <span v-if="!isCollapsed" class="text">商户管理</span>
        </router-link>
        <router-link to="/admin/nearby/dashboard" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
            <circle cx="12" cy="10" r="3"/>
          </svg>
          <span v-if="!isCollapsed" class="text">周边服务</span>
        </router-link>
        <router-link to="/admin/survey" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
            <polyline points="14 2 14 8 20 8"/>
            <line x1="16" y1="13" x2="8" y2="13"/>
            <line x1="16" y1="17" x2="8" y2="17"/>
            <polyline points="10 9 9 9 8 9"/>
          </svg>
          <span v-if="!isCollapsed" class="text">问卷调查</span>
        </router-link>
        <router-link to="/admin/notice" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
            <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
          </svg>
          <span v-if="!isCollapsed" class="text">通知公告</span>
        </router-link>
        <router-link to="/admin/profile" class="menu-item" active-class="active">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
            <circle cx="12" cy="7" r="4"/>
          </svg>
          <span v-if="!isCollapsed" class="text">个人信息</span>
        </router-link>
        <div class="menu-group">
          <div class="menu-title" @click="toggleSubmenu('propertyManage')">
            <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
              <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
            </svg>
            <span v-if="!isCollapsed" class="text">物业管理</span>
            <svg v-if="!isCollapsed" class="arrow" :class="{ open: submenus.propertyManage }" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="6 9 12 15 18 9"/>
            </svg>
          </div>
          <div v-if="submenus.propertyManage && !isCollapsed" class="submenu">
            <router-link to="/admin/property/role" class="submenu-item" active-class="active">职位管理</router-link>
            <router-link to="/admin/property/worker" class="submenu-item" active-class="active">物业人员</router-link>
          </div>
        </div>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部导航 -->
      <header class="header">
        <div class="header-left">
          <button class="toggle-btn" @click="isCollapsed = !isCollapsed">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="3" y1="12" x2="21" y2="12"/>
              <line x1="3" y1="6" x2="21" y2="6"/>
              <line x1="3" y1="18" x2="21" y2="18"/>
            </svg>
          </button>
          <div class="breadcrumb">
            <span class="breadcrumb-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
              </svg>
            </span>
            <span class="page-title">{{ currentPageTitle }}</span>
          </div>
        </div>
        <div class="header-right">
          <div class="user-info">
            <div class="user-avatar">
              {{ userStore.userInfo?.realName?.charAt(0) || 'A' }}
            </div>
            <div class="user-detail">
              <span class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.userName }}</span>
              <span class="user-role">管理员</span>
            </div>
          </div>
          <button class="logout-btn" @click="handleLogout">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
            <span>退出</span>
          </button>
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
  property: true,
  propertyManage: true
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
  background: var(--bg-light);
}

/* 侧边栏 */
.sidebar {
  width: 260px;
  background: var(--bg-dark);
  color: var(--text-inverse);
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  position: relative;
  flex-shrink: 0;
}

.sidebar::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(14, 165, 233, 0.05) 0%, transparent 50%);
  pointer-events: none;
}

.sidebar.collapsed {
  width: 72px;
}

/* Logo */
.logo {
  height: 68px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  position: relative;
}

.logo-icon {
  width: 36px;
  height: 36px;
  background: var(--gradient-primary);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-icon svg {
  width: 20px;
  height: 20px;
  color: white;
}

.logo-text {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.5px;
  white-space: nowrap;
  background: linear-gradient(135deg, #38bdf8 0%, #34d399 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 菜单 */
.menu {
  padding: 16px 12px;
  overflow-y: auto;
  height: calc(100vh - 68px);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  color: var(--text-muted);
  text-decoration: none;
  border-radius: var(--radius-md);
  margin-bottom: 4px;
  position: relative;
  overflow: hidden;
}

.menu-item::before {
  content: '';
  position: absolute;
  inset: 0;
  background: transparent;
  transition: background 0.2s;
}

.menu-item:hover::before {
  background: rgba(255, 255, 255, 0.05);
}

.menu-item:hover {
  color: var(--text-inverse);
}

.menu-item.active {
  background: linear-gradient(135deg, rgba(14, 165, 233, 0.2) 0%, rgba(16, 185, 129, 0.15) 100%);
  color: #38bdf8;
}

.menu-item.active::after {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 24px;
  background: var(--gradient-primary);
  border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
}

.menu-item .icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}

.menu-item .text {
  margin-left: 12px;
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  position: relative;
  z-index: 1;
}

.sidebar.collapsed .menu-item {
  justify-content: center;
  padding: 12px;
}

/* 菜单组 */
.menu-group {
  margin-bottom: 4px;
}

.menu-group .menu-title {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  color: var(--text-muted);
  cursor: pointer;
  border-radius: var(--radius-md);
  position: relative;
  overflow: hidden;
}

.menu-group .menu-title::before {
  content: '';
  position: absolute;
  inset: 0;
  background: transparent;
  transition: background 0.2s;
}

.menu-group .menu-title:hover::before {
  background: rgba(255, 255, 255, 0.05);
}

.menu-group .menu-title:hover {
  color: var(--text-inverse);
}

.menu-group .menu-title .icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}

.menu-group .menu-title .text {
  flex: 1;
  margin-left: 12px;
  font-size: 14px;
  font-weight: 500;
  position: relative;
  z-index: 1;
}

.menu-group .arrow {
  width: 16px;
  height: 16px;
  transition: transform 0.2s;
  position: relative;
  z-index: 1;
}

.menu-group .arrow.open {
  transform: rotate(180deg);
}

/* 子菜单 */
.submenu {
  background: rgba(0, 0, 0, 0.2);
  border-radius: var(--radius-md);
  margin: 4px 0;
  padding: 8px 0;
}

.submenu-item {
  display: block;
  padding: 10px 16px 10px 48px;
  color: var(--text-muted);
  text-decoration: none;
  font-size: 13px;
  border-radius: var(--radius-sm);
  margin: 2px 8px;
  transition: all 0.2s;
}

.submenu-item:hover {
  color: var(--text-inverse);
  background: rgba(255, 255, 255, 0.05);
}

.submenu-item.active {
  color: #38bdf8;
  background: rgba(14, 165, 233, 0.15);
}

/* 主容器 */
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
}

/* 顶部导航 */
.header {
  height: 68px;
  background: var(--bg-card);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 var(--spacing-xl);
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

.toggle-btn {
  width: 40px;
  height: 40px;
  background: var(--bg-hover);
  border: none;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  transition: all 0.2s;
}

.toggle-btn:hover {
  background: var(--bg-dark);
  color: var(--text-inverse);
}

.toggle-btn svg {
  width: 20px;
  height: 20px;
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.breadcrumb-icon {
  width: 32px;
  height: 32px;
  background: var(--gradient-primary);
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
}

.breadcrumb-icon svg {
  width: 18px;
  height: 18px;
  color: white;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: 8px 12px;
  background: var(--bg-hover);
  border-radius: var(--radius-lg);
}

.user-avatar {
  width: 36px;
  height: 36px;
  background: var(--gradient-primary);
  color: white;
  border-radius: var(--radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.user-detail {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-role {
  font-size: 12px;
  color: var(--text-muted);
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: 10px 16px;
  background: transparent;
  color: var(--danger);
  border: 1px solid var(--danger);
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.logout-btn:hover {
  background: var(--danger);
  color: white;
}

.logout-btn svg {
  width: 18px;
  height: 18px;
}

/* 内容区 */
.content {
  flex: 1;
  padding: var(--spacing-xl);
  overflow: auto;
  background: linear-gradient(180deg, var(--bg-light) 0%, #f1f5f9 100%);
}

/* 响应式 */
@media (max-width: 1200px) {
  .sidebar {
    width: 72px;
  }
  
  .sidebar .logo-text,
  .sidebar .menu-item .text,
  .sidebar .menu-group .text,
  .sidebar .menu-group .arrow,
  .sidebar .submenu {
    display: none;
  }
  
  .sidebar .menu-item {
    justify-content: center;
    padding: 12px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 0 var(--spacing-md);
  }
  
  .user-detail {
    display: none;
  }
  
  .logout-btn span {
    display: none;
  }
  
  .content {
    padding: var(--spacing-md);
  }
}
</style>
