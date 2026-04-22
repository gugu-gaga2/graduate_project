<template>
  <div class="page-container">
    <h2>房产服务</h2>

    <!-- 房屋列表 -->
    <div class="house-section">
      <h3>可租买房屋</h3>

      <!-- 筛选表单 -->
      <div class="filter-form">
        <select v-model="filters.houseType" @change="loadHouseList">
          <option value="">户型</option>
          <option value="2室1厅">2室1厅</option>
          <option value="3室1厅">3室1厅</option>
          <option value="3室2厅">3室2厅</option>
          <option value="4室2厅">4室2厅</option>
        </select>
        <select v-model="filters.orientation" @change="loadHouseList">
          <option value="">朝向</option>
          <option value="东">东</option>
          <option value="南">南</option>
          <option value="西">西</option>
          <option value="北">北</option>
          <option value="东南">东南</option>
          <option value="西南">西南</option>
          <option value="东北">东北</option>
          <option value="西北">西北</option>
        </select>
        <select v-model="filters.decoration" @change="loadHouseList">
          <option value="">装修</option>
          <option value="1">毛坯</option>
          <option value="2">简装</option>
          <option value="3">精装</option>
        </select>
        <input v-model.number="filters.minArea" type="number" placeholder="最小面积(㎡)" @change="loadHouseList" />
        <span>-</span>
        <input v-model.number="filters.maxArea" type="number" placeholder="最大面积(㎡)" @change="loadHouseList" />
        <button class="reset-btn" @click="resetFilters">重置</button>
      </div>

      <!-- 紧凑表格形式 -->
      <div class="house-table-container" v-if="!loading && houseList.length">
        <table class="house-table">
          <thead>
            <tr>
              <th>编号</th>
              <th>户型</th>
              <th>面积</th>
              <th>楼层</th>
              <th>朝向</th>
              <th>装修</th>
              <th>月租</th>
              <th>售价</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in houseList" :key="item.id">
              <td class="house-no-cell">{{ item.houseNo }}</td>
              <td>{{ item.houseType || '-' }}</td>
              <td>{{ item.areaSize ? item.areaSize + '㎡' : '-' }}</td>
              <td>{{ item.floor }}层</td>
              <td>{{ item.orientation || '-' }}</td>
              <td>{{ getDecorationText(item.decoration) }}</td>
              <td class="price-cell">
                <span class="rent-price">{{ item.rentPrice ? '¥' + item.rentPrice : '面议' }}</span>
              </td>
              <td class="price-cell">
                <span class="sale-price">{{ item.salePrice ? '¥' + item.salePrice : '面议' }}</span>
              </td>
              <td class="action-cell">
                <button class="btn-mini rent" @click="applyHouse(item, 'rent')">租</button>
                <button class="btn-mini buy" @click="applyHouse(item, 'buy')">买</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-if="loading" class="loading-text">加载中...</div>
      <div v-if="!loading && !houseList.length" class="empty-text">暂无可租买房屋</div>
    </div>

    <!-- 我的申请记录 -->
    <div class="history-section">
      <h3>我的申请记录</h3>
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>房屋编号</th>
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
              <td>{{ item.houseNo }}</td>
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
          <div class="house-info">
            <p><strong>房屋编号：</strong>{{ selectedHouse?.houseNo }}</p>
            <p><strong>户型：</strong>{{ selectedHouse?.houseType || '-' }}</p>
            <p><strong>面积：</strong>{{ selectedHouse?.areaSize || '-' }}㎡</p>
            <p><strong>楼层：</strong>{{ selectedHouse?.floor }}层</p>
            <p><strong>朝向：</strong>{{ selectedHouse?.orientation || '-' }}</p>
            <p>
              <strong>月租金：</strong>¥{{ selectedHouse?.rentPrice || '面议' }}
            </p>
            <p>
              <strong>售价：</strong>¥{{ selectedHouse?.salePrice || '面议' }}
            </p>
          </div>

          <div v-if="applyForm.applyType === 'rent'" class="form-group">
            <label>租赁期限 <span class="required">*</span></label>
            <select v-model="applyForm.months">
              <option :value="3">3个月</option>
              <option :value="6">6个月</option>
              <option :value="12">12个月</option>
              <option :value="24">24个月</option>
              <option :value="36">36个月</option>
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
const houseList = ref([])
const myApplications = ref([])

const filters = ref({
  houseType: '',
  orientation: '',
  decoration: '',
  minArea: null,
  maxArea: null
})

