<template>
  <div class="page-container">
    <!-- 数据概览 -->
    <div class="stats-row">
      <div class="stat-item">
        <div class="stat-value">{{ stats.total }}</div>
        <div class="stat-label">商户总数</div>
      </div>
      <div class="stat-item active">
        <div class="stat-value">{{ stats.active }}</div>
        <div class="stat-label">营业中</div>
      </div>
      <div class="stat-item inactive">
        <div class="stat-value">{{ stats.inactive }}</div>
        <div class="stat-label">休息中</div>
      </div>
      <div class="stat-item rating">
        <div class="stat-value">{{ stats.avgRating }}</div>
        <div class="stat-label">平均评分</div>
      </div>
    </div>

    <div class="page-header">
      <h2>商户管理</h2>
      <div class="header-actions">
        <select v-model="categoryFilter" class="status-select" @change="handleSearch">
          <option value="">全部分类</option>
          <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
        <select v-model="statusFilter" class="status-select" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="1">营业中</option>
          <option value="0">休息</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索商户名称/联系人"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
        <button class="add-btn" @click="addItem">+ 新增商户</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>商户名称</th>
            <th>所属分类</th>
            <th>联系人</th>
            <th>联系电话</th>
            <th>营业时间</th>
            <th>评分</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="9" class="loading-text">加载中...</td>
          </tr>
          <tr v-else-if="!tableData.length">
            <td colspan="9" class="empty-text">暂无数据</td>
          </tr>
          <tr v-for="item in tableData" :key="item.id">
            <td>{{ item.id }}</td>
            <td>
              <div class="merchant-name-cell">
                <div class="merchant-logo" v-if="item.logo">
                  <img :src="item.logo" :alt="item.name" @error="handleImgError" />
                </div>
                <div class="merchant-logo placeholder" v-else>
                  {{ item.name?.charAt(0) }}
                </div>
                <span>{{ item.name }}</span>
              </div>
            </td>
            <td>
              <span class="category-tag">{{ getCategoryName(item.categoryId) }}</span>
            </td>
            <td>{{ item.contactPerson || '-' }}</td>
            <td>{{ item.contactPhone || '-' }}</td>
            <td>{{ item.businessHours || '-' }}</td>
            <td>
              <div class="rating-cell">
                <svg viewBox="0 0 24 24" fill="currentColor" class="star-icon">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                </svg>
                <span>{{ item.rating?.toFixed(1) || '5.0' }}</span>
              </div>
            </td>
            <td>
              <span class="status-tag" :class="item.status === 1 ? 'active' : 'inactive'">
                {{ item.status === 1 ? '营业中' : '休息' }}
              </span>
            </td>
            <td class="action-cell">
              <button class="btn-link" @click="viewDetail(item)">详情</button>
              <button class="btn-link" @click="editItem(item)">编辑</button>
              <button class="btn-link" :class="item.status === 1 ? 'warning' : 'success'" @click="toggleStatus(item)">
                {{ item.status === 1 ? '停业' : '营业' }}
              </button>
              <button class="btn-link danger" @click="deleteItem(item)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <span class="total">共 {{ total }} 条</span>
      <button :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">上一页</button>
      <span class="page-info">{{ pageNum }} / {{ pages }}</span>
      <button :disabled="pageNum >= pages" @click="changePage(pageNum + 1)">下一页</button>
    </div>

    <!-- 新增/编辑弹窗 -->
    <div v-if="showEdit" class="modal-overlay" @click="showEdit = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑商户' : '新增商户' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>服务分类 <span class="required">*</span></label>
            <select v-model="editForm.categoryId">
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>商户名称 <span class="required">*</span></label>
            <input v-model="editForm.name" type="text" placeholder="请输入商户名称" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>联系人</label>
              <input v-model="editForm.contactPerson" type="text" placeholder="联系人" />
            </div>
            <div class="form-group">
              <label>联系电话</label>
              <input v-model="editForm.contactPhone" type="text" placeholder="联系电话" />
            </div>
          </div>
          <div class="form-group">
            <label>营业时间</label>
            <input v-model="editForm.businessHours" type="text" placeholder="如：09:00-21:00" />
          </div>
          <div class="form-group">
            <label>商户地址</label>
            <input v-model="editForm.address" type="text" placeholder="请输入商户地址" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>经度</label>
              <input v-model.number="editForm.longitude" type="number" step="0.000001" placeholder="如：116.4074" />
            </div>
            <div class="form-group">
              <label>纬度</label>
              <input v-model.number="editForm.latitude" type="number" step="0.000001" placeholder="如：39.9042" />
            </div>
          </div>
          <div class="form-group">
            <label>商户Logo</label>
            <input v-model="editForm.logo" type="text" placeholder="Logo图片URL" />
          </div>
          <div class="form-group">
            <label>商户评分</label>
            <input v-model.number="editForm.rating" type="number" step="0.1" min="0" max="5" placeholder="0-5分" />
          </div>
          <div class="form-group">
            <label>商户简介</label>
            <textarea v-model="editForm.description" rows="3" placeholder="请输入商户简介"></textarea>
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="showEdit = false">取消</button>
            <button class="btn-save" @click="saveItem">保存</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content detail-modal" @click.stop>
        <div class="modal-header">
          <h3>商户详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body" v-if="currentMerchant">
          <div class="detail-header">
            <div class="detail-logo">
              <img v-if="currentMerchant.logo" :src="currentMerchant.logo" :alt="currentMerchant.name" />
              <div v-else class="logo-placeholder">{{ currentMerchant.name?.charAt(0) }}</div>
            </div>
            <div class="detail-info">
              <h4>{{ currentMerchant.name }}</h4>
              <div class="detail-tags">
                <span class="tag category">{{ getCategoryName(currentMerchant.categoryId) }}</span>
                <span class="tag" :class="currentMerchant.status === 1 ? 'success' : 'danger'">
                  {{ currentMerchant.status === 1 ? '营业中' : '休息' }}
                </span>
              </div>
              <div class="detail-rating">
                <svg viewBox="0 0 24 24" fill="currentColor">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                </svg>
                <span>{{ currentMerchant.rating?.toFixed(1) || '5.0' }}分</span>
              </div>
            </div>
          </div>
          
          <div class="detail-section">
            <div class="detail-row">
              <span class="label">联系人：</span>
              <span class="value">{{ currentMerchant.contactPerson || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">联系电话：</span>
              <span class="value">{{ currentMerchant.contactPhone || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">营业时间：</span>
              <span class="value">{{ currentMerchant.businessHours || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">商户地址：</span>
              <span class="value">{{ currentMerchant.address || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">坐标位置：</span>
              <span class="value">{{ currentMerchant.longitude }}, {{ currentMerchant.latitude }}</span>
            </div>
          </div>
          
          <div class="detail-section" v-if="currentMerchant.description">
            <h5>商家简介</h5>
            <p>{{ currentMerchant.description }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import api from '@/api'

const loading = ref(false)
const allData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const categoryFilter = ref('')
const statusFilter = ref('')
const categories = ref([])

// 统计数据
const stats = computed(() => {
  const total = allData.value.length
  const active = allData.value.filter(m => m.status === 1).length
  const inactive = total - active
  const avgRating = total > 0 
    ? (allData.value.reduce((sum, m) => sum + (m.rating || 5), 0) / total).toFixed(1)
    : '5.0'
  return { total, active, inactive, avgRating }
})

// 根据筛选条件过滤数据
const filteredData = computed(() => {
  let result = allData.value

  // 按关键词搜索（商户名称或联系人）
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(item =>
      item.name?.toLowerCase().includes(keyword) ||
      item.contactPerson?.toLowerCase().includes(keyword)
    )
  }

  // 按分类筛选
  if (categoryFilter.value) {
    result = result.filter(item => item.categoryId === categoryFilter.value)
  }

  // 按状态筛选
  if (statusFilter.value !== '') {
    const status = parseInt(statusFilter.value)
    result = result.filter(item => item.status === status)
  }

  return result
})

// 分页数据
const tableData = computed(() => {
  const start = (pageNum.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})

const total = computed(() => filteredData.value.length)
const pages = computed(() => Math.ceil(filteredData.value.length / pageSize.value) || 1)

const showEdit = ref(false)
const showDetail = ref(false)
const currentMerchant = ref(null)
const editForm = reactive({
  id: null,
  categoryId: null,
  name: '',
  contactPerson: '',
  contactPhone: '',
  businessHours: '',
  address: '',
  longitude: null,
  latitude: null,
  logo: '',
  rating: 5.0,
  description: ''
})

onMounted(() => {
  loadCategories()
  loadData()
})

async function loadCategories() {
  try {
    const res = await api.get('/service/category/list', { params: { pageNum: 1, pageSize: 100 } })
    if (res.code === 200) {
      categories.value = res.data?.list || []
    }
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/merchant/list', {
      params: {
        pageNum: 1,
        pageSize: 1000
      }
    })
    if (res.code === 200) {
      allData.value = res.data?.list || []
    }
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
}

function resetSearch() {
  searchKeyword.value = ''
  categoryFilter.value = ''
  statusFilter.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function getCategoryName(categoryId) {
  const cat = categories.value.find(c => c.id === categoryId)
  return cat ? cat.name : '-'
}

function handleImgError(e) {
  e.target.style.display = 'none'
}

function addItem() {
  Object.assign(editForm, {
    id: null,
    categoryId: categories.value[0]?.id || null,
    name: '',
    contactPerson: '',
    contactPhone: '',
    businessHours: '',
    address: '',
    longitude: null,
    latitude: null,
    logo: '',
    rating: 5.0,
    description: ''
  })
  showEdit.value = true
}

function editItem(item) {
  Object.assign(editForm, {
    id: item.id,
    categoryId: item.categoryId,
    name: item.name,
    contactPerson: item.contactPerson || '',
    contactPhone: item.contactPhone || '',
    businessHours: item.businessHours || '',
    address: item.address || '',
    longitude: item.longitude || null,
    latitude: item.latitude || null,
    logo: item.logo || '',
    rating: item.rating || 5.0,
    description: item.description || ''
  })
  showEdit.value = true
}

function viewDetail(item) {
  currentMerchant.value = item
  showDetail.value = true
}

async function saveItem() {
  if (!editForm.name || !editForm.categoryId) {
    alert('请填写必填项')
    return
  }
  try {
    const res = editForm.id
      ? await api.put(`/merchant/${editForm.id}`, editForm)
      : await api.post('/merchant', editForm)
    if (res.code === 200) {
      alert(editForm.id ? '更新成功' : '新增成功')
      showEdit.value = false
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function toggleStatus(item) {
  const newStatus = item.status === 1 ? 0 : 1
  try {
    const res = await api.put(`/merchant/${item.id}/status`, null, {
      params: { status: newStatus }
    })
    if (res.code === 200) {
      alert(newStatus === 1 ? '已设为营业中' : '已设为休息')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function deleteItem(item) {
  if (!confirm(`确定要删除商户 ${item.name} 吗？`)) return
  try {
    const res = await api.delete(`/merchant/${item.id}`)
    if (res.code === 200) {
      alert('删除成功')
      loadData()
    } else {
      alert(res.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}
</script>

<style scoped>
.page-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

/* 统计行 */
.stats-row {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  flex: 1;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  padding: 16px 20px;
  text-align: center;
  border: 1px solid #e2e8f0;
}

.stat-item.active {
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  border-color: #10b981;
}

.stat-item.inactive {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-color: #f43f5e;
}

.stat-item.rating {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-color: #f59e0b;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
}

.stat-item.active .stat-value {
  color: #059669;
}

.stat-item.inactive .stat-value {
  color: #e11d48;
}

.stat-item.rating .stat-value {
  color: #d97706;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
  margin-top: 4px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 10px;
}

.page-header h2 {
  font-size: 18px;
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.status-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  outline: none;
}

.header-actions input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  width: 150px;
  outline: none;
}

.search-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.reset-btn {
  padding: 8px 20px;
  background: #6c757d;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.add-btn {
  padding: 8px 20px;
  background: #28a745;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.table-container {
  overflow-x: auto;
  margin-bottom: 20px;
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

.loading-text,
.empty-text {
  text-align: center;
  color: #999;
  padding: 40px !important;
}

/* 商户名称单元格 */
.merchant-name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.merchant-logo {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.merchant-logo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.merchant-logo.placeholder {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}

/* 分类标签 */
.category-tag {
  display: inline-block;
  padding: 4px 10px;
  background: rgba(14, 165, 233, 0.1);
  color: #0ea5e9;
  border-radius: 12px;
  font-size: 12px;
}

/* 评分单元格 */
.rating-cell {
  display: flex;
  align-items: center;
  gap: 4px;
}

.star-icon {
  width: 14px;
  height: 14px;
  color: #f59e0b;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.status-tag.active {
  background: #d4edda;
  color: #155724;
}

.status-tag.inactive {
  background: #f8d7da;
  color: #721c24;
}

.action-cell {
  white-space: nowrap;
}

.btn-link {
  background: none;
  border: none;
  color: #667eea;
  cursor: pointer;
  margin-right: 8px;
  font-size: 13px;
}

.btn-link:hover {
  text-decoration: underline;
}

.btn-link.danger {
  color: #ff4757;
}

.btn-link.warning {
  color: #ffa502;
}

.btn-link.success {
  color: #2ed573;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.pagination .total {
  color: #666;
  margin-right: 20px;
}

.pagination button {
  padding: 6px 12px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
}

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
  width: 550px;
  max-width: 90%;
  max-height: 80vh;
  overflow: auto;
}

.modal-content.detail-modal {
  width: 600px;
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

.required {
  color: #ff4757;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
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

.btn-save {
  padding: 10px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

/* 详情弹窗样式 */
.detail-header {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
}

.detail-logo {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
}

.detail-logo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.logo-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 700;
}

.detail-info h4 {
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 12px 0;
}

.detail-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.tag {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.tag.category {
  background: rgba(14, 165, 233, 0.1);
  color: #0ea5e9;
}

.tag.success {
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
}

.tag.danger {
  background: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

.detail-rating {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 18px;
  font-weight: 600;
  color: #f59e0b;
}

.detail-rating svg {
  width: 20px;
  height: 20px;
}

.detail-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
}

.detail-section h5 {
  font-size: 14px;
  font-weight: 600;
  color: #64748b;
  margin: 0 0 12px 0;
}

.detail-row {
  display: flex;
  padding: 8px 0;
  border-bottom: 1px solid #e2e8f0;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-row .label {
  width: 80px;
  color: #64748b;
  font-size: 14px;
}

.detail-row .value {
  flex: 1;
  color: #1e293b;
  font-size: 14px;
}

.detail-section p {
  color: #475569;
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
}

/* 响应式 */
@media (max-width: 768px) {
  .stats-row {
    flex-wrap: wrap;
  }
  
  .stat-item {
    flex: 1 1 45%;
    margin-bottom: 12px;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-actions {
    width: 100%;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
