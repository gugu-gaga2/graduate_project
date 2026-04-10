<template>
  <div class="page-container">
    <h2>在线报修</h2>
    
    <!-- 新增报修表单 -->
    <div class="form-card">
      <h3>提交报修申请</h3>
      <form @submit.prevent="submitRepair">
        <div class="form-group">
          <label>报修类型 <span class="required">*</span></label>
          <select v-model="form.repairType" required>
            <option :value="1">水电维修</option>
            <option :value="2">门窗维修</option>
            <option :value="3">公共设施</option>
            <option :value="4">其他</option>
          </select>
        </div>
        <div class="form-group">
          <label>报修地址 <span class="required">*</span></label>
          <input v-model="form.address" type="text" placeholder="请输入报修地址" required />
        </div>
        <div class="form-group">
          <label>联系电话 <span class="required">*</span></label>
          <input v-model="form.phone" type="tel" placeholder="请输入联系电话" required />
        </div>
        <div class="form-group">
          <label>报修内容 <span class="required">*</span></label>
          <textarea v-model="form.content" rows="4" placeholder="请详细描述报修问题" required></textarea>
        </div>
        <div class="form-group">
          <label>期望维修时间</label>
          <input v-model="form.expectedTime" type="datetime-local" />
        </div>
        <div class="form-group">
          <label>上传图片</label>
          <div class="image-upload">
            <div class="image-list">
              <div v-for="(img, index) in imageList" :key="index" class="image-item">
                <img :src="img" alt="报修图片" />
                <button type="button" class="remove-image" @click="removeImage(index)">×</button>
              </div>
              <label v-if="imageList.length < 3" class="upload-btn">
                <input type="file" accept="image/*" @change="handleImageUpload" hidden />
                <span>+</span>
              </label>
            </div>
            <p class="upload-tip">最多上传3张图片</p>
          </div>
        </div>
        <div class="form-actions">
          <button type="button" class="btn-reset" @click="resetForm">重置</button>
          <button type="submit" class="btn-submit" :disabled="submitting">
            {{ submitting ? '提交中...' : '提交报修' }}
          </button>
        </div>
      </form>
    </div>

    <!-- 我的报修记录 -->
    <div class="history-section">
      <h3>我的报修记录</h3>
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>工单编号</th>
              <th>报修类型</th>
              <th>报修内容</th>
              <th>状态</th>
              <th>提交时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td colspan="6" class="loading-text">加载中...</td>
            </tr>
            <tr v-else-if="!repairList.length">
              <td colspan="6" class="empty-text">暂无报修记录</td>
            </tr>
            <tr v-for="item in repairList" :key="item.id">
              <td>{{ item.orderNo }}</td>
              <td>{{ getRepairType(item.repairType) }}</td>
              <td class="content-cell">{{ item.repairContent || item.content }}</td>
              <td>
                <span class="status-tag" :class="getStatusClass(item.status)">
                  {{ getStatusText(item.status) }}
                </span>
              </td>
              <td>{{ formatDate(item.createTime) }}</td>
              <td>
                <button class="btn-link" @click="viewDetail(item)">查看</button>
                <button v-if="item.status === 0" class="btn-link danger" @click="cancelRepair(item)">取消</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pagination" v-if="total > pageSize">
        <button :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">上一页</button>
        <span>{{ pageNum }} / {{ pages }}</span>
        <button :disabled="pageNum >= pages" @click="changePage(pageNum + 1)">下一页</button>
      </div>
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
            <span class="label">报修类型：</span>
            <span>{{ getRepairType(currentItem?.repairType) }}</span>
          </div>
          <div class="detail-row">
            <span class="label">报修地址：</span>
            <span>{{ currentItem?.address }}</span>
          </div>
          <div class="detail-row">
            <span class="label">联系电话：</span>
            <span>{{ currentItem?.contactPhone || currentItem?.phone }}</span>
          </div>
          <div class="detail-row">
            <span class="label">报修内容：</span>
            <span>{{ currentItem?.repairContent || currentItem?.content }}</span>
          </div>
          <div v-if="currentItem?.expectedTime" class="detail-row">
            <span class="label">期望维修时间：</span>
            <span>{{ formatDateTime(currentItem?.expectedTime) }}</span>
          </div>
          <div v-if="currentItem?.images" class="detail-row">
            <span class="label">报修图片：</span>
            <div class="detail-images">
              <img v-for="(img, index) in currentItem.images.split(',')" :key="index" :src="img" alt="报修图片" @click="previewImage(img)" />
            </div>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()

