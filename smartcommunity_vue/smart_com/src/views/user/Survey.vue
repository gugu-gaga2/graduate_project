<template>
  <div class="page-container">
    <h2>问卷调查</h2>

    <!-- 可参与的问卷 -->
    <div class="survey-section">
      <h3>可参与的问卷</h3>
      <div class="survey-list" v-if="!loading">
        <div v-for="item in availableSurveys" :key="item.id" class="survey-card">
          <div class="survey-header">
            <span class="survey-type" :class="getTypeClass(item.surveyType)">
              {{ getTypeText(item.surveyType) }}
            </span>
            <span class="survey-status active">进行中</span>
          </div>
          <h4 class="survey-title">{{ item.title }}</h4>
          <p class="survey-desc">{{ item.description || '暂无描述' }}</p>
          <div class="survey-meta">
            <span>截止时间：{{ formatDate(item.endTime) }}</span>
            <span>已参与：{{ item.currentAnswers || 0 }}人</span>
          </div>
          <button class="btn-participate" @click="participate(item)">参与问卷</button>
        </div>
      </div>
      <div v-if="loading" class="loading-text">加载中...</div>
      <div v-if="!loading && !availableSurveys.length" class="empty-text">暂无可参与的问卷</div>
    </div>

    <!-- 已参与的问卷 -->
    <div class="history-section">
      <h3>我的参与记录</h3>
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>问卷标题</th>
              <th>问卷类型</th>
              <th>参与时间</th>
              <th>状态</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loadingHistory">
              <td colspan="4" class="loading-text">加载中...</td>
            </tr>
            <tr v-else-if="!mySurveys.length">
              <td colspan="4" class="empty-text">暂无参与记录</td>
            </tr>
            <tr v-for="item in mySurveys" :key="item.id">
              <td>{{ item.title }}</td>
              <td>
                <span class="type-tag" :class="getTypeClass(item.surveyType)">
                  {{ getTypeText(item.surveyType) }}
                </span>
              </td>
              <td>{{ formatDate(item.submitTime) }}</td>
              <td>
                <span class="status-tag completed">已完成</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 问卷填写弹窗 -->
    <div v-if="showSurvey" class="modal-overlay">
      <div class="modal-content large" @click.stop>
        <div class="modal-header">
          <h3>{{ currentSurvey?.title }}</h3>
          <button class="close-btn" @click="showSurvey = false">×</button>
        </div>
        <div class="modal-body">
          <p class="survey-intro">{{ currentSurvey?.description }}</p>
          
          <!-- 满意度调查类型：显示满意程度选择 -->
          <div v-if="(currentSurvey?.surveyType || 3) === 1" class="satisfaction-section">
            <div class="feedback-title">请选择您的满意程度：</div>
            <div class="satisfaction-options">
              <label class="satisfaction-option" :class="{ selected: satisfactionLevel === 5 }">
                <input type="radio" v-model="satisfactionLevel" :value="5" />
                <span class="option-emoji">😊</span>
                <span class="option-text">非常满意</span>
              </label>
              <label class="satisfaction-option" :class="{ selected: satisfactionLevel === 4 }">
                <input type="radio" v-model="satisfactionLevel" :value="4" />
                <span class="option-emoji">🙂</span>
                <span class="option-text">满意</span>
              </label>
              <label class="satisfaction-option" :class="{ selected: satisfactionLevel === 3 }">
                <input type="radio" v-model="satisfactionLevel" :value="3" />
                <span class="option-emoji">😐</span>
                <span class="option-text">一般</span>
              </label>
              <label class="satisfaction-option" :class="{ selected: satisfactionLevel === 2 }">
                <input type="radio" v-model="satisfactionLevel" :value="2" />
                <span class="option-emoji">😕</span>
                <span class="option-text">不满意</span>
              </label>
              <label class="satisfaction-option" :class="{ selected: satisfactionLevel === 1 }">
                <input type="radio" v-model="satisfactionLevel" :value="1" />
                <span class="option-emoji">😞</span>
                <span class="option-text">非常不满意</span>
              </label>
            </div>
            <div class="feedback-suggestion">
              <label>意见建议（可选）：</label>
              <textarea v-model="satisfactionComment" rows="3" placeholder="请输入您的意见或建议"></textarea>
            </div>
            
            <!-- 显示问卷题目 -->
            <div v-if="surveyQuestions.length > 0" class="questions-area">
              <div class="feedback-title">请回答以下问题：</div>
              <div v-for="(q, index) in surveyQuestions" :key="index" class="question-item">
                <div class="question-title">
                  <span class="q-num">{{ index + 1 }}.</span>
                  <span>{{ q.questionText }}</span>
                  <span class="q-type">({{ q.questionType === 1 ? '单选' : q.questionType === 2 ? '多选' : '简答' }})</span>
                </div>
                
                <!-- 单选 -->
                <div v-if="q.questionType === 1" class="options-list">
                  <label v-for="(opt, optIndex) in q.options" :key="optIndex" class="option-item">
                    <input type="radio" :name="`q_${index}`" :value="optIndex" v-model="answers[index]" />
                    <span>{{ opt }}</span>
                  </label>
                </div>
                
                <!-- 多选 -->
                <div v-else-if="q.questionType === 2" class="options-list">
                  <label v-for="(opt, optIndex) in q.options" :key="optIndex" class="option-item">
                    <input type="checkbox" :value="optIndex" v-model="answers[index]" />
                    <span>{{ opt }}</span>
                  </label>
                </div>
                
                <!-- 简答 -->
                <div v-else class="text-area">
                  <textarea v-model="answers[index]" rows="3" placeholder="请输入您的回答"></textarea>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 意见征集类型：显示是否同意选择 -->
          <div v-else-if="(currentSurvey?.surveyType || 3) === 2" class="opinion-section">
            <div class="feedback-title">您是否同意？</div>
            <div class="agree-options">
              <label class="agree-option" :class="{ selected: isAgree === true }">
                <input type="radio" v-model="isAgree" :value="true" />
                <span class="agree-icon">✓</span>
                <span class="agree-text">同意</span>
              </label>
              <label class="agree-option disagree" :class="{ selected: isAgree === false }">
                <input type="radio" v-model="isAgree" :value="false" />
                <span class="agree-icon">✗</span>
                <span class="agree-text">不同意</span>
              </label>
            </div>
            <div class="feedback-suggestion">
              <label>补充意见（可选）：</label>
              <textarea v-model="opinionComment" rows="3" placeholder="请输入您的补充意见"></textarea>
            </div>
            
            <!-- 显示问卷题目 -->
            <div v-if="surveyQuestions.length > 0" class="questions-area">
              <div class="feedback-title">请回答以下问题：</div>
              <div v-for="(q, index) in surveyQuestions" :key="index" class="question-item">
                <div class="question-title">
                  <span class="q-num">{{ index + 1 }}.</span>
                  <span>{{ q.questionText }}</span>
                  <span class="q-type">({{ q.questionType === 1 ? '单选' : q.questionType === 2 ? '多选' : '简答' }})</span>
                </div>
                
                <!-- 单选 -->
                <div v-if="q.questionType === 1" class="options-list">
                  <label v-for="(opt, optIndex) in q.options" :key="optIndex" class="option-item">
                    <input type="radio" :name="`q_${index}`" :value="optIndex" v-model="answers[index]" />
                    <span>{{ opt }}</span>
                  </label>
                </div>
                
                <!-- 多选 -->
                <div v-else-if="q.questionType === 2" class="options-list">
                  <label v-for="(opt, optIndex) in q.options" :key="optIndex" class="option-item">
                    <input type="checkbox" :value="optIndex" v-model="answers[index]" />
                    <span>{{ opt }}</span>
                  </label>
                </div>
                
                <!-- 简答 -->
                <div v-else class="text-area">
                  <textarea v-model="answers[index]" rows="3" placeholder="请输入您的回答"></textarea>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 其他类型：显示原有题目 -->
          <div v-else class="questions-area">
            <div v-for="(q, index) in surveyQuestions" :key="index" class="question-item">
              <div class="question-title">
                <span class="q-num">{{ index + 1 }}.</span>
                <span>{{ q.questionText }}</span>
                <span class="q-type">({{ q.questionType === 1 ? '单选' : q.questionType === 2 ? '多选' : '简答' }})</span>
              </div>
              
              <!-- 单选 -->
              <div v-if="q.questionType === 1" class="options-list">
                <label v-for="(opt, optIndex) in q.options" :key="optIndex" class="option-item">
                  <input type="radio" :name="`q_${index}`" :value="optIndex" v-model="answers[index]" />
                  <span>{{ opt }}</span>
                </label>
              </div>
              
              <!-- 多选 -->
              <div v-else-if="q.questionType === 2" class="options-list">
                <label v-for="(opt, optIndex) in q.options" :key="optIndex" class="option-item">
                  <input type="checkbox" :value="optIndex" v-model="answers[index]" />
                  <span>{{ opt }}</span>
                </label>
              </div>
              
              <!-- 简答 -->
              <div v-else class="text-area">
                <textarea v-model="answers[index]" rows="3" placeholder="请输入您的回答"></textarea>
              </div>
            </div>
          </div>
          
          <div class="form-actions">
            <button class="btn-cancel" @click="showSurvey = false">取消</button>
            <button class="btn-submit" @click="submitSurvey" :disabled="submitting">
              {{ submitting ? '提交中...' : '提交问卷' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'

const loading = ref(false)
const loadingHistory = ref(false)
const availableSurveys = ref([])
const mySurveys = ref([])

const showSurvey = ref(false)
const currentSurvey = ref(null)
const surveyQuestions = ref([])
const answers = ref([])
const submitting = ref(false)

// 满意度调查相关
const satisfactionLevel = ref(null)
const satisfactionComment = ref('')

// 意见征集相关
const isAgree = ref(null)
const opinionComment = ref('')

onMounted(() => {
  loadAvailableSurveys()
  loadMySurveys()
})

async function loadAvailableSurveys() {
  loading.value = true
  try {
    const res = await api.get('/survey/available')
    if (res.code === 200) {
      availableSurveys.value = res.data || []
    }
  } catch (error) {
    console.error('加载问卷列表失败', error)
  } finally {
    loading.value = false
  }
}

async function loadMySurveys() {
  loadingHistory.value = true
  try {
    const res = await api.get('/survey/my-submissions')
    if (res.code === 200) {
      mySurveys.value = res.data || []
    }
  } catch (error) {
    console.error('加载参与记录失败', error)
  } finally {
    loadingHistory.value = false
  }
}

async function participate(survey) {
  currentSurvey.value = survey
  // 重置所有反馈状态
  satisfactionLevel.value = null
  satisfactionComment.value = ''
  isAgree.value = null
  opinionComment.value = ''
  surveyQuestions.value = []
  answers.value = []
  
  // 所有类型问卷都需要加载题目
  try {
    const res = await api.get(`/survey/${survey.id}/questions`)
    if (res.code === 200) {
      surveyQuestions.value = res.data || []
      // 初始化答案
      answers.value = surveyQuestions.value.map(q => {
        if (q.questionType === 2) return [] // 多选初始化为空数组
        return q.questionType === 3 ? '' : null // 简答为空字符串，单选为null
      })
    }
  } catch (error) {
    console.error('加载问卷失败', error)
  }
  showSurvey.value = true
}

async function submitSurvey() {
  let submitData = {}
  
  // 根据问卷类型构建提交数据
  const surveyType = currentSurvey.value.surveyType || 3  // 默认为其他类型
  
  if (surveyType === 1) {
    // 满意度调查
    if (!satisfactionLevel.value) {
      alert('请选择满意程度')
      return
    }
    submitData = {
      surveyType: 1,
      satisfactionLevel: satisfactionLevel.value,
      comment: satisfactionComment.value,
      answers: answers.value
    }
  } else if (surveyType === 2) {
    // 意见征集
    if (isAgree.value === null) {
      alert('请选择是否同意')
      return
    }
    submitData = {
      surveyType: 2,
      isAgree: isAgree.value,
      comment: opinionComment.value,
      answers: answers.value
    }
  } else {
    // 其他类型问卷
    const hasEmpty = answers.value.some((a, i) => {
      if (surveyQuestions.value[i]?.questionType === 2) {
        return !a || a.length === 0
      }
      return a === null || a === ''
    })
    
    if (hasEmpty && surveyQuestions.value.length > 0) {
      alert('请完成所有题目')
      return
    }
    submitData = {
      surveyType: 3,
      answers: answers.value
    }
  }
  
  submitting.value = true
  try {
    const res = await api.post(`/survey/${currentSurvey.value.id}/submit`, submitData)
    if (res.code === 200) {
      alert('问卷提交成功，感谢您的参与！')
      showSurvey.value = false
      loadAvailableSurveys()
      loadMySurveys()
    } else {
      alert(res.message || '提交失败')
    }
  } catch (error) {
    console.error('提交失败', error)
    alert('网络错误，请稍后重试')
  } finally {
    submitting.value = false
  }
}

function getTypeText(type) {
  const types = { 1: '满意度调查', 2: '意见征集', 3: '其他' }
  return types[type] || '问卷调查'
}

function getTypeClass(type) {
  const classMap = { 1: 'satisfaction', 2: 'opinion', 3: 'other' }
  return classMap[type] || 'other'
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

.survey-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 30px;
}

.survey-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 20px;
}

.survey-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.survey-card {
  background: #f8f9fc;
  border-radius: 12px;
  padding: 20px;
  transition: transform 0.2s;
}

.survey-card:hover {
  transform: translateY(-4px);
}

.survey-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.survey-type {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.survey-type.satisfaction {
  background: #cce5ff;
  color: #004085;
}

.survey-type.opinion {
  background: #d4edda;
  color: #155724;
}

.survey-type.other {
  background: #e2e3e5;
  color: #6c757d;
}

.survey-status {
  font-size: 12px;
  color: #28a745;
}

.survey-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.survey-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
  line-height: 1.5;
}

.survey-meta {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #999;
  margin-bottom: 16px;
}

.btn-participate {
  width: 100%;
  padding: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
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

.type-tag.satisfaction {
  background: #cce5ff;
  color: #004085;
}

.type-tag.opinion {
  background: #d4edda;
  color: #155724;
}

.type-tag.other {
  background: #e2e3e5;
  color: #6c757d;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.status-tag.completed {
  background: #d4edda;
  color: #155724;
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
  width: 650px;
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

.survey-intro {
  color: #666;
  font-size: 14px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.questions-area {
  margin-bottom: 20px;
}

.question-item {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8f9fc;
  border-radius: 8px;
}

.question-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 12px;
}

.q-num {
  font-weight: 600;
  margin-right: 4px;
}

.q-type {
  color: #999;
  font-size: 12px;
  margin-left: 4px;
}

.options-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.option-item input {
  cursor: pointer;
}

.text-area textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 6px;
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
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

/* 满意度调查样式 */
.satisfaction-section {
  margin-bottom: 20px;
}

.feedback-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 16px;
}

.satisfaction-options {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.satisfaction-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 20px;
  background: #f8f9fc;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
  min-width: 80px;
}

.satisfaction-option:hover {
  background: #e8f4f8;
}

.satisfaction-option.selected {
  background: #e8f4f8;
  border-color: #667eea;
}

.satisfaction-option input {
  display: none;
}

.option-emoji {
  font-size: 28px;
  margin-bottom: 8px;
}

.option-text {
  font-size: 13px;
  color: #666;
}

.satisfaction-option.selected .option-text {
  color: #667eea;
  font-weight: 500;
}

/* 意见征集样式 */
.opinion-section {
  margin-bottom: 20px;
}

.agree-options {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.agree-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 32px;
  background: #f8f9fc;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
}

.agree-option:hover {
  background: #e8f4f8;
}

.agree-option.selected {
  background: #d4edda;
  border-color: #28a745;
}

.agree-option.disagree.selected {
  background: #f8d7da;
  border-color: #dc3545;
}

.agree-option input {
  display: none;
}

.agree-icon {
  font-size: 24px;
  font-weight: bold;
  color: #28a745;
}

.agree-option.disagree .agree-icon {
  color: #dc3545;
}

.agree-text {
  font-size: 16px;
  font-weight: 500;
}

/* 反馈建议输入框 */
.feedback-suggestion {
  margin-top: 16px;
}

.feedback-suggestion label {
  display: block;
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
}

.feedback-suggestion textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  resize: vertical;
  font-size: 14px;
}
</style>
