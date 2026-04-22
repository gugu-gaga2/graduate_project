<template>
  <div class="admin-home">
    <h2 class="page-title">管理员控制台</h2>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #0ea5e9 0%, #06b6d4 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
            <circle cx="9" cy="7" r="4"/>
            <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
            <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.customers }}</span>
          <span class="stat-label">客户总数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pendingRepairs }}</span>
          <span class="stat-label">待处理报修</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #22c55e 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="18" height="18" rx="2"/>
            <circle cx="9" cy="12" r="2"/>
            <path d="M15 9h2"/>
            <path d="M15 15h2"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.availableParking }}</span>
          <span class="stat-label">空闲车位</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #8b5cf6 0%, #a855f7 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
            <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.notices }}</span>
          <span class="stat-label">已发布公告</span>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="quick-actions">
      <h3>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>
        </svg>
        快捷操作
      </h3>
      <div class="actions-grid">
        <router-link to="/admin/customer" class="action-item">
          <div class="action-icon" style="background: rgba(14, 165, 233, 0.1); color: var(--primary);">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
            </svg>
          </div>
          <span>客户管理</span>
        </router-link>
        <router-link to="/admin/repair" class="action-item">
          <div class="action-icon" style="background: rgba(245, 158, 11, 0.1); color: #f59e0b;">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
            </svg>
          </div>
          <span>报修管理</span>
        </router-link>
        <router-link to="/admin/notice" class="action-item">
          <div class="action-icon" style="background: rgba(139, 92, 246, 0.1); color: #8b5cf6;">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
            </svg>
          </div>
          <span>发布公告</span>
        </router-link>
        <router-link to="/admin/survey" class="action-item">
          <div class="action-icon" style="background: rgba(16, 185, 129, 0.1); color: #10b981;">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
              <polyline points="14 2 14 8 20 8"/>
              <line x1="16" y1="13" x2="8" y2="13"/>
              <line x1="16" y1="17" x2="8" y2="17"/>
            </svg>
          </div>
          <span>问卷调查</span>
        </router-link>
      </div>
    </div>

    <!-- 最近报修 -->
    <div class="recent-section">
      <h3>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10"/>
          <polyline points="12 6 12 12 16 14"/>
        </svg>
        最近报修工单
      </h3>
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>工单编号</th>
              <th>报修人</th>
              <th>报修类型</th>
              <th>状态</th>
              <th>提交时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in recentRepairs" :key="item.id">
              <td><span class="order-no">{{ item.orderNo }}</span></td>
              <td>{{ item.customerName }}</td>
              <td>{{ getRepairType(item.repairType) }}</td>
              <td>
                <span class="status-tag" :class="getRepairStatusClass(item.status)">
                  {{ getRepairStatus(item.status) }}
                </span>
              </td>
              <td class="date-cell">{{ formatDate(item.createTime) }}</td>
            </tr>
            <tr v-if="!recentRepairs.length">
              <td colspan="5" class="empty-cell">暂无报修工单</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'

const stats = ref({
  customers: 0,
  pendingRepairs: 0,
  availableParking: 0,
  notices: 0
})

const recentRepairs = ref([])

onMounted(async () => {
  await Promise.all([
    loadStats(),
    loadRecentRepairs()
  ])
})

async function loadStats() {
  try {
    // 并行请求统计数据
    const [customerRes, repairRes, parkingRes, noticeRes] = await Promise.all([
      api.get('/customer/list', { params: { pageNum: 1, pageSize: 1 } }),
      api.get('/repair/statistics'),
      api.get('/parking/space/statistics'),
      api.get('/notice/statistics')
    ])
    
    stats.value.customers = customerRes.data?.total || 0
    stats.value.pendingRepairs = repairRes.data?.pending || 0
    stats.value.availableParking = parkingRes.data?.available || 0
    stats.value.notices = noticeRes.data?.published || 0
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

async function loadRecentRepairs() {
  try {
    const res = await api.get('/repair/list', { params: { pageNum: 1, pageSize: 5 } })
    recentRepairs.value = res.data?.list || []
  } catch (error) {
    console.error('加载报修数据失败', error)
  }
}

function getRepairType(type) {
  const types = { 1: '水电维修', 2: '门窗维修', 3: '公共设施', 4: '其他' }
  return types[type] || '未知'
}

function getRepairStatus(status) {
  const statusMap = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭', 4: '已取消' }
  return statusMap[status] || '未知'
}

function getRepairStatusClass(status) {
  const classMap = { 0: 'pending', 1: 'processing', 2: 'completed', 3: 'closed', 4: 'cancelled' }
  return classMap[status] || ''
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.admin-home {
  padding: 0;
  max-width: 1400px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: var(--spacing-xl);
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.stat-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
  margin-top: 2px;
}

/* 快捷操作 */
.quick-actions {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.quick-actions h3 {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
}

.quick-actions h3 svg {
  width: 18px;
  height: 18px;
  color: var(--primary);
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-md);
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-lg);
  background: var(--bg-light);
  border-radius: var(--radius-md);
  text-decoration: none;
  color: var(--text-primary);
  transition: all 0.2s;
  border: 1px solid transparent;
}

.action-item:hover {
  background: var(--bg-card);
  border-color: var(--border);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-icon svg {
  width: 24px;
  height: 24px;
}

.action-item span {
  font-size: 14px;
  font-weight: 500;
}

/* 最近报修 */
.recent-section {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.recent-section h3 {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
}

.recent-section h3 svg {
  width: 18px;
  height: 18px;
  color: var(--primary);
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: var(--spacing-md);
  text-align: left;
  border-bottom: 1px solid var(--border-light);
}

.data-table th {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  background: var(--bg-light);
}

.data-table td {
  font-size: 14px;
  color: var(--text-primary);
}

.order-no {
  font-family: 'SF Mono', 'Monaco', monospace;
  font-size: 13px;
  background: var(--bg-light);
  padding: 4px 8px;
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
}

.date-cell {
  color: var(--text-secondary);
  font-size: 13px;
}

.empty-cell {
  text-align: center;
  color: var(--text-muted);
  padding: var(--spacing-xl);
}

/* 状态标签 */
.status-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
  font-weight: 500;
}

.status-tag.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
}

.status-tag.processing {
  background: rgba(59, 130, 246, 0.1);
  color: #2563eb;
}

.status-tag.completed {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.status-tag.closed,
.status-tag.cancelled {
  background: rgba(100, 116, 139, 0.1);
  color: #64748b;
}

/* 响应式 */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
