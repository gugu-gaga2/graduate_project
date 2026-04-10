<template>
  <div class="page-container">
    <div class="page-header">
      <h2>通知公告管理</h2>
      <div class="header-actions">
        <select v-model="typeFilter" class="status-select" @change="handleSearch">
          <option value="">全部类型</option>
          <option value="1">通知</option>
          <option value="2">公告</option>
          <option value="3">紧急</option>
          <option value="4">活动</option>
        </select>
        <select v-model="statusFilter" class="status-select" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="0">草稿</option>
          <option value="1">已发布</option>
          <option value="2">已撤回</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索标题"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="add-btn" @click="addItem">+ 新增公告</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>类型</th>
            <th>发布人</th>
            <th>阅读量</th>
            <th>状态</th>
            <th>发布时间</th>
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
            <td class="title-cell">{{ item.title }}</td>
            <td>
              <span class="type-tag" :class="getTypeClass(item.noticeType)">
                {{ getTypeText(item.noticeType) }}
              </span>
            </td>
            <td>{{ item.publisher || '-' }}</td>
            <td>{{ item.viewCount || 0 }}</td>
            <td>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </td>
            <td>{{ formatDate(item.publishTime) }}</td>
            <td class="action-cell">
              <button class="btn-link" @click="viewDetail(item)">查看</button>
              <button class="btn-link" @click="editItem(item)">编辑</button>
              <button v-if="item.status === 0" class="btn-link success" @click="publishItem(item)">发布</button>
              <button v-if="item.status === 1" class="btn-link warning" @click="withdrawItem(item)">撤回</button>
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

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>公告详情</h3>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <h4 class="detail-title">{{ currentItem?.title }}</h4>
          <div class="detail-meta">
            <span>类型：{{ getTypeText(currentItem?.noticeType) }}</span>
            <span>发布人：{{ currentItem?.publisher || '-' }}</span>
            <span>发布时间：{{ formatDate(currentItem?.publishTime) }}</span>
            <span>阅读量：{{ currentItem?.viewCount || 0 }}</span>
          </div>
          <div class="detail-content" v-html="currentItem?.content"></div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <div v-if="showEdit" class="modal-overlay" @click="showEdit = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑公告' : '新增公告' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>标题 <span class="required">*</span></label>
            <input v-model="editForm.title" type="text" placeholder="请输入标题" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>类型 <span class="required">*</span></label>
              <select v-model="editForm.noticeType">
                <option :value="1">通知</option>
                <option :value="2">公告</option>
                <option :value="3">紧急</option>
                <option :value="4">活动</option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label>内容 <span class="required">*</span></label>
            <textarea v-model="editForm.content" rows="8" placeholder="请输入公告内容"></textarea>
          </div>
          <div class="form-group">
            <label>备注</label>
            <input v-model="editForm.remark" type="text" placeholder="备注信息" />
          </div>
          <div class="form-actions">
            <button class="btn-cancel" @click="showEdit = false">取消</button>
            <button class="btn-draft" @click="saveItem(false)">保存草稿</button>
            <button class="btn-save" @click="saveItem(true)">发布</button>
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
const typeFilter = ref('')
const statusFilter = ref('')

const showDetail = ref(false)
const showEdit = ref(false)
const currentItem = ref(null)
const editForm = reactive({
  id: null,
  title: '',
  noticeType: 1,
  content: '',
  remark: ''
})

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/notice/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value,
        noticeType: typeFilter.value,
        status: statusFilter.value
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

function addItem() {
  Object.assign(editForm, {
    id: null,
    title: '',
    noticeType: 1,
    content: '',
    remark: ''
  })
  showEdit.value = true
}

function editItem(item) {
  Object.assign(editForm, {
    id: item.id,
    title: item.title,
    noticeType: item.noticeType || 1,
    content: item.content,
    remark: item.remark || ''
  })
  showEdit.value = true
}

async function saveItem(publish = false) {
  if (!editForm.title || !editForm.content) {
    alert('请填写必填项')
    return
  }
  try {
    const data = { ...editForm, status: publish ? 1 : 0 }
    const res = editForm.id
      ? await api.put(`/notice/${editForm.id}`, data)
      : await api.post('/notice', data)
    if (res.code === 200) {
      alert(publish ? '发布成功' : '保存成功')
      showEdit.value = false
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function publishItem(item) {
  if (!confirm('确定发布该公告？')) return
  try {
    const res = await api.put(`/notice/${item.id}/publish`)
    if (res.code === 200) {
      alert('发布成功')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function withdrawItem(item) {
  if (!confirm('确定撤回该公告？')) return
  try {
    const res = await api.put(`/notice/${item.id}/withdraw`)
    if (res.code === 200) {
      alert('已撤回')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function deleteItem(item) {
  if (!confirm(`确定要删除公告 "${item.title}" 吗？`)) return
  try {
    const res = await api.delete(`/notice/${item.id}`)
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
  const types = { 1: '通知', 2: '公告', 3: '紧急', 4: '活动' }
  return types[type] || '公告'
}

function getTypeClass(type) {
  const classMap = { 1: 'info', 2: 'default', 3: 'danger', 4: 'success' }
  return classMap[type] || 'default'
}

function getStatusText(status) {
  const statusMap = { 0: '草稿', 1: '已发布', 2: '已撤回' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'draft', 1: 'published', 2: 'withdrawn' }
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

.title-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.type-tag.default {
  background: #e8f5e9;
  color: #2e7d32;
}

.type-tag.info {
  background: #e3f2fd;
  color: #1565c0;
}

.type-tag.danger {
  background: #ffebee;
  color: #c62828;
}

.type-tag.success {
  background: #fff3e0;
  color: #e65100;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.status-tag.draft {
  background: #e2e3e5;
  color: #6c757d;
}

.status-tag.published {
  background: #d4edda;
  color: #155724;
}

.status-tag.withdrawn {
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

.btn-link.success {
  color: #28a745;
}

.btn-link.warning {
  color: #ffc107;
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

.detail-title {
  font-size: 18px;
  color: #333;
  margin-bottom: 16px;
}

.detail-meta {
  display: flex;
  gap: 20px;
  color: #666;
  font-size: 13px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.detail-content {
  padding: 16px;
  background: #f8f9fc;
  border-radius: 8px;
  line-height: 1.8;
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

.btn-draft {
  padding: 10px 20px;
  border: 1px solid #667eea;
  background: #fff;
  color: #667eea;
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
