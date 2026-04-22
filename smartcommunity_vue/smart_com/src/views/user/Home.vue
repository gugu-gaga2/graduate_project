<template>
  <div class="user-home">
    <div class="welcome-section">
      <div class="welcome-bg"></div>
      <div class="welcome-content">
        <div class="welcome-avatar">
          {{ userStore.userInfo?.realName?.charAt(0) || 'U' }}
        </div>
        <div class="welcome-text">
          <h1>欢迎回来，{{ userStore.userInfo?.realName || '用户' }}</h1>
          <p>智慧社区，为您的生活保驾护航</p>
        </div>
      </div>
    </div>

    <!-- 快捷功能 -->
    <div class="quick-actions">
      <h2>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
        </svg>
        快捷服务
      </h2>
      <div class="actions-grid">
        <!-- 非游客显示全部功能 -->
        <template v-if="!isVisitor">
          <router-link to="/user/repair" class="action-card">
            <div class="action-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
              </svg>
            </div>
            <div class="action-content">
              <div class="title">在线报修</div>
              <div class="desc">快速提交维修申请</div>
            </div>
            <svg class="action-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
          <router-link to="/user/parking" class="action-card">
            <div class="action-icon" style="background: linear-gradient(135deg, #10b981 0%, #22c55e 100%);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2"/>
                <circle cx="9" cy="12" r="2"/>
                <path d="M15 9h2"/>
                <path d="M15 15h2"/>
              </svg>
            </div>
            <div class="action-content">
              <div class="title">车位申请</div>
              <div class="desc">租赁或购买车位</div>
            </div>
            <svg class="action-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
          <router-link to="/user/survey" class="action-card">
            <div class="action-icon" style="background: linear-gradient(135deg, #8b5cf6 0%, #a855f7 100%);">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
                <line x1="16" y1="13" x2="8" y2="13"/>
                <line x1="16" y1="17" x2="8" y2="17"/>
              </svg>
            </div>
            <div class="action-content">
              <div class="title">问卷调查</div>
              <div class="desc">参与社区问卷调查</div>
            </div>
            <svg class="action-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </router-link>
        </template>
        <!-- 所有人都能看到 -->
        <router-link to="/user/house" class="action-card">
          <div class="action-icon" style="background: linear-gradient(135deg, #0ea5e9 0%, #06b6d4 100%);">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="4" y="2" width="16" height="20" rx="2"/>
              <path d="M9 22V12h6v10"/>
            </svg>
          </div>
          <div class="action-content">
            <div class="title">房产服务</div>
            <div class="desc">查看和管理房产信息</div>
          </div>
          <svg class="action-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="9 18 15 12 9 6"/>
          </svg>
        </router-link>
        <router-link to="/user/nearby" class="action-card">
          <div class="action-icon" style="background: linear-gradient(135deg, #f43f5e 0%, #ec4899 100%);">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
              <circle cx="12" cy="10" r="3"/>
            </svg>
          </div>
          <div class="action-content">
            <div class="title">周边服务</div>
            <div class="desc">发现附近优质商家</div>
          </div>
          <svg class="action-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="9 18 15 12 9 6"/>
          </svg>
        </router-link>
        <router-link to="/user/notice" class="action-card">
          <div class="action-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
            </svg>
          </div>
          <div class="action-content">
            <div class="title">通知公告</div>
            <div class="desc">查看社区最新通知</div>
          </div>
          <svg class="action-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="9 18 15 12 9 6"/>
          </svg>
        </router-link>
        <!-- 游客可见：职位申请 -->
        <router-link v-if="isVisitor" to="/user/job" class="action-card">
          <div class="action-icon" style="background: linear-gradient(135deg, #84cc16 0%, #22c55e 100%);">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2"/>
              <circle cx="9" cy="12" r="2"/>
            </svg>
          </div>
          <div class="action-content">
            <div class="title">职位申请</div>
            <div class="desc">申请成为社区工作人员</div>
          </div>
          <svg class="action-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="9 18 15 12 9 6"/>
          </svg>
        </router-link>
      </div>
    </div>

    <!-- 最新公告 -->
    <div class="notice-section">
      <h2>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
          <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
        </svg>
        最新公告
      </h2>
      <div class="notice-list">
        <div v-for="item in notices" :key="item.id" class="notice-item">
          <span class="notice-type" :class="getNoticeTypeClass(item.noticeType)">
            {{ getNoticeType(item.noticeType) }}
          </span>
          <span class="notice-title">{{ item.title }}</span>
          <span class="notice-date">{{ formatDate(item.publishTime) }}</span>
        </div>
        <div v-if="!notices.length" class="empty-text">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
          </svg>
          <span>暂无公告</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()
