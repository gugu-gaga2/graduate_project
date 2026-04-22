<template>
  <div class="worker-list">
    <!-- 标签页切换 -->
    <div class="tabs">
      <button :class="{ active: activeTab === 'worker' }" @click="activeTab = 'worker'">
        物业人员管理
      </button>
      <button :class="{ active: activeTab === 'pending' }" @click="switchToPending">
        待审核申请
        <span v-if="pendingCount > 0" class="badge">{{ pendingCount }}</span>
      </button>
    </div>

    <!-- 物业人员管理 -->
    <div v-if="activeTab === 'worker'" class="tab-content">
      <div class="page-header">
        <h2>物业人员管理</h2>
        <div class="header-actions">
          <div class="search-box">
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索姓名/手机号"
              @keyup.enter="handleSearch"
            />
            <button class="search-btn" @click="handleSearch">搜索</button>
          </div>
          <select v-model="filterRoleId" class="filter-select" @change="loadData">
            <option value="">全部职位</option>
            <option v-for="role in roleOptions" :key="role.id" :value="role.id">
              {{ role.roleName }}
            </option>
          </select>
          <select v-model="filterStatus" class="filter-select" @change="loadData">
            <option value="">全部状态</option>
            <option :value="1">启用</option>
            <option :value="0">禁用</option>
          </select>
          <button class="btn-primary" @click="openAddDialog">添加人员</button>
        </div>
      </div>

      <!-- 数据表格 -->
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>姓名</th>
              <th>手机号</th>
              <th>职位</th>
              <th>工作状态</th>
              <th>工作经验</th>
              <th>工单数</th>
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
              <td>{{ item.customerName }}</td>
              <td>{{ item.phone || '-' }}</td>
              <td>{{ item.roleName || '-' }}</td>
              <td>
                <span class="status-tag" :class="item.workStatus === 0 ? 'available' : 'busy'">
                  {{ item.workStatus === 0 ? '空闲' : '工作中' }}
                </span>
              </td>
              <td>{{ item.workExperience || '-' }}</td>
              <td>{{ item.orderCount || 0 }}</td>
              <td>
                <span class="status-tag" :class="item.status === 1 ? 'active' : 'inactive'">
                  {{ item.status === 1 ? '启用' : '禁用' }}
                </span>
              </td>
              <td class="action-cell">
                <button class="btn-link" @click="viewDetail(item)">查看</button>
                <button class="btn-link" @click="editItem(item)">编辑</button>
                <button class="btn-link" :class="item.workStatus === 0 ? 'warning' : 'success'" @click="toggleWorkStatus(item)">
                  {{ item.workStatus === 0 ? '工作中' : '空闲' }}
                </button>
                <button class="btn-link danger" @click="deleteItem(item)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <span class="total">共 {{ total }} 条</span>
        <button :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">上一页</button>
        <span class="page-info">{{ pageNum }} / {{ pages || 1 }}</span>
        <button :disabled="pageNum >= pages" @click="changePage(pageNum + 1)">下一页</button>
      </div>
    </div>

    <!-- 待审核申请 -->
    <div v-if="activeTab === 'pending'" class="tab-content">
      <div class="page-header">
        <h2>待审核申请</h2>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-num">{{ pendingList.length }}</div>
          <div class="stat-label">待审核</div>
        </div>
      </div>

      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>申请人</th>
              <th>联系电话</th>
              <th>申请职位</th>
              <th>工作经验</th>
              <th>技能</th>
              <th>申请时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="pendingLoading">
              <td colspan="8" class="loading-text">加载中...</td>
            </tr>
            <tr v-else-if="!pendingList.length">
              <td colspan="8" class="empty-text">暂无待审核申请</td>
            </tr>
            <tr v-for="item in pendingList" :key="item.id">
              <td>{{ item.id }}</td>
              <td>{{ item.customerName }}</td>
              <td>{{ item.phone || '-' }}</td>
              <td>{{ item.roleName }}</td>
              <td>{{ item.workExperience || '-' }}</td>
              <td>{{ item.skills || '-' }}</td>
              <td>{{ formatDate(item.createTime) }}</td>
              <td class="action-cell">
                <button class="btn-link" @click="viewDetail(item)">查看</button>
                <button class="btn-link success" @click="reviewApp(item, 'approve')">通过</button>
                <button class="btn-link danger" @click="reviewApp(item, 'reject')">拒绝</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ activeTab === 'pending' ? '申请详情' : '物业人员详情' }}</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-row">
            <span class="label">姓名：</span>
            <span>{{ currentItem?.customerName }}</span>
          </div>
          <div class="detail-row">
            <span class="label">手机号：</span>
            <span>{{ currentItem?.phone || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">职位：</span>
            <span>{{ currentItem?.roleName || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">工作状态：</span>
            <span>{{ currentItem?.workStatus === 0 ? '空闲' : '工作中' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">工作经验：</span>
            <span>{{ currentItem?.workExperience || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">技能：</span>
            <span>{{ currentItem?.skills || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">工单数：</span>
            <span>{{ currentItem?.orderCount || 0 }}</span>
          </div>
          <div v-if="activeTab === 'pending'" class="detail-row">
            <span class="label">申请时间：</span>
            <span>{{ formatDate(currentItem?.createTime) }}</span>
          </div>

          <!-- 审核操作（仅待审核状态显示） -->
          <template v-if="activeTab === 'pending'">
            <div class="detail-row" style="border-top: 2px solid #eee; margin-top: 10px; padding-top: 15px;">
              <span class="label">审核操作：</span>
              <div class="review-actions">
                <button class="btn-approve" @click="reviewFromDetail('approve')">通过</button>
                <button class="btn-reject" @click="reviewFromDetail('reject')">拒绝</button>
              </div>
            </div>
          </template>
        </div>
      </div>
    </div>

    <!-- 添加/编辑弹窗 -->
    <div v-if="showDialog" class="modal-overlay" @click="closeDialog">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑物业人员' : '添加物业人员' }}</h3>
          <button class="close-btn" @click="closeDialog">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>客户ID <span class="required">*</span></label>
            <input v-model.number="form.customerId" type="number" placeholder="请输入客户ID" />
          </div>
          <div class="form-group">
            <label>姓名 <span class="required">*</span></label>
            <input v-model="form.customerName" type="text" placeholder="请输入姓名" />
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input v-model="form.phone" type="text" placeholder="请输入手机号" />
          </div>
          <div class="form-group">
            <label>职位 <span class="required">*</span></label>
            <select v-model="form.roleId">
              <option value="">请选择职位</option>
              <option v-for="role in roleOptions" :key="role.id" :value="role.id">
                {{ role.roleName }}
              </option>
            </select>
          </div>
          <div class="form-group">
            <label>工作经验</label>
            <input v-model="form.workExperience" type="text" placeholder="如：3年水电维修经验" />
          </div>
          <div class="form-group">
            <label>技能</label>
            <textarea v-model="form.skills" rows="2" placeholder="如：水电维修、管道疏通"></textarea>
          </div>
          <div class="form-group">
            <label>状态</label>
            <select v-model="form.status">
              <option :value="1">启用</option>
              <option :value="0">禁用</option>
            </select>
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="closeDialog">取消</button>
            <button class="btn-save" @click="saveForm">保存</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '@/api'

const loading = ref(false)
const pendingLoading = ref(false)
const tableData = ref([])
const pendingList = ref([])
const pendingCount = ref(0)
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const pages = ref(0)
const searchKeyword = ref('')
const filterRoleId = ref('')
const filterStatus = ref('')
const roleOptions = ref([])
const activeTab = ref('worker')

const showDetail = ref(false)
const showDialog = ref(false)
const isEdit = ref(false)
const currentItem = ref(null)
const currentId = ref(null)
const form = reactive({
  customerId: null,
  customerName: '',
  phone: '',
  roleId: '',
  workExperience: '',
  skills: '',
  status: 1
})

onMounted(() => {
  loadData()
  loadRoleOptions()
  loadPendingCount()
})

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (filterRoleId.value) params.roleId = filterRoleId.value
    if (filterStatus.value) params.status = filterStatus.value

    const res = await api.get('/property/worker/list', { params })
    if (res.code === 200) {
      // 只显示已通过的物业人员(status=1)
      const allList = res.data?.list || []
      tableData.value = allList.filter(w => w.status === 1)
      total.value = res.data?.total || 0
      pages.value = res.data?.pages || 0
    }
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

async function loadRoleOptions() {
  try {
    const res = await api.get('/property/role/options')
    if (res.code === 200) {
      roleOptions.value = res.data || []
    }
  } catch (error) {
    console.error('加载职位选项失败', error)
  }
}

async function loadPendingCount() {
  try {
    const res = await api.get('/property/worker/pending')
    if (res.code === 200) {
      pendingCount.value = (res.data || []).length
    }
  } catch (error) {
    console.error('加载待审核数量失败', error)
  }
}

async function loadPendingList() {
  pendingLoading.value = true
  try {
    const res = await api.get('/property/worker/pending')
    if (res.code === 200) {
      pendingList.value = res.data || []
    }
  } catch (error) {
    console.error('加载待审核列表失败', error)
  } finally {
    pendingLoading.value = false
  }
}

function switchToPending() {
  activeTab.value = 'pending'
  loadPendingList()
}

function handleSearch() {
  pageNum.value = 1
  loadData()
}

function changePage(page) {
  pageNum.value = page
  loadData()
}

function viewDetail(item) {
  currentItem.value = item
  showDetail.value = true
}

function openAddDialog() {
  isEdit.value = false
  currentId.value = null
  Object.assign(form, {
    customerId: null,
    customerName: '',
    phone: '',
    roleId: '',
    workExperience: '',
    skills: '',
    status: 1
  })
  showDialog.value = true
}

function editItem(item) {
  isEdit.value = true
  currentId.value = item.id
  Object.assign(form, {
    customerId: item.customerId,
    customerName: item.customerName || '',
    phone: item.phone || '',
    roleId: item.roleId || '',
    workExperience: item.workExperience || '',
    skills: item.skills || '',
    status: item.status || 1
  })
  showDialog.value = true
}

function closeDialog() {
  showDialog.value = false
}

async function saveForm() {
  if (!form.customerId) {
    alert('请输入客户ID')
    return
  }
  if (!form.customerName.trim()) {
    alert('请输入姓名')
    return
  }
  if (!form.roleId) {
    alert('请选择职位')
    return
  }

  const submitData = { ...form }
  if (submitData.roleId) {
    submitData.roleId = Number(submitData.roleId)
  }

  try {
    let res
    if (isEdit.value) {
      res = await api.put(`/property/worker/${currentId.value}`, submitData)
    } else {
      res = await api.post('/property/worker', submitData)
    }

    if (res.code === 200) {
      alert('保存成功')
      closeDialog()
      loadData()
    } else {
      alert(res.message || '保存失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function toggleWorkStatus(item) {
  const newStatus = item.workStatus === 0 ? 1 : 0
  const action = newStatus === 0 ? '空闲' : '工作中'

  if (!confirm(`确定要设置该人员为"${action}"吗？`)) return

  try {
    const res = await api.put(`/property/worker/${item.id}/work-status`, null, {
      params: { workStatus: newStatus }
    })
    if (res.code === 200) {
      alert('操作成功')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function deleteItem(item) {
  if (!confirm(`确定要删除物业人员 "${item.customerName}" 吗？`)) return

  try {
    const res = await api.delete(`/property/worker/${item.id}`)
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

async function reviewApp(item, action) {
  const actionText = action === 'approve' ? '通过' : '拒绝'
  if (!confirm(`确定要${actionText}该申请吗？`)) return

  try {
    const res = await api.put(`/property/worker/review/${item.id}`, null, {
      params: { action }
    })
    if (res.code === 200) {
      alert(action === 'approve' ? '已通过，该用户已成为工作人员' : '已拒绝')
      loadPendingList()
      loadPendingCount()
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function reviewFromDetail(action) {
  const actionText = action === 'approve' ? '通过' : '拒绝'
  if (!confirm(`确定要${actionText}该申请吗？`)) return

  try {
    const res = await api.put(`/property/worker/review/${currentItem.value.id}`, null, {
      params: { action }
    })
    if (res.code === 200) {
      alert(action === 'approve' ? '已通过，该用户已成为工作人员' : '已拒绝')
      showDetail.value = false
      loadPendingList()
      loadPendingCount()
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}
</script>

<style scoped>
.worker-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

/* 标签页 */
.tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.tabs button {
  padding: 10px 20px;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 15px;
  color: #666;
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
}

.tabs button.active {
  color: #667eea;
  font-weight: 600;
}

.tabs button.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  right: 0;
  height: 2px;
  background: #667eea;
}

.badge {
  background: #ff4757;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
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

.search-box {
  display: flex;
  gap: 10px;
}

.search-box input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  width: 180px;
  outline: none;
}

.search-box input:focus {
  border-color: #667eea;
}

.search-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.filter-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  outline: none;
  min-width: 100px;
}

.btn-primary {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

/* 统计卡片 */
.stats-cards {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 16px;
  border-radius: 12px;
  text-align: center;
}

.stat-num {
  font-size: 28px;
  font-weight: 700;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.table-container {
  overflow-x: auto;
  margin-bottom: 20px;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 900px;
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

.status-tag.available {
  background: #e3f2fd;
  color: #1565c0;
}

.status-tag.busy {
  background: #fff3e0;
  color: #e65100;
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

.btn-link.warning {
  color: #e65100;
}

.btn-link.success {
  color: #10b981;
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

/* 弹窗样式 */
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

.review-actions {
  display: flex;
  gap: 10px;
}

.btn-approve {
  padding: 6px 16px;
  background: #10b981;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.btn-reject {
  padding: 6px 16px;
  background: #f43f5e;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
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
.form-group select,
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

.btn-save {
  padding: 10px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
</style>
