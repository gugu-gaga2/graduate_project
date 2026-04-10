<template>
  <div class="page-container">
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
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="8" class="loading-text">加载中...</td>
          </tr>
          <tr v-else-if="!tableData.length">
            <td colspan="8" class="empty-text">暂无数据</td>
          </tr>
          <tr v-for="item in tableData" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.name }}</td>
            <td>{{ getCategoryName(item.categoryId) }}</td>
            <td>{{ item.contactPerson || '-' }}</td>
            <td>{{ item.contactPhone || '-' }}</td>
            <td>{{ item.businessHours || '-' }}</td>
            <td>
              <span class="status-tag" :class="item.status === 1 ? 'active' : 'inactive'">
                {{ item.status === 1 ? '营业中' : '休息' }}
              </span>
            </td>
            <td class="action-cell">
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
const editForm = reactive({
  id: null,
  categoryId: null,
  name: '',
  contactPerson: '',
  contactPhone: '',
  businessHours: '',
  address: '',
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

function addItem() {
  Object.assign(editForm, {
    id: null,
    categoryId: categories.value[0]?.id || null,
    name: '',
    contactPerson: '',
    contactPhone: '',
    businessHours: '',
    address: '',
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
    description: item.description || ''
  })
  showEdit.value = true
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
</style>
