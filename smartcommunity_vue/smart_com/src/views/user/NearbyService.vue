<template>
  <div class="nearby-service">
    <!-- 搜索和筛选区 -->
    <div class="search-section">
      <div class="search-bar">
        <div class="search-input">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/>
            <path d="M21 21l-4.35-4.35"/>
          </svg>
          <input 
            v-model="searchKeyword" 
            type="text" 
            placeholder="搜索商家名称、地址..."
            @keyup.enter="handleSearch"
          />
          <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">×</button>
        </div>
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="location-btn" @click="getLocation" :disabled="locationLoading">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
            <circle cx="12" cy="10" r="3"/>
          </svg>
          <span>{{ locationText }}</span>
        </button>
      </div>

      <!-- 分类筛选 -->
      <div class="category-filter">
        <div 
          class="category-item" 
          :class="{ active: !selectedCategory }"
          @click="selectCategory(null)"
        >
          全部
        </div>
        <div 
          v-for="cat in categories" 
          :key="cat.id"
          class="category-item"
          :class="{ active: selectedCategory === cat.id }"
          @click="selectCategory(cat.id)"
        >
          <span class="cat-icon">{{ cat.icon || '📍' }}</span>
          <span class="cat-name">{{ cat.name }}</span>
        </div>
      </div>

      <!-- 距离筛选 -->
      <div class="distance-filter" v-if="hasLocation">
        <span class="filter-label">距离范围：</span>
        <div class="distance-options">
          <button 
            v-for="r in radiusOptions" 
            :key="r.value"
            :class="['distance-btn', { active: radius === r.value }]"
            @click="setRadius(r.value)"
          >
            {{ r.label }}
          </button>
        </div>
      </div>
    </div>

    <!-- 服务列表 -->
    <div class="service-content">
      <!-- 排序控制 -->
      <div class="list-header">
        <div class="result-info">
          <span v-if="loading">加载中...</span>
          <span v-else>共找到 <strong>{{ total }}</strong> 家商户</span>
        </div>
        <div class="sort-options">
          <select v-model="sortBy" class="sort-select">
            <option value="distance">按距离</option>
            <option value="rating">按评分</option>
          </select>
        </div>
      </div>

      <!-- 商户列表 -->
      <div class="merchant-grid" v-if="!loading && merchants.length">
        <div 
          v-for="item in merchants" 
          :key="item.id" 
          class="merchant-card"
          @click="viewDetail(item)"
        >
          <div class="merchant-image">
            <img v-if="item.logo" :src="item.logo" :alt="item.name" @error="handleImgError" />
            <div v-else class="image-placeholder">
              <span>{{ item.name?.charAt(0) }}</span>
            </div>
            <div class="category-badge">{{ item.categoryName }}</div>
          </div>
          <div class="merchant-info">
            <h3 class="merchant-name">{{ item.name }}</h3>
            <div class="merchant-meta">
              <div class="rating">
                <svg viewBox="0 0 24 24" fill="currentColor">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                </svg>
                <span>{{ item.rating?.toFixed(1) || '5.0' }}</span>
              </div>
              <div class="distance" v-if="item.distanceText">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                  <circle cx="12" cy="10" r="3"/>
                </svg>
                <span>{{ item.distanceText }}</span>
              </div>
            </div>
            <p class="merchant-address">{{ item.address }}</p>
            <div class="merchant-hours" v-if="item.businessHours">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
              <span>{{ item.businessHours }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div class="empty-state" v-if="!loading && !merchants.length">
        <div class="empty-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
            <circle cx="12" cy="10" r="3"/>
          </svg>
        </div>
        <h3>暂无周边服务</h3>
        <p v-if="!hasLocation">请点击定位按钮获取当前位置</p>
        <p v-else>当前范围内没有找到商户，试试扩大搜索范围</p>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="total > pageSize">
        <button :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">上一页</button>
        <span class="page-info">{{ pageNum }} / {{ totalPages }}</span>
        <button :disabled="pageNum >= totalPages" @click="changePage(pageNum + 1)">下一页</button>
      </div>
    </div>

    <!-- 商户详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="closeDetail">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ currentMerchant?.name }}</h3>
          <button class="close-btn" @click="closeDetail">×</button>
        </div>
        <div class="modal-body" v-if="currentMerchant">
          <div class="detail-image">
            <img v-if="currentMerchant.logo" :src="currentMerchant.logo" :alt="currentMerchant.name" />
            <div v-else class="image-placeholder large">
              <span>{{ currentMerchant.name?.charAt(0) }}</span>
            </div>
          </div>
          
          <div class="detail-tags">
            <span class="tag category">{{ currentMerchant.categoryName }}</span>
            <span class="tag rating">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
              </svg>
              {{ currentMerchant.rating?.toFixed(1) || '5.0' }}分
            </span>
            <span class="tag distance" v-if="currentMerchant.distanceText">
              {{ currentMerchant.distanceText }}
            </span>
          </div>

          <div class="detail-section">
            <div class="info-row">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                <circle cx="12" cy="10" r="3"/>
              </svg>
              <span>{{ currentMerchant.address }}</span>
            </div>
            <div class="info-row" v-if="currentMerchant.businessHours">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
              <span>营业时间：{{ currentMerchant.businessHours }}</span>
            </div>
            <div class="info-row" v-if="currentMerchant.contactPhone">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/>
              </svg>
              <span>{{ currentMerchant.contactPhone }}</span>
            </div>
          </div>

          <div class="detail-section" v-if="currentMerchant.description">
            <h4>商家简介</h4>
            <p>{{ currentMerchant.description }}</p>
          </div>

          <div class="detail-actions">
            <a v-if="currentMerchant.contactPhone" :href="`tel:${currentMerchant.contactPhone}`" class="action-btn primary">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/>
              </svg>
              联系商家
            </a>
            <button class="action-btn" @click="navigateTo(currentMerchant)" v-if="currentMerchant.longitude && currentMerchant.latitude">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polygon points="3 11 22 2 13 21 11 13 3 11"/>
              </svg>
              导航前往
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import api from '@/api'

