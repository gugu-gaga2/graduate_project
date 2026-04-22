<template>
  <div class="dashboard-container">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 3h18v18H3z"/>
            <path d="M3 9h18"/>
            <path d="M9 21V9"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalMerchants }}</div>
          <div class="stat-label">商户总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b 0%, #f97316 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalCategories }}</div>
          <div class="stat-label">服务分类</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981 0%, #22c55e 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <polyline points="12 6 12 12 16 14"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.activeMerchants }}</div>
          <div class="stat-label">营业中</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f43f5e 0%, #ec4899 100%);">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.avgRating }}</div>
          <div class="stat-label">平均评分</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <!-- 分类分布 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>商户分类分布</h3>
        </div>
        <div class="chart-body">
          <div class="category-chart">
            <div 
              v-for="(item, index) in categoryStats" 
              :key="item.name"
              class="category-bar"
            >
              <div class="bar-label">
                <span class="bar-dot" :style="{ background: chartColors[index % chartColors.length] }"></span>
                <span class="bar-name">{{ item.name }}</span>
              </div>
              <div class="bar-track">
                <div 
                  class="bar-fill" 
                  :style="{ 
                    width: getPercentage(item.count) + '%',
                    background: chartColors[index % chartColors.length]
                  }"
                ></div>
              </div>
              <div class="bar-count">{{ item.count }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 评分分布 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>评分分布</h3>
        </div>
        <div class="chart-body">
          <div class="rating-chart">
            <div 
              v-for="rating in ratingDistribution" 
              :key="rating.label"
              class="rating-item"
            >
              <div class="rating-label">{{ rating.label }}星</div>
              <div class="rating-bar-wrapper">
                <div 
                  class="rating-bar" 
                  :style="{ width: rating.percentage + '%' }"
                  :class="rating.class"
                ></div>
              </div>
              <div class="rating-count">{{ rating.count }}家</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 最近商户 -->
    <div class="recent-section">
      <div class="section-header">
        <h3>最近添加商户</h3>
        <router-link to="/admin/merchant" class="view-all">查看全部</router-link>
      </div>
      <div class="merchant-list">
        <div 
          v-for="merchant in recentMerchants" 
          :key="merchant.id"
          class="merchant-item"
        >
          <div class="merchant-avatar">
            <span>{{ merchant.name?.charAt(0) }}</span>
          </div>
          <div class="merchant-info">
            <div class="merchant-name">{{ merchant.name }}</div>
            <div class="merchant-category">{{ merchant.categoryName }}</div>
          </div>
          <div class="merchant-meta">
            <div class="merchant-rating">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
              </svg>
              {{ merchant.rating?.toFixed(1) || '5.0' }}
            </div>
            <div class="merchant-status" :class="merchant.status === 1 ? 'active' : 'inactive'">
              {{ merchant.status === 1 ? '营业中' : '休息' }}
            </div>
          </div>
        </div>
        <div v-if="!recentMerchants.length" class="empty-state">
          暂无商户数据
        </div>
      </div>
    </div>

    <!-- 快捷操作 -->
    <div class="quick-actions">
      <router-link to="/admin/service/category" class="action-btn">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/>
        </svg>
        管理分类
      </router-link>
      <router-link to="/admin/merchant" class="action-btn primary">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M3 3h18v18H3z"/>
          <path d="M3 9h18"/>
          <path d="M9 21V9"/>
        </svg>
        管理商户
      </router-link>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/api'

// 状态
const categories = ref([])
const merchants = ref([])
const loading = ref(false)

// 图表颜色
const chartColors = [
  '#667eea', '#f59e0b', '#10b981', '#f43f5e', '#8b5cf6', 
  '#06b6d4', '#ec4899', '#64748b'
]

// 统计数据
const stats = computed(() => {
  const total = merchants.value.length
  const active = merchants.value.filter(m => m.status === 1).length
  const avgRating = total > 0 
    ? (merchants.value.reduce((sum, m) => sum + (m.rating || 5), 0) / total).toFixed(1)
    : '5.0'
  
  return {
    totalMerchants: total,
    totalCategories: categories.value.length,
    activeMerchants: active,
    avgRating: avgRating
  }
})

// 分类统计
const categoryStats = computed(() => {
  const categoryMap = new Map()
  
  merchants.value.forEach(m => {
    const name = m.categoryName || '未分类'
    categoryMap.set(name, (categoryMap.get(name) || 0) + 1)
  })
  
  return Array.from(categoryMap.entries())
    .map(([name, count]) => ({ name, count }))
    .sort((a, b) => b.count - a.count)
})

// 评分分布
const ratingDistribution = computed(() => {
  const distribution = { 5: 0, 4: 0, 3: 0, 2: 0, 1: 0 }
  
  merchants.value.forEach(m => {
    const rating = Math.floor(m.rating || 5)
    if (rating >= 1 && rating <= 5) {
      distribution[rating]++
    }
  })
  
  const total = merchants.value.length || 1
  const classMap = { 5: 'excellent', 4: 'good', 3: 'average', 2: 'poor', 1: 'bad' }
  
  return Object.entries(distribution)
    .map(([label, count]) => ({
      label,
      count,
      percentage: (count / total) * 100,
      class: classMap[label]
    }))
    .reverse()
})

// 最近商户
const recentMerchants = computed(() => {
  return [...merchants.value]
    .sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
    .slice(0, 5)
})

// 获取百分比
function getPercentage(count) {
  const max = Math.max(...categoryStats.value.map(c => c.count), 1)
  return (count / max) * 100
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    // 并行加载分类和商户
    const [catRes, merchantRes] = await Promise.all([
      api.get('/service/category/list', { params: { pageNum: 1, pageSize: 100 } }),
      api.get('/merchant/list', { params: { pageNum: 1, pageSize: 1000 } })
    ])
    
    if (catRes.code === 200) {
      categories.value = catRes.data?.list || []
    }
    
    if (merchantRes.code === 200) {
      merchants.value = merchantRes.data?.list || []
    }
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-container {
  max-width: 1200px;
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
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 28px;
  height: 28px;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: var(--text-muted);
  margin-top: 4px;
}

/* 图表区域 */
.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.chart-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  overflow: hidden;
}

.chart-header {
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-light);
}

