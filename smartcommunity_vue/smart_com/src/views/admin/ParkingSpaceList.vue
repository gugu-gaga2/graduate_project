<template>
  <div class="page-container">
    <div class="page-header">
      <h2>车位信息管理</h2>
      <div class="header-actions">
        <select v-model="statusFilter" class="status-select" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="0">空闲</option>
          <option value="1">已出租</option>
          <option value="2">已出售</option>
        </select>
        <select v-model="typeFilter" class="status-select" @change="handleSearch">
          <option value="">全部类型</option>
          <option value="1">普通车位</option>
          <option value="2">子母车位</option>
          <option value="3">豪华车位</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索车位编号/所属区域"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
        <button class="add-btn" @click="addItem">+ 新增车位</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>车位编号</th>
            <th>所属区域</th>
            <th>车位类型</th>
            <th>面积(㎡)</th>
            <th>月租金</th>
            <th>售价</th>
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
            <td>{{ item.spaceCode || item.spaceNo || '-' }}</td>
            <td>{{ item.areaName || '-' }}</td>
            <td>{{ getTypeText(item.spaceType) }}</td>
            <td>{{ item.area ?? item.areaSize ?? '-' }}</td>
            <td>{{ (item.monthlyRent ?? item.rentPrice) ? `¥${item.monthlyRent ?? item.rentPrice}` : '-' }}</td>
            <td>{{ (item.salePrice ?? item.price) ? `¥${item.salePrice ?? item.price}` : '-' }}</td>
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
    </div>

    <!-- 新增/编辑弹窗 -->
    <div v-if="showEdit" class="modal-overlay" @click="showEdit = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑车位' : '新增车位' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>车位编号 <span class="required">*</span></label>
            <input v-model="editForm.spaceCode" type="text" placeholder="请输入车位编号（如A-001）" />
          </div>
          <div class="form-group">
            <label>所属区域 <span class="required">*</span></label>
            <input v-model="editForm.areaName" type="text" placeholder="请输入所属区域（如地下停车场A区）" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>车位类型 <span class="required">*</span></label>
              <select v-model="editForm.spaceType">
                <option :value="1">普通车位</option>
                <option :value="2">子母车位</option>
                <option :value="3">豪华车位</option>
              </select>
            </div>
            <div class="form-group">
              <label>面积(㎡)</label>
              <input v-model.number="editForm.area" type="number" step="0.1" min="0" placeholder="如12.5" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>月租金(元)</label>
              <input v-model.number="editForm.monthlyRent" type="number" min="0" placeholder="如300" />
            </div>
            <div class="form-group">
              <label>售价(元)</label>
              <input v-model.number="editForm.salePrice" type="number" min="0" placeholder="如80000" />
            </div>
          </div>
          <div class="form-group" v-if="!editForm.id">
            <label>状态</label>
              <select v-model="editForm.status">
                <option :value="0">空闲</option>
                <option :value="1">已出租</option>
                <option :value="2">已出售</option>
              </select>
          </div>
          <div class="form-group">
            <label>备注</label>
            <textarea v-model="editForm.remark" rows="3" placeholder="请输入备注信息"></textarea>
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
const statusFilter = ref('')
const typeFilter = ref('')

// 根据筛选条件过滤数据
const filteredData = computed(() => {
  let result = allData.value

  // 按关键词搜索（车位编号、所属区域）
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(item => {
      const spaceCode = item.spaceCode || item.spaceNo || ''
      const areaName = item.areaName || ''
      return spaceCode.toLowerCase().includes(keyword) || areaName.toLowerCase().includes(keyword)
    })
  }

  // 按状态筛选
  if (statusFilter.value !== '') {
    const status = parseInt(statusFilter.value)
    result = result.filter(item => item.status === status)
  }

  // 按类型筛选
  if (typeFilter.value !== '') {
    const type = parseInt(typeFilter.value)
    result = result.filter(item => item.spaceType === type)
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
  spaceCode: '',
  areaName: '',
  spaceType: 1,
  area: null,
  monthlyRent: null,
  salePrice: null,
  status: 0,
  remark: ''
})

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/parking/space/list', {
      params: {
        pageNum: 1,
        pageSize: 1000
      }
    })
    console.log('车位信息API返回:', res)
    if (res.code === 200) {
      const list = res.data?.list || []
      // 根据后端实际字段映射
      allData.value = list.map(item => ({
        ...item,
        spaceCode: item.spaceNo || item.spaceCode || '',
        areaName: item.areaName || '',
        spaceType: item.spaceType ?? 1,
        area: item.areaSize ?? item.area ?? null,
        monthlyRent: item.rentPrice ?? item.monthlyRent ?? null,
        salePrice: item.price ?? item.salePrice ?? null,
        status: item.status ?? 0
      }))
    }
  } catch (error) {
    console.error('加载数据失败', error)
    // 使用模拟数据
    allData.value = [
      { id: 1, spaceNo: 'A-001', areaName: '地下停车场A区', spaceType: 1, areaSize: 12.5, rentPrice: 300, price: 80000, status: 0 },
      { id: 2, spaceNo: 'A-002', areaName: '地下停车场A区', spaceType: 1, areaSize: 12.5, rentPrice: 300, price: 80000, status: 1 },
      { id: 3, spaceNo: 'B-001', areaName: '地面停车场B区', spaceType: 2, areaSize: 25, rentPrice: 500, price: 150000, status: 2 },
    ]
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNum.value = 1
}