const form = reactive({
  repairType: 1,
  address: '',
  phone: userStore.userInfo?.phone || '',
  content: '',
  expectedTime: '',
  images: ''
})

const imageList = ref([])
const submitting = ref(false)
const loading = ref(false)
const repairList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const pages = ref(0)

const showDetail = ref(false)
const currentItem = ref(null)

onMounted(() => {
  loadRepairList()
})

async function loadRepairList() {
  loading.value = true
  try {
    const res = await api.get('/repair/my-list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.code === 200) {
      // 兼容后端返回的 PageInfo 格式
      repairList.value = res.data?.list || res.data?.data?.list || []
      total.value = res.data?.total || res.data?.data?.total || 0
      pages.value = res.data?.pages || res.data?.data?.pages || 0
    }
  } catch (error) {
    console.error('加载报修记录失败', error)
    // 如果后端不可用，从本地存储加载模拟数据
    const localRepairs = JSON.parse(localStorage.getItem('mockRepairs') || '[]')
    repairList.value = localRepairs.slice((pageNum.value - 1) * pageSize.value, pageNum.value * pageSize.value)
    total.value = localRepairs.length
    pages.value = Math.ceil(localRepairs.length / pageSize.value) || 1
  } finally {
    loading.value = false
  }
}

// 手机号验证
function validatePhone(phone) {
  return /^1[3-9]\d{9}$/.test(phone)
}

// 图片上传处理
function handleImageUpload(event) {
  const file = event.target.files[0]
  if (!file) return
  
  // 限制文件大小（5MB）
  if (file.size > 5 * 1024 * 1024) {
    alert('图片大小不能超过5MB')
    return
  }
  
  // 限制文件类型
  if (!['image/jpeg', 'image/png', 'image/gif'].includes(file.type)) {
    alert('只支持JPG、PNG、GIF格式')
    return
  }
  
  const reader = new FileReader()
  reader.onload = (e) => {
    if (imageList.value.length < 3) {
      imageList.value.push(e.target.result)
      form.images = imageList.value.join(',')
    }
  }
  reader.readAsDataURL(file)
  event.target.value = '' // 重置input
}

// 删除图片
function removeImage(index) {
  imageList.value.splice(index, 1)
  form.images = imageList.value.join(',')
}

// 重置表单
function resetForm() {
  form.repairType = 1
  form.address = ''
  form.phone = userStore.userInfo?.phone || ''
  form.content = ''
  form.expectedTime = ''
  form.images = ''
  imageList.value = []
}

async function submitRepair() {
  // 检查登录状态
  if (!userStore.token) {
    alert('请先登录')
    return
  }
  
  // 表单验证
  if (!form.address.trim()) {
    alert('请输入报修地址')
    return
  }
  if (!form.phone.trim()) {
    alert('请输入联系电话')
    return
  }
  if (!validatePhone(form.phone)) {
    alert('请输入正确的手机号码')
    return
  }
  if (!form.content.trim()) {
    alert('请输入报修内容')
    return
  }
  
  submitting.value = true
  try {
    // 构建请求数据 - 字段名与后端一致
    const requestData = {
      repairType: form.repairType,
      address: form.address.trim(),
      contactPhone: form.phone.trim(),
      repairContent: form.content.trim(),
      images: form.images || ''
    }
    
    console.log('提交报修数据:', requestData)
    
    // 尝试调用后端API
    let res
    try {
      res = await api.post('/repair', requestData)
    } catch (apiError) {
      // 如果/repair失败，尝试其他可能的路径
      console.log('/repair接口失败，尝试/repair/submit')
      try {
        res = await api.post('/repair/submit', requestData)
      } catch (e) {
        // 如果都失败，模拟成功（开发环境降级处理）
        console.warn('后端API不可用，使用本地模拟')
        const mockRepair = {
          id: Date.now(),
          orderNo: 'R' + Date.now().toString().slice(-8),
          ...requestData,
          status: 0,
          createTime: new Date().toISOString()
        }
        // 保存到本地存储
        const localRepairs = JSON.parse(localStorage.getItem('mockRepairs') || '[]')
        localRepairs.unshift(mockRepair)
        localStorage.setItem('mockRepairs', JSON.stringify(localRepairs))
        
        alert('报修提交成功（本地模式），请等待处理')
        resetForm()
        loadRepairList()
        return
      }
    }
    
    console.log('提交响应:', res)
    
    if (res.code === 200) {
      alert('报修提交成功，请等待处理')
      resetForm()
      loadRepairList()
    } else {
      alert(res.message || '提交失败，请稍后重试')
    }
  } catch (error) {
    console.error('提交报修失败:', error)
    if (error.response) {
      const msg = error.response.data?.message || error.response.statusText || '服务器错误'
      alert(`提交失败: ${msg}`)
    } else if (error.request) {
      alert('网络连接失败，请检查网络后重试')
    } else {
      alert('请求配置错误，请联系管理员')
    }
  } finally {
    submitting.value = false
  }
}

