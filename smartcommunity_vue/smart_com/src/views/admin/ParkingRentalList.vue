<template>
  <div class="page-container">
    <div class="page-header">
      <h2>车位租买管理</h2>
      <div class="header-actions">
        <select v-model="typeFilter" class="status-select" @change="handleSearch">
          <option value="">全部类型</option>
          <option value="1">租赁</option>
          <option value="2">购买</option>
        </select>
        <select v-model="statusFilter" class="status-select" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="0">待审核</option>
          <option value="1">已通过</option>
          <option value="3">已取消</option>
          <option value="4">已拒绝</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索申请人/合同编号"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>合同编号</th>
            <th>申请人</th>
            <th>联系电话</th>
            <th>车位编号</th>
            <th>交易类型</th>
            <th>金额</th>
            <th>支付方式</th>
            <th>支付状态</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="11" class="loading-text">加载中...</td>
          </tr>
          <tr v-else-if="!tableData.length">
            <td colspan="11" class="empty-text">暂无数据</td>
          </tr>
          <tr v-for="item in tableData" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.contractNo || '-' }}</td>
            <td>{{ item.customerName }}</td>
            <td>{{ item.customerPhone || '-' }}</td>
            <td>{{ item.spaceNo || '-' }}</td>
            <td>
              <span class="type-tag" :class="item.dealType === 1 ? 'rent' : 'buy'">
                {{ item.dealType === 1 ? '租赁' : '购买' }}
              </span>
            </td>
            <td>¥{{ item.dealPrice || 0 }}</td>
            <td>{{ getPaymentMethod(item.paymentMethod) }}</td>
            <td>
              <span class="pay-status" :class="getPayStatusClass(item.paymentStatus)">
                {{ getPayStatusText(item.paymentStatus) }}
              </span>
            </td>
            <td>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </td>
            <td class="action-cell">
              <button class="btn-link" @click="viewDetail(item)">查看</button>
              <button v-if="item.status === 0" class="btn-link success" @click="approveItem(item)">通过</button>
              <button v-if="item.status === 0" class="btn-link danger" @click="rejectItem(item)">拒绝</button>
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

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>申请详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-row">
            <span class="label">合同编号：</span>
            <span>{{ currentItem?.contractNo || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">申请人：</span>
            <span>{{ currentItem?.customerName }}</span>
          </div>
          <div class="detail-row">
            <span class="label">联系电话：</span>
            <span>{{ currentItem?.customerPhone || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">车位编号：</span>
            <span>{{ currentItem?.spaceNo || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">交易类型：</span>
            <span>{{ currentItem?.dealType === 1 ? '租赁' : '购买' }}</span>
          </div>
          <div v-if="currentItem?.dealType === 1" class="detail-row">
            <span class="label">起止日期：</span>
            <span>{{ formatDate(currentItem?.startDate) }} 至 {{ formatDate(currentItem?.endDate) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">金额：</span>
            <span>¥{{ currentItem?.dealPrice || 0 }}</span>
          </div>
          <div class="detail-row">
            <span class="label">支付方式：</span>
            <span>{{ getPaymentMethod(currentItem?.paymentMethod) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">支付状态：</span>
            <span class="pay-status" :class="getPayStatusClass(currentItem?.paymentStatus)">
              {{ getPayStatusText(currentItem?.paymentStatus) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="label">审核状态：</span>
            <span class="status-tag" :class="getStatusClass(currentItem?.status)">
              {{ getStatusText(currentItem?.status) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="label">经办人：</span>
            <span>{{ currentItem?.adminName || '-' }}</span>
          </div>
          <div v-if="currentItem?.remark" class="detail-row">
            <span class="label">备注：</span>
            <span>{{ currentItem?.remark }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/api'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loading = ref(false)
const allData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const typeFilter = ref('')
const statusFilter = ref('')

const showDetail = ref(false)
const currentItem = ref(null)

// 根据筛选条件过滤数据
const filteredData = computed(() => {
  let result = allData.value

  // 按关键词搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(item =>
      item.customerName?.toLowerCase().includes(keyword) ||
      item.contractNo?.toLowerCase().includes(keyword)
    )
  }

  // 按交易类型筛选
  if (typeFilter.value !== '') {
    const type = parseInt(typeFilter.value)
    result = result.filter(item => item.dealType === type)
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

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/parking/rental/list', {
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
  typeFilter.value = ''
  statusFilter.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function viewDetail(item) {
  currentItem.value = item
  showDetail.value = true
}

async function approveItem(item) {
  if (!confirm('确认通过该申请？')) return
  
  const adminId = userStore.userInfo?.id
  const adminName = userStore.userInfo?.username || userStore.userInfo?.realName
  
  if (!adminId || !adminName) {
    alert('请重新登录')
    return
  }
  
  try {
    const res = await api.put(`/parking/rental/${item.id}/approve`, null, {
      params: { adminId, adminName }
    })
    if (res.code === 200) {
      alert('审核通过')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    console.error('审核通过失败:', error)
    alert(error.response?.data?.message || error.message || '网络错误')
  }
}

async function rejectItem(item) {
  const reason = prompt('请输入拒绝原因（可选）：')
  if (reason === null) return // 用户点击取消
  if (!confirm('确认拒绝该申请？')) return
  
  const adminId = userStore.userInfo?.id
  const adminName = userStore.userInfo?.username || userStore.userInfo?.realName
  
  if (!adminId || !adminName) {
    alert('请重新登录')
    return
  }
  
  try {
    const res = await api.put(`/parking/rental/${item.id}/reject`, null, {
      params: { adminId, adminName, rejectReason: reason || '' }
    })
    if (res.code === 200) {
      alert('已拒绝')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    console.error('拒绝审核失败:', error)
    alert(error.response?.data?.message || error.message || '网络错误')
  }
}

function getStatusText(status) {
  const statusMap = { 0: '待审核', 1: '已通过', 3: '已取消', 4: '已拒绝' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'pending', 1: 'approved', 3: 'cancelled', 4: 'rejected' }
  return classMap[status] || ''
}

function getPaymentMethod(method) {
  const methods = { 1: '现金', 2: '银行卡', 3: '支付宝', 4: '微信', 5: '其他' }
  return methods[method] || '未知'
}

function getPayStatusText(status) {
  const statusMap = { 1: '待支付', 2: '已支付', 3: '已退款' }
  return statusMap[status] || '未知'
}

function getPayStatusClass(status) {
  const classMap = { 1: 'unpaid', 2: 'paid', 3: 'refunded' }
  return classMap[status] || ''
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.page-container {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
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

.type-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.type-tag.rent {
  background: #cce5ff;
  color: #004085;
}

.type-tag.buy {
  background: #d4edda;
  color: #155724;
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

.status-tag.approved {
  background: #d4edda;
  color: #155724;
}

.status-tag.cancelled {
  background: #e2e3e5;
  color: #6c757d;
}

.status-tag.rejected {
  background: #f8d7da;
  color: #721c24;
}

.pay-status {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.pay-status.unpaid {
  background: #fff3cd;
  color: #856404;
}

.pay-status.paid {
  background: #d4edda;
  color: #155724;
}

.pay-status.refunded {
  background: #e2e3e5;
  color: #6c757d;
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

.btn-link.success {
  color: #28a745;
}

.btn-link.danger {
  color: #ff4757;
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

.detail-row {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}

.detail-row .label {
  width: 100px;
  color: #666;
}
</style>
