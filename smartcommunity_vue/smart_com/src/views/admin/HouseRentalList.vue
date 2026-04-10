<template>
  <div class="page-container">
    <div class="header">
      <h2>房屋租买管理</h2>
    </div>

    <!-- 筛选 -->
    <div class="filter-bar">
      <select v-model="statusFilter" @change="loadList">
        <option value="">全部状态</option>
        <option value="0">待审核</option>
        <option value="1">已通过</option>
        <option value="3">已取消</option>
        <option value="4">已拒绝</option>
      </select>
    </div>

    <!-- 列表 -->
    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>合同编号</th>
            <th>房屋编号</th>
            <th>客户姓名</th>
            <th>联系电话</th>
            <th>交易类型</th>
            <th>金额</th>
            <th>状态</th>
            <th>申请时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="9" class="loading-text">加载中...</td>
          </tr>
          <tr v-else-if="!list.length">
            <td colspan="9" class="empty-text">暂无数据</td>
          </tr>
          <tr v-for="item in list" :key="item.id">
            <td>{{ item.contractNo }}</td>
            <td>{{ item.houseNo }}</td>
            <td>{{ item.customerName }}</td>
            <td>{{ item.customerPhone || '-' }}</td>
            <td>
              <span class="type-tag" :class="item.dealType === 1 ? 'rent' : 'buy'">
                {{ item.dealType === 1 ? '租赁' : '购买' }}
              </span>
            </td>
            <td>¥{{ item.dealPrice || 0 }}</td>
            <td>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </td>
            <td>{{ formatDate(item.createTime) }}</td>
            <td class="actions">
              <button v-if="item.status === 0" class="btn-approve" @click="approve(item)">
                通过
              </button>
              <button v-if="item.status === 0" class="btn-reject" @click="reject(item)">
                拒绝
              </button>
              <button class="btn-view" @click="viewDetail(item)">
                详情
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > pageSize">
      <button :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">上一页</button>
      <span>{{ pageNum }} / {{ pages }}</span>
      <button :disabled="pageNum >= pages" @click="changePage(pageNum + 1)">下一页</button>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>租买详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-grid">
            <div class="detail-item">
              <span class="label">合同编号</span>
              <span class="value">{{ currentItem?.contractNo }}</span>
            </div>
            <div class="detail-item">
              <span class="label">房屋编号</span>
              <span class="value">{{ currentItem?.houseNo }}</span>
            </div>
            <div class="detail-item">
              <span class="label">客户姓名</span>
              <span class="value">{{ currentItem?.customerName }}</span>
            </div>
            <div class="detail-item">
              <span class="label">联系电话</span>
              <span class="value">{{ currentItem?.customerPhone || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">交易类型</span>
              <span class="value">{{ currentItem?.dealType === 1 ? '租赁' : '购买' }}</span>
            </div>
            <div class="detail-item">
              <span class="label">成交价格</span>
              <span class="value price">¥{{ currentItem?.dealPrice }}</span>
            </div>
            <div v-if="currentItem?.dealType === 1" class="detail-item">
              <span class="label">租赁月数</span>
              <span class="value">{{ currentItem?.months }}个月</span>
            </div>
            <div v-if="currentItem?.dealType === 1" class="detail-item">
              <span class="label">租赁期限</span>
              <span class="value">{{ formatDate(currentItem?.startDate) }} ~ {{ formatDate(currentItem?.endDate) }}</span>
            </div>
            <div class="detail-item">
              <span class="label">状态</span>
              <span class="value">
                <span class="status-tag" :class="getStatusClass(currentItem?.status)">
                  {{ getStatusText(currentItem?.status) }}
                </span>
              </span>
            </div>
            <div class="detail-item">
              <span class="label">申请时间</span>
              <span class="value">{{ formatDate(currentItem?.createTime) }}</span>
            </div>
            <div v-if="currentItem?.adminName" class="detail-item">
              <span class="label">办理人</span>
              <span class="value">{{ currentItem?.adminName }}</span>
            </div>
            <div v-if="currentItem?.remark" class="detail-item full">
              <span class="label">备注</span>
              <span class="value">{{ currentItem?.remark }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const pages = ref(0)
const statusFilter = ref('')

const showDetail = ref(false)
const currentItem = ref(null)

const adminId = ref(1) // 从登录信息获取
const adminName = ref('管理员') // 从登录信息获取

onMounted(() => {
  loadList()
})

async function loadList() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const res = await api.get('/house/rental/list', { params })
    if (res.code === 200) {
      list.value = res.data?.list || []
      total.value = res.data?.total || 0
      pages.value = res.data?.pages || 0
    }
  } catch (error) {
    console.error('加载列表失败', error)
  } finally {
    loading.value = false
  }
}

function changePage(page) {
  pageNum.value = page
  loadList()
}

async function approve(item) {
  if (!confirm(`确认通过 ${item.customerName} 的${item.dealType === 1 ? '租赁' : '购买'}申请？`)) {
    return
  }
  try {
    const res = await api.put(`/house/rental/${item.id}/approve`, null, {
      params: { adminId: adminId.value, adminName: adminName.value }
    })
    if (res.code === 200) {
      alert('审核通过，用户已自动添加到居民列表')
      loadList()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function reject(item) {
  const reason = prompt('请输入拒绝原因：')
  if (!reason) return
  try {
    const res = await api.put(`/house/rental/${item.id}/reject`, null, {
      params: { adminId: adminId.value, adminName: adminName.value, rejectReason: reason }
    })
    if (res.code === 200) {
      alert('已拒绝')
      loadList()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

function viewDetail(item) {
  currentItem.value = item
  showDetail.value = true
}

function getStatusText(status) {
  const statusMap = { 0: '待审核', 1: '已通过', 2: '已完成', 3: '已取消', 4: '已拒绝' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'pending', 1: 'approved', 2: 'completed', 3: 'cancelled', 4: 'rejected' }
  return classMap[status] || ''
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.page-container {
  padding: 0;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  font-size: 20px;
  color: #333;
  margin: 0;
}

.filter-bar {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.filter-bar select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
  min-width: 120px;
}

.table-container {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 14px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.data-table th {
  background: #fafafa;
  font-weight: 500;
  color: #666;
}

.loading-text,
.empty-text {
  text-align: center;
  color: #999;
  padding: 40px;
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

.status-tag.completed {
  background: #d1ecf1;
  color: #0c5460;
}

.status-tag.cancelled {
  background: #e2e3e5;
  color: #6c757d;
}

.status-tag.rejected {
  background: #f8d7da;
  color: #721c24;
}

.actions {
  display: flex;
  gap: 8px;
}

.btn-approve,
.btn-reject,
.btn-view {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.btn-approve {
  background: #28a745;
  color: #fff;
}

.btn-reject {
  background: #dc3545;
  color: #fff;
}

.btn-view {
  background: #17a2b8;
  color: #fff;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 20px;
}

.pagination button {
  padding: 8px 16px;
  border: 1px solid #ddd;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
}

.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination span {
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
  width: 600px;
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

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-item.full {
  grid-column: span 2;
}

.detail-item .label {
  font-size: 13px;
  color: #999;
}

.detail-item .value {
  font-size: 15px;
  color: #333;
}

.detail-item .value.price {
  color: #ff4757;
  font-weight: 600;
}

@media (max-width: 768px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
  .detail-item.full {
    grid-column: span 1;
  }
}
</style>