.chart-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.chart-body {
  padding: var(--spacing-lg);
}

/* 分类图表 */
.category-chart {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.category-bar {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.bar-label {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100px;
  flex-shrink: 0;
}

.bar-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.bar-name {
  font-size: 13px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.bar-track {
  flex: 1;
  height: 8px;
  background: var(--bg-hover);
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.6s ease;
}

.bar-count {
  width: 40px;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

/* 评分图表 */
.rating-chart {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.rating-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.rating-label {
  width: 50px;
  font-size: 13px;
  color: var(--text-secondary);
}

.rating-bar-wrapper {
  flex: 1;
  height: 20px;
  background: var(--bg-hover);
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.rating-bar {
  height: 100%;
  border-radius: var(--radius-sm);
  transition: width 0.6s ease;
}

.rating-bar.excellent { background: linear-gradient(90deg, #10b981, #22c55e); }
.rating-bar.good { background: linear-gradient(90deg, #0ea5e9, #06b6d4); }
.rating-bar.average { background: linear-gradient(90deg, #f59e0b, #f97316); }
.rating-bar.poor { background: linear-gradient(90deg, #f43f5e, #ec4899); }
.rating-bar.bad { background: linear-gradient(90deg, #ef4444, #dc2626); }

.rating-count {
  width: 50px;
  text-align: right;
  font-size: 13px;
  color: var(--text-muted);
}

/* 最近商户 */
.recent-section {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
  margin-bottom: var(--spacing-xl);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-light);
}

.section-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.view-all {
  font-size: 14px;
  color: var(--primary);
  text-decoration: none;
}

.view-all:hover {
  text-decoration: underline;
}

.merchant-list {
  padding: var(--spacing-md);
}

.merchant-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  border-radius: var(--radius-md);
  transition: background 0.2s;
}

.merchant-item:hover {
  background: var(--bg-hover);
}

.merchant-avatar {
  width: 44px;
  height: 44px;
  background: var(--gradient-primary);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 18px;
  flex-shrink: 0;
}

.merchant-info {
  flex: 1;
}

.merchant-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.merchant-category {
  font-size: 13px;
  color: var(--text-muted);
}

.merchant-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.merchant-rating {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #f59e0b;
}

.merchant-rating svg {
  width: 14px;
  height: 14px;
}

.merchant-status {
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.merchant-status.active {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.merchant-status.inactive {
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

.empty-state {
  text-align: center;
  padding: var(--spacing-xl);
  color: var(--text-muted);
}

/* 快捷操作 */
.quick-actions {
  display: flex;
  gap: var(--spacing-md);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border-radius: var(--radius-lg);
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.2s;
  border: 1px solid var(--border);
  background: var(--bg-card);
  color: var(--text-primary);
}

.action-btn svg {
  width: 18px;
  height: 18px;
}

.action-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.action-btn.primary {
  background: var(--gradient-primary);
  border: none;
  color: white;
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(14, 165, 233, 0.3);
}

/* 响应式 */
@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .charts-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    padding: var(--spacing-md);
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
  }
  
  .stat-icon svg {
    width: 24px;
    height: 24px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .quick-actions {
    flex-direction: column;
  }
  
  .action-btn {
    justify-content: center;
  }
}
</style>