// 状态
const loading = ref(false)
const locationLoading = ref(false)
const categories = ref([])
const merchants = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const searchKeyword = ref('')
const selectedCategory = ref(null)
const sortBy = ref('distance')
const radius = ref(5000)
const hasLocation = ref(false)
const longitude = ref(null)
const latitude = ref(null)
const showDetail = ref(false)
const currentMerchant = ref(null)

// 配置
const radiusOptions = [
  { label: '500米', value: 500 },
  { label: '1公里', value: 1000 },
  { label: '3公里', value: 3000 },
  { label: '5公里', value: 5000 },
  { label: '10公里', value: 10000 }
]

// 计算属性
const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)
const locationText = computed(() => {
  if (locationLoading.value) return '定位中...'
  if (hasLocation.value) return '已定位'
  return '点击定位'
})

// 加载分类
async function loadCategories() {
  try {
    const res = await api.get('/nearby/categories')
    if (res.code === 200) {
      categories.value = res.data || []
    }
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

// 获取位置
function getLocation() {
  if (!navigator.geolocation) {
    alert('您的浏览器不支持定位功能')
    return
  }
  
  locationLoading.value = true
  navigator.geolocation.getCurrentPosition(
    (position) => {
      longitude.value = position.coords.longitude
      latitude.value = position.coords.latitude
      hasLocation.value = true
      locationLoading.value = false
      loadMerchants()
    },
    (error) => {
      locationLoading.value = false
      let message = '定位失败'
      switch (error.code) {
        case error.PERMISSION_DENIED:
          message = '请允许访问位置信息'
          break
        case error.POSITION_UNAVAILABLE:
          message = '位置信息不可用'
          break
        case error.TIMEOUT:
          message = '定位超时'
          break
      }
      alert(message)
      // 使用默认位置（北京）
      longitude.value = 116.4074
      latitude.value = 39.9042
      hasLocation.value = true
      loadMerchants()
    },
    { enableHighAccuracy: true, timeout: 10000, maximumAge: 60000 }
  )
}

// 加载商户列表
async function loadMerchants() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }

    let endpoint = '/merchant/list'

    if (hasLocation.value && longitude.value && latitude.value) {
      endpoint = '/nearby/services'
      params.longitude = longitude.value
      params.latitude = latitude.value
      params.radius = radius.value
      if (selectedCategory.value) {
        params.categoryId = selectedCategory.value
      }
      if (searchKeyword.value) {
        params.keyword = searchKeyword.value
      }
    } else {
      if (selectedCategory.value) {
        params.categoryId = selectedCategory.value
      }
      if (searchKeyword.value) {
        params.keyword = searchKeyword.value
      }
    }

    const res = await api.get(endpoint, { params })
    if (res.code === 200) {
      if (endpoint === '/nearby/services') {
        merchants.value = res.data?.list || []
        total.value = res.data?.total || 0
      } else {
        merchants.value = res.data?.list || []
        total.value = res.data?.total || 0
      }

      // 排序
      if (sortBy.value === 'rating') {
        merchants.value.sort((a, b) => (b.rating || 0) - (a.rating || 0))
      }
    }
  } catch (error) {
    console.error('加载商户失败', error)
  } finally {
    loading.value = false
  }
}

