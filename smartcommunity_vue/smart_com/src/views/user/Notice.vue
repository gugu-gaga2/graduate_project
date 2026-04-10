<template>
  <div class="page-container">
    <h2>通知公告</h2>

    <!-- 筛选 -->
    <div class="filter-bar">
      <select v-model="typeFilter" @change="loadNotices">
        <option value="">全部类型</option>
        <option value="1">通知</option>
        <option value="2">公告</option>
        <option value="3">紧急</option>
        <option value="4">活动</option>
      </select>
    </div>

    <!-- 公告列表 -->
    <div class="notice-list" v-if="!loading">
      <div v-for="item in noticeList" :key="item.id" class="notice-card" @click="viewDetail(item)">
        <div class="notice-header">
          <span class="notice-type" :class="getTypeClass(item.noticeType)">
            {{ getTypeText(item.noticeType) }}
          </span>
          <span class="notice-date">{{ formatDate(item.publishTime) }}</span>
        </div>
        <h4 class="notice-title">{{ item.title }}</h4>
        <p class="notice-summary">{{ getSummary(item.content) }}</p>
        <div class="notice-footer">
          <span class="publisher">发布人：{{ item.publisher || '管理员' }}</span>
          <span class="view-count">阅读：{{ item.viewCount || 0 }}</span>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading-text">加载中...</div>
    <div v-if="!loading && !noticeList.length" class="empty-text">暂无公告</div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > pageSize">
      <button :disabled="pageNum <= 1" @click="changePage(pageNum - 1)">上一页</button>
      <span>{{ pageNum }} / {{ pages }}</span>
      <button :disabled="pageNum >= pages" @click="changePage(pageNum + 1)">下一页</button>
    </div>

    <!-- 详情弹窗 -->
    <div v-if="showDetail" class="modal-overlay" @click="showDetail = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <div class="header-left">
            <span class="notice-type" :class="getTypeClass(currentItem?.noticeType)">
              {{ getTypeText(currentItem?.noticeType) }}
            </span>
          </div>
          <button class="close-btn" @click="showDetail = false">×</button>
        </div>
        <div class="modal-body">
          <h3 class="detail-title">{{ currentItem?.title }}</h3>
          <div class="detail-meta">
            <span>发布人：{{ currentItem?.publisher || '管理员' }}</span>
            <span>发布时间：{{ formatDate(currentItem?.publishTime) }}</span>
            <span>阅读量：{{ currentItem?.viewCount || 0 }}</span>
          </div>
          <div class="detail-content" v-html="currentItem?.content"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/api'

const loading = ref(false)
const noticeList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const pages = ref(0)
const typeFilter = ref('')

const showDetail = ref(false)
const currentItem = ref(null)

onMounted(() => {
  loadNotices()
})

async function loadNotices() {
  loading.value = true
  try {
    const res = await api.get('/notice/list', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        noticeType: typeFilter.value,
        status: 1 // 只查询已发布的
      }
    })
    if (res.code === 200) {
      noticeList.value = res.data?.list || []
      total.value = res.data?.total || 0
      pages.value = res.data?.pages || 0
    }
  } catch (error) {
    console.error('加载公告失败', error)
  } finally {
    loading.value = false
  }
}

async function viewDetail(item) {
  currentItem.value = item
  showDetail.value = true
  // 增加阅读量
  try {
    await api.put(`/notice/${item.id}/view`)
  } catch (error) {
    // 忽略错误
  }
}

function changePage(page) {
  pageNum.value = page
  loadNotices()
}

function getTypeText(type) {
  const types = { 1: '通知', 2: '公告', 3: '紧急', 4: '活动' }
  return types[type] || '公告'
}

function getTypeClass(type) {
  const classMap = { 1: 'info', 2: 'default', 3: 'danger', 4: 'success' }
  return classMap[type] || 'default'
}

function getSummary(content) {
  if (!content) return ''
  // 移除HTML标签
  const text = content.replace(/<[^>]+>/g, '')
  return text.length > 80 ? text.substring(0, 80) + '...' : text
}

function formatDate(dateStr) {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString('zh-CN')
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

.filter-bar {
  margin-bottom: 20px;
}

.filter-bar select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  background: #fff;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notice-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: transform 0.2s;
}

.notice-card:hover {
  transform: translateY(-2px);
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.notice-type {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.notice-type.default {
  background: #e8f5e9;
  color: #2e7d32;
}

.notice-type.info {
  background: #e3f2fd;
  color: #1565c0;
}

.notice-type.danger {
  background: #ffebee;
  color: #c62828;
}

.notice-type.success {
  background: #fff3e0;
  color: #e65100;
}

.notice-date {
  color: #999;
  font-size: 13px;
}

.notice-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.notice-summary {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

.loading-text,
.empty-text {
  text-align: center;
  color: #999;
  padding: 60px;
  background: #fff;
  border-radius: 12px;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 20px;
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

.pagination span {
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
  width: 650px;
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

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
}

.modal-body {
  padding: 24px;
}

.detail-title {
  font-size: 20px;
  color: #333;
  margin-bottom: 16px;
}

.detail-meta {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 13px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.detail-content {
  line-height: 1.8;
  color: #333;
  font-size: 15px;
}

.detail-content :deep(p) {
  margin-bottom: 12px;
}

.detail-content :deep(ul),
.detail-content :deep(ol) {
  padding-left: 20px;
  margin-bottom: 12px;
}
</style>
