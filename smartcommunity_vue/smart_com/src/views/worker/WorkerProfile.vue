<template>
  <div class="worker-profile">
    <div class="profile-header">
      <h1>个人中心</h1>
    </div>

    <div class="profile-content">
      <div class="profile-card">
        <div class="card-header">
          <div class="avatar-section">
            <div class="avatar-large">{{ userStore.userInfo?.realName?.charAt(0) || 'W' }}</div>
            <div class="user-info">
              <h2>{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</h2>
              <span class="user-type">物业工作人员</span>
            </div>
          </div>
        </div>

        <div class="card-body">
          <div class="info-row">
            <span class="label">用户名</span>
            <span class="value">{{ userStore.userInfo?.username }}</span>
          </div>
          <div class="info-row">
            <span class="label">联系电话</span>
            <span class="value">{{ userStore.userInfo?.phone || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="label">我的职位</span>
            <span class="value">{{ workerInfo?.roleName || '-' }}</span>
          </div>
          <div class="info-row">
            <span class="label">工作状态</span>
            <span class="value status" :class="getWorkStatusClass(workerInfo?.workStatus)">
              {{ getWorkStatusText(workerInfo?.workStatus) }}
            </span>
          </div>
          <div class="info-row">
            <span class="label">累计接单</span>
            <span class="value">{{ workerInfo?.orderCount || 0 }} 单</span>
          </div>
        </div>
      </div>

      <div class="profile-card">
        <div class="card-header">
          <h3>我的技能</h3>
        </div>
        <div class="card-body">
          <p class="skills-text">{{ workerInfo?.skills || '暂无技能描述' }}</p>
        </div>
      </div>

      <div class="profile-card">
        <div class="card-header">
          <h3>工作经验</h3>
        </div>
        <div class="card-body">
          <p class="experience-text">{{ workerInfo?.workExperience || '暂无工作经验描述' }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()
const workerInfo = ref(null)

async function loadWorkerInfo() {
  try {
    const res = await api.get('/property/worker/customer/' + userStore.userInfo?.id)
    if (res.code === 200 && res.data) {
      workerInfo.value = res.data
    }
  } catch (error) {
    console.error('加载物业人员信息失败', error)
  }
}

function getWorkStatusText(status) {
  const map = { 0: '空闲', 1: '工作中' }
  return map[status] || '未知'
}

function getWorkStatusClass(status) {
  const map = { 0: 'free', 1: 'busy' }
  return map[status] || ''
}

onMounted(() => {
  loadWorkerInfo()
})
</script>

<style scoped>
.worker-profile {
  max-width: 700px;
  margin: 0 auto;
}

.profile-header {
  margin-bottom: 24px;
}

.profile-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.profile-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  overflow: hidden;
}

.card-header {
  padding: 20px;
  border-bottom: 1px solid var(--border-light);
  background: var(--bg-light);
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-large {
  width: 64px;
  height: 64px;
  background: var(--gradient-primary);
  color: white;
  border-radius: var(--radius-full);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 600;
}

.user-info h2 {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.user-type {
  font-size: 14px;
  color: var(--primary);
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.card-body {
  padding: 20px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-light);
}

.info-row:last-child {
  border-bottom: none;
}

.info-row .label {
  color: var(--text-secondary);
  font-size: 14px;
}

.info-row .value {
  color: var(--text-primary);
  font-weight: 500;
}

.info-row .value.status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
}

.info-row .value.status.free {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.info-row .value.status.busy {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
}

.skills-text,
.experience-text {
  color: var(--text-primary);
  line-height: 1.8;
}
</style>