const notices = ref([])

// 判断是否为游客（userType === '0' 或未设置）
const isVisitor = computed(() => {
  const userType = userStore.userInfo?.userType
  return userType === '0' || userType === 0 || !userType
})

onMounted(() => {
  loadNotices()
})

async function loadNotices() {
  try {
    const res = await api.get('/notice/list', { params: { pageNum: 1, pageSize: 5 } })
    if (res.code === 200) {
      notices.value = res.data?.list || []
    }
  } catch (error) {
    console.error('加载公告失败', error)
  }
}

function getNoticeType(type) {
  const types = { 1: '通知', 2: '公告', 3: '紧急', 4: '活动' }
  return types[type] || '公告'
}

function getNoticeTypeClass(type) {
  const classMap = { 1: 'info', 2: 'default', 3: 'danger', 4: 'success' }
  return classMap[type] || 'default'
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.user-home {
  padding: 0;
}

/* 欢迎区域 */
.welcome-section {
  position: relative;
  border-radius: var(--radius-xl);
  padding: var(--spacing-2xl);
  margin-bottom: var(--spacing-xl);
  overflow: hidden;
}

.welcome-bg {
  position: absolute;
  inset: 0;
  background: var(--gradient-primary);
  opacity: 0.9;
}

.welcome-bg::before {
  content: '';
  position: absolute;
  inset: 0;
  background: 
    radial-gradient(circle at 20% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.15) 0%, transparent 50%);
}

.welcome-content {
  position: relative;
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

.welcome-avatar {
  width: 72px;
  height: 72px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  color: white;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.welcome-text h1 {
  font-size: 26px;
  font-weight: 700;
  color: white;
  margin-bottom: var(--spacing-sm);
}

.welcome-text p {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.85);
}

/* 快捷服务 */
.quick-actions {
  margin-bottom: var(--spacing-xl);
}

.quick-actions h2 {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
}

.quick-actions h2 svg {
  width: 20px;
  height: 20px;
  color: var(--primary);
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-md);
}

.action-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  text-decoration: none;
  color: var(--text-primary);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  transition: all 0.2s;
}

.action-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
  border-color: var(--border);
}

.action-icon {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.action-icon svg {
  width: 26px;
  height: 26px;
  color: white;
}

.action-content {
  flex: 1;
}

.action-content .title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 2px;
}

.action-content .desc {
  font-size: 13px;
  color: var(--text-secondary);
}

.action-arrow {
  width: 20px;
  height: 20px;
  color: var(--text-muted);
  transition: transform 0.2s;
}

.action-card:hover .action-arrow {
  transform: translateX(4px);
  color: var(--primary);
}

/* 公告区域 */
.notice-section {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.notice-section h2 {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
}

.notice-section h2 svg {
  width: 20px;
  height: 20px;
  color: var(--primary);
}

.notice-list {
  display: flex;
  flex-direction: column;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md) 0;
  border-bottom: 1px solid var(--border-light);
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-type {
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.notice-type.default {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.notice-type.info {
  background: rgba(59, 130, 246, 0.1);
  color: #2563eb;
}

.notice-type.danger {
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

.notice-type.success {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
}

.notice-title {
  flex: 1;
  font-size: 14px;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-date {
  color: var(--text-muted);
  font-size: 13px;
}

.empty-text {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-2xl);
  color: var(--text-muted);
}

.empty-text svg {
  width: 40px;
  height: 40px;
  opacity: 0.5;
}

/* 响应式 */
@media (max-width: 992px) {
  .actions-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 576px) {
  .welcome-section {
    padding: var(--spacing-xl);
  }
  
  .welcome-avatar {
    width: 56px;
    height: 56px;
    font-size: 22px;
  }
  
  .welcome-text h1 {
    font-size: 20px;
  }
  
  .welcome-text p {
    font-size: 13px;
  }
  
  .action-card {
    padding: var(--spacing-md);
  }
  
  .action-icon {
    width: 44px;
    height: 44px;
  }
  
  .action-icon svg {
    width: 22px;
    height: 22px;
  }
}
</style>
