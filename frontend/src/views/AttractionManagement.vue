<template>
  <div class="attraction-management">
    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        添加景点
      </el-button>
      <el-button @click="loadAttractions">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <!-- 景点表格 -->
    <el-table :data="attractions" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="景点名称" width="200" />
      <el-table-column prop="location" label="位置" width="200" />
      <el-table-column prop="price" label="价格" width="100">
        <template #default="scope">
          ¥{{ scope.row.price }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'active' ? 'success' : 'danger'">
            {{ scope.row.status === 'active' ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteAttraction(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑景点对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      @close="resetForm"
    >
      <el-form :model="attractionForm" :rules="rules" ref="attractionFormRef" label-width="80px">
        <el-form-item label="景点名称" prop="name">
          <el-input v-model="attractionForm.name" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="attractionForm.location" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="attractionForm.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="图片URL" prop="imageUrl">
          <el-input v-model="attractionForm.imageUrl" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="attractionForm.status" style="width: 100%">
            <el-option label="启用" value="active" />
            <el-option label="禁用" value="inactive" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="attractionForm.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAttraction" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { attractionApi } from '../api'

export default {
  name: 'AttractionManagement',
  components: {
    Plus,
    Refresh
  },
  setup() {
    const attractions = ref([])
    const loading = ref(false)
    const saving = ref(false)
    const dialogVisible = ref(false)
    const isEdit = ref(false)
    const attractionFormRef = ref()

    const attractionForm = reactive({
      id: null,
      name: '',
      description: '',
      location: '',
      price: 0,
      imageUrl: '',
      status: 'active'
    })

    const rules = {
      name: [
        { required: true, message: '请输入景点名称', trigger: 'blur' }
      ],
      location: [
        { required: true, message: '请输入景点位置', trigger: 'blur' }
      ],
      price: [
        { required: true, message: '请输入价格', trigger: 'blur' }
      ]
    }

    const dialogTitle = ref('添加景点')

    // 加载景点列表
    const loadAttractions = async () => {
      loading.value = true
      try {
        attractions.value = await attractionApi.getAll()
      } catch (error) {
        ElMessage.error('加载景点列表失败')
      } finally {
        loading.value = false
      }
    }

    // 显示添加对话框
    const showAddDialog = () => {
      isEdit.value = false
      dialogTitle.value = '添加景点'
      dialogVisible.value = true
    }

    // 显示编辑对话框
    const showEditDialog = (attraction) => {
      isEdit.value = true
      dialogTitle.value = '编辑景点'
      Object.assign(attractionForm, attraction)
      dialogVisible.value = true
    }

    // 重置表单
    const resetForm = () => {
      Object.assign(attractionForm, {
        id: null,
        name: '',
        description: '',
        location: '',
        price: 0,
        imageUrl: '',
        status: 'active'
      })
      if (attractionFormRef.value) {
        attractionFormRef.value.resetFields()
      }
    }

    // 保存景点
    const saveAttraction = async () => {
      if (!attractionFormRef.value) return
      
      try {
        await attractionFormRef.value.validate()
        saving.value = true
        
        if (isEdit.value) {
          await attractionApi.update(attractionForm.id, attractionForm)
          ElMessage.success('景点更新成功')
        } else {
          await attractionApi.create(attractionForm)
          ElMessage.success('景点创建成功')
        }
        
        dialogVisible.value = false
        loadAttractions()
      } catch (error) {
        if (error.response?.data?.error) {
          ElMessage.error(error.response.data.error)
        } else {
          ElMessage.error('保存失败')
        }
      } finally {
        saving.value = false
      }
    }

    // 删除景点
    const deleteAttraction = async (attraction) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除景点 "${attraction.name}" 吗？`,
          '确认删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        await attractionApi.delete(attraction.id)
        ElMessage.success('景点删除成功')
        loadAttractions()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    onMounted(() => {
      loadAttractions()
    })

    return {
      attractions,
      loading,
      saving,
      dialogVisible,
      dialogTitle,
      attractionForm,
      attractionFormRef,
      rules,
      loadAttractions,
      showAddDialog,
      showEditDialog,
      resetForm,
      saveAttraction,
      deleteAttraction
    }
  }
}
</script>

<style scoped>
.attraction-management {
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
</style>
