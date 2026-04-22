<template>
  <div class="page-container">
    <div class="page-header">
      <h2>楼栋管理</h2>
      <div class="header-actions">
        <select v-model="communityFilter" class="status-select">
          <option value="">全部社区</option>
          <option v-for="c in communities" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
        <select v-model="searchStatus" class="status-select">
          <option value="">全部状态</option>
          <option :value="1">启用</option>
          <option :value="0">禁用</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索楼栋名称/编号"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
        <button class="add-btn" @click="addItem">+ 新增楼栋</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>楼栋名称</th>
            <th>楼栋编号</th>
            <th>所属社区</th>
            <th>楼栋类型</th>
            <th>楼层数</th>
            <th>单元数</th>
            <th>每层户数</th>
            <th>总户数</th>
            <th>建造年份</th>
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
            <td>{{ item.buildingName || '-' }}</td>
            <td>{{ item.buildingNo || '-' }}</td>
            <td>{{ getCommunityName(item.communityId) }}</td>
            <td>{{ getBuildingTypeName(item.buildingType) }}</td>
            <td>{{ item.totalFloors ?? '-' }}</td>
            <td>{{ item.totalUnits ?? '-' }}</td>
            <td>{{ item.householdsPerFloor ?? '-' }}</td>
            <td>{{ item.totalHouseholds ?? '-' }}</td>
            <td>{{ item.buildYear || '-' }}</td>
            <td>
              <span class="status-tag" :class="item.status === 1 ? 'active' : 'inactive'">
                {{ item.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td class="action-cell">
              <button class="btn-link" @click="editItem(item)">编辑</button>
              <button class="btn-link generate" @click="generateHouses(item)">生成房屋</button>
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
          <h3>{{ editForm.id ? '编辑楼栋' : '新增楼栋' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>所属社区 <span class="required">*</span></label>
            <select v-model="editForm.communityId">
              <option v-for="c in communities" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>楼栋名称 <span class="required">*</span></label>
              <input v-model="editForm.buildingName" type="text" placeholder="如：1号楼" />
            </div>
            <div class="form-group">
              <label>楼栋编号 <span class="required">*</span></label>
              <input v-model="editForm.buildingNo" type="text" placeholder="如：A1" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>楼栋类型</label>
              <select v-model="editForm.buildingType">
                <option :value="1">住宅楼</option>
                <option :value="2">商业楼</option>
                <option :value="3">综合楼</option>
                <option :value="4">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label>建造年份</label>
              <input v-model.number="editForm.buildYear" type="number" placeholder="建造年份" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>楼层数</label>
              <input v-model.number="editForm.totalFloors" type="number" placeholder="楼层数" />
            </div>
            <div class="form-group">
              <label>单元数</label>
              <input v-model.number="editForm.totalUnits" type="number" placeholder="单元数" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>每层户数</label>
              <input v-model.number="editForm.householdsPerFloor" type="number" placeholder="每层户数" />
            </div>
            <div class="form-group">
              <label>总户数（自动计算）</label>
              <input type="text" :value="calculatedHouseholds" readonly class="readonly-input" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>状态</label>
              <select v-model="editForm.status">
                <option :value="1">启用</option>
                <option :value="0">禁用</option>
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
const communityFilter = ref('')
const searchStatus = ref('')
const communities = ref([])

const showEdit = ref(false)
const editForm = reactive({
  id: null,
  communityId: null,
  buildingName: '',
  buildingNo: '',
  buildingType: 1,
  totalFloors: null,
  totalUnits: null,
  householdsPerFloor: null,
  totalHouseholds: null,
  buildYear: null,
  status: 1
})

// 自动计算总户数
const calculatedHouseholds = computed(() => {
  const floors = editForm.totalFloors
  const units = editForm.totalUnits
  const perFloor = editForm.householdsPerFloor
  if (floors && units && perFloor) {
    return floors * units * perFloor
  }
  return '-'
})

// 前端过滤
const filteredData = computed(() => {
  let data = [...allData.value]
  
  // 社区筛选
  if (communityFilter.value) {
    data = data.filter(item => item.communityId === Number(communityFilter.value))
  }
  
  // 状态筛选
  if (searchStatus.value !== '') {
    data = data.filter(item => item.status === Number(searchStatus.value))
  }
  
  // 关键字搜索
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (keyword) {
    data = data.filter(item =>
      (item.buildingName || '').toLowerCase().includes(keyword) ||
      (item.buildingNo || '').toLowerCase().includes(keyword)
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

onMounted(() => {
  loadCommunities()
  loadData()
})

async function loadCommunities() {
  try {
    const res = await api.get('/community/list', { params: { pageNum: 1, pageSize: 100 } })
    if (res.code === 200) {
      communities.value = res.data?.list || []
    }
  } catch (error) {
    console.error('加载社区失败', error)
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/building/list')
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
  communityFilter.value = ''
  searchStatus.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function getCommunityName(communityId) {
  const community = communities.value.find(c => c.id === communityId)
  return community ? community.name : '-'
}

function getBuildingTypeName(type) {
  const types = { 1: '住宅楼', 2: '商业楼', 3: '综合楼', 4: '其他' }
  return types[type] || '-'
}

function addItem() {
  Object.assign(editForm, {
    id: null,
    communityId: communities.value[0]?.id || null,
    buildingName: '',
    buildingNo: '',
    buildingType: 1,
    totalFloors: null,
    totalUnits: null,
    householdsPerFloor: null,
    totalHouseholds: null,
    buildYear: null,
    status: 1
  })
  showEdit.value = true
}

function editItem(item) {
  Object.assign(editForm, {
    id: item.id,
    communityId: item.communityId,
    buildingName: item.buildingName || '',
    buildingNo: item.buildingNo || '',
    buildingType: item.buildingType ?? 1,
    totalFloors: item.totalFloors ?? null,
    totalUnits: item.totalUnits ?? null,
    householdsPerFloor: item.householdsPerFloor ?? null,
    totalHouseholds: item.totalHouseholds ?? null,
    buildYear: item.buildYear ?? null,
    status: item.status ?? 1
  })
  showEdit.value = true
}

async function saveItem() {
  if (!editForm.buildingName || !editForm.buildingNo || !editForm.communityId) {
    alert('请填写必填项')
    return
  }
  try {
    const res = editForm.id
      ? await api.put(`/building/${editForm.id}`, editForm)
      : await api.post('/building', editForm)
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
  if (!confirm(`确定要删除楼栋 ${item.buildingName} 吗？`)) return
  try {
    const res = await api.delete(`/building/${item.id}`)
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

async function generateHouses(item) {
  if (!item.totalFloors || !item.totalUnits || !item.householdsPerFloor) {
    alert('该楼栋的楼层数、单元数、每层户数信息不完整，无法生成房屋')
    return
  }
  if (!confirm(`确定要根据楼栋信息生成房屋吗？\n楼层数：${item.totalFloors}\n单元数：${item.totalUnits}\n每层户数：${item.householdsPerFloor}\n预计生成：${item.totalFloors * item.totalUnits * item.householdsPerFloor} 套房屋`)) return
  try {
    const res = await api.post(`/building/${item.id}/generate-houses`)
    if (res.code === 200) {
      alert(res.message || '生成成功')
      loadData()
    } else {
      alert(res.message || '生成失败')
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

.btn-link.generate {
  color: #28a745;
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

.readonly-input {
  background: #f5f5f5 !important;
  color: #999 !important;
  cursor: not-allowed;
}
</style>
