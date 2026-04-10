<template>
  <div class="page-container">
    <div class="page-header">
      <h2>问卷调查管理</h2>
      <div class="header-actions">
        <select v-model="statusFilter" class="status-select" @change="handleSearch">
          <option value="">全部状态</option>
          <option value="0">未开始</option>
          <option value="1">进行中</option>
          <option value="2">已结束</option>
        </select>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索问卷标题"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="add-btn" @click="addItem">+ 新增问卷</button>
      </div>
    </div>

    <div class="table-container">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>问卷标题</th>
            <th>问卷类型</th>
            <th>问题数量</th>
            <th>参与人数</th>
            <th>状态</th>
            <th>截止时间</th>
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
            <td>{{ item.title }}</td>
            <td>{{ getTypeText(item.surveyType) }}</td>
            <td>{{ item.questionCount || 0 }}</td>
            <td>{{ item.currentAnswers || 0 }}</td>
            <td>
              <span class="status-tag" :class="getStatusClass(item.status)">
                {{ getStatusText(item.status) }}
              </span>
            </td>
            <td>{{ formatDate(item.endTime) }}</td>
            <td class="action-cell">
              <button class="btn-link" @click="viewStats(item)">统计</button>
              <button class="btn-link" @click="editItem(item)">编辑</button>
              <button v-if="item.status === 0" class="btn-link success" @click="startSurvey(item)">开始</button>
              <button v-if="item.status === 1" class="btn-link warning" @click="endSurvey(item)">结束</button>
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
      <div class="modal-content large" @click.stop>
        <div class="modal-header">
          <h3>{{ editForm.id ? '编辑问卷' : '新增问卷' }}</h3>
          <button class="close-btn" @click="showEdit = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>问卷标题 <span class="required">*</span></label>
            <input v-model="editForm.title" type="text" placeholder="请输入问卷标题" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>问卷类型</label>
              <select v-model="editForm.surveyType">
                <option :value="1">满意度调查</option>
                <option :value="2">意见征集</option>
                <option :value="3">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label>截止时间</label>
              <input v-model="editForm.endTime" type="datetime-local" />
            </div>
          </div>
          <div class="form-group">
            <label>问卷描述</label>
            <textarea v-model="editForm.description" rows="3" placeholder="请输入问卷描述"></textarea>
          </div>
          
          <div class="questions-section">
            <div class="section-header">
              <h4>问卷题目</h4>
              <button class="add-question-btn" @click="addQuestion">+ 添加题目</button>
            </div>
            <div v-for="(q, index) in editForm.questions" :key="index" class="question-item">
              <div class="question-header">
                <span>题目 {{ index + 1 }}</span>
                <button class="remove-btn" @click="removeQuestion(index)">删除</button>
              </div>
              <input v-model="q.questionText" type="text" placeholder="请输入题目内容" />
              <select v-model="q.questionType">
                <option :value="1">单选题</option>
                <option :value="2">多选题</option>
                <option :value="3">简答题</option>
              </select>
              <div v-if="q.questionType !== 3" class="options-area">
                <div v-for="(opt, optIndex) in q.options" :key="optIndex" class="option-row">
                  <input v-model="q.options[optIndex]" type="text" :placeholder="`选项${optIndex + 1}`" />
                  <button v-if="q.options.length > 2" class="remove-opt-btn" @click="removeOption(q, optIndex)">×</button>
                </div>
                <button class="add-option-btn" @click="addOption(q)">+ 添加选项</button>
              </div>
            </div>
          </div>
          
          <div class="form-actions">
            <button class="btn-cancel" @click="showEdit = false">取消</button>
            <button class="btn-save" @click="saveItem">保存</button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 统计弹窗 -->
    <div v-if="showStats" class="modal-overlay" @click="showStats = false">
      <div class="modal-content large" @click.stop>
        <div class="modal-header">
          <h3>问卷统计 - {{ statsData.survey?.title }}</h3>
          <button class="close-btn" @click="showStats = false">×</button>
        </div>
        <div class="modal-body">
          <div class="stats-summary">
            <div class="summary-item">
              <span class="summary-label">问卷类型</span>
              <span class="summary-value">{{ (statsData.survey?.surveyType || 3) === 1 ? '满意度调查' : (statsData.survey?.surveyType || 3) === 2 ? '意见征集' : '其他' }}</span>
            </div>
            <div class="summary-item">
              <span class="summary-label">参与人数</span>
              <span class="summary-value">{{ statsData.totalParticipants || 0 }} 人</span>
            </div>
          </div>
          
          <!-- 满意度调查统计 -->
          <div v-if="(statsData.survey?.surveyType || 3) === 1" class="satisfaction-stats">
            <h4>满意程度分布</h4>
            <div class="satisfaction-bar">
              <div class="bar-item" v-for="level in [5, 4, 3, 2, 1]" :key="level">
                <span class="bar-label">{{ level === 5 ? '非常满意' : level === 4 ? '满意' : level === 3 ? '一般' : level === 2 ? '不满意' : '非常不满意' }}</span>
                <div class="bar-wrapper">
                  <div class="bar-fill" :style="{ width: getSatisfactionPercent(level) + '%' }"></div>
                </div>
                <span class="bar-count">{{ statsData.satisfactionCount?.[level] || 0 }} ({{ getSatisfactionPercent(level) }}%)</span>
              </div>
            </div>
            <div class="avg-score">
              <span>平均满意度：</span>
              <span class="score">{{ statsData.averageScore || 0 }}</span>
              <span>分</span>
            </div>
          </div>
          
          <!-- 意见征集统计 -->
          <div v-else-if="(statsData.survey?.surveyType || 3) === 2" class="opinion-stats">
            <h4>意见征集结果</h4>
            <div class="opinion-result">
              <div class="opinion-bar agree">
                <span class="opinion-label">同意</span>
                <div class="bar-wrapper">
                  <div class="bar-fill" :style="{ width: getOpinionPercent('agree') + '%' }"></div>
                </div>
                <span class="bar-count">{{ statsData.opinionCount?.agree || 0 }} ({{ getOpinionPercent('agree') }}%)</span>
              </div>
              <div class="opinion-bar disagree">
                <span class="opinion-label">不同意</span>
                <div class="bar-wrapper">
                  <div class="bar-fill" :style="{ width: getOpinionPercent('disagree') + '%' }"></div>
                </div>
                <span class="bar-count">{{ statsData.opinionCount?.disagree || 0 }} ({{ getOpinionPercent('disagree') }}%)</span>
              </div>
            </div>
            <div class="agree-rate">
              <span>同意率：</span>
              <span class="rate">{{ statsData.agreeRate || 0 }}</span>
              <span>%</span>
            </div>
          </div>
          
          <!-- 题目统计 -->
          <div v-if="statsData.questionStats && statsData.questionStats.length > 0" class="question-stats">
            <h4>题目统计</h4>
            <div v-for="(q, index) in statsData.questionStats" :key="index" class="question-stat-item">
              <div class="q-title">题目 {{ index + 1 }}：{{ q.questionText }}</div>
              <div v-if="q.optionCounts" class="option-stats">
                <div v-for="(count, opt) in q.optionCounts" :key="opt" class="option-stat">
                  <span class="opt-label">{{ opt }}</span>
                  <div class="opt-bar-wrapper">
                    <div class="opt-bar-fill" :style="{ width: Math.round(count / statsData.totalParticipants * 100) + '%' }"></div>
                  </div>
                  <span class="opt-count">{{ count }}票</span>
                </div>
              </div>
            </div>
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
const statusFilter = ref('')

