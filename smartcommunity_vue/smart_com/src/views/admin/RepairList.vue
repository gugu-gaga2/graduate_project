<template>
  <div class="page-container">
    <div class="page-header">
      <h2>报修管理</h2>
      <div class="header-actions">
        <select v-model="statusFilter" class="status-select" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="0">待处理</option>
          <option value="1">处理中</option>
          <option value="2">已完成</option>
          <option value="3">已关闭</option>
        </select>
        <select v-model="typeFilter" class="status-select" @change="handleSearch">
          <option value="">全部类型</option>
          <option value="1">水电维修</option>
          <option value="2">门窗维修</option>
          <option value="3">公共设施</option>
          <option value="4">其他</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索工单号/报修人/联系电话"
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
            <th>工单编号</th>
            <th>报修人</th>
            <th>联系电话</th>
            <th>报修类型</th>
            <th>报修内容</th>
            <th>状态</th>
            <th>提交时间</th>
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
            <td>{{ item.orderNo }}</td>
            <td>{{ item.customerName }}</td>
            <td>{{ item.phone || '-' }}</td>
            <td>{{ getRepairType(item.repairType) }}</td>
            <td class="content-cell">{{ item.content }}</td>
            <td>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </td>
            <td>{{ formatDate(item.createTime) }}</td>
            <td class="action-cell">
              <button class="btn-link" @click="viewDetail(item)">查看</button>
              <button v-if="item.status === 0" class="btn-link success" @click="processItem(item)">处理</button>
              <button v-if="item.status === 1" class="btn-link warning" @click="completeItem(item)">完成</button>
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
          <h3>报修详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <div class="detail-row">
            <span class="label">工单编号：</span>
            <span>{{ currentItem?.orderNo }}</span>
          </div>
          <div class="detail-row">
            <span class="label">报修人：</span>
            <span>{{ currentItem?.customerName }}</span>
          </div>
          <div class="detail-row">
            <span class="label">联系电话：</span>
            <span>{{ currentItem?.phone || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">报修类型：</span>
            <span>{{ getRepairType(currentItem?.repairType) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">报修地址：</span>
            <span>{{ currentItem?.address || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">报修内容：</span>
            <span>{{ currentItem?.content }}</span>
          </div>
          <div class="detail-row">
            <span class="label">状态：</span>
            <span class="status-tag" :class="getStatusClass(currentItem?.status)">
              {{ getStatusText(currentItem?.status) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="label">提交时间：</span>
            <span>{{ formatDate(currentItem?.createTime) }}</span>
          </div>
          <div v-if="currentItem?.handleTime" class="detail-row">
            <span class="label">处理时间：</span>
            <span>{{ formatDate(currentItem?.handleTime) }}</span>
          </div>
          <div v-if="currentItem?.handleRemark" class="detail-row">
            <span class="label">处理备注：</span>
            <span>{{ currentItem?.handleRemark }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 处理弹窗 -->
    <div v-if="showProcess" class="modal-overlay" @click="showProcess = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>处理报修</h3>
          <button class="close-btn" @click="showProcess = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>处理备注</label>
            <textarea v-model="processForm.remark" rows="4" placeholder="请输入处理情况说明"></textarea>
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="showProcess = false">取消</button>
            <button class="btn-save" @click="submitProcess">确认处理</button>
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

  // 按关键词搜索（工单号、报修人、联系电话）
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(item =>
      item.orderNo?.toLowerCase().includes(keyword) ||
      item.customerName?.toLowerCase().includes(keyword) ||
      item.phone?.includes(keyword)
    )
  }

  // 按状态筛选
  if (statusFilter.value !== '') {
    const status = parseInt(statusFilter.value)
    result = result.filter(item => item.status === status)
  }

  // 按报修类型筛选
  if (typeFilter.value !== '') {
    const type = parseInt(typeFilter.value)
    result = result.filter(item => item.repairType === type)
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

const showDetail = ref(false)
const showProcess = ref(false)
const currentItem = ref(null)
const processForm = reactive({ remark: '' })

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/repair/list', {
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
  statusFilter.value = ''
  typeFilter.value = ''
  pageNum.value = 1
}

function changePage(page) {
  pageNum.value = page
}

function viewDetail(item) {
  currentItem.value = item
  showDetail.value = true
}

function processItem(item) {
  currentItem.value = item
  processForm.remark = ''
  showProcess.value = true
}

async function submitProcess() {
  try {
    const res = await api.put(`/repair/${currentItem.value.id}/process`, {
      remark: processForm.remark
    })
    if (res.code === 200) {
      alert('处理成功')
      showProcess.value = false
      loadData()
    } else {
      alert(res.message || '处理失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function completeItem(item) {
  if (!confirm('确认该报修已完成？')) return
  try {
    const res = await api.put(`/repair/${item.id}/complete`)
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

function getRepairType(type) {
  const types = { 1: '水电维修', 2: '门窗维修', 3: '公共设施', 4: '其他' }
  return types[type] || '未知'
}

function getStatusText(status) {
  const statusMap = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'pending', 1: 'processing', 2: 'completed', 3: 'closed' }
  return classMap[status] || ''
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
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
}

.page-header h2 {
  font-size: 18px;
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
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

.content-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

.status-tag.processing {
  background: #cce5ff;
  color: #004085;
}

.status-tag.completed {
  background: #d4edda;
  color: #155724;
}

.status-tag.closed {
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

.btn-link.warning {
  color: #ffc107;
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

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  color: #666;
  font-size: 14px;
}

.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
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