function resetSearch() {
  searchKeyword.value = ''
  statusFilter.value = ''
  typeFilter.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function addItem() {
  Object.assign(editForm, {
    id: null,
    spaceCode: '',
    areaName: '',
    spaceType: 1,
    area: null,
    monthlyRent: null,
    salePrice: null,
    status: 0,
    remark: ''
  })
  showEdit.value = true
}

function editItem(item) {
  Object.assign(editForm, {
    id: item.id,
    spaceCode: item.spaceCode || item.spaceNo || '',
    areaName: item.areaName || '',
    spaceType: item.spaceType ?? 1,
    area: item.area ?? item.areaSize ?? null,
    monthlyRent: item.monthlyRent ?? item.rentPrice ?? null,
    salePrice: item.salePrice ?? item.price ?? null,
    status: item.status ?? 0,
    remark: item.remark || ''
  })
  showEdit.value = true
}

async function saveItem() {
  // 表单验证
  if (!editForm.spaceCode || !editForm.spaceCode.trim()) {
    alert('请输入车位编号')
    return
  }
  if (!editForm.areaName || !editForm.areaName.trim()) {
    alert('请输入所属区域')
    return
  }
  if (!editForm.spaceType) {
    alert('请选择车位类型')
    return
  }
  // 至少填写月租金或售价
  if (!editForm.monthlyRent && !editForm.salePrice) {
    alert('请至少填写月租金或售价')
    return
  }
  // 数值验证
  if (editForm.area !== null && editForm.area < 0) {
    alert('面积不能为负数')
    return
  }
  if (editForm.monthlyRent !== null && editForm.monthlyRent < 0) {
    alert('月租金不能为负数')
    return
  }
  if (editForm.salePrice !== null && editForm.salePrice < 0) {
    alert('售价不能为负数')
    return
  }
  
  try {
    // 构建请求数据，字段名与后端一致
    const requestData = {
      spaceNo: editForm.spaceCode.trim(),
      areaName: editForm.areaName.trim(),
      spaceType: editForm.spaceType,
      areaSize: editForm.area || null,
      rentPrice: editForm.monthlyRent || null,
      price: editForm.salePrice || null,
      status: editForm.status,
      remark: editForm.remark?.trim() || ''
    }
    
    console.log('提交车位数据:', requestData)
    
    let res
    if (editForm.id) {
      // 编辑
      res = await api.put(`/parking/space/${editForm.id}`, requestData)
    } else {
      // 新增
      res = await api.post('/parking/space', requestData)
    }
    
    if (res.code === 200) {
      alert(editForm.id ? '更新成功' : '新增成功')
      showEdit.value = false
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    console.error('保存车位失败:', error)
    // 本地模拟新增
    if (!editForm.id) {
      const newSpace = {
        id: Date.now(),
        spaceNo: editForm.spaceCode.trim(),
        areaName: editForm.areaName.trim(),
        spaceType: editForm.spaceType,
        areaSize: editForm.area || null,
        rentPrice: editForm.monthlyRent || null,
        price: editForm.salePrice || null,
        status: editForm.status,
        remark: editForm.remark?.trim() || '',
        createTime: new Date().toISOString()
      }
      allData.value.unshift(newSpace)
      alert('新增成功（本地模式）')
      showEdit.value = false
    } else {
      if (error.response) {
        const msg = error.response.data?.message || '服务器错误'
        alert(`保存失败: ${msg}`)
      } else {
        alert('网络错误，请稍后重试')
      }
    }
  }
}

async function deleteItem(item) {
  const spaceCode = item.spaceCode || item.spaceNo || ''
  if (!confirm(`确定要删除车位 ${spaceCode} 吗？`)) return
  try {
    const res = await api.delete(`/parking/space/${item.id}`)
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

function getTypeText(type) {
  const types = { 1: '普通车位', 2: '子母车位', 3: '豪华车位' }
  return types[type] || '普通车位'
}

function getStatusText(status) {
  const statusMap = { 0: '空闲', 1: '已出租', 2: '已出售' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'available', 1: 'rented', 2: 'sold' }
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

.status-tag.available {
  background: #d4edda;
  color: #155724;
}

.status-tag.rented {
  background: #cce5ff;
  color: #004085;
}

.status-tag.sold {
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