const showEdit = ref(false)
const editForm = reactive({
  id: null,
  title: '',
  surveyType: 1,
  endTime: '',
  description: '',
  questions: []
})

const showStats = ref(false)
const statsData = ref({})

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await api.get('/survey/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value,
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

function addItem() {
  Object.assign(editForm, {
    id: null,
    title: '',
    surveyType: 1,
    endTime: '',
    description: '',
    questions: []
  })
  showEdit.value = true
}

async function editItem(item) {
  try {
    // 加载问卷详情（含题目）
    const res = await api.get(`/survey/${item.id}/questions`)
    const questions = res.code === 200 ? res.data : []
    
    Object.assign(editForm, {
      id: item.id,
      title: item.title,
      surveyType: item.surveyType || 1,
      endTime: item.endTime || '',
      description: item.description || '',
      questions: questions
    })
    showEdit.value = true
  } catch (error) {
    console.error('加载问卷详情失败', error)
    Object.assign(editForm, {
      id: item.id,
      title: item.title,
      surveyType: item.surveyType || 1,
      endTime: item.endTime || '',
      description: item.description || '',
      questions: []
    })
    showEdit.value = true
  }
}

function addQuestion() {
  editForm.questions.push({
    questionText: '',
    questionType: 1,
    options: ['选项1', '选项2']
  })
}

function removeQuestion(index) {
  editForm.questions.splice(index, 1)
}

function addOption(question) {
  question.options.push(`选项${question.options.length + 1}`)
}

function removeOption(question, index) {
  question.options.splice(index, 1)
}

async function saveItem() {
  if (!editForm.title) {
    alert('请输入问卷标题')
    return
  }
  try {
    const res = editForm.id
      ? await api.put(`/survey/${editForm.id}`, editForm)
      : await api.post('/survey', editForm)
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

async function startSurvey(item) {
  if (!confirm('确定开始该问卷？')) return
  try {
    const res = await api.put(`/survey/${item.id}/publish`)
    if (res.code === 200) {
      alert('问卷已开始')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function endSurvey(item) {
  if (!confirm('确定结束该问卷？')) return
  try {
    const res = await api.put(`/survey/${item.id}/end`)
    if (res.code === 200) {
      alert('问卷已结束')
      loadData()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (error) {
    alert('网络错误')
  }
}

async function deleteItem(item) {
  if (!confirm(`确定要删除问卷 ${item.title} 吗？`)) return
  try {
    const res = await api.delete(`/survey/${item.id}`)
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

function viewStats(item) {
  loadStatistics(item)
}

async function loadStatistics(item) {
  try {
    const res = await api.get(`/survey/${item.id}/statistics`)
    if (res.code === 200) {
      statsData.value = res.data
      showStats.value = true
    } else {
      alert(res.message || '获取统计失败')
    }
  } catch (error) {
    console.error('获取统计失败', error)
    alert('网络错误')
  }
}

function getSatisfactionPercent(level) {
  const count = statsData.value.satisfactionCount?.[level] || 0
  const total = statsData.value.totalParticipants || 0
  return total > 0 ? Math.round(count / total * 100) : 0
}

function getOpinionPercent(type) {
  const count = statsData.value.opinionCount?.[type] || 0
  const total = (statsData.value.opinionCount?.agree || 0) + (statsData.value.opinionCount?.disagree || 0)
  return total > 0 ? Math.round(count / total * 100) : 0
}

function getTypeText(type) {
  const types = { 1: '满意度调查', 2: '意见征集', 3: '其他' }
  return types[type] || '其他'
}

function getStatusText(status) {
  const statusMap = { 0: '未开始', 1: '进行中', 2: '已结束' }
  return statusMap[status] || '未知'
}

function getStatusClass(status) {
  const classMap = { 0: 'pending', 1: 'active', 2: 'ended' }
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

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.status-tag.pending {
  background: #e2e3e5;
  color: #6c757d;
}

.status-tag.active {
  background: #d4edda;
  color: #155724;
}

.status-tag.ended {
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
  width: 500px;
  max-width: 90%;
  max-height: 80vh;
  overflow: auto;
}

.modal-content.large {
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

.questions-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h4 {
  margin: 0;
  font-size: 15px;
  color: #333;
}

.add-question-btn {
  padding: 6px 12px;
  background: #667eea;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
}

.question-item {
  background: #f8f9fc;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.question-header span {
  font-weight: 500;
  color: #667eea;
}

.remove-btn {
  background: none;
  border: none;
  color: #ff4757;
  cursor: pointer;
  font-size: 12px;
}

.question-item > input {
  margin-bottom: 8px;
}

.question-item > select {
  margin-bottom: 8px;
}

.options-area {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.option-row {
  display: flex;
  gap: 8px;
}

.option-row input {
  flex: 1;
}

.remove-opt-btn {
  background: #f8d7da;
  border: none;
  color: #721c24;
  width: 30px;
  height: 30px;
  border-radius: 4px;
  cursor: pointer;
}

.add-option-btn {
  align-self: flex-start;
  padding: 4px 10px;
  background: none;
  border: 1px dashed #667eea;
  color: #667eea;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-top: 4px;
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

/* 统计弹窗样式 */
.stats-summary {
  display: flex;
  gap: 30px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.summary-label {
  color: #999;
  font-size: 13px;
}

.summary-value {
  font-size: 18px;
  font-weight: 500;
  color: #333;
}

.satisfaction-stats h4,
.opinion-stats h4,
.question-stats h4 {
  font-size: 15px;
  color: #333;
  margin-bottom: 16px;
}

.satisfaction-bar,
.opinion-result {
  margin-bottom: 16px;
}

.bar-item,
.opinion-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.bar-label,
.opinion-label {
  width: 80px;
  font-size: 13px;
  color: #666;
}

.bar-wrapper {
  flex: 1;
  height: 20px;
  background: #f0f0f0;
  border-radius: 10px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 10px;
  transition: width 0.3s;
}

.opinion-bar.agree .bar-fill {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
}

.opinion-bar.disagree .bar-fill {
  background: linear-gradient(135deg, #dc3545 0%, #ff6b6b 100%);
}

.bar-count {
  width: 80px;
  text-align: right;
  font-size: 13px;
  color: #666;
}

.avg-score,
.agree-rate {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #666;
  margin-top: 16px;
}

.avg-score .score,
.agree-rate .rate {
  font-size: 24px;
  font-weight: 600;
  color: #667eea;
}

.question-stats {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.question-stat-item {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8f9fc;
  border-radius: 8px;
}

.q-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 12px;
}

.option-stats {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-stat {
  display: flex;
  align-items: center;
  gap: 10px;
}

.opt-label {
  width: 100px;
  font-size: 13px;
  color: #666;
}

.opt-bar-wrapper {
  flex: 1;
  height: 16px;
  background: #e9ecef;
  border-radius: 8px;
  overflow: hidden;
}

.opt-bar-fill {
  height: 100%;
  background: #667eea;
  border-radius: 8px;
}

.opt-count {
  width: 60px;
  text-align: right;
  font-size: 12px;
  color: #999;
}
</style>