// 选择分类
function selectCategory(catId) {
  selectedCategory.value = catId
  pageNum.value = 1
  loadMerchants()
}

// 设置距离范围
function setRadius(r) {
  radius.value = r
  pageNum.value = 1
  loadMerchants()
}

// 搜索
function handleSearch() {
  pageNum.value = 1
  loadMerchants()
}

// 清除搜索
function clearSearch() {
  searchKeyword.value = ''
  pageNum.value = 1
  loadMerchants()
}

// 分页
function changePage(page) {
  pageNum.value = page
  loadMerchants()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 查看详情
async function viewDetail(item) {
  currentMerchant.value = item
  showDetail.value = true
  
  // 如果有位置，获取完整详情
  if (hasLocation.value) {
    try {
      const res = await api.get(`/nearby/services/${item.id}`, {
        params: {
          longitude: longitude.value,
          latitude: latitude.value
        }
      })
      if (res.code === 200) {
        currentMerchant.value = res.data
      }
    } catch (error) {
      console.error('获取详情失败', error)
    }
  }
}

// 关闭详情
function closeDetail() {
  showDetail.value = false
  currentMerchant.value = null
}

// 导航
function navigateTo(item) {
  if (item.longitude && item.latitude) {
    const url = `https://uri.amap.com/navigation?to=${item.longitude},${item.latitude},${item.name}&mode=car&coordinate=gaode`
    window.open(url, '_blank')
  }
}

// 图片错误处理
function handleImgError(e) {
  e.target.style.display = 'none'
}

// 监听排序变化
watch(sortBy, () => {
  if (merchants.value.length) {
    if (sortBy.value === 'rating') {
      merchants.value.sort((a, b) => (b.rating || 0) - (a.rating || 0))
    } else if (hasLocation.value) {
      merchants.value.sort((a, b) => (a.distance || 0) - (b.distance || 0))
    }
  }
})

// 初始化
onMounted(() => {
  loadCategories()
  // 默认使用北京位置
  longitude.value = 116.4074
  latitude.value = 39.9042
  hasLocation.value = true
  loadMerchants()
})
</script>

<style scoped>
.nearby-service {
  max-width: 1200px;
  margin: 0 auto;
}

/* 搜索区域 */
.search-section {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.search-bar {
  display: flex;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-lg);
  flex-wrap: wrap;
}

.search-input {
  flex: 1;
  min-width: 250px;
  position: relative;
  display: flex;
  align-items: center;
}

.search-input svg {
  position: absolute;
  left: 14px;
  width: 18px;
  height: 18px;
  color: var(--text-muted);
}

.search-input input {
  width: 100%;
  padding: 12px 40px 12px 42px;
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  font-size: 14px;
  transition: all 0.2s;
}

.search-input input:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(14, 165, 233, 0.1);
  outline: none;
}

.clear-btn {
  position: absolute;
  right: 12px;
  width: 24px;
  height: 24px;
  border: none;
  background: var(--bg-hover);
  border-radius: 50%;
  color: var(--text-muted);
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-btn {
  padding: 12px 24px;
  background: var(--gradient-primary);
  color: white;
  border: none;
  border-radius: var(--radius-lg);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.search-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(14, 165, 233, 0.3);
}

.location-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: var(--bg-hover);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.location-btn:hover:not(:disabled) {
  border-color: var(--primary);
  color: var(--primary);
}

.location-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.location-btn svg {
  width: 18px;
  height: 18px;
}

/* 分类筛选 */
.category-filter {
  display: flex;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
  margin-bottom: var(--spacing-md);
}

.category-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  background: var(--bg-hover);
  border-radius: var(--radius-lg);
  cursor: pointer;
  font-size: 14px;
  color: var(--text-secondary);
  transition: all 0.2s;
  border: 1px solid transparent;
}

.category-item:hover {
  background: rgba(14, 165, 233, 0.08);
  color: var(--primary);
}

.category-item.active {
  background: var(--gradient-primary);
  color: white;
}

.cat-icon {
  font-size: 16px;
}

/* 距离筛选 */
.distance-filter {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

.filter-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.distance-options {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.distance-btn {
  padding: 6px 14px;
  background: var(--bg-hover);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.distance-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.distance-btn.active {
  background: var(--primary);
  border-color: var(--primary);
  color: white;
}

/* 内容区域 */
.service-content {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
}

.result-info {
  font-size: 14px;
  color: var(--text-secondary);
}

.result-info strong {
  color: var(--primary);
  font-weight: 600;
}

.sort-select {
  padding: 8px 16px;
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  font-size: 14px;
  color: var(--text-primary);
  cursor: pointer;
  outline: none;
}

/* 商户网格 */
.merchant-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--spacing-lg);
}

.merchant-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid var(--border-light);
}

