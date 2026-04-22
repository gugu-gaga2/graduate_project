<template>
  <div class="job-application">
    <!-- 可申请职位 -->
    <div class="section-card">
      <h2>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <rect x="3" y="3" width="18" height="18" rx="2"/>
          <circle cx="9" cy="12" r="2"/>
        </svg>
        可申请职位
      </h2>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="!positions.length" class="empty">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10"/>
          <line x1="12" y1="8" x2="12" y2="12"/>
          <line x1="12" y1="16" x2="12.01" y2="16"/>
        </svg>
        <span>暂无开放职位</span>
      </div>
      <div v-else class="position-list">
        <div v-for="pos in positions" :key="pos.id" class="position-item">
          <div class="position-info">
            <div class="position-name">{{ pos.roleName }}</div>
            <div class="position-desc">{{ pos.description || '暂无描述' }}</div>
          </div>
          <button class="apply-btn" @click="openApplyForm(pos)">申请职位</button>
        </div>
      </div>
    </div>

    <!-- 我的申请记录 -->
    <div class="section-card">
      <h2>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
          <polyline points="14 2 14 8 20 8"/>
        </svg>
        我的申请记录
      </h2>
      <div v-if="myApplications.length === 0" class="empty">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
        </svg>
        <span>暂无申请记录</span>
      </div>
      <div v-else class="application-list">
        <div v-for="app in myApplications" :key="app.id" class="application-item">
          <div class="app-info">
            <div class="app-position">{{ app.roleName }}</div>
            <div class="app-time">申请时间：{{ formatDate(app.createTime) }}</div>
          </div>
          <div class="app-status" :class="getStatusClass(app.status)">
            {{ getStatusText(app.status) }}
          </div>
        </div>
      </div>
    </div>

    <!-- 申请表单弹窗 -->
    <div v-if="showApplyForm" class="modal-overlay" @click="closeApplyForm">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>申请职位 - {{ selectedPosition?.roleName }}</h3>
          <button class="close-btn" @click="closeApplyForm">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>姓名 <span class="required">*</span></label>
            <input v-model="applyForm.customerName" type="text" placeholder="请输入您的姓名" />
          </div>
          <div class="form-group">
            <label>联系电话 <span class="required">*</span></label>
            <input v-model="applyForm.phone" type="text" placeholder="请输入手机号" />
          </div>
          <div class="form-group">
            <label>工作经验</label>
            <textarea v-model="applyForm.workExperience" rows="3" placeholder="请描述您的工作经验"></textarea>
          </div>
          <div class="form-group">
            <label>个人技能</label>
            <input v-model="applyForm.skills" type="text" placeholder="请输入您的技能，如：水电维修" />
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="closeApplyForm">取消</button>
            <button class="btn-submit" @click="submitApplication">提交申请</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()
const loading = ref(false)
const positions = ref([])
const myApplications = ref([])
const showApplyForm = ref(false)
const selectedPosition = ref(null)
const applyForm = reactive({
  customerName: '',
  phone: '',
  workExperience: '',
  skills: ''
})

onMounted(() => {
  loadPositions()
  loadMyApplications()
  // 自动填充用户信息
  applyForm.customerName = userStore.userInfo?.realName || userStore.userInfo?.userName || ''
  applyForm.phone = userStore.userInfo?.phone || ''
})

async function loadPositions() {
  loading.value = true
  try {
    const res = await api.get('/property/role/options')
    if (res.code === 200) {
      // 只显示启用的职位
      positions.value = (res.data || []).filter(r => r.status === 1)
    }
  } catch (error) {
    console.error('加载职位失败', error)
  } finally {
    loading.value = false
  }
}

async function loadMyApplications() {
  try {
    // 通过客户ID获取自己的申请记录（status=0 表示申请中）
    const res = await api.get(`/property/worker/customer/${userStore.userInfo?.id}`)
    if (res.code === 200 && res.data) {
      myApplications.value = [res.data]
    } else {
      myApplications.value = []
    }
  } catch (error) {
    console.error('加载申请记录失败', error)
    myApplications.value = []
  }
}

function openApplyForm(position) {
  selectedPosition.value = position
  // 重置表单
  applyForm.customerName = userStore.userInfo?.realName || userStore.userInfo?.userName || ''
  applyForm.phone = userStore.userInfo?.phone || ''
  applyForm.workExperience = ''
  applyForm.skills = ''
  showApplyForm.value = true
}

function closeApplyForm() {
  showApplyForm.value = false
  selectedPosition.value = null
}

async function submitApplication() {
  if (!applyForm.customerName.trim()) {
    alert('请输入姓名')
    return
  }
  if (!applyForm.phone.trim()) {
    alert('请输入联系电话')
    return
  }

  try {
    const res = await api.post('/property/worker/apply', {
      customerId: userStore.userInfo?.id,
      customerName: applyForm.customerName,
      phone: applyForm.phone,
      roleId: selectedPosition.value.id,
      roleName: selectedPosition.value.roleName,
      workExperience: applyForm.workExperience,
      skills: applyForm.skills
    })
    if (res.code === 200) {
      alert('申请提交成功，请等待审核')
      closeApplyForm()
      loadMyApplications()
    } else {
      alert(res.message || '提交失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

function getStatusText(status) {
  const map = { 0: '待审核', 1: '已通过' }
  return map[status] || '未知'
}

function getStatusClass(status) {
  const map = { 0: 'pending', 1: 'approved' }
  return map[status] || ''
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.job-application {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.section-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.section-card h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.section-card h2 svg {
  width: 20px;
  height: 20px;
  color: var(--primary);
}

.loading,
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 40px;
  color: var(--text-muted);
}

.empty svg {
  width: 40px;
  height: 40px;
  opacity: 0.5;
}

.position-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.position-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

.position-info {
  flex: 1;
}

.position-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.position-desc {
  font-size: 13px;
  color: var(--text-secondary);
}

.apply-btn {
  padding: 8px 20px;
  background: var(--gradient-primary);
  color: white;
  border: none;
  border-radius: var(--radius-md);
  font-size: 14px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.apply-btn:hover {
  opacity: 0.9;
}

.application-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.application-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

.app-info {
  flex: 1;
}

.app-position {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.app-time {
  font-size: 13px;
  color: var(--text-secondary);
}

.app-status {
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.app-status.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
}

.app-status.approved {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: #fff;
  border-radius: 12px;
  width: 500px;
  max-width: 90%;
  max-height: 80vh;
  overflow: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  color: #666;
  font-size: 14px;
}

.form-group .required {
  color: #ff4757;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.btn-cancel {
  padding: 10px 20px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 6px;
  cursor: pointer;
}

.btn-submit {
  padding: 10px 20px;
  background: var(--gradient-primary);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
</style>
