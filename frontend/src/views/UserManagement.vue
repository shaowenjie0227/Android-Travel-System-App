<template>
  <div class="user-management">
    <!-- 操作栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        添加用户
      </el-button>
      <el-button @click="loadUsers">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名、姓名或邮箱"
        style="width: 300px; margin-right: 10px;"
        clearable
        @keyup.enter="searchUsers"
      />
      <el-button type="primary" @click="searchUsers">搜索</el-button>
      <el-button @click="clearSearch">清除</el-button>
    </div>

    <!-- 用户表格 -->
    <el-table :data="users" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="120" />
      <el-table-column prop="fullName" label="姓名" width="120" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'primary'">
            {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column prop="lastLogin" label="最后登录" width="180">
        <template #default="scope">
          {{ scope.row.lastLogin ? formatDate(scope.row.lastLogin) : '从未登录' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          <el-button
            size="small"
            :type="scope.row.status === 'active' ? 'warning' : 'success'"
            @click="toggleUserStatus(scope.row)"
          >
            {{ scope.row.status === 'active' ? '禁用' : '启用' }}
          </el-button>
          <el-button
            size="small"
            type="danger"
            @click="deleteUser(scope.row)"
            :disabled="scope.row.role === 'admin'"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      @close="resetForm"
    >
      <el-form :model="userForm" :rules="rules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="姓名" prop="fullName">
          <el-input v-model="userForm.fullName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入电话号码" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="普通用户" value="user" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="userForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="正常" value="active" />
            <el-option label="禁用" value="inactive" />
            <el-option label="封禁" value="banned" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUser" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { userApi } from '../api'

export default {
  name: 'UserManagement',
  components: {
    Plus,
    Refresh
  },
  setup() {
    const users = ref([])
    const loading = ref(false)
    const saving = ref(false)
    const dialogVisible = ref(false)
    const isEdit = ref(false)
    const userFormRef = ref()
    const searchKeyword = ref('')

    const userForm = reactive({
      id: null,
      username: '',
      password: '',
      email: '',
      fullName: '',
      phone: '',
      role: 'user',
      status: 'active'
    })

    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' }
      ],
      email: [
        { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
      ]
    }

    const dialogTitle = ref('添加用户')

    // 加载用户列表
    const loadUsers = async () => {
      loading.value = true
      try {
        users.value = await userApi.getAll()
        console.log('用户列表加载成功:', users.value)
      } catch (error) {
        console.error('加载用户列表失败:', error)
        if (error.response) {
          // 服务器响应了错误状态码
          console.error('响应状态:', error.response.status)
          console.error('响应数据:', error.response.data)
          ElMessage.error(`加载用户列表失败: ${error.response.status} - ${error.response.data?.error || error.response.statusText}`)
        } else if (error.request) {
          // 请求已发出但没有收到响应
          console.error('请求失败:', error.request)
          ElMessage.error('无法连接到服务器，请检查后端服务是否启动')
        } else {
          // 其他错误
          console.error('错误:', error.message)
          ElMessage.error(`加载用户列表失败: ${error.message}`)
        }
      } finally {
        loading.value = false
      }
    }

    // 显示添加对话框
    const showAddDialog = () => {
      isEdit.value = false
      dialogTitle.value = '添加用户'
      dialogVisible.value = true
    }

    // 显示编辑对话框
    const showEditDialog = (user) => {
      isEdit.value = true
      dialogTitle.value = '编辑用户'
      Object.assign(userForm, user)
      dialogVisible.value = true
    }

    // 搜索用户
    const searchUsers = async () => {
      if (!searchKeyword.value.trim()) {
        loadUsers()
        return
      }

      loading.value = true
      try {
        users.value = await userApi.search(searchKeyword.value)
      } catch (error) {
        ElMessage.error('搜索失败')
      } finally {
        loading.value = false
      }
    }

    // 清除搜索
    const clearSearch = () => {
      searchKeyword.value = ''
      loadUsers()
    }

    // 重置表单
    const resetForm = () => {
      Object.assign(userForm, {
        id: null,
        username: '',
        password: '',
        email: '',
        fullName: '',
        phone: '',
        role: 'user',
        status: 'active'
      })
      if (userFormRef.value) {
        userFormRef.value.resetFields()
      }
    }

    // 保存用户
    const saveUser = async () => {
      if (!userFormRef.value) return
      
      try {
        await userFormRef.value.validate()
        saving.value = true
        
        if (isEdit.value) {
          await userApi.update(userForm.id, userForm)
          ElMessage.success('用户更新成功')
        } else {
          await userApi.create(userForm)
          ElMessage.success('用户创建成功')
        }
        
        dialogVisible.value = false
        loadUsers()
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

    // 切换用户状态
    const toggleUserStatus = async (user) => {
      const newStatus = user.status === 'active' ? 'inactive' : 'active'
      const action = newStatus === 'active' ? '启用' : '禁用'

      try {
        await ElMessageBox.confirm(
          `确定要${action}用户 "${user.username}" 吗？`,
          `确认${action}`,
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        await userApi.updateStatus(user.id, { status: newStatus })
        ElMessage.success(`用户${action}成功`)
        loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error(`${action}失败`)
        }
      }
    }

    // 删除用户
    const deleteUser = async (user) => {
      if (user.role === 'admin') {
        ElMessage.warning('不能删除管理员用户')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除用户 "${user.username}" 吗？`,
          '确认删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        await userApi.delete(user.id)
        ElMessage.success('用户删除成功')
        loadUsers()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    // 获取状态类型
    const getStatusType = (status) => {
      switch (status) {
        case 'active': return 'success'
        case 'inactive': return 'warning'
        case 'banned': return 'danger'
        default: return 'info'
      }
    }

    // 获取状态文本
    const getStatusText = (status) => {
      switch (status) {
        case 'active': return '正常'
        case 'inactive': return '禁用'
        case 'banned': return '封禁'
        default: return '未知'
      }
    }

    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN')
    }

    onMounted(() => {
      loadUsers()
    })

    return {
      users,
      loading,
      saving,
      dialogVisible,
      dialogTitle,
      userForm,
      userFormRef,
      rules,
      searchKeyword,
      loadUsers,
      searchUsers,
      clearSearch,
      showAddDialog,
      showEditDialog,
      resetForm,
      saveUser,
      toggleUserStatus,
      deleteUser,
      getStatusType,
      getStatusText,
      formatDate
    }
  }
}
</script>

<style scoped>
.user-management {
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
</style>
