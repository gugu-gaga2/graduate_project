<template>
  <div class="page-container">
    <div class="page-header">
      <h2>居民档案管理</h2>
      <div class="header-actions">
        <select v-model="houseFilter" class="status-select">
          <option value="">全部房屋</option>
          <option v-for="h in houses" :key="h.id" :value="h.id">{{ h.houseNo }}</option>
        </select>
        <select v-model="searchStatus" class="status-select">
          <option value="">全部状态</option>
          <option :value="1">正常</option>
          <option :value="0">迁出</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索姓名/身份证/手机号"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
        <button class="add-btn" @click="addItem">+ 新增居民</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>姓名</th>
            <th>性别</th>
            <th>身份证号</th>
            <th>手机号</th>
            <th>所属房屋</th>
            <th>居民类型</th>
            <th>与户主关系</th>
            <th>是否业主</th>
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
            <td>{{ item.name || '-' }}</td>
            <td>{{ item.gender === 1 ? '男' : '女' }}</td>
            <td>{{ maskIdCard(item.idCard) }}</td>
            <td>{{ item.phone || '-' }}</td>
            <td>{{ getHouseName(item.houseId) }}</td>
            <td>{{ getResidentTypeText(item.residentType) }}</td>
            <td>{{ item.relationToOwner || '-' }}</td>
            <td>
              <span class="status-tag" :class="item.isOwner === 1 ? 'active' : 'inactive'">
                {{ item.isOwner === 1 ? '是' : '否' }}
              </span>
            </td>
            <td>
              <span class="status-tag" :class="item.status === 1 ? 'active' : 'inactive'">
                {{ item.status === 1 ? '正常' : '迁出' }}
              </span>
            </td>
            <td class="action-cell">
              <button class="btn-link" @click="viewDetail(item)">查看</button>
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

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>居民详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-row">
            <span class="label">姓名：</span>
            <span>{{ currentItem?.name }}</span>
          </div>
          <div class="detail-row">
            <span class="label">性别：</span>
            <span>{{ currentItem?.gender === 1 ? '男' : '女' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">身份证号：</span>
            <span>{{ currentItem?.idCard }}</span>
          </div>
          <div class="detail-row">
            <span class="label">出生日期：</span>
            <span>{{ formatDate(currentItem?.birthDate) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">手机号：</span>
            <span>{{ currentItem?.phone || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">所属房屋：</span>
            <span>{{ getHouseName(currentItem?.houseId) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">居民类型：</span>
            <span>{{ getResidentTypeText(currentItem?.residentType) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">与户主关系：</span>
            <span>{{ currentItem?.relationToOwner || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">是否业主：</span>
            <span>{{ currentItem?.isOwner === 1 ? '是' : '否' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">入住时间：</span>
            <span>{{ formatDate(currentItem?.moveInDate) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">迁出时间：</span>
            <span>{{ formatDate(currentItem?.moveOutDate) || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">紧急联系人：</span>
            <span>{{ currentItem?.emergencyContact || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">紧急联系电话：</span>
            <span>{{ currentItem?.emergencyPhone || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">备注：</span>
            <span>{{ currentItem?.remark || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">状态：</span>
            <span>{{ currentItem?.status === 1 ? '正常' : '迁出' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <div v-if="showEdit" class="modal-overlay" @click="showEdit = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑居民' : '新增居民' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>所属房屋 <span class="required">*</span></label>
            <select v-model="editForm.houseId">
              <option v-for="h in houses" :key="h.id" :value="h.id">{{ h.houseNo }}</option>
            </select>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>姓名 <span class="required">*</span></label>
              <input v-model="editForm.name" type="text" placeholder="请输入姓名" />
            </div>
            <div class="form-group">
              <label>性别 <span class="required">*</span></label>
              <select v-model="editForm.gender">
                <option :value="1">男</option>
                <option :value="2">女</option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label>身份证号 <span class="required">*</span></label>
            <input v-model="editForm.idCard" type="text" placeholder="请输入身份证号" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>手机号</label>
              <input v-model="editForm.phone" type="text" placeholder="手机号" />
            </div>
            <div class="form-group">
              <label>出生日期</label>
              <input v-model="editForm.birthDate" type="date" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>居民类型</label>
              <select v-model="editForm.residentType">
                <option :value="1">业主</option>
                <option :value="2">家属</option>
                <option :value="3">租户</option>
                <option :value="4">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label>与户主关系</label>
              <input v-model="editForm.relationToOwner" type="text" placeholder="如：本人、配偶、子女" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>是否业主</label>
              <select v-model="editForm.isOwner">
                <option :value="1">是</option>
                <option :value="0">否</option>
              </select>
            </div>
            <div class="form-group">
              <label>状态</label>
              <select v-model="editForm.status">
                <option :value="1">正常</option>
                <option :value="0">迁出</option>
              </select>
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>入住时间</label>
              <input v-model="editForm.moveInDate" type="date" />
            </div>
            <div class="form-group">
              <label>迁出时间</label>
              <input v-model="editForm.moveOutDate" type="date" />
            </div>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>紧急联系人</label>
              <input v-model="editForm.emergencyContact" type="text" placeholder="紧急联系人" />
            </div>
            <div class="form-group">
              <label>紧急联系电话</label>
              <input v-model="editForm.emergencyPhone" type="text" placeholder="紧急联系电话" />
            </div>
          </div>
          <div class="form-group">
            <label>备注</label>
            <textarea v-model="editForm.remark" rows="2" placeholder="请输入备注"></textarea>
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
const houseFilter = ref('')
const searchStatus = ref('')
const houses = ref([])

const showDetail = ref(false)
const showEdit = ref(false)
const currentItem = ref(null)

// 前端过滤
const filteredData = computed(() => {
  let data = [...allData.value]
  
  // 房屋筛选
  if (houseFilter.value) {
    data = data.filter(item => item.houseId === Number(houseFilter.value))
  }
  
  // 状态筛选
  if (searchStatus.value !== '') {
    data = data.filter(item => item.status === Number(searchStatus.value))
  }
  
  // 关键字搜索
  const keyword = searchKeyword.value.trim().toLowerCase()
  if (keyword) {
    data = data.filter(item =>
      (item.name || '').toLowerCase().includes(keyword) ||
      (item.idCard || '').toLowerCase().includes(keyword) ||
      (item.phone || '').toLowerCase().includes(keyword)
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
  houseId: null,
  name: '',
  gender: 1,
  idCard: '',
  phone: '',
  birthDate: '',
  residentType: 1,
  relationToOwner: '',
  isOwner: 0,
  moveInDate: '',
  moveOutDate: '',
  emergencyContact: '',
  emergencyPhone: '',
  remark: '',
  status: 1
})

onMounted(() => {
  loadHouses()
  loadData()
})

async function loadHouses() {
  try {
    const res = await api.get('/house/list', { params: { pageNum: 1, pageSize: 100 } })
    if (res.code === 200) {
      houses.value = res.data?.list || []
    }
  } catch (error) {
    console.error('加载房屋失败', error)
  }
}

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/resident/list')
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
  houseFilter.value = ''
  searchStatus.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function getHouseName(houseId) {
  const house = houses.value.find(h => h.id === houseId)
  return house ? house.houseNo : '-'
}

function getResidentTypeText(type) {
  const types = { 1: '业主', 2: '家属', 3: '租户', 4: '其他' }
  return types[type] || '-'
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

function viewDetail(item) {
  currentItem.value = item
  showDetail.value = true
}

function addItem() {
  Object.assign(editForm, {
    id: null,
    houseId: houses.value[0]?.id || null,
    name: '',
    gender: 1,
    idCard: '',
    phone: '',
    birthDate: '',
    residentType: 1,
    relationToOwner: '',
    isOwner: 0,
    moveInDate: '',
    moveOutDate: '',
    emergencyContact: '',
    emergencyPhone: '',
    remark: '',
    status: 1
  })
  showEdit.value = true
}

function editItem(item) {
  Object.assign(editForm, {
    id: item.id,
    houseId: item.houseId,
    name: item.name || '',
    gender: item.gender ?? 1,
    idCard: item.idCard || '',
    phone: item.phone || '',
    birthDate: item.birthDate ? item.birthDate.substring(0, 10) : '',
    residentType: item.residentType ?? 1,
    relationToOwner: item.relationToOwner || '',
    isOwner: item.isOwner ?? 0,
    moveInDate: item.moveInDate ? item.moveInDate.substring(0, 10) : '',
    moveOutDate: item.moveOutDate ? item.moveOutDate.substring(0, 10) : '',
    emergencyContact: item.emergencyContact || '',
    emergencyPhone: item.emergencyPhone || '',
    remark: item.remark || '',
    status: item.status ?? 1
  })
  showEdit.value = true
}

async function saveItem() {
  if (!editForm.name || !editForm.idCard || !editForm.houseId) {
    alert('请填写必填项')
    return
  }
  try {
    const res = editForm.id
      ? await api.put(`/resident/${editForm.id}`, editForm)
      : await api.post('/resident', editForm)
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
  if (!confirm(`确定要删除居民 ${item.name} 吗？`)) return
  try {
    const res = await api.delete(`/resident/${item.id}`)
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

function maskIdCard(idCard) {
  if (!idCard || idCard.length < 8) return idCard
  return idCard.substring(0, 4) + '********' + idCard.substring(idCard.length - 4)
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
  width: 200px;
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
