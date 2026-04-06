<template>
  <div class="reservation-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>景点预约管理</h2>
      <p>管理所有用户的景点预约信息</p>
    </div>

    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button @click="loadReservations">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名或景点名称"
        style="width: 300px; margin-left: 10px;"
        @input="handleSearch"
        clearable
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 预约表格 -->
    <el-table :data="filteredReservations" v-loading="loading" style="width: 100%" stripe>
      <el-table-column prop="id" label="预约ID" width="80" />

      <!-- 用户信息 -->
      <el-table-column label="预约用户" width="200">
        <template #default="scope">
          <div class="user-info">
            <div class="user-name">{{ scope.row.reservation?.visitorName || '未知用户' }}</div>
            <div class="user-phone">{{ scope.row.reservation?.visitorPhone || '无电话' }}</div>
          </div>
        </template>
      </el-table-column>

      <!-- 景点信息 -->
      <el-table-column label="预约景点" width="250">
        <template #default="scope">
          <div class="travel-info">
            <div class="travel-title">{{ scope.row.travel?.title || '未知景点' }}</div>
            <div class="travel-location">{{ scope.row.travel?.location || '未知位置' }}</div>
            <div class="travel-price">¥{{ scope.row.travel?.price || 0 }}</div>
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="reservation.reservationDate" label="预约日期" width="120" />
      <el-table-column prop="reservation.visitorCount" label="访客数量" width="100" />

      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.reservation?.status)">
            {{ getStatusText(scope.row.reservation?.status) }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column prop="reservation.createdAt" label="创建时间" width="180" />

      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="showDetailDialog(scope.row)">详情</el-button>
          <el-button
            size="small"
            type="warning"
            @click="updateStatus(scope.row, 'CONFIRMED')"
            v-if="scope.row.reservation?.status === 'PENDING'"
          >
            确认
          </el-button>
          <el-button
            size="small"
            type="danger"
            @click="updateStatus(scope.row, 'CANCELLED')"
            v-if="scope.row.reservation?.status === 'PENDING' || scope.row.reservation?.status === 'CONFIRMED'"
          >
            取消
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 预约详情对话框 -->
    <el-dialog
      title="预约详情"
      v-model="detailDialogVisible"
      width="600px"
    >
      <div v-if="selectedReservation" class="reservation-detail">
        <!-- 用户信息 -->
        <el-card class="detail-card" header="预约用户信息">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="访客姓名">
              {{ selectedReservation.reservation?.visitorName || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              {{ selectedReservation.reservation?.visitorPhone || '未提供' }}
            </el-descriptions-item>
            <el-descriptions-item label="身份证号">
              {{ selectedReservation.reservation?.visitorIdCard || '未提供' }}
            </el-descriptions-item>
            <el-descriptions-item label="访客数量">
              {{ selectedReservation.reservation?.visitorCount || 1 }} 人
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 景点信息 -->
        <el-card class="detail-card" header="景点信息">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="景点名称">
              {{ selectedReservation.travel?.title || '未知景点' }}
            </el-descriptions-item>
            <el-descriptions-item label="景点位置">
              {{ selectedReservation.travel?.location || '未知位置' }}
            </el-descriptions-item>
            <el-descriptions-item label="景点价格">
              ¥{{ selectedReservation.travel?.price || 0 }}
            </el-descriptions-item>
            <el-descriptions-item label="景点描述" :span="2">
              {{ selectedReservation.travel?.description || '无描述' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 预约信息 -->
        <el-card class="detail-card" header="预约信息">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="预约ID">
              {{ selectedReservation.reservation?.id }}
            </el-descriptions-item>
            <el-descriptions-item label="预约日期">
              {{ selectedReservation.reservation?.reservationDate }}
            </el-descriptions-item>
            <el-descriptions-item label="预约状态">
              <el-tag :type="getStatusType(selectedReservation.reservation?.status)">
                {{ getStatusText(selectedReservation.reservation?.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">
              {{ formatDateTime(selectedReservation.reservation?.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="特殊要求" :span="2">
              {{ selectedReservation.reservation?.specialRequirements || '无特殊要求' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          type="warning"
          @click="updateStatusFromDetail('CONFIRMED')"
          v-if="selectedReservation?.reservation?.status === 'PENDING'"
        >
          确认预约
        </el-button>
        <el-button
          type="danger"
          @click="updateStatusFromDetail('CANCELLED')"
          v-if="selectedReservation?.reservation?.status === 'PENDING' || selectedReservation?.reservation?.status === 'CONFIRMED'"
        >
          取消预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { reservationApi, userApi, travelApi } from '../api'

export default {
  name: 'ReservationManagement',
  components: {
    Refresh,
    Search
  },
  setup() {
    const reservations = ref([])
    const loading = ref(false)
    const detailDialogVisible = ref(false)
    const selectedReservation = ref(null)
    const searchKeyword = ref('')

    // 过滤后的预约列表
    const filteredReservations = computed(() => {
      if (!searchKeyword.value) {
        return reservations.value
      }

      const keyword = searchKeyword.value.toLowerCase()
      return reservations.value.filter(item => {
        const visitorName = item.reservation?.visitorName?.toLowerCase() || ''
        const travelTitle = item.travel?.title?.toLowerCase() || ''
        const travelLocation = item.travel?.location?.toLowerCase() || ''

        return visitorName.includes(keyword) ||
               travelTitle.includes(keyword) ||
               travelLocation.includes(keyword)
      })
    })

    // 获取状态类型
    const getStatusType = (status) => {
      const types = {
        PENDING: 'warning',
        CONFIRMED: 'primary',
        COMPLETED: 'success',
        CANCELLED: 'danger'
      }
      return types[status] || 'info'
    }

    // 获取状态文本
    const getStatusText = (status) => {
      const texts = {
        PENDING: '待确认',
        CONFIRMED: '已确认',
        COMPLETED: '已完成',
        CANCELLED: '已取消'
      }
      return texts[status] || status
    }

    // 格式化日期时间
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '未知'
      return new Date(dateTime).toLocaleString('zh-CN')
    }

    // 搜索处理
    const handleSearch = () => {
      // 搜索逻辑已在computed中处理
    }

    // 加载预约列表
    const loadReservations = async () => {
      loading.value = true
      try {
        // 获取所有用户的预约详情
        const allUsers = await userApi.getAll()
        const allReservations = []

        for (const user of allUsers) {
          try {
            const userReservations = await reservationApi.getUserReservations(user.id)
            allReservations.push(...userReservations)
          } catch (error) {
            console.warn(`获取用户 ${user.id} 的预约失败:`, error)
          }
        }

        reservations.value = allReservations
        console.log('加载的预约数据:', allReservations)
      } catch (error) {
        console.error('加载预约列表失败:', error)
        ElMessage.error('加载预约列表失败')
      } finally {
        loading.value = false
      }
    }

    // 显示详情对话框
    const showDetailDialog = (reservationDetail) => {
      selectedReservation.value = reservationDetail
      detailDialogVisible.value = true
    }

    // 更新预约状态
    const updateStatus = async (reservationDetail, newStatus) => {
      try {
        await ElMessageBox.confirm(
          `确定要将预约状态更改为"${getStatusText(newStatus)}"吗？`,
          '确认操作',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        await reservationApi.updateStatus(reservationDetail.reservation.id, { status: newStatus })
        ElMessage.success('状态更新成功')
        loadReservations()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('更新状态失败:', error)
          ElMessage.error('更新状态失败')
        }
      }
    }

    // 从详情对话框更新状态
    const updateStatusFromDetail = async (newStatus) => {
      if (!selectedReservation.value) return

      try {
        await updateStatus(selectedReservation.value, newStatus)
        detailDialogVisible.value = false
      } catch (error) {
        console.error('从详情更新状态失败:', error)
      }
    }

    onMounted(() => {
      loadReservations()
    })

    return {
      reservations,
      filteredReservations,
      loading,
      detailDialogVisible,
      selectedReservation,
      searchKeyword,
      getStatusType,
      getStatusText,
      formatDateTime,
      handleSearch,
      loadReservations,
      showDetailDialog,
      updateStatus,
      updateStatusFromDetail
    }
  }
}
</script>

<style scoped>
.reservation-management {
  background: white;
  padding: 20px;
  border-radius: 4px;
}

.page-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.page-header h2 {
  margin: 0 0 5px 0;
  color: #303133;
  font-size: 24px;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.toolbar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.toolbar .el-button {
  margin-right: 10px;
}

.user-info {
  line-height: 1.4;
}

.user-name {
  font-weight: bold;
  color: #303133;
}

.user-phone {
  font-size: 12px;
  color: #909399;
}

.travel-info {
  line-height: 1.4;
}

.travel-title {
  font-weight: bold;
  color: #303133;
  margin-bottom: 2px;
}

.travel-location {
  font-size: 12px;
  color: #909399;
  margin-bottom: 2px;
}

.travel-price {
  font-size: 12px;
  color: #e6a23c;
  font-weight: bold;
}

.reservation-detail {
  max-height: 500px;
  overflow-y: auto;
}

.detail-card {
  margin-bottom: 15px;
}

.detail-card:last-child {
  margin-bottom: 0;
}

:deep(.el-descriptions__label) {
  font-weight: bold;
}

:deep(.el-card__header) {
  background-color: #f5f7fa;
  font-weight: bold;
}
</style>
