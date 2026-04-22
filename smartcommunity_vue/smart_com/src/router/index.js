import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

// 路由配置
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 登录注册
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { guest: true }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
      meta: { guest: true }
    },
    // 管理员路由
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        {
          path: '',
          name: 'AdminHome',
          component: () => import('@/views/admin/Home.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'customer',
          name: 'CustomerList',
          component: () => import('@/views/admin/CustomerList.vue'),
          meta: { title: '客户管理' }
        },
        {
          path: 'repair',
          name: 'RepairList',
          component: () => import('@/views/admin/RepairList.vue'),
          meta: { title: '报修管理' }
        },
        {
          path: 'parking/space',
          name: 'ParkingSpaceList',
          component: () => import('@/views/admin/ParkingSpaceList.vue'),
          meta: { title: '车位信息' }
        },
        {
          path: 'parking/rental',
          name: 'ParkingRentalList',
          component: () => import('@/views/admin/ParkingRentalList.vue'),
          meta: { title: '车位租买' }
        },
        {
          path: 'community',
          name: 'CommunityList',
          component: () => import('@/views/admin/CommunityList.vue'),
          meta: { title: '社区管理' }
        },
        {
          path: 'building',
          name: 'BuildingList',
          component: () => import('@/views/admin/BuildingList.vue'),
          meta: { title: '楼栋管理' }
        },
        {
          path: 'house',
          name: 'HouseList',
          component: () => import('@/views/admin/HouseList.vue'),
          meta: { title: '房屋管理' }
        },
        {
          path: 'house-rental',
          name: 'HouseRentalList',
          component: () => import('@/views/admin/HouseRentalList.vue'),
          meta: { title: '房屋租买' }
        },
        {
          path: 'resident',
          name: 'ResidentList',
          component: () => import('@/views/admin/ResidentList.vue'),
          meta: { title: '居民档案' }
        },
        {
          path: 'service/category',
          name: 'ServiceCategoryList',
          component: () => import('@/views/admin/ServiceCategoryList.vue'),
          meta: { title: '服务分类' }
        },
        {
          path: 'merchant',
          name: 'MerchantList',
          component: () => import('@/views/admin/MerchantList.vue'),
          meta: { title: '商户管理' }
        },
        {
          path: 'nearby/dashboard',
          name: 'NearbyServiceDashboard',
          component: () => import('@/views/admin/NearbyServiceDashboard.vue'),
          meta: { title: '周边服务' }
        },
        {
          path: 'survey',
          name: 'SurveyList',
          component: () => import('@/views/admin/SurveyList.vue'),
          meta: { title: '问卷调查' }
        },
        {
          path: 'notice',
          name: 'NoticeList',
          component: () => import('@/views/admin/NoticeList.vue'),
          meta: { title: '通知公告' }
        },
        {
          path: 'profile',
          name: 'AdminProfile',
          component: () => import('@/views/admin/Profile.vue'),
          meta: { title: '个人信息' }
        },
        {
          path: 'property/role',
          name: 'RoleList',
          component: () => import('@/views/admin/RoleList.vue'),
          meta: { title: '职位管理' }
        },
        {
          path: 'property/worker',
          name: 'WorkerInfoList',
          component: () => import('@/views/admin/WorkerInfoList.vue'),
          meta: { title: '物业人员' }
        }
      ]
    },
    // 普通用户路由
    {
      path: '/user',
      component: () => import('@/layouts/UserLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'UserHome',
          component: () => import('@/views/user/Home.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'repair',
          name: 'UserRepair',
          component: () => import('@/views/user/Repair.vue'),
          meta: { title: '在线报修' }
        },
        {
          path: 'parking',
          name: 'UserParking',
          component: () => import('@/views/user/Parking.vue'),
          meta: { title: '车位申请' }
        },
        {
          path: 'survey',
          name: 'UserSurvey',
          component: () => import('@/views/user/Survey.vue'),
          meta: { title: '问卷调查' }
        },
        {
          path: 'notice',
          name: 'UserNotice',
          component: () => import('@/views/user/Notice.vue'),
          meta: { title: '通知公告' }
        },
        {
          path: 'house',
          name: 'UserHouse',
          component: () => import('@/views/user/House.vue'),
          meta: { title: '房产服务' }
        },
        {
          path: 'nearby',
          name: 'UserNearby',
          component: () => import('@/views/user/NearbyService.vue'),
          meta: { title: '周边服务' }
        },
        {
          path: 'job',
          name: 'UserJob',
          component: () => import('@/views/user/JobApplication.vue'),
          meta: { title: '职位申请' }
        },
        {
          path: 'profile',
          name: 'UserProfile',
          component: () => import('@/views/user/Profile.vue'),
          meta: { title: '个人中心' }
        }
      ]
    },
    // 物业工作人员路由
    {
      path: '/worker',
      component: () => import('@/layouts/WorkerLayout.vue'),
      meta: { requiresAuth: true, requiresWorker: true },
      children: [
        {
          path: '',
          name: 'WorkerHome',
          component: () => import('@/views/worker/WorkerTasks.vue'),
          meta: { title: '工作任务' }
        },
        {
          path: 'profile',
          name: 'WorkerProfile',
          component: () => import('@/views/worker/WorkerProfile.vue'),
          meta: { title: '个人中心' }
        }
      ]
    },
    // 默认重定向
    {
      path: '/',
      redirect: '/login'
    }
  ],
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const isLoggedIn = userStore.isLoggedIn()
  const isAdmin = userStore.isAdmin()
  const isWorker = userStore.isWorker()

  // 需要登录但未登录，跳转到登录页
  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/login')
  }
  // 需要管理员权限但不是管理员
  else if (to.meta.requiresAdmin && !isAdmin) {
    next('/user')
  }
  // 需要工作人员权限但不是工作人员
  else if (to.meta.requiresWorker && !isWorker) {
    next('/user')
  }
  // 已登录但访问登录/注册页，根据类型跳转
  else if (to.meta.guest && isLoggedIn) {
    next(isAdmin ? '/admin' : (isWorker ? '/worker' : '/user'))
  }
  else {
    next()
  }
})

export default router
