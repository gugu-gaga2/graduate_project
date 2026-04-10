<template>
  <div class="customer-list">
    <div class="page-header">
      <h2>客户管理</h2>
      <div class="search-box">
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索用户名/姓名/手机号"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>真实姓名</th>
            <th>性别</th>
            <th>年龄</th>
            <th>手机号</th>
            <th>邮箱</th>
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
            <td>{{ item.userName }}</td>
            <td>{{ item.realName }}</td>
            <td>{{ item.gender === 1 ? '男' : item.gender === 2 ? '女' : '未知' }}</td>
            <td>{{ item.age || '-' }}</td>
            <td>{{ item.phone || '-' }}</td>
            <td>{{ item.email || '-' }}</td>
            <td>
              <span class="status-tag" :class="item.status === 1 ? 'active' : 'inactive'">
                {{ item.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td class="action-cell">
              <button class="btn-link" @click="viewDetail(item)">查看</button>
              <button class="btn-link" @click="editItem(item)">编辑</button>
              <button class="btn-link" :class="item.status === 1 ? 'warning' : 'success'" @click="toggleStatus(item)">
                {{ item.status === 1 ? '禁用' : '启用' }}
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
      <span class="page-info">{{ pageNum }} / {{ pages }}</span>
      <button :disabled="pageNum >= pages" @click="changePage(pageNum + 1)">下一页</button>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>客户详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-row">
            <span class="label">用户名：</span>
            <span>{{ currentItem?.userName }}</span>
          </div>
          <div class="detail-row">
            <span class="label">真实姓名：</span>
            <span>{{ currentItem?.realName }}</span>
          </div>
          <div class="detail-row">
            <span class="label">性别：</span>
            <span>{{ currentItem?.gender === 1 ? '男' : currentItem?.gender === 2 ? '女' : '未知' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">年龄：</span>
            <span>{{ currentItem?.age || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">手机号：</span>
            <span>{{ currentItem?.phone || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">邮箱：</span>
            <span>{{ currentItem?.email || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">地址：</span>
            <span>{{ currentItem?.address || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">房屋信息：</span>
            <span>{{ currentItem?.houseInfo || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">缴费状态：</span>
            <span>{{ currentItem?.payStatus || '-' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="showEdit" class="modal-overlay" @click="showEdit = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑客户信息</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>真实姓名</label>
            <input v-model="editForm.realName" type="text" />
          </div>
          <div class="form-group">
            <label>性别</label>
            <select v-model="editForm.gender">
              <option :value="1">男</option>
              <option :value="2">女</option>
            </select>
          </div>
          <div class="form-group">
            <label>年龄</label>
            <input v-model.number="editForm.age" type="number" />
          </div>
          <div class="form-group">
            <label>手机号</label>
            <input v-model="editForm.phone" type="text" />
          </div>
          <div class="form-group">
            <label>邮箱</label>
            <input v-model="editForm.email" type="email" />
          </div>
          <div class="form-group">
            <label>地址</label>
            <input v-model="editForm.address" type="text" />
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="showEdit = false">取消</button>
            <button class="btn-save" @click="saveEdit">保存</button>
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
const tableData = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const pages = ref(0)
const searchKeyword = ref('')

const showDetail = ref(false)
const showEdit = ref(false)
const currentItem = ref(null)
const editForm = reactive({
  realName: '',
  gender: 1,
  age: null,
  phone: '',
  email: '',
  address: ''
})

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/customer/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    if (res.code === 200) {
      tableData.value = res.data?.list || []
      total.value = res.data?.total || 0
      pages.value = res.data?.pages || 0
    }
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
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

function editItem(item) {
  currentItem.value = item
  Object.assign(editForm, {
    realName: item.realName || '',
    gender: item.gender || 1,
    age: item.age || null,
    phone: item.phone || '',
    email: item.email || '',
    address: item.address || ''
  })
  showEdit.value = true
}

async function saveEdit() {
  try {
    const res = await api.put(`/customer/${currentItem.value.id}`, editForm)
    if (res.code === 200) {
      alert('更新成功')
      showEdit.value = false
      loadData()
    } else {
      alert(res.message || '更新失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function toggleStatus(item) {
  const newStatus = item.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '禁用' : '启用'
  
  if (!confirm(`确定要${action}该客户吗？`)) return
  
  try {
    const res = await api.put(`/customer/${item.id}/status`, null, {
      params: { status: newStatus }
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
  if (!confirm(`确定要删除客户 ${item.realName || item.userName} 吗？`)) return
  
  try {
    const res = await api.delete(`/customer/${item.id}`)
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
.customer-list {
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
}

.page-header h2 {
  font-size: 18px;
  color: #333;
  margin: 0;
}

.search-box {
  display: flex;
  gap: 10px;
}

.search-box input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  width: 250px;
  outline: none;
}

.search-box input:focus {
  border-color: #667eea;
}

.search-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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

.btn-link.warning {
  color: #f5576c;
}

.btn-link.success {
  color: #2ed573;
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

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  color: #666;
  font-size: 14px;
}

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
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
