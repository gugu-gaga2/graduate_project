<template>
  <div class="worker-tasks">
    <div class="page-header">
      <h1>我的工作任务</h1>
      <div class="task-stats">
        <div class="stat-item">
          <span class="stat-value">{{ processingCount }}</span>
          <span class="stat-label">处理中</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ completedCount }}</span>
          <span class="stat-label">已完成</span>
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>

    <!-- 空状态 -->
    <div v-else-if="tasks.length === 0" class="empty-state">
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
      </svg>
      <h3>暂无工作任务</h3>
      <p>当前没有分配给您的工作任务</p>
    </div>

    <!-- 任务列表 -->
    <div v-else class="task-list">
      <div
        v-for="task in tasks"
        :key="task.id"
        class="task-card"
        :class="{ processing: task.status === 1, completed: task.status === 2 }"
      >
        <div class="task-header">
          <div class="task-no">{{ task.orderNo }}</div>
          <div class="task-status" :class="getStatusClass(task.status)">
            {{ getStatusText(task.status) }}
          </div>
        </div>

        <div class="task-body">
          <div class="task-info">
            <div class="info-item">
              <span class="label">报修类型</span>
              <span class="value">{{ getRepairTypeText(task.repairType) }}</span>
            </div>
            <div class="info-item">
              <span class="label">紧急程度</span>
              <span class="value urgency" :class="getUrgencyClass(task.urgencyLevel)">
                {{ getUrgencyText(task.urgencyLevel) }}
              </span>
            </div>
          </div>
          <div class="task-content">{{ task.repairContent }}</div>
          <div class="task-info">
            <div class="info-item">
              <span class="label">报修人</span>
              <span class="value">{{ task.customerName }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系电话</span>
              <span class="value">{{ task.contactPhone }}</span>
            </div>
          </div>
          <div class="task-address">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
              <circle cx="12" cy="10" r="3"/>
            </svg>
            <span>{{ task.address }}</span>
          </div>
        </div>

        <div class="task-footer">
          <div class="task-time">
            <span v-if="task.assignTime">指派时间：{{ formatDate(task.assignTime) }}</span>
            <span v-if="task.completeTime">完成时间：{{ formatDate(task.completeTime) }}</span>
          </div>
          <div v-if="task.status === 1" class="task-actions">
            <button class="btn-complete" @click="openCompleteModal(task)">
              完成维修
            </button>
          </div>
          <div v-if="task.status === 2" class="task-result">
            <span class="result-label">维修结果：</span>
            <span class="result-text">{{ task.repairResult }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 完成维修弹窗 -->
    <div v-if="showCompleteModal" class="modal-overlay" @click="closeCompleteModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>完成维修</h3>
          <button class="close-btn" @click="closeCompleteModal">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>工单编号</label>
            <div class="static-text">{{ selectedTask?.orderNo }}</div>
          </div>
          <div class="form-group">
            <label>维修结果 <span class="required">*</span></label>
            <textarea
              v-model="completeForm.repairResult"
              rows="4"
              placeholder="请填写维修结果说明..."
            ></textarea>
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="closeCompleteModal">取消</button>
            <button class="btn-submit" @click="submitComplete">提交</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()
const loading = ref(false)
const tasks = ref([])
const showCompleteModal = ref(false)
const selectedTask = ref(null)
const completeForm = ref({
  repairResult: ''
})

// 计算处理中和已完成的数量
const processingCount = computed(() => tasks.value.filter(t => t.status === 1).length)
const completedCount = computed(() => tasks.value.filter(t => t.status === 2).length)

// 加载工作任务
async function loadTasks() {
  loading.value = true
  try {
    const res = await api.get('/repair/worker/tasks')
    if (res.code === 200) {
      tasks.value = res.data || []
    }
  } catch (error) {
    console.error('加载任务失败', error)
  } finally {
    loading.value = false
  }
}

// 打开完成弹窗
function openCompleteModal(task) {
  selectedTask.value = task
  completeForm.value.repairResult = ''
  showCompleteModal.value = true
}

// 关闭完成弹窗
function closeCompleteModal() {
  showCompleteModal.value = false
  selectedTask.value = null
}

// 提交完成
async function submitComplete() {
  if (!completeForm.value.repairResult.trim()) {
    alert('请填写维修结果')
    return
  }

  try {
    const res = await api.put(`/repair/worker/complete/${selectedTask.value.id}`, {
      repairResult: completeForm.value.repairResult
    })
    if (res.code === 200) {
      alert('提交成功')
      closeCompleteModal()
      loadTasks()
    } else {
      alert(res.message || '提交失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

// 获取状态文本
function getStatusText(status) {
  const map = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭', 4: '已取消' }
  return map[status] || '未知'
}

// 获取状态样式
function getStatusClass(status) {
  const map = { 0: 'pending', 1: 'processing', 2: 'completed', 3: 'closed', 4: 'cancelled' }
  return map[status] || ''
}

// 获取报修类型文本
function getRepairTypeText(type) {
  const map = { 1: '水电维修', 2: '门窗维修', 3: '公共设施', 4: '其他' }
  return map[type] || '未知'
}

// 获取紧急程度文本
function getUrgencyText(level) {
  const map = { 1: '一般', 2: '紧急', 3: '非常紧急' }
  return map[level] || '未知'
}

// 获取紧急程度样式
function getUrgencyClass(level) {
  const map = { 1: 'normal', 2: 'urgent', 3: 'critical' }
  return map[level] || ''
}

// 格式化日期
function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

onMounted(() => {
  loadTasks()
})
</script>

<style scoped>
.worker-tasks {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
}

.task-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 20px;
  background: var(--bg-card);
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary);
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}

/* 加载状态 */
.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 60px;
  color: var(--text-muted);
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid var(--border);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
}

.empty-state svg {
  width: 64px;
  height: 64px;
  color: var(--text-muted);
  opacity: 0.5;
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 18px;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.empty-state p {
  color: var(--text-secondary);
}

/* 任务列表 */
.task-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.task-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  overflow: hidden;
  transition: box-shadow 0.2s;
}

.task-card:hover {
  box-shadow: var(--shadow-md);
}

.task-card.processing {
  border-left: 4px solid var(--primary);
}

.task-card.completed {
  border-left: 4px solid var(--success);
  opacity: 0.8;
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: var(--bg-light);
  border-bottom: 1px solid var(--border-light);
}

.task-no {
  font-weight: 600;
  color: var(--text-primary);
}

.task-status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.task-status.pending { background: rgba(245, 158, 11, 0.1); color: #d97706; }
.task-status.processing { background: rgba(14, 165, 233, 0.1); color: #0284c7; }
.task-status.completed { background: rgba(34, 197, 94, 0.1); color: #16a34a; }
.task-status.closed { background: rgba(107, 114, 128, 0.1); color: #6b7280; }
.task-status.cancelled { background: rgba(239, 68, 68, 0.1); color: #dc2626; }

.task-body {
  padding: 20px;
}

.task-info {
  display: flex;
  gap: 24px;
  margin-bottom: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item .label {
  font-size: 13px;
  color: var(--text-muted);
}

.info-item .value {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
}

.urgency.normal { color: var(--text-secondary); }
.urgency.urgent { color: #f59e0b; }
.urgency.critical { color: #ef4444; font-weight: 600; }

.task-content {
  padding: 12px 16px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
  color: var(--text-primary);
  line-height: 1.6;
}

.task-address {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--text-secondary);
  font-size: 14px;
}

.task-address svg {
  width: 16px;
  height: 16px;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid var(--border-light);
  background: var(--bg-light);
}

.task-time {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  color: var(--text-muted);
}

.task-actions {
  display: flex;
  gap: 12px;
}

.btn-complete {
  padding: 10px 20px;
  background: var(--gradient-primary);
  color: white;
  border: none;
  border-radius: var(--radius-md);
  font-size: 14px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.btn-complete:hover {
  opacity: 0.9;
}

.task-result {
  font-size: 14px;
}

.result-label {
  color: var(--text-muted);
}

.result-text {
  color: var(--text-primary);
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

.form-group .static-text {
  padding: 10px;
  background: var(--bg-light);
  border-radius: 6px;
  color: var(--text-primary);
}

.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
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
