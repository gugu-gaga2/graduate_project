<template>
  <div class="page-container">
    <div class="page-header">
      <h2>社区管理</h2>
      <div class="header-actions">
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索社区名称/编码/地址"
          @keyup.enter="handleSearch"
        />
        <select v-model="searchStatus" class="status-select">
          <option value="">全部状态</option>
          <option :value="1">启用</option>
          <option :value="0">禁用</option>
        </select>
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
        <button class="add-btn" @click="addItem">+ 新增社区</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>社区名称</th>
            <th>社区编码</th>
            <th>详细地址</th>
            <th>物业公司</th>
            <th>楼栋数</th>
            <th>总户数</th>
            <th>联系电话</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="10" class="loading-text">加载中...</td>
          </tr>
          <tr v-else-if="!tableData.length">
            <td colspan="10" class="empty-text">暂无数据</td>
          </tr>
          <tr v-for="item in tableData" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.name || '-' }}</td>
            <td>{{ item.code || '-' }}</td>
            <td>{{ item.address || '-' }}</td>
            <td>{{ item.propertyCompany || '-' }}</td>
            <td>{{ item.totalBuildings ?? '-' }}</td>
            <td>{{ item.totalHouseholds ?? '-' }}</td>
            <td>{{ item.contactPhone || '-' }}</td>
            <td>
              <span class="status-tag" :class="item.status === 1 ? 'active' : 'inactive'">
                {{ item.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td class="action-cell">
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
      <div class="modal-content modal-wide" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑社区' : '新增社区' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <!-- 社区基本信息 -->
          <div class="section-title">基本信息</div>
          <div class="form-group">
            <label>社区名称 <span class="required">*</span></label>
            <input v-model="editForm.name" type="text" placeholder="请输入社区名称，如：汤臣一品" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>社区编码 <span class="required">*</span></label>
              <input v-model="editForm.code" type="text" placeholder="如：TCP" />
            </div>
            <div class="form-group">
              <label>详细地址</label>
              <input v-model="editForm.address" type="text" placeholder="请输入详细地址" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>物业公司</label>
              <input v-model="editForm.propertyCompany" type="text" placeholder="物业公司" />
            </div>
            <div class="form-group">
              <label>联系电话</label>
              <input v-model="editForm.contactPhone" type="text" placeholder="联系电话" />
            </div>
          </div>
          <div class="form-group">
            <label>社区描述</label>
            <textarea v-model="editForm.description" rows="2" placeholder="请输入社区描述"></textarea>
          </div>

          <!-- 楼栋信息（仅新增时显示） -->
          <template v-if="!editForm.id">
            <div class="section-title">
              楼栋信息
              <span class="section-hint">（选填，可后续在楼栋管理中添加）</span>
            </div>
            
            <div class="building-list">
              <div v-for="(building, index) in editForm.buildings" :key="index" class="building-item">
                <div class="building-header">
                  <span>楼栋 #{{ index + 1 }}</span>
                  <button class="btn-remove-building" @click="removeBuilding(index)">删除</button>
                </div>
                <div class="form-row">
                  <div class="form-group">
                    <label>楼栋编号</label>
                    <input v-model="building.buildingNo" type="text" placeholder="如：E-001（东区1号楼）" />
                  </div>
                  <div class="form-group">
                    <label>楼栋名称</label>
                    <input v-model="building.buildingName" type="text" placeholder="如：东区1号楼" />
                  </div>
                </div>
                <div class="form-row">
                  <div class="form-group">
                    <label>楼层数</label>
                    <input v-model.number="building.totalFloors" type="number" placeholder="如：28" />
                  </div>
                  <div class="form-group">
                    <label>单元数</label>
                    <input v-model.number="building.totalUnits" type="number" placeholder="如：3" />
                  </div>
                </div>
                <div class="form-row">
                  <div class="form-group">
                    <label>每层户数</label>
                    <input v-model.number="building.householdsPerFloor" type="number" placeholder="如：2" />
                  </div>
                  <div class="form-group">
                    <label>楼栋总户数（自动计算）</label>
                    <input :value="calcHouseholds(building)" type="text" readonly class="calculated" />
                  </div>
                </div>
                <div class="form-row">
                  <div class="form-group">
                    <label>楼栋类型</label>
                    <select v-model="building.buildingType">
                      <option :value="1">住宅</option>
                      <option :value="2">商业</option>
                      <option :value="3">综合</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label>建造年份</label>
                    <input v-model.number="building.buildYear" type="number" placeholder="如：2020" />
                  </div>
                </div>
              </div>
            </div>

            <button class="btn-add-building" @click="addBuilding">
              + 添加楼栋
            </button>

            <!-- 统计信息 -->
            <div v-if="editForm.buildings.length > 0" class="building-summary">
              <div class="summary-item">
                <span class="label">楼栋数量：</span>
                <span class="value">{{ editForm.buildings.length }}</span>
              </div>
              <div class="summary-item">
                <span class="label">总户数：</span>
                <span class="value">{{ totalHouseholds }}</span>
              </div>
            </div>
          </template>

          <!-- 编辑时的统计信息 -->
          <template v-else>
            <div class="form-row">
              <div class="form-group">
                <label>楼栋数</label>
                <input v-model.number="editForm.totalBuildings" type="number" placeholder="楼栋数" />
              </div>
              <div class="form-group">
                <label>总户数</label>
                <input v-model.number="editForm.totalHouseholds" type="number" placeholder="总户数" />
              </div>
            </div>
            <div class="form-group">
              <label>状态</label>
              <select v-model="editForm.status">
                <option :value="1">启用</option>
                <option :value="0">禁用</option>
              </select>
            </div>
          </template>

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
const searchStatus = ref('')

const showEdit = ref(false)

// 前端过滤
const filteredData = computed(() => {
  let data = [...allData.value]
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (keyword) {
    data = data.filter(item =>
      (item.name || '').toLowerCase().includes(keyword) ||
      (item.code || '').toLowerCase().includes(keyword) ||
      (item.address || '').toLowerCase().includes(keyword) ||
      (item.propertyCompany || '').toLowerCase().includes(keyword)
    )
  }
  if (searchStatus.value !== '') {
    data = data.filter(item => item.status === Number(searchStatus.value))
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
  name: '',
  code: '',
  address: '',
  propertyCompany: '',
  developer: '',
  totalBuildings: null,
  totalHouseholds: null,
  contactPhone: '',
  description: '',
  status: 1,
  buildings: []
})

// 计算楼栋总户数
function calcHouseholds(building) {
  const floors = building.totalFloors || 0
  const units = building.totalUnits || 0
  const hpf = building.householdsPerFloor || 0
  return floors * units * hpf
}

// 计算所有楼栋的总户数
const totalHouseholds = computed(() => {
  return editForm.buildings.reduce((sum, b) => sum + calcHouseholds(b), 0)
})

// 添加楼栋
function addBuilding() {
  editForm.buildings.push({
    buildingNo: '',
    buildingName: '',
    buildingType: 1,
    totalFloors: null,
    totalUnits: null,
    householdsPerFloor: null,
    buildYear: new Date().getFullYear()
  })
}

// 删除楼栋
function removeBuilding(index) {
  editForm.buildings.splice(index, 1)
}

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/community/list')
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
  searchStatus.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function addItem() {
  Object.assign(editForm, {
    id: null,
    name: '',
    code: '',
    address: '',
    propertyCompany: '',
    developer: '',
    totalBuildings: null,
    totalHouseholds: null,
    contactPhone: '',
    description: '',
    status: 1,
    buildings: []
  })
  showEdit.value = true
}

function editItem(item) {
  Object.assign(editForm, {
    id: item.id,
    name: item.name || '',
    code: item.code || '',
    address: item.address || '',
    propertyCompany: item.propertyCompany || '',
    developer: item.developer || '',
    totalBuildings: item.totalBuildings ?? null,
    totalHouseholds: item.totalHouseholds ?? null,
    contactPhone: item.contactPhone || '',
    description: item.description || '',
    status: item.status ?? 1,
    buildings: []
  })
  showEdit.value = true
}

async function saveItem() {
  if (!editForm.name || !editForm.code) {
    alert('请填写必填项')
    return
  }
  try {
    let res
    if (editForm.id) {
      // 编辑模式
      res = await api.put(`/community/${editForm.id}`, editForm)
    } else {
      // 新增模式
      if (editForm.buildings && editForm.buildings.length > 0) {
        // 包含楼栋信息
        res = await api.post('/community/with-buildings', editForm)
      } else {
        // 仅社区信息
        res = await api.post('/community', editForm)
      }
    }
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
  const action = newStatus === 0 ? '禁用' : '启用'
  if (!confirm(`确定要${action}该社区吗？`)) return
  try {
    const res = await api.put(`/community/${item.id}/status`, null, {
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
  if (!confirm(`确定要删除社区 ${item.name} 吗？`)) return
  try {
    const res = await api.delete(`/community/${item.id}`)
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

.header-actions input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  width: 200px;
  outline: none;
}

.header-actions .status-select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  outline: none;
  background: #fff;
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

.modal-wide {
  width: 700px;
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

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.section-hint {
  font-weight: normal;
  color: #999;
  font-size: 12px;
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
.form-group textarea,
.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
}

.form-group input.calculated {
  background: #f5f5f5;
  color: #666;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

/* 楼栋列表样式 */
.building-list {
  margin-bottom: 16px;
}

.building-item {
  background: #f8f9fa;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
}

.building-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-weight: 600;
  color: #333;
}

.btn-remove-building {
  background: #ff4757;
  color: #fff;
  border: none;
  padding: 4px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.btn-add-building {
  width: 100%;
  padding: 12px;
  background: #fff;
  border: 2px dashed #ddd;
  border-radius: 8px;
  color: #666;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.btn-add-building:hover {
  border-color: #667eea;
  color: #667eea;
}

.building-summary {
  display: flex;
  gap: 24px;
  padding: 12px 16px;
  background: #e8f4fd;
  border-radius: 8px;
  margin-top: 16px;
}

.summary-item {
  display: flex;
  align-items: center;
}

.summary-item .label {
  color: #666;
}

.summary-item .value {
  font-weight: 600;
  color: #667eea;
  font-size: 16px;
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
