<template>
  <div class="login-container">
    <!-- 左侧装饰 -->
    <div class="login-left">
      <div class="login-illustration">
        <div class="floating-card card-1">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
          </svg>
        </div>
        <div class="floating-card card-2">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
            <circle cx="9" cy="7" r="4"/>
          </svg>
        </div>
        <div class="floating-card card-3">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="18" height="18" rx="2"/>
            <circle cx="9" cy="12" r="2"/>
          </svg>
        </div>
      </div>
      <div class="login-info">
        <h1>智慧社区管理系统</h1>
        <p>让社区生活更智能、更便捷、更美好</p>
      </div>
    </div>

    <!-- 右侧登录表单 -->
    <div class="login-right">
      <div class="login-box">
        <div class="login-header">
          <h2 class="title">欢迎登录</h2>
          <p class="subtitle">请输入您的账号信息</p>
        </div>
        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group">
            <label for="userName">用户名</label>
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
              <input
                id="userName"
                v-model="form.userName"
                type="text"
                placeholder="请输入用户名"
                :class="{ 'error': errors.userName }"
              />
            </div>
            <span v-if="errors.userName" class="error-msg">{{ errors.userName }}</span>
          </div>
          <div class="form-group">
            <label for="password">密码</label>
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
              <input
                id="password"
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                :class="{ 'error': errors.password }"
              />
            </div>
            <span v-if="errors.password" class="error-msg">{{ errors.password }}</span>
          </div>
          <div class="form-group">
            <label>用户类型</label>
            <div class="type-selector">
              <label class="type-option" :class="{ active: form.userType === 'admin' }">
                <input type="radio" v-model="form.userType" value="admin" />
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2L2 7l10 5 10-5-10-5z"/>
                  <path d="M2 17l10 5 10-5"/>
                  <path d="M2 12l10 5 10-5"/>
                </svg>
                <span>管理员</span>
              </label>
              <label class="type-option" :class="{ active: form.userType === 'user' }">
                <input type="radio" v-model="form.userType" value="user" />
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                  <circle cx="12" cy="7" r="4"/>
                </svg>
                <span>普通用户</span>
              </label>
            </div>
            <span v-if="errors.userType" class="error-msg">{{ errors.userType }}</span>
          </div>
          <div v-if="errorMsg" class="api-error">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="8" x2="12" y2="12"/>
              <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
            <span>{{ errorMsg }}</span>
          </div>
          <button type="submit" class="btn-primary" :disabled="loading">
            <span v-if="!loading">登录</span>
            <span v-else class="loading-text">
              <svg class="spinner" viewBox="0 0 24 24">
                <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" fill="none" stroke-dasharray="31.4 31.4" stroke-linecap="round"/>
              </svg>
              登录中...
            </span>
          </button>
        </form>
        <div class="footer-link">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { authAPI } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

//前端发送的是 username 和 password，后端字段名必须完全一致
const form = reactive({
  userName: '',
  password: '',
  userType: 'admin'
})

const errors = reactive({
  userName: '',
  password: '',
  userType: ''
})

const errorMsg = ref('')
const loading = ref(false)

// 表单验证逻辑
function validate() {
  let isValid = true
  errors.userName = ''
  errors.password = ''
  errors.userType = ''

  if (!form.userName.trim()) {
    errors.userName = '请输入用户名'
    isValid = false
  } else if (form.userName.length < 3) {
    errors.userName = '用户名至少3个字符'
    isValid = false
  }

  if (!form.password) {
    errors.password = '请输入密码'
    isValid = false
  } else if (form.password.length < 6) {
    errors.password = '密码至少6个字符'
    isValid = false
  }

  if (!form.userType) {
    errors.userType = '请选择用户类型'
    isValid = false
  }

  return isValid
}

// 处理登录
async function handleLogin() {
  if (!validate()) return

  loading.value = true
  errorMsg.value = ''

  try {
    const res = await authAPI.login({
      userName: form.userName,
      password: form.password,
      userType: form.userType
    })

    // 假设后端返回格式: { code: 200, message: '成功', data: { token: 'xxx', user: {...} } }
    if (res.code === 200 && res.data) {
      userStore.loginSuccess(res.data.token, res.data.user || res.data)
      // 根据后端返回的用户类型跳转到不同页面
      const userType = res.data.user?.userType || res.data.userType
      if (userType === 'admin') {
        router.push('/admin')
      } else if (userType === '2') {
        router.push('/worker')
      } else {
        router.push('/user')
      }
    } else {
      errorMsg.value = res.message || '登录失败'
    }
  } catch (error) {
    errorMsg.value = error.response?.data?.message || '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  background: var(--bg-dark);
}

/* 左侧装饰区域 */
.login-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: var(--spacing-2xl);
  background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 50%, #0f172a 100%);
  position: relative;
  overflow: hidden;
}