const showApply = ref(false)
const selectedHouse = ref(null)
const submitting = ref(false)

const applyForm = reactive({
  applyType: 'rent',
  houseId: null,
  months: 12,
  phone: '',
  remark: ''
})

const calculateAmount = computed(() => {
  if (!selectedHouse.value) return 0
  if (applyForm.applyType === 'rent') {
    // 租赁：月租金 * 月数
    return (selectedHouse.value.rentPrice || 0) * applyForm.months
  } else {
    // 购买：售价
    return selectedHouse.value.salePrice || 0
  }
})

onMounted(() => {
  loadHouseList()
  loadMyApplications()
})

async function loadHouseList() {
  loading.value = true
  try {
    const params = {}
    if (filters.value.houseType) params.houseType = filters.value.houseType
    if (filters.value.orientation) params.orientation = filters.value.orientation
    if (filters.value.decoration) params.decoration = filters.value.decoration
    if (filters.value.minArea) params.minArea = filters.value.minArea
    if (filters.value.maxArea) params.maxArea = filters.value.maxArea

    const res = await api.get('/house/available', { params })
    if (res.code === 200) {
      houseList.value = res.data?.list || res.data || []
    }
  } catch (error) {
    console.error('加载房屋列表失败', error)
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  filters.value = {
    houseType: '',
    orientation: '',
    decoration: '',
    minArea: null,
    maxArea: null
  }
  loadHouseList()
}

async function loadMyApplications() {
  loadingHistory.value = true
  try {
    const res = await api.get('/house/rental/my-list')
    if (res.code === 200) {
      myApplications.value = res.data?.list || res.data || []
    }
  } catch (error) {
    console.error('加载申请记录失败', error)
  } finally {
    loadingHistory.value = false
  }
}

function applyHouse(house, type) {
  selectedHouse.value = house
  applyForm.applyType = type
  applyForm.houseId = house.id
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
    const isRent = applyForm.applyType === 'rent'
    const data = {
      houseId: applyForm.houseId,
      dealType: isRent ? 1 : 2,
      months: isRent ? applyForm.months : null,
      amount: calculateAmount.value,
      customerPhone: applyForm.phone,
      remark: applyForm.remark
    }
    const res = await api.post('/house/rental', data)
    if (res.code === 200) {
      alert('申请提交成功，请等待审核')
      showApply.value = false
      loadMyApplications()
      loadHouseList()
    } else {
      alert(res.message || '提交失败')
    }
  } catch (error) {
    alert('网络错误')
  } finally {
    submitting.value = false
  }
}

function getPropertyTypeText(type) {
  const types = { 1: '住宅', 2: '商铺', 3: '办公' }
  return types[type] || '住宅'
}

function getPropertyTypeClass(type) {
  return type === 2 ? 'shop' : type === 3 ? 'office' : ''
}

function getDecorationText(type) {
  const types = { 1: '毛坯', 2: '简装', 3: '精装', 4: '豪装' }
  return types[type] || '未知'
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

.house-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 30px;
}

.house-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 16px;
}

/* 筛选表单样式 */
.filter-form {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px;
  background: #f8f9fc;
  border-radius: 8px;
}

.filter-form select,
.filter-form input {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 13px;
  outline: none;
}

.filter-form input[type="number"] {
  width: 100px;
}

.filter-form span {
  color: #666;
}

.reset-btn {
  padding: 8px 16px;
  background: #6c757d;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
}

.reset-btn:hover {
  background: #5a6268;
}

/* 紧凑表格样式 */
.house-table-container {
  overflow-x: auto;
}

.house-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.house-table th,
.house-table td {
  padding: 10px 12px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
  white-space: nowrap;
}

.house-table th {
  font-weight: 500;
  color: #666;
  background: #fafafa;
}

.house-table tr:hover {
  background: #f8f9fc;
}

.house-no-cell {
  font-weight: 600;
  color: #28a745;
}

.price-cell {
  color: #ff4757;
  font-weight: 500;
}

.rent-price {
  color: #667eea;
}

.sale-price {
  color: #ff4757;
}

.action-cell {
  display: flex;
  gap: 6px;
}

.btn-mini {
  padding: 4px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.btn-mini.rent {
  background: #667eea;
  color: #fff;
}

.btn-mini.buy {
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

.house-info {
  background: #f8f9fc;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}

.house-info p {
  margin: 8px 0;
  font-size: 14px;
}

.total-amount {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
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
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  color: #fff;
  border: none;
  border-radius:6px;
  cursor: pointer;
}

.btn-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>