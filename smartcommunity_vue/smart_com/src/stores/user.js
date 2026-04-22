import { ref } from 'vue'
import { defineStore } from 'pinia'

//export：暴露useUserStore方法 -> 使用：import { useUserStore } from '@/stores/user'
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  // 设置token
  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  // 设置用户信息
  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  // 登录成功后保存信息
  function loginSuccess(tokenValue, info) {
    setToken(tokenValue)
    setUserInfo(info)
  }

  // 退出登录
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  // 检查是否已登录
  function isLoggedIn() {
    return !!token.value
  }

  // 检查是否是管理员
  function isAdmin() {
    return userInfo.value?.userType === 'admin'
  }

  // 检查是否是物业工作人员
  function isWorker() {
    return userInfo.value?.userType === '2'
  }

  // 检查是否是居民
  function isResident() {
    return userInfo.value?.userType === '1'
  }

  // 获取用户类型
  function getUserType() {
    return userInfo.value?.userType || ''
  }

  //返回属性和方法
  return {
    token,
    userInfo,
    setToken,
    setUserInfo,
    loginSuccess,
    logout,
    isLoggedIn,
    isAdmin,
    isWorker,
    isResident,
    getUserType
  }
})
