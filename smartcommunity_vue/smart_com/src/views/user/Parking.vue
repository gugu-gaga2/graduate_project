<template>
  <div class="page-container">
    <h2>车位申请</h2>

    <!-- 车位列表 -->
    <div class="parking-section">
      <h3>可申请车位</h3>

      <div class="parking-grid" v-if="!loading">
        <div v-for="item in parkingList" :key="item.id" class="parking-card">
          <div class="card-header">
            <span class="space-code">{{ item.spaceNo }}</span>
            <span class="space-type" :class="item.spaceType === 2 ? 'luxury' : ''">
              {{ getTypeText(item.spaceType) }}
            </span>
          </div>
          <div class="card-body">
            <div class="info-row">
              <span class="label">区域：</span>
              <span>{{ item.areaName || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="label">面积：</span>
              <span>{{ item.areaSize || '-' }}㎡</span>
            </div>
            <div class="price-row">
              <div v-if="item.rentPrice" class="price-item rent">
                <span class="price-label">月租</span>
                <span class="price-value">¥{{ item.rentPrice }}</span>
              </div>
              <div v-if="item.price" class="price-item buy">
                <span class="price-label">售价</span>
                <span class="price-value">¥{{ item.price }}</span>
              </div>
            </div>
          </div>
          <div class="card-footer">
            <button v-if="item.rentPrice" class="btn-rent" @click="applyParking(item, 'rent')">
              租赁申请
            </button>
            <button v-if="item.price" class="btn-buy" @click="applyParking(item, 'buy')">
              购买申请
            </button>
          </div>
        </div>
      </div>

      <div v-if="loading" class="loading-text">加载中...</div>
      <div v-if="!loading && !parkingList.length" class="empty-text">暂无可申请车位</div>
    </div>

    <!-- 我的申请记录 -->
    <div class="history-section">
      <h3>我的申请记录</h3>
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>车位编号</th>
              <th>申请类型</th>
              <th>金额</th>
              <th>状态</th>
              <th>申请时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loadingHistory">
              <td colspan="5" class="loading-text">加载中...</td>
            </tr>
            <tr v-else-if="!myApplications.length">
              <td colspan="5" class="empty-text">暂无申请记录</td>
            </tr>
            <tr v-for="item in myApplications" :key="item.id">
              <td>{{ item.spaceNo }}</td>
              <td>
                <span class="type-tag" :class="item.dealType === 1 ? 'rent' : 'buy'">
                  {{ item.dealType === 1 ? '租赁' : '购买' }}
                </span>
              </td>
              <td>¥{{ item.dealPrice || item.amount || 0 }}</td>
              <td>
                <span class="status-tag" :class="getStatusClass(item.status)">
                  {{ getStatusText(item.status) }}
                </span>
              </td>
              <td>{{ formatDate(item.createTime) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 申请弹窗 -->
    <div v-if="showApply" class="modal-overlay" @click="showApply = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ applyForm.applyType === 'rent' ? '租赁申请' : '购买申请' }}</h3>
          <button class="close-btn" @click="showApply = false">×</button>
        </div>
        <div class="modal-body">
          <div class="space-info">
            <p><strong>车位编号：</strong>{{ selectedSpace?.spaceNo }}</p>
            <p><strong>车位类型：</strong>{{ getTypeText(selectedSpace?.spaceType) }}</p>
            <p><strong>所属区域：</strong>{{ selectedSpace?.areaName || '-' }}</p>
            <p v-if="applyForm.applyType === 'rent'">
              <strong>月租金：</strong>¥{{ selectedSpace?.rentPrice }}
            </p>
            <p v-else>
              <strong>售价：</strong>¥{{ selectedSpace?.price }}
            </p>
          </div>

          <div v-if="applyForm.applyType === 'rent'" class="form-group">
            <label>租赁期限 <span class="required">*</span></label>
            <select v-model="applyForm.months">
              <option :value="1">1个月</option>
              <option :value="3">3个月</option>
              <option :value="6">6个月</option>
              <option :value="12">12个月</option>
              <option :value="24">24个月</option>
            </select>
          </div>

          <div class="total-amount">
            <span>应付金额：</span>
            <span class="amount">¥{{ calculateAmount }}</span>
          </div>

          <div class="form-group">
            <label>联系电话 <span class="required">*</span></label>
            <input v-model="applyForm.phone" type="tel" placeholder="请输入联系电话" />
          </div>

          <div class="form-group">
            <label>备注</label>
            <textarea v-model="applyForm.remark" rows="3" placeholder="请输入备注"></textarea>
          </div>

          <div class="form-actions">
            <button class="btn-cancel" @click="showApply = false">取消</button>
            <button class="btn-submit" @click="submitApplication" :disabled="submitting">
              {{ submitting ? '提交中...' : '提交申请' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()

const loading = ref(false)
const loadingHistory = ref(false)
const parkingList = ref([])
const myApplications = ref([])

const showApply = ref(false)
const selectedSpace = ref(null)
const submitting = ref(false)

const applyForm = reactive({
  applyType: 'rent',
  spaceId: null,
  months: 3,
  phone: userStore.userInfo?.phone || '',
  remark: ''
})

const calculateAmount = computed(() => {
  if (!selectedSpace.value) return 0
  if (applyForm.applyType === 'rent') {
    return (selectedSpace.value.rentPrice || 0) * applyForm.months
  } else {
    return selectedSpace.value.price || 0
  }
})

onMounted(() => {
  loadParkingList()
  loadMyApplications()
})

async function loadParkingList() {
  loading.value = true
  try {
    const res = await api.get('/parking/space/available')
    if (res.code === 200) {
      parkingList.value = res.data || []
    }
  } catch (error) {
    console.error('加载车位列表失败', error)
  } finally {
    loading.value = false
  }
}

async function loadMyApplications() {
  loadingHistory.value = true
  try {
    const res = await api.get('/parking/rental/my-list')
    if (res.code === 200) {
      // 兼容 PageInfo 格式
      myApplications.value = res.data?.list || res.data || []
    }
  } catch (error) {
    console.error('加载申请记录失败', error)
  } finally {
    loadingHistory.value = false
  }
}

function applyParking(space, type) {
  selectedSpace.value = space
  applyForm.applyType = type
  applyForm.spaceId = space.id
  applyForm.phone = userStore.userInfo?.phone || ''
  applyForm.remark = ''
  showApply.value = true
}

async function submitApplication() {
  if (!applyForm.phone) {
    alert('请输入联系电话')
    return
  }
  submitting.value = true
  try {
    // 字段名与后端一致
    const data = {
      spaceId: applyForm.spaceId,
      dealType: applyForm.applyType === 'rent' ? 1 : 2,
      months: applyForm.applyType === 'rent' ? applyForm.months : null,
      amount: calculateAmount.value,
      customerPhone: applyForm.phone,
      remark: applyForm.remark
    }
    const res = await api.post('/parking/rental', data)
    if (res.code === 200) {
      alert('申请提交成功，请等待审核')
      showApply.value = false
      loadMyApplications()
      loadParkingList()
    } else {
      alert(res.message || '提交失败')
    }
  } catch (error) {
    alert('网络错误')
  } finally {
    submitting.value = false
  }
}

function getTypeText(type) {
  const types = { 1: '普通车位', 2: '子母车位', 3: '豪华车位' }
  return types[type] || '普通车位'
}

function getStatusText(status) {
  const statusMap = { 0: '待审核', 1: '已通过', 3: '已取消', 4: '已拒绝' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'pending', 1: 'approved', 3: 'cancelled', 4: 'rejected' }
  return classMap[status] || ''
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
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

.parking-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 30px;
}

.parking-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 20px;
}

.parking-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.parking-card {
  background: #f8f9fc;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.2s;
}

.parking-card:hover {
  transform: translateY(-4px);
}

.card-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 12px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.space-code {
  color: #fff;
  font-weight: 600;
  font-size: 16px;
}

.space-type {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.space-type.luxury {
  background: rgba(255, 193, 7, 0.9);
  color: #333;
}

.card-body {
  padding: 16px;
}

.info-row {
  display: flex;
  margin-bottom: 8px;
  font-size: 14px;
}

.info-row .label {
  color: #666;
  width: 50px;
}

.price-row {
  display: flex;
  gap: 20px;
  margin-top: 12px;
}

.price-item {
  display: flex;
  flex-direction: column;
}

.price-label {
  font-size: 12px;
  color: #999;
}

.price-value {
  font-size: 18px;
  font-weight: 600;
  color: #ff4757;
}

.card-footer {
  padding: 12px 16px;
  display: flex;
  gap: 10px;
}

.btn-rent,
.btn-buy {
  flex: 1;
  padding: 10px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}

.btn-rent {
  background: #667eea;
  color: #fff;
}

.btn-buy {
  background: #28a745;
  color: #fff;
}

.loading-text,
.empty-text {
  text-align: center;
  color: #999;
  padding: 40px;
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

.type-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.type-tag.rent {
  background: #cce5ff;
  color: #004085;
}

.type-tag.buy {
  background: #d4edda;
  color: #155724;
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

.status-tag.approved {
  background: #d4edda;
  color: #155724;
}

.status-tag.cancelled {
  background: #e2e3e5;
  color: #6c757d;
}

.status-tag.rejected {
  background: #f8d7da;
  color: #721c24;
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
  width: 450px;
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

.space-info {
  background: #f8f9fc;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}

.space-info p {
  margin: 8px 0;
  font-size: 14px;
}

.total-amount {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.total-amount .amount {
  font-size: 24px;
  font-weight: 600;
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

.btn-submit {
  padding: 10px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
