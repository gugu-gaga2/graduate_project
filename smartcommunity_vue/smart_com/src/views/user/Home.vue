<template>
  <div class="user-home">
    <div class="welcome-section">
      <div class="welcome-text">
        <h1>欢迎回来，{{ userStore.userInfo?.realName || '用户' }}</h1>
        <p>智慧社区，为您的生活保驾护航</p>
      </div>
    </div>

    <!-- 快捷功能 -->
    <div class="quick-actions">
      <h2>快捷服务</h2>
      <div class="actions-grid">
        <router-link to="/user/repair" class="action-card">
          <div class="icon">🔧</div>
          <div class="title">在线报修</div>
          <div class="desc">快速提交维修申请</div>
        </router-link>
        <router-link to="/user/parking" class="action-card">
          <div class="icon">🚗</div>
          <div class="title">车位申请</div>
          <div class="desc">租赁或购买车位</div>
        </router-link>
        <router-link to="/user/survey" class="action-card">
          <div class="icon">📝</div>
          <div class="title">问卷调查</div>
          <div class="desc">参与社区问卷调查</div>
        </router-link>
        <router-link to="/user/notice" class="action-card">
          <div class="icon">📢</div>
          <div class="title">通知公告</div>
          <div class="desc">查看社区最新通知</div>
        </router-link>
      </div>
    </div>

    <!-- 最新公告 -->
    <div class="notice-section">
      <h2>最新公告</h2>
      <div class="notice-list">
        <div v-for="item in notices" :key="item.id" class="notice-item">
          <span class="notice-type" :class="getNoticeTypeClass(item.noticeType)">
            {{ getNoticeType(item.noticeType) }}
          </span>
          <span class="notice-title">{{ item.title }}</span>
          <span class="notice-date">{{ formatDate(item.publishTime) }}</span>
        </div>
        <div v-if="!notices.length" class="empty-text">暂无公告</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()
const notices = ref([])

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
  padding: 20px 0;
}

.welcome-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 40px;
  color: #fff;
  margin-bottom: 30px;
}

.welcome-text h1 {
  font-size: 28px;
  margin-bottom: 10px;
}

.welcome-text p {
  font-size: 16px;
  opacity: 0.9;
}

.quick-actions {
  margin-bottom: 30px;
}

.quick-actions h2 {
  font-size: 18px;
  color: #333;
  margin-bottom: 16px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.action-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  text-decoration: none;
  color: #333;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.2);
}

.action-card .icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.action-card .title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
}

.action-card .desc {
  font-size: 13px;
  color: #999;
}

.notice-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.notice-section h2 {
  font-size: 18px;
  color: #333;
  margin-bottom: 16px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-type {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  white-space: nowrap;
}

.notice-type.default {
  background: #e8f5e9;
  color: #2e7d32;
}

.notice-type.info {
  background: #e3f2fd;
  color: #1565c0;
}

.notice-type.danger {
  background: #ffebee;
  color: #c62828;
}

.notice-type.success {
  background: #fff3e0;
  color: #e65100;
}

.notice-title {
  flex: 1;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-date {
  color: #999;
  font-size: 13px;
}

.empty-text {
  text-align: center;
  color: #999;
  padding: 20px;
}

@media (max-width: 992px) {
  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 576px) {
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
