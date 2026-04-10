<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="title">智慧社区管理系统</h2>
      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label for="userName">用户名</label>
          <input
            id="userName"
            v-model="form.userName"
            type="text"
            placeholder="请输入用户名"
            :class="{ 'error': errors.userName }"
          />
          <span v-if="errors.userName" class="error-msg">{{ errors.userName }}</span>
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input
            id="password"
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :class="{ 'error': errors.password }"
          />
          <span v-if="errors.password" class="error-msg">{{ errors.password }}</span>
        </div>
        <div class="form-group">
          <label>用户类型</label>
          <div class="radio-group">
            <label class="radio-item">
              <input type="radio" v-model="form.userType" value="admin" />
              <span>管理员</span>
            </label>
            <label class="radio-item">
              <input type="radio" v-model="form.userType" value="user" />
              <span>普通用户</span>
            </label>
          </div>
          <span v-if="errors.userType" class="error-msg">{{ errors.userType }}</span>
        </div>
        <div v-if="errorMsg" class="api-error">{{ errorMsg }}</div>
        <button type="submit" class="btn-primary" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
      <div class="footer-link">
        还没有账号？<router-link to="/register">立即注册</router-link>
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
      // 根据用户类型跳转到不同页面
      const userType = form.userType
      if (userType === 'admin') {
        router.push('/admin')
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
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  background: #fff;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 400px;
}

.title {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
  font-size: 24px;
  font-weight: 600;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-group label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.form-group input {
  padding: 12px 16px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s;
  outline: none;
}

.form-group input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-group input.error {
  border-color: #ff4757;
}

.error-msg {
  color: #ff4757;
  font-size: 12px;
}

.api-error {
  color: #ff4757;
  font-size: 14px;
  text-align: center;
  padding: 10px;
  background: #fff5f5;
  border-radius: 6px;
}

.btn-primary {
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.footer-link {
  text-align: center;
  margin-top: 20px;
  color: #666;
  font-size: 14px;
}

.footer-link a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
}

.footer-link a:hover {
  text-decoration: underline;
}

.radio-group {
  display: flex;
  gap: 20px;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
}

.radio-item input[type="radio"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}
</style>
