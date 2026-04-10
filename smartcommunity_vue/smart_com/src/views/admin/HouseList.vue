<template>
  <div class="page-container">
    <div class="page-header">
      <h2>房屋管理</h2>
      <div class="header-actions">
        <select v-model="unitFilter" class="status-select">
          <option value="">全部单元</option>
          <option v-for="u in units" :key="u.id" :value="u.id">{{ u.unitName }}</option>
        </select>
        <select v-model="statusFilter" class="status-select">
          <option value="">全部状态</option>
          <option value="0">空置</option>
          <option value="1">自住</option>
          <option value="2">出租</option>
          <option value="3">出售</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索房屋编号/业主"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
        <button class="add-btn" @click="addItem">+ 新增房屋</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>房屋编号</th>
            <th>所属单元</th>
            <th>楼层</th>
            <th>面积(㎡)</th>
            <th>户型</th>
            <th>朝向</th>
            <th>装修</th>
            <th>物业类型</th>
            <th>业主</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="12" class="loading-text">加载中...</td>
          </tr>
          <tr v-else-if="!tableData.length">
            <td colspan="12" class="empty-text">暂无数据</td>
          </tr>
          <tr v-for="item in tableData" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.houseNo || '-' }}</td>
            <td>{{ getUnitName(item.unitId) }}</td>
            <td>{{ item.floor ? item.floor + '层' : '-' }}</td>
            <td>{{ item.areaSize ?? '-' }}</td>
            <td>{{ item.houseType || '-' }}</td>
            <td>{{ item.orientation || '-' }}</td>
            <td>{{ getDecorationText(item.decoration) }}</td>
            <td>{{ getPropertyTypeText(item.propertyType) }}</td>
            <td>{{ item.ownerName || '-' }}</td>
            <td>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </td>
            <td class="action-cell">
              <button class="btn-link" @click="editItem(item)">编辑</button>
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
      <select v-model="pageSize" class="page-size-select" @change="pageNum = 1">
        <option :value="10">10条/页</option>
        <option :value="20">20条/页</option>
        <option :value="50">50条/页</option>
      </select>
    </div>

    <!-- 新增/编辑弹窗 -->
    <div v-if="showEdit" class="modal-overlay" @click="showEdit = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑房屋' : '新增房屋' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>所属单元 <span class="required">*</span></label>
            <select v-model="editForm.unitId">
              <option v-for="u in units" :key="u.id" :value="u.id">{{ u.unitName }}</option>
            </select>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>房屋编号 <span class="required">*</span></label>
              <input v-model="editForm.houseNo" type="text" placeholder="如：1-101" />
            </div>
            <div class="form-group">
              <label>楼层 <span class="required">*</span></label>
              <input v-model.number="editForm.floor" type="number" placeholder="楼层" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>室数</label>
              <input v-model.number="editForm.roomCount" type="number" placeholder="室数" />
            </div>
            <div class="form-group">
              <label>厅数</label>
              <input v-model.number="editForm.hallCount" type="number" placeholder="厅数" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>面积(㎡)</label>
              <input v-model.number="editForm.areaSize" type="number" step="0.01" placeholder="面积" />
            </div>
            <div class="form-group">
              <label>户型</label>
              <input v-model="editForm.houseType" type="text" placeholder="如：3室2厅" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>朝向</label>
              <select v-model="editForm.orientation">
                <option value="">请选择</option>
                <option value="东">东</option>
                <option value="南">南</option>
                <option value="西">西</option>
                <option value="北">北</option>
                <option value="东南">东南</option>
                <option value="西南">西南</option>
                <option value="东北">东北</option>
                <option value="西北">西北</option>
              </select>
            </div>
            <div class="form-group">
              <label>装修情况</label>
              <select v-model="editForm.decoration">
                <option :value="1">毛坯</option>
                <option :value="2">简装</option>
                <option :value="3">精装</option>
                <option :value="4">豪装</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>物业类型</label>
              <select v-model="editForm.propertyType">
                <option :value="1">住宅</option>
                <option :value="2">商业</option>
                <option :value="3">办公</option>
                <option :value="4">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label>业主姓名</label>
              <input v-model="editForm.ownerName" type="text" placeholder="业主姓名" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>状态</label>
              <select v-model="editForm.status">
                <option :value="0">空置</option>
                <option :value="1">自住</option>
                <option :value="2">出租</option>
                <option :value="3">出售</option>
              </select>
            </div>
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
const unitFilter = ref('')
const statusFilter = ref('')
const units = ref([])