.merchant-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
  border-color: var(--border);
}

.merchant-image {
  position: relative;
  height: 160px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
}

.merchant-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--gradient-primary);
}

.image-placeholder span {
  font-size: 48px;
  color: white;
  font-weight: 700;
}

.image-placeholder.large span {
  font-size: 64px;
}

.category-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 10px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border-radius: var(--radius-sm);
  font-size: 12px;
  backdrop-filter: blur(4px);
}

.merchant-info {
  padding: var(--spacing-md);
}

.merchant-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.merchant-meta {
  display: flex;
  gap: var(--spacing-md);
  margin-bottom: 8px;
}

.rating, .distance {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-secondary);
}

.rating svg {
  width: 14px;
  height: 14px;
  color: #f59e0b;
}

.distance svg {
  width: 14px;
  height: 14px;
  color: var(--primary);
}

.merchant-address {
  font-size: 13px;
  color: var(--text-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6px;
}

.merchant-hours {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-muted);
}

.merchant-hours svg {
  width: 14px;
  height: 14px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: var(--spacing-2xl);
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto var(--spacing-lg);
  background: var(--bg-hover);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-icon svg {
  width: 40px;
  height: 40px;
  color: var(--text-muted);
}

.empty-state h3 {
  font-size: 18px;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.empty-state p {
  color: var(--text-muted);
  font-size: 14px;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--spacing-md);
  margin-top: var(--spacing-xl);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--border-light);
}

.pagination button {
  padding: 10px 20px;
  background: var(--bg-hover);
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.pagination button:hover:not(:disabled) {
  border-color: var(--primary);
  color: var(--primary);
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: var(--text-secondary);
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  padding: var(--spacing-md);
}

.modal-content {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  width: 100%;
  max-width: 500px;
  max-height: 85vh;
  overflow-y: auto;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-light);
}

.modal-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.close-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: var(--bg-hover);
  border-radius: 50%;
  font-size: 24px;
  color: var(--text-muted);
  cursor: pointer;
  transition: all 0.2s;
}

.close-btn:hover {
  background: var(--danger);
  color: white;
}

.modal-body {
  padding: var(--spacing-lg);
}

.detail-image {
  height: 200px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  margin-bottom: var(--spacing-lg);
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-tags {
  display: flex;
  gap: 8px;
  margin-bottom: var(--spacing-lg);
  flex-wrap: wrap;
}

.tag {
  padding: 6px 12px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 500;
}

.tag.category {
  background: rgba(14, 165, 233, 0.1);
  color: var(--primary);
}

.tag.rating {
  background: rgba(245, 158, 11, 0.1);
  color: #d97706;
  display: flex;
  align-items: center;
  gap: 4px;
}

.tag.rating svg {
  width: 14px;
  height: 14px;
}

.tag.distance {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.detail-section {
  margin-bottom: var(--spacing-lg);
}

.detail-section h4 {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
}

.detail-section p {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-sm);
  margin-bottom: var(--spacing-sm);
  font-size: 14px;
  color: var(--text-secondary);
}

.info-row svg {
  width: 18px;
  height: 18px;
  color: var(--primary);
  flex-shrink: 0;
  margin-top: 2px;
}

.detail-actions {
  display: flex;
  gap: var(--spacing-md);
  margin-top: var(--spacing-xl);
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px 20px;
  border-radius: var(--radius-lg);
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;
  border: 1px solid var(--border);
  background: var(--bg-card);
  color: var(--text-primary);
}

.action-btn svg {
  width: 18px;
  height: 18px;
}

.action-btn.primary {
  background: var(--gradient-primary);
  border: none;
  color: white;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

/* 响应式 */
@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
  }

  .search-input {
    min-width: 100%;
  }

  .search-btn, .location-btn {
    width: 100%;
    justify-content: center;
  }

  .merchant-grid {
    grid-template-columns: 1fr;
  }

  .category-filter {
    overflow-x: auto;
    flex-wrap: nowrap;
    padding-bottom: var(--spacing-sm);
    -webkit-overflow-scrolling: touch;
  }

  .category-item {
    flex-shrink: 0;
  }

  .list-header {
    flex-direction: column;
    gap: var(--spacing-sm);
    align-items: flex-start;
  }

  .detail-actions {
    flex-direction: column;
  }
}
</style>
