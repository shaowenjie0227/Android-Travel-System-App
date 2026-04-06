<template>
  <div class="travel-management">
    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        添加景点
      </el-button>
      <el-button @click="loadTravels">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索景点标题或位置..."
        style="width: 300px; margin-right: 10px;"
        @keyup.enter="searchTravels"
      />
      <el-button @click="searchTravels">搜索</el-button>
      <el-button @click="clearSearch">清除</el-button>
    </div>



    <!-- 景点表格 -->
    <el-table :data="travels" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="图片" width="100">
        <template #default="scope">
          <div v-if="scope.row.imageUrl" class="table-image">
            <img :src="getFullImageUrl(scope.row.imageUrl)" class="table-img" @click="previewTableImage(getFullImageUrl(scope.row.imageUrl))" />
          </div>
          <span v-else class="no-image">无图片</span>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="景点名称" width="160" />
      <el-table-column prop="location" label="位置" width="160" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="scope">
          <span v-if="scope.row.price === 0" class="free-price">免费</span>
          <span v-else>¥{{ scope.row.price?.toFixed(2) || '0.00' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览量" width="100">
        <template #default="scope">
          {{ scope.row.viewCount || 0 }}
        </template>
      </el-table-column>
      <el-table-column prop="tags" label="标签" width="200">
        <template #default="scope">
          <el-tag
            v-for="tag in scope.row.tags"
            :key="tag"
            size="small"
            style="margin-right: 5px;"
          >
            {{ tag }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteTravel(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 表格图片预览对话框 -->
    <el-dialog v-model="tableImagePreviewVisible" title="图片预览" width="60%">
      <div class="preview-container">
        <img :src="previewImageUrl" class="preview-image" />
      </div>
    </el-dialog>

    <!-- 添加/编辑景点对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="700px"
      @close="resetForm"
    >
      <el-form :model="travelForm" :rules="rules" ref="travelFormRef" label-width="100px">
        <el-form-item label="景点名称" prop="title">
          <el-input v-model="travelForm.title" placeholder="请输入景点名称" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="travelForm.location" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="经度" prop="longitude">
          <el-input-number
            v-model="travelForm.longitude"
            :precision="6"
            style="width: 100%"
            placeholder="请输入经度"
          />
        </el-form-item>
        <el-form-item label="纬度" prop="latitude">
          <el-input-number
            v-model="travelForm.latitude"
            :precision="6"
            style="width: 100%"
            placeholder="请输入纬度"
          />
        </el-form-item>
        <el-form-item label="门票价格" prop="price">
          <el-input-number
            v-model="travelForm.price"
            :min="0"
            :precision="2"
            style="width: 100%"
            placeholder="请输入门票价格（元），免费景点填0"
          />
        </el-form-item>
        <el-form-item label="景点图片" prop="imageUrl">
          <ImageUpload v-model="travelForm.imageUrl" />
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-select
            v-model="travelForm.tags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="请选择或输入标签"
            style="width: 100%"
          >
            <el-option
              v-for="tag in commonTags"
              :key="tag"
              :label="tag"
              :value="tag"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="travelForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入景点描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTravel" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { travelApi } from '../api'
import ImageUpload from '../components/ImageUpload.vue'

export default {
  name: 'TravelManagement',
  components: {
    Plus,
    Refresh,
    ImageUpload
  },
  setup() {
    const travels = ref([])
    const loading = ref(false)
    const saving = ref(false)
    const dialogVisible = ref(false)
    const isEdit = ref(false)
    const travelFormRef = ref()
    const searchKeyword = ref('')
    const tableImagePreviewVisible = ref(false)
    const previewImageUrl = ref('')

    const travelForm = reactive({
      id: null,
      title: '',
      description: '',
      imageUrl: '',
      tags: [],
      price: 0,
      location: '',
      latitude: null,
      longitude: null
    })

    const commonTags = [
      '自然风光', '历史文化', '主题公园', '博物馆', '寺庙古迹',
      '湖泊', '山峰', '海滩', '森林公园', '湿地公园',
      '观鸟胜地', '摄影胜地', '徒步路线', '温泉', '古镇'
    ]

    const rules = {
      title: [
        { required: true, message: '请输入景点名称', trigger: 'blur' }
      ],
      location: [
        { required: true, message: '请输入位置', trigger: 'blur' }
      ],
      description: [
        { required: true, message: '请输入描述', trigger: 'blur' }
      ]
    }

    const dialogTitle = ref('添加景点')

    // 加载景点列表
    const loadTravels = async () => {
      loading.value = true
      try {
        const result = await travelApi.getAll()
        if (Array.isArray(result)) {
          travels.value = result
        } else {
          travels.value = []
        }
      } catch (error) {
        ElMessage.error('加载景点列表失败')
        travels.value = []
      } finally {
        loading.value = false
      }
    }

    // 搜索景点
    const searchTravels = async () => {
      if (!searchKeyword.value.trim()) {
        loadTravels()
        return
      }

      loading.value = true
      try {
        travels.value = await travelApi.search(searchKeyword.value)
      } catch (error) {
        console.error('搜索失败:', error)
        ElMessage.error('搜索失败')
      } finally {
        loading.value = false
      }
    }

    // 清除搜索
    const clearSearch = () => {
      searchKeyword.value = ''
      loadTravels()
    }

    // 显示添加对话框
    const showAddDialog = () => {
      isEdit.value = false
      dialogTitle.value = '添加景点'
      dialogVisible.value = true
    }

    // 显示编辑对话框
    const showEditDialog = (travel) => {
      isEdit.value = true
      dialogTitle.value = '编辑景点'
      Object.assign(travelForm, travel)
      dialogVisible.value = true
    }

    // 重置表单
    const resetForm = () => {
      Object.assign(travelForm, {
        id: null,
        title: '',
        description: '',
        imageUrl: '',
        tags: [],
        price: 0,
        location: '',
        latitude: null,
        longitude: null
      })
      if (travelFormRef.value) {
        travelFormRef.value.resetFields()
      }
    }

    // 保存景点
    const saveTravel = async () => {
      if (!travelFormRef.value) return

      try {
        await travelFormRef.value.validate()
        saving.value = true

        if (isEdit.value) {
          await travelApi.update(travelForm.id, travelForm)
          ElMessage.success('景点更新成功')
        } else {
          await travelApi.create(travelForm)
          ElMessage.success('景点创建成功')
        }

        dialogVisible.value = false
        loadTravels()
      } catch (error) {
        console.error('保存失败:', error)
        if (error.response?.data?.message) {
          ElMessage.error(error.response.data.message)
        } else {
          ElMessage.error('保存失败')
        }
      } finally {
        saving.value = false
      }
    }

    // 删除景点
    const deleteTravel = async (travel) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除景点 "${travel.title}" 吗？`,
          '确认删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        await travelApi.delete(travel.id)
        ElMessage.success('景点删除成功')
        loadTravels()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }

    // 预览表格中的图片
    const previewTableImage = (imageUrl) => {
      previewImageUrl.value = imageUrl
      tableImagePreviewVisible.value = true
    }

    // 获取完整的图片URL用于显示
    const getFullImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return `http://localhost:8080${url}`
    }

    onMounted(() => {
      loadTravels()
    })

    return {
      travels,
      loading,
      saving,
      dialogVisible,
      dialogTitle,
      travelForm,
      travelFormRef,
      rules,
      searchKeyword,
      commonTags,
      loadTravels,
      searchTravels,
      clearSearch,
      showAddDialog,
      showEditDialog,
      resetForm,
      saveTravel,
      deleteTravel,
      tableImagePreviewVisible,
      previewImageUrl,
      previewTableImage,
      getFullImageUrl
    }
  }
}
</script>

<style scoped>
.travel-management {
  background: white;
  padding: 20px;
  border-radius: 4px;
}

.toolbar {
  margin-bottom: 20px;
}

.toolbar .el-button {
  margin-right: 10px;
}

.search-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.table-image {
  display: flex;
  justify-content: center;
  align-items: center;
}

.table-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  transition: transform 0.2s;
}

.table-img:hover {
  transform: scale(1.1);
}

.no-image {
  color: #909399;
  font-size: 12px;
}

.preview-container {
  text-align: center;
}

.preview-image {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
}

.free-price {
  color: #67c23a;
  font-weight: bold;
}
</style>
