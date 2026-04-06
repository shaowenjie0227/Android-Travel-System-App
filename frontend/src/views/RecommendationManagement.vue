<template>
  <div class="recommendation-management">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>用户推荐管理</h2>
      <p>管理所有用户的景点推荐记录</p>
    </div>

    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button @click="loadRecommendations">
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

    <!-- 推荐表格 -->
    <el-table :data="filteredRecommendations" v-loading="loading" style="width: 100%" stripe>
      <el-table-column prop="recommendation.id" label="推荐ID" width="80" />
      
      <!-- 推荐用户 -->
      <el-table-column label="推荐用户" width="200">
        <template #default="scope">
          <div class="user-info">
            <div class="user-name">{{ scope.row.user?.fullName || scope.row.user?.username || '未知用户' }}</div>
            <div class="user-email">{{ scope.row.user?.email || '无邮箱' }}</div>
          </div>
        </template>
      </el-table-column>
      
      <!-- 推荐景点 -->
      <el-table-column label="推荐景点" width="250">
        <template #default="scope">
          <div class="travel-info">
            <div class="travel-title">{{ scope.row.travel?.title || '未知景点' }}</div>
            <div class="travel-location">{{ scope.row.travel?.location || '未知位置' }}</div>
            <div class="travel-price">¥{{ scope.row.travel?.price || 0 }}</div>
          </div>
        </template>
      </el-table-column>
      
      <!-- 推荐理由 -->
      <el-table-column label="推荐理由" width="300">
        <template #default="scope">
          <div class="reason-text">
            {{ scope.row.recommendation?.reason || '无推荐理由' }}
          </div>
        </template>
      </el-table-column>
      
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.recommendation?.status)">
            {{ getStatusText(scope.row.recommendation?.status) }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="recommendation.createdAt" label="推荐时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.recommendation?.createdAt) }}
        </template>
      </el-table-column>
      
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button size="small" @click="showDetailDialog(scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 推荐详情对话框 -->
    <el-dialog
      title="推荐详情"
      v-model="detailDialogVisible"
      width="600px"
    >
      <div v-if="selectedRecommendation" class="recommendation-detail">
        <!-- 推荐用户信息 -->
        <el-card class="detail-card" header="推荐用户信息">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户名">
              {{ selectedRecommendation.user?.username || '未知' }}
            </el-descriptions-item>
            <el-descriptions-item label="姓名">
              {{ selectedRecommendation.user?.fullName || '未提供' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ selectedRecommendation.user?.email || '未提供' }}
            </el-descriptions-item>
            <el-descriptions-item label="电话">
              {{ selectedRecommendation.user?.phone || '未提供' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 推荐景点信息 -->
        <el-card class="detail-card" header="推荐景点信息">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="景点名称">
              {{ selectedRecommendation.travel?.title || '未知景点' }}
            </el-descriptions-item>
            <el-descriptions-item label="景点位置">
              {{ selectedRecommendation.travel?.location || '未知位置' }}
            </el-descriptions-item>
            <el-descriptions-item label="景点价格">
              ¥{{ selectedRecommendation.travel?.price || 0 }}
            </el-descriptions-item>
            <el-descriptions-item label="浏览量">
              {{ selectedRecommendation.travel?.viewCount || 0 }}
            </el-descriptions-item>
            <el-descriptions-item label="景点描述" :span="2">
              {{ selectedRecommendation.travel?.description || '无描述' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- 推荐信息 -->
        <el-card class="detail-card" header="推荐信息">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="推荐ID">
              {{ selectedRecommendation.recommendation?.id }}
            </el-descriptions-item>
            <el-descriptions-item label="推荐状态">
              <el-tag :type="getStatusType(selectedRecommendation.recommendation?.status)">
                {{ getStatusText(selectedRecommendation.recommendation?.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="推荐时间">
              {{ formatDateTime(selectedRecommendation.recommendation?.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="更新时间">
              {{ formatDateTime(selectedRecommendation.recommendation?.updatedAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="推荐理由" :span="2">
              {{ selectedRecommendation.recommendation?.reason || '无推荐理由' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </div>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="totalRecommendations"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import { recommendationApi } from '../api'

export default {
  name: 'RecommendationManagement',
  components: {
    Refresh,
    Search
  },
  setup() {
    const recommendations = ref([])
    const loading = ref(false)
    const detailDialogVisible = ref(false)
    const selectedRecommendation = ref(null)
    const searchKeyword = ref('')
    const currentPage = ref(1)
    const pageSize = ref(20)
    const totalRecommendations = ref(0)

    // 过滤后的推荐列表
    const filteredRecommendations = computed(() => {
      if (!searchKeyword.value) {
        return recommendations.value
      }
      
      const keyword = searchKeyword.value.toLowerCase()
      return recommendations.value.filter(item => {
        const userName = item.user?.fullName?.toLowerCase() || item.user?.username?.toLowerCase() || ''
        const travelTitle = item.travel?.title?.toLowerCase() || ''
        const travelLocation = item.travel?.location?.toLowerCase() || ''
        
        return userName.includes(keyword) || 
               travelTitle.includes(keyword) || 
               travelLocation.includes(keyword)
      })
    })

    // 获取状态类型
    const getStatusType = (status) => {
      const types = {
        ACTIVE: 'success',
        CANCELLED: 'danger'
      }
      return types[status] || 'info'
    }

    // 获取状态文本
    const getStatusText = (status) => {
      const texts = {
        ACTIVE: '有效',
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

    // 加载推荐列表
    const loadRecommendations = async () => {
      loading.value = true
      try {
        const response = await recommendationApi.getAll()
        recommendations.value = response.data || response || []
        totalRecommendations.value = recommendations.value.length

        console.log('加载推荐列表成功，共', totalRecommendations.value, '条记录')
      } catch (error) {
        console.error('加载推荐列表失败:', error)
        ElMessage.error('加载推荐列表失败: ' + (error.message || '未知错误'))
        recommendations.value = []
        totalRecommendations.value = 0
      } finally {
        loading.value = false
      }
    }

    // 显示详情对话框
    const showDetailDialog = (recommendationDetail) => {
      selectedRecommendation.value = recommendationDetail
      detailDialogVisible.value = true
    }

    // 分页处理
    const handleSizeChange = (newSize) => {
      pageSize.value = newSize
      loadRecommendations()
    }

    const handleCurrentChange = (newPage) => {
      currentPage.value = newPage
      loadRecommendations()
    }

    onMounted(() => {
      loadRecommendations()
    })

    return {
      recommendations,
      filteredRecommendations,
      loading,
      detailDialogVisible,
      selectedRecommendation,
      searchKeyword,
      currentPage,
      pageSize,
      totalRecommendations,
      getStatusType,
      getStatusText,
      formatDateTime,
      handleSearch,
      loadRecommendations,
      showDetailDialog,
      handleSizeChange,
      handleCurrentChange
    }
  }
}
</script>

<style scoped>
.recommendation-management {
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

.user-email {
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

.reason-text {
  max-width: 280px;
  word-wrap: break-word;
  line-height: 1.4;
}

.recommendation-detail {
  max-height: 500px;
  overflow-y: auto;
}

.detail-card {
  margin-bottom: 15px;
}

.detail-card:last-child {
  margin-bottom: 0;
}

.pagination-container {
  margin-top: 20px;
  text-align: center;
}

:deep(.el-descriptions__label) {
  font-weight: bold;
}

:deep(.el-card__header) {
  background-color: #f5f7fa;
  font-weight: bold;
}
</style>