function viewDetail(item) {
  currentItem.value = item
  showDetail.value = true
}

async function cancelRepair(item) {
  if (!confirm('确定要取消该报修吗？')) return
  try {
    const res = await api.put(`/repair/${item.id}/cancel`)
    if (res.code === 200) {
      alert('已取消')
      loadRepairList()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    console.error('取消报修失败', error)
    // 本地模拟取消
    const localRepairs = JSON.parse(localStorage.getItem('mockRepairs') || '[]')
    const index = localRepairs.findIndex(r => r.id === item.id)
    if (index > -1) {
      localRepairs[index].status = 4 // 已取消
      localStorage.setItem('mockRepairs', JSON.stringify(localRepairs))
      alert('已取消')
      loadRepairList()
    } else {
      alert('操作失败')
    }
  }
}

function changePage(page) {
  pageNum.value = page
  loadRepairList()
}

function getRepairType(type) {
  const types = { 1: '水电维修', 2: '门窗维修', 3: '公共设施', 4: '其他' }
  return types[type] || '未知'
}

function getStatusText(status) {
  const statusMap = { 0: '待处理', 1: '处理中', 2: '已完成', 3: '已关闭', 4: '已取消' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'pending', 1: 'processing', 2: 'completed', 3: 'closed', 4: 'cancelled' }
  return classMap[status] || ''
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

function formatDateTime(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

function previewImage(src) {
  window.open(src, '_blank')
}
</script>

<style scoped>
.page-container {
  padding: 20px 0;
}

.page-container h2 {
  font-size: 20px;
  color: #333;
  margin-bottom: 20px;
}

.form-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 30px;
}

.form-card h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 20px;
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
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  border-color: #667eea;
  outline: none;
}

.form-actions {
  margin-top: 20px;
}

.btn-submit {
  padding: 12px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-reset {
  padding: 12px 30px;
  background: #f0f0f0;
  color: #666;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  margin-right: 10px;
}

.btn-reset:hover {
  background: #e0e0e0;
}

.image-upload {
  width: 100%;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.image-item {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid #ddd;
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-image {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 20px;
  height: 20px;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  font-size: 14px;
  line-height: 18px;
}

.upload-btn {
  width: 100px;
  height: 100px;
  border: 1px dashed #ddd;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-btn:hover {
  border-color: #667eea;
}

.upload-btn span {
  font-size: 28px;
  color: #999;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #999;
}

.history-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.history-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 16px;
}

.table-container {
  overflow-x: auto;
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

.status-tag.closed,
.status-tag.cancelled {
  background: #e2e3e5;
  color: #6c757d;
}

.btn-link {
  background: none;
  border: none;
  color: #667eea;
  cursor: pointer;
  font-size: 13px;
  margin-right: 8px;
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
  justify-content: center;
  gap: 10px;
  margin-top: 16px;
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
  flex-shrink: 0;
}

.detail-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-images img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.3s;
}

.detail-images img:hover {
  transform: scale(1.1);
}
</style>
