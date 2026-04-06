<template>
  <div class="admin-layout">
    <!-- 顶部导航栏 -->
    <el-header class="admin-header">
      <div class="header-left">
        <h1>旅游管理系统</h1>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-icon><User /></el-icon>
            {{ currentUser.fullName || currentUser.username || '管理员' }}
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item disabled>
                <div class="dropdown-user-info">
                  <div><strong>{{ currentUser.fullName || currentUser.username }}</strong></div>
                  <div class="user-detail">用户名: {{ currentUser.username }}</div>
                  <div class="user-detail" v-if="currentUser.email">邮箱: {{ currentUser.email }}</div>
                  <div class="user-detail">角色: {{ currentUser.role }}</div>
                </div>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主要内容区域 -->
    <el-container class="admin-main">
      <!-- 侧边栏 -->
      <el-aside class="admin-sidebar" width="250px">
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="dashboard">
            <el-icon><Odometer /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="travels">
            <el-icon><MapLocation /></el-icon>
            <span>景点管理</span>
          </el-menu-item>
          <el-menu-item index="users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="reservations">
            <el-icon><Calendar /></el-icon>
            <span>预约管理</span>
          </el-menu-item>
          <el-menu-item index="recommendations">
            <el-icon><Star /></el-icon>
            <span>推荐管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 内容区域 -->
      <el-main class="admin-content">
        <div v-if="activeMenu === 'dashboard'" class="dashboard">
          <h2>数据概览</h2>
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-item">
                  <div class="stat-icon travels">
                    <el-icon><MapLocation /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ stats.totalTravels }}</div>
                    <div class="stat-label">景点总数</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-item">
                  <div class="stat-icon users">
                    <el-icon><User /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ stats.totalUsers }}</div>
                    <div class="stat-label">用户总数</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-item">
                  <div class="stat-icon views">
                    <el-icon><View /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ stats.totalViews }}</div>
                    <div class="stat-label">总浏览量</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-item">
                  <div class="stat-icon reservations">
                    <el-icon><Calendar /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ stats.totalReservations }}</div>
                    <div class="stat-label">预约总数</div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 第二行统计 -->
          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="6">
              <el-card class="stat-card">
                <div class="stat-item">
                  <div class="stat-icon recommendations">
                    <el-icon><Star /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-number">{{ stats.totalRecommendations }}</div>
                    <div class="stat-label">推荐总数</div>
                  </div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <!-- 预留位置 -->
            </el-col>
            <el-col :span="6">
              <!-- 预留位置 -->
            </el-col>
            <el-col :span="6">
              <!-- 预留位置 -->
            </el-col>
          </el-row>
        </div>

        <TravelManagement v-else-if="activeMenu === 'travels'" />

        <UserManagement v-else-if="activeMenu === 'users'" />

        <BookingManagement v-else-if="activeMenu === 'reservations'" />

        <RecommendationManagement v-else-if="activeMenu === 'recommendations'" />
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User,
  ArrowDown,
  Odometer,
  MapLocation,
  View,
  Calendar,
  Star
} from '@element-plus/icons-vue'
import TravelManagement from './TravelManagement.vue'
import UserManagement from './UserManagement.vue'
import BookingManagement from './BookingManagement.vue'
import RecommendationManagement from './RecommendationManagement.vue'
import { travelApi, userApi, reservationApi, recommendationApi } from '../api'
import { getUserFullName, getUserEmail, getUsername, getUserRole, logout } from '../utils/auth'

export default {
  name: 'Admin',
  components: {
    User,
    ArrowDown,
    Odometer,
    MapLocation,
    View,
    Calendar,
    Star,
    TravelManagement,
    UserManagement,
    BookingManagement,
    RecommendationManagement
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('dashboard')

    // 当前用户信息
    const currentUser = reactive({
      username: getUsername(),
      fullName: getUserFullName(),
      email: getUserEmail(),
      role: getUserRole()
    })
    
    const stats = reactive({
      totalTravels: 0,
      totalUsers: 0,
      totalViews: 0,
      totalReservations: 0,
      totalRecommendations: 0
    })
    
    // 加载统计数据
    const loadStats = async () => {
      try {
        const travels = await travelApi.getAll()
        stats.totalTravels = travels.length
        stats.totalViews = travels.reduce((sum, travel) => sum + (travel.viewCount || 0), 0)

        // 获取真实用户数据
        const users = await userApi.getAll()
        stats.totalUsers = users.length

        // 获取预约统计
        let totalReservations = 0
        for (const user of users) {
          try {
            const userReservations = await reservationApi.getUserReservations(user.id)
            totalReservations += userReservations.length
          } catch (error) {
            console.warn(`获取用户 ${user.id} 的预约失败:`, error)
          }
        }
        stats.totalReservations = totalReservations

        // 获取推荐统计
        try {
          const allRecommendations = await recommendationApi.getAll()
          stats.totalRecommendations = allRecommendations.length
        } catch (error) {
          console.warn('获取推荐统计失败:', error)
          stats.totalRecommendations = 0
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    }
    
    // 菜单选择
    const handleMenuSelect = (index) => {
      activeMenu.value = index
    }
    
    // 用户操作
    const handleCommand = async (command) => {
      if (command === 'logout') {
        try {
          await ElMessageBox.confirm('确定要退出登录吗？', '确认退出', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          })
          
          logout()
          ElMessage.success('已退出登录')
          router.push('/login')
        } catch (error) {
          // 用户取消
        }
      }
    }
    
    onMounted(() => {
      loadStats()
    })
    
    return {
      activeMenu,
      currentUser,
      stats,
      handleMenuSelect,
      handleCommand
    }
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.admin-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.dropdown-user-info {
  padding: 5px 0;
  min-width: 200px;
}

.dropdown-user-info strong {
  color: #303133;
  font-size: 14px;
}

.user-detail {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.admin-main {
  flex: 1;
  height: calc(100vh - 60px);
}

.admin-sidebar {
  background: #fff;
  border-right: 1px solid #e4e7ed;
}

.sidebar-menu {
  border-right: none;
  height: 100%;
}

.admin-content {
  background: #f5f7fa;
  padding: 20px;
}

.dashboard h2 {
  margin: 0 0 20px;
  color: #303133;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.stat-icon.travels {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.users {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.views {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.reservations {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-icon.recommendations {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.users {
  background: white;
  padding: 20px;
  border-radius: 4px;
}

.users h2 {
  margin: 0 0 20px;
  color: #303133;
}
</style>
