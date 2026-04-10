<template>
  <div class="profile-page">
    <h2>个人信息</h2>

    <div class="profile-card">
      <div class="avatar-section">
        <div class="avatar">
          {{ userStore.userInfo?.realName?.charAt(0) || 'A' }}
        </div>
        <div class="info">
          <div class="name">{{ userStore.userInfo?.realName || userStore.userInfo?.userName }}</div>
          <div class="type">
            <span class="role-tag">{{ roleText }}</span>
          </div>
        </div>
      </div>

      <!-- 查看模式 -->
      <div v-if="!isEditing" class="detail-section">
        <div class="detail-row">
          <span class="label">账号</span>
          <span class="value">{{ userStore.userInfo?.userName || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">真实姓名</span>
          <span class="value">{{ profileData.realName || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">手机号</span>
          <span class="value">{{ profileData.phone || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">邮箱</span>
          <span class="value">{{ profileData.email || '-' }}</span>
        </div>
        <div class="detail-row">
          <span class="label">角色</span>
          <span class="value">{{ roleText }}</span>
        </div>
      </div>

      <!-- 编辑模式 -->
      <div v-else class="edit-form">
        <div class="form-row">
          <label>真实姓名</label>
          <input v-model="editForm.realName" type="text" placeholder="请输入真实姓名" />
        </div>
        <div class="form-row">
          <label>手机号</label>
          <input v-model="editForm.phone" type="tel" placeholder="请输入手机号" />
        </div>
        <div class="form-row">
          <label>邮箱</label>
          <input v-model="editForm.email" type="email" placeholder="请输入邮箱" />
        </div>
      </div>

      <div class="action-buttons">
        <button v-if="!isEditing" class="edit-btn" @click="startEdit">编辑信息</button>
        <template v-else>
          <button class="save-btn" @click="saveProfile">保存</button>
          <button class="cancel-btn" @click="cancelEdit">取消</button>
        </template>
      </div>
    </div>

    <!-- 修改密码 -->
    <div class="password-card">
      <h3>修改密码</h3>
      <div class="password-form">
        <div class="form-row">
          <label>原密码</label>
          <input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" />
        </div>
        <div class="form-row">
          <label>新密码</label>
          <input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
        </div>
        <div class="form-row">
          <label>确认密码</label>
          <input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" />
        </div>
        <button class="change-pwd-btn" @click="changePassword">修改密码</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'

const userStore = useUserStore()

const isEditing = ref(false)
const profileData = ref({
  realName: '',
  phone: '',
  email: '',
  role: ''
})

const editForm = ref({
  realName: '',
  phone: '',
  email: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const roleText = computed(() => {
  return profileData.value.role === 'super_admin' ? '超级管理员' : '管理员'
})

onMounted(() => {
  loadProfile()
})

async function loadProfile() {
  try {
    const userId = userStore.userInfo?.id
    if (!userId) return
    
    const res = await api.get(`/profile/admin/${userId}`)
    if (res.code === 200) {
      profileData.value = res.data
    }
  } catch (error) {
    console.error('加载个人信息失败', error)
  }
}

function startEdit() {
  editForm.value = {
    realName: profileData.value.realName,
    phone: profileData.value.phone,
    email: profileData.value.email
  }
  isEditing.value = true
}

function cancelEdit() {
  isEditing.value = false
}

async function saveProfile() {
  try {
    const userId = userStore.userInfo?.id
    const res = await api.put(`/profile/admin/${userId}`, editForm.value)
    if (res.code === 200) {
      profileData.value = { ...profileData.value, ...editForm.value }
      isEditing.value = false
      // 更新 store 中的用户信息
      userStore.setUserInfo({ ...userStore.userInfo, realName: editForm.value.realName })
      alert('保存成功')
    } else {
      alert(res.message || '保存失败')
    }
  } catch (error) {
    alert('保存失败，请重试')
  }
}

async function changePassword() {
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword) {
    alert('请填写完整')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    alert('两次密码输入不一致')
    return
  }
  
  try {
    const userId = userStore.userInfo?.id
    const res = await api.put(`/profile/admin/${userId}/password`, {
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    if (res.code === 200) {
      alert('密码修改成功')
      passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    } else {
      alert(res.message || '修改失败')
    }
  } catch (error) {
    alert('修改失败，请重试')
  }
}
</script>

<style scoped>
.profile-page {
  padding: 0;
}

.profile-page h2 {
  font-size: 20px;
  color: #333;
  margin-bottom: 20px;
}

.profile-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 20px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 20px;
}

.avatar {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #1a1f3c 0%, #2d3561 100%);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
}

.info .name {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.info .type {
  margin-top: 8px;
}

.role-tag {
  padding: 4px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 12px;
  font-size: 12px;
}

.detail-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.detail-row {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-row .label {
  font-size: 13px;
  color: #999;
}

.detail-row .value {
  font-size: 15px;
  color: #333;
}

.edit-form,
.password-form {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.form-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-row label {
  font-size: 13px;
  color: #666;
}

.form-row input {
  padding: 10px 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.3s;
}

.form-row input:focus {
  border-color: #667eea;
}

.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.edit-btn,
.save-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}

.cancel-btn {
  padding: 10px 24px;
  background: #f5f5f5;
  color: #666;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}

.password-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.password-card h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 20px;
}

.change-pwd-btn {
  padding: 10px 24px;
  background: #ff4757;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  margin-top: 10px;
}

@media (max-width: 768px) {
  .detail-section,
  .edit-form,
  .password-form {
    grid-template-columns: 1fr;
  }
}
</style>