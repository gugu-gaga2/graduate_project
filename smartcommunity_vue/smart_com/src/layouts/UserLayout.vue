<template>
  <div class="user-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-inner">
        <div class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
              <polyline points="9 22 9 12 15 12 15 22"/>
            </svg>
          </div>
          <span class="logo-text">智慧社区</span>
        </div>
        <nav class="nav">
          <router-link to="/user" class="nav-item" exact-active-class="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
            </svg>
            <span>首页</span>
          </router-link>
          <!-- 居民可用功能 -->
          <template v-if="isResident">
            <router-link to="/user/repair" class="nav-item" active-class="active">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
              </svg>
              <span>在线报修</span>
            </router-link>
            <router-link to="/user/parking" class="nav-item" active-class="active">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2"/>
                <circle cx="9" cy="12" r="2"/>
                <path d="M15 9h2"/>
                <path d="M15 15h2"/>
              </svg>
              <span>车位申请</span>
            </router-link>
            <router-link to="/user/survey" class="nav-item" active-class="active">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
                <line x1="16" y1="13" x2="8" y2="13"/>
                <line x1="16" y1="17" x2="8" y2="17"/>
              </svg>
              <span>问卷调查</span>
            </router-link>
          </template>
          <!-- 所有人都能看到 -->
          <router-link to="/user/house" class="nav-item" active-class="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="4" y="2" width="16" height="20" rx="2"/>
              <path d="M9 22V12h6v10"/>
              <path d="M8 6h.01"/>
              <path d="M16 6h.01"/>
              <path d="M12 6h.01"/>
            </svg>
            <span>房产服务</span>
          </router-link>
          <router-link to="/user/nearby" class="nav-item" active-class="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
              <circle cx="12" cy="10" r="3"/>
            </svg>
            <span>周边服务</span>
          </router-link>
          <!-- 通知公告 - 所有人都能看到 -->
          <router-link to="/user/notice" class="nav-item" active-class="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
            </svg>
            <span>通知公告</span>
          </router-link>
          <!-- 非居民且非工作人员可见职位申请 -->
          <router-link v-if="isNonResidentNonWorker" to="/user/job" class="nav-item" active-class="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2"/>
              <circle cx="9" cy="12" r="2"/>
            </svg>
            <span>职位申请</span>
          </router-link>
        </nav>
        <div class="user-section">
          <router-link to="/user/profile" class="profile-link">
            <div class="avatar">{{ userStore.userInfo?.realName?.charAt(0) || 'U' }}</div>
            <span class="name">{{ userStore.userInfo?.realName || userStore.userInfo?.userName }}</span>
          </router-link>
          <button class="logout-btn" @click="handleLogout">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
          </button>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main">
      <router-view />
    </main>

    <!-- 底部 -->
    <footer class="footer">
      <div class="footer-inner">
        <div class="footer-content">
          <div class="footer-brand">
            <div class="footer-logo">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
              </svg>
            </div>
            <span>智慧社区</span>
          </div>
          <p class="footer-text">让社区生活更美好</p>
        </div>
        <div class="footer-divider"></div>
        <p class="copyright">© 2026 智慧社区管理系统 · 您身边的贴心管家</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 判断是否为游客（userType === '0' 或未设置）
const isVisitor = computed(() => {
  const userType = userStore.userInfo?.userType
  return userType === '0' || userType === 0 || !userType
})

// 判断是否为居民
const isResident = computed(() => {
  const userType = userStore.userInfo?.userType
  return userType === 1
})

// 判断是否为非居民且非工作人员（可以申请职位）
const isNonResidentNonWorker = computed(() => {
  const userType = userStore.userInfo?.userType
  return userType !== 1 && userType !== 2
})

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-light);
}

/* 顶部导航 */
.header {
  background: var(--bg-card);
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  height: 68px;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 0 var(--spacing-xl);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

/* Logo */
.logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: var(--gradient-primary);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-icon svg {
  width: 22px;
  height: 22px;
  color: white;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  background: var(--gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 导航 */
.nav {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  color: var(--text-secondary);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  border-radius: var(--radius-md);
  transition: all 0.2s;
}

.nav-item svg {
  width: 18px;
  height: 18px;
}

.nav-item:hover {
  color: var(--primary);
  background: rgba(14, 165, 233, 0.08);
}

.nav-item.active {
  color: var(--primary);
  background: rgba(14, 165, 233, 0.12);
}

/* 用户区域 */
.user-section {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.profile-link {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: 6px 12px 6px 6px;
  background: var(--bg-hover);
  border-radius: var(--radius-lg);
  text-decoration: none;
  transition: all 0.2s;
}

.profile-link:hover {
  background: var(--border);
}

.avatar {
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

.name {
  color: var(--text-primary);
  font-size: 14px;
  font-weight: 500;
}

.logout-btn {
  width: 40px;
  height: 40px;
  background: transparent;
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  transition: all 0.2s;
}

.logout-btn:hover {
  background: var(--danger);
  border-color: var(--danger);
  color: white;
}

.logout-btn svg {
  width: 18px;
  height: 18px;
}

/* 主内容区 */
.main {
  flex: 1;
  padding: var(--spacing-xl);
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
}

/* 底部 */
.footer {
  background: var(--bg-dark);
  color: var(--text-inverse);
  margin-top: auto;
}

.footer-inner {
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: var(--spacing-xl);
}

.footer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.footer-logo {
  width: 28px;
  height: 28px;
  background: var(--gradient-primary);
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-logo svg {
  width: 16px;
  height: 16px;
  color: white;
}

.footer-brand span {
  font-size: 15px;
  font-weight: 600;
  background: linear-gradient(135deg, #38bdf8 0%, #34d399 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.footer-text {
  color: var(--text-muted);
  font-size: 13px;
}

.footer-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
  margin: var(--spacing-lg) 0;
}

.copyright {
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
}

/* 响应式 */
@media (max-width: 1024px) {
  .nav-item span {
    display: none;
  }
  
  .nav-item {
    padding: 10px 12px;
  }
  
  .nav-item svg {
    width: 20px;
    height: 20px;
  }
}

@media (max-width: 768px) {
  .header-inner {
    padding: 0 var(--spacing-md);
  }
  
  .logo-text {
    display: none;
  }
  
  .name {
    display: none;
  }
  
  .profile-link {
    padding: 6px;
  }
  
  .main {
    padding: var(--spacing-md);
  }
}
</style>
