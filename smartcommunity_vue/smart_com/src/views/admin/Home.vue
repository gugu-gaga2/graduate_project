<template>
  <div class="admin-home">
    <h2 class="page-title">管理员控制台</h2>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">👥</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.customers }}</span>
          <span class="stat-label">客户总数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">🔧</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.pendingRepairs }}</span>
          <span class="stat-label">待处理报修</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">🚗</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.availableParking }}</span>
          <span class="stat-label">空闲车位</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">📢</div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.notices }}</span>
          <span class="stat-label">已发布公告</span>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="quick-actions">
      <h3>快捷操作</h3>
      <div class="actions-grid">
        <router-link to="/admin/customer" class="action-item">
          <span class="icon">👥</span>
          <span>客户管理</span>
        </router-link>
        <router-link to="/admin/repair" class="action-item">
          <span class="icon">🔧</span>
          <span>报修管理</span>
        </router-link>
        <router-link to="/admin/notice" class="action-item">
          <span class="icon">📢</span>
          <span>发布公告</span>
        </router-link>
        <router-link to="/admin/survey" class="action-item">
          <span class="icon">📝</span>
          <span>问卷调查</span>
        </router-link>
      </div>
    </div>

    <!-- 最近报修 -->
    <div class="recent-section">
      <h3>最近报修工单</h3>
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
              <td>{{ item.orderNo }}</td>
              <td>{{ item.customerName }}</td>
              <td>{{ getRepairType(item.repairType) }}</td>
              <td>
                <span class="status-tag" :class="getRepairStatusClass(item.status)">
                  {{ getRepairStatus(item.status) }}
                </span>
              </td>
              <td>{{ formatDate(item.createTime) }}</td>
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
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}

.quick-actions {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.quick-actions h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 16px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: #f8f9fc;
  border-radius: 8px;
  text-decoration: none;
  color: #333;
  transition: all 0.3s;
}

.action-item:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  transform: translateY(-2px);
}

.action-item .icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.recent-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.recent-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 16px;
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
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.data-table th {
  font-weight: 500;
  color: #666;
  background: #fafafa;
}

.data-table td {
  color: #333;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.status-tag.pending {
  background: #fff3cd;
  color: #856404;
}

.status-tag.processing {
  background: #cce5ff;
  color: #004085;
}

.status-tag.completed {
  background: #d4edda;
  color: #155724;
}

.status-tag.closed,
.status-tag.cancelled {
  background: #e2e3e5;
  color: #6c757d;
}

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