const showEdit = ref(false)

// 前端过滤
const filteredData = computed(() => {
  let data = [...allData.value]
  
  // 单元筛选
  if (unitFilter.value) {
    data = data.filter(item => item.unitId === Number(unitFilter.value))
  }
  
  // 状态筛选
  if (statusFilter.value !== '') {
    data = data.filter(item => item.status === Number(statusFilter.value))
  }
  
  // 关键字搜索
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (keyword) {
    data = data.filter(item =>
      (item.houseNo || '').toLowerCase().includes(keyword) ||
      (item.ownerName || '').toLowerCase().includes(keyword)
    )
  }
  
  return data
})

const total = computed(() => filteredData.value.length)
const pages = computed(() => Math.ceil(total.value / pageSize.value) || 1)

// 前端分页
const tableData = computed(() => {
  const start = (pageNum.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})
const editForm = reactive({
  id: null,
  unitId: null,
  houseNo: '',
  floor: null,
  roomCount: null,
  hallCount: null,
  areaSize: null,
  houseType: '',
  orientation: '',
  decoration: 3,
  propertyType: 1,
  ownerName: '',
  status: 0
})

onMounted(() => {
  loadUnits()
  loadData()
})

async function loadUnits() {
  try {
    const res = await api.get('/unit/list', { params: { pageNum: 1, pageSize: 100 } })
    if (res.code === 200) {
      units.value = res.data?.list || []
    }
  } catch (error) {
    console.error('加载单元失败', error)
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/house/list')
    if (res.code === 200) {
      allData.value = res.data?.list || res.data || []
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
  unitFilter.value = ''
  statusFilter.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function getUnitName(unitId) {
  const unit = units.value.find(u => u.id === unitId)
  return unit ? unit.unitName : '-'
}

function getDecorationText(decoration) {
  const decorations = { 1: '毛坯', 2: '简装', 3: '精装', 4: '豪装' }
  return decorations[decoration] || '-'
}

function getPropertyTypeText(type) {
  const types = { 1: '住宅', 2: '商业', 3: '办公', 4: '其他' }
  return types[type] || '-'
}

function addItem() {
  Object.assign(editForm, {
    id: null,
    unitId: units.value[0]?.id || null,
    houseNo: '',
    floor: null,
    roomCount: null,
    hallCount: null,
    areaSize: null,
    houseType: '',
    orientation: '',
    decoration: 3,
    propertyType: 1,
    ownerName: '',
    status: 0
  })
  showEdit.value = true
}

function editItem(item) {
  Object.assign(editForm, {
    id: item.id,
    unitId: item.unitId,
    houseNo: item.houseNo || '',
    floor: item.floor ?? null,
    roomCount: item.roomCount ?? null,
    hallCount: item.hallCount ?? null,
    areaSize: item.areaSize ?? null,
    houseType: item.houseType || '',
    orientation: item.orientation || '',
    decoration: item.decoration ?? 3,
    propertyType: item.propertyType ?? 1,
    ownerName: item.ownerName || '',
    status: item.status ?? 0
  })
  showEdit.value = true
}

async function saveItem() {
  if (!editForm.houseNo || !editForm.unitId || editForm.floor === null) {
    alert('请填写必填项')
    return
  }
  try {
    const res = editForm.id
      ? await api.put(`/house/${editForm.id}`, editForm)
      : await api.post('/house', editForm)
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

async function deleteItem(item) {
  if (!confirm(`确定要删除房屋 ${item.houseNo} 吗？`)) return
  try {
    const res = await api.delete(`/house/${item.id}`)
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

function getStatusText(status) {
  const statusMap = { 0: '空置', 1: '自住', 2: '出租', 3: '出售' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'empty', 1: 'self', 2: 'rent', 3: 'sale' }
  return classMap[status] || ''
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

.status-tag.empty {
  background: #e2e3e5;
  color: #6c757d;
}

.status-tag.self {
  background: #d4edda;
  color: #155724;
}

.status-tag.rent {
  background: #cce5ff;
  color: #004085;
}

.status-tag.sale {
  background: #fff3cd;
  color: #856404;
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

.page-size-select {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: #fff;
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
