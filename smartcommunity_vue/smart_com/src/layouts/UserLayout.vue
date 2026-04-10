<template>
  <div class="user-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="logo">智慧社区</div>
      <nav class="nav">
        <router-link to="/user" class="nav-item" exact-active-class="active">首页</router-link>
        <router-link to="/user/repair" class="nav-item" active-class="active">在线报修</router-link>
        <router-link to="/user/parking" class="nav-item" active-class="active">车位申请</router-link>
        <router-link to="/user/house" class="nav-item" active-class="active">房产服务</router-link>
        <router-link to="/user/survey" class="nav-item" active-class="active">问卷调查</router-link>
        <router-link to="/user/notice" class="nav-item" active-class="active">通知公告</router-link>
      </nav>
      <div class="user-info">
        <router-link to="/user/profile" class="profile-link">
          <span class="avatar">{{ userStore.userInfo?.realName?.charAt(0) || 'U' }}</span>
          <span class="name">{{ userStore.userInfo?.realName || userStore.userInfo?.userName }}</span>
        </router-link>
        <button class="logout-btn" @click="handleLogout">退出</button>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main">
      <router-view />
    </main>

    <!-- 底部 -->
    <footer class="footer">
      <p>© 2026 智慧社区管理系统 - 您身边的贴心管家</p>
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
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f6fa;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 0 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  color: #667eea;
}

.nav {
  flex: 1;
  display: flex;
  gap: 30px;
  justify-content: center;
}

.nav-item {
  color: #666;
  text-decoration: none;
  font-size: 15px;
  padding: 8px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
}

.nav-item:hover {
  color: #667eea;
}

.nav-item.active {
  color: #667eea;
  border-bottom-color: #667eea;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.profile-link {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
}

.avatar {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.name {
  color: #333;
  font-weight: 500;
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

.main {
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
}

.footer {
  background: #fff;
  padding: 20px;
  text-align: center;
  color: #999;
  font-size: 14px;
  border-top: 1px solid #eee;
}
</style>