.login-left::before {
  content: '';
  position: absolute;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(14, 165, 233, 0.15) 0%, transparent 70%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.login-illustration {
  position: relative;
  width: 300px;
  height: 300px;
  margin-bottom: var(--spacing-xl);
}

.floating-card {
  position: absolute;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: float 6s ease-in-out infinite;
}

.floating-card svg {
  width: 28px;
  height: 28px;
  color: #38bdf8;
}

.card-1 {
  width: 80px;
  height: 80px;
  top: 20%;
  left: 10%;
  animation-delay: 0s;
}

.card-2 {
  width: 100px;
  height: 100px;
  top: 50%;
  right: 10%;
  animation-delay: -2s;
}

.card-3 {
  width: 70px;
  height: 70px;
  bottom: 20%;
  left: 30%;
  animation-delay: -4s;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
}

.login-info {
  text-align: center;
  position: relative;
  z-index: 1;
}

.login-info h1 {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-inverse);
  margin-bottom: var(--spacing-md);
  background: linear-gradient(135deg, #38bdf8 0%, #34d399 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-info p {
  font-size: 16px;
  color: var(--text-muted);
}

/* 右侧登录表单区域 */
.login-right {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-2xl);
  background: var(--bg-card);
}

.login-box {
  width: 100%;
  max-width: 380px;
}

.login-header {
  text-align: center;
  margin-bottom: var(--spacing-xl);
}

.title {
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
}

.subtitle {
  font-size: 14px;
  color: var(--text-secondary);
}

/* 表单 */
.login-form {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-sm);
}

.form-group label {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.input-wrapper {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  width: 18px;
  height: 18px;
  color: var(--text-muted);
  pointer-events: none;
}

.form-group input {
  width: 100%;
  padding: 14px 16px 14px 44px;
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  font-size: 14px;
  transition: all 0.2s;
  outline: none;
  background: var(--bg-light);
}

.form-group input::placeholder {
  color: var(--text-muted);
}

.form-group input:focus {
  border-color: var(--primary);
  background: var(--bg-card);
  box-shadow: 0 0 0 3px rgba(14, 165, 233, 0.1);
}

.form-group input.error {
  border-color: var(--danger);
}

.error-msg {
  font-size: 12px;
  color: var(--danger);
}

/* 用户类型选择器 */
.type-selector {
  display: flex;
  gap: var(--spacing-md);
}

.type-option {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.2s;
  background: var(--bg-light);
}

.type-option input {
  display: none;
}

.type-option svg {
  width: 24px;
  height: 24px;
  color: var(--text-muted);
  transition: color 0.2s;
}

.type-option span {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
}

.type-option:hover {
  border-color: var(--primary-light);
}

.type-option.active {
  border-color: var(--primary);
  background: rgba(14, 165, 233, 0.05);
}

.type-option.active svg {
  color: var(--primary);
}

.type-option.active span {
  color: var(--primary);
}

/* API错误 */
.api-error {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  background: rgba(239, 68, 68, 0.08);
  border-radius: var(--radius-md);
  color: var(--danger);
  font-size: 13px;
}

.api-error svg {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

/* 登录按钮 */
.btn-primary {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 14px;
  background: var(--gradient-primary);
  color: white;
  border: none;
  border-radius: var(--radius-md);
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 14px rgba(14, 165, 233, 0.3);
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(14, 165, 233, 0.4);
}

.btn-primary:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

.loading-text {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.spinner {
  width: 18px;
  height: 18px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 底部链接 */
.footer-link {
  text-align: center;
  margin-top: var(--spacing-xl);
  font-size: 14px;
  color: var(--text-secondary);
}

.footer-link a {
  color: var(--primary);
  font-weight: 600;
  text-decoration: none;
}

.footer-link a:hover {
  text-decoration: underline;
}

/* 响应式 */
@media (max-width: 900px) {
  .login-left {
    display: none;
  }
  
  .login-right {
    width: 100%;
    padding: var(--spacing-lg);
  }
}

@media (max-width: 480px) {
  .type-selector {
    flex-direction: column;
  }
}
</style>
