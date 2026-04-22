<template>
  <div class="worker-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-inner">
        <div class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
            </svg>
          </div>
          <span class="logo-text">物业工作台</span>
        </div>
        <nav class="nav">
          <router-link to="/worker" class="nav-item" exact-active-class="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
            </svg>
            <span>工作任务</span>
          </router-link>
          <router-link to="/worker/profile" class="nav-item" active-class="active">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span>个人中心</span>
          </router-link>
        </nav>
        <div class="user-section">
          <router-link to="/worker/profile" class="profile-link">
            <div class="avatar">{{ userStore.userInfo?.realName?.charAt(0) || 'W' }}</div>
            <span class="name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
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
        <p class="copyright">© 2026 智慧社区管理系统 · 物业工作台</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.worker-layout {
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

.copyright {
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
}

/* 响应式 */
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
