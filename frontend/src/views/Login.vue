<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>旅游管理系统</h2>
        <p>管理员登录</p>
      </div>
      
      <el-form
        :model="loginForm"
        :rules="rules"
        ref="loginFormRef"
        class="login-form"
        @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            size="large"
            prefix-icon="User"
            clearable
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            size="large"
            prefix-icon="Lock"
            show-password
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            class="login-button"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <p>请使用管理员账号登录</p>
        <p class="tip">提示：只有角色为 admin 的用户才能访问后台管理系统</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { userApi } from '../api'

export default {
  name: 'Login',
  components: {
    User,
    Lock
  },
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const loginFormRef = ref()
    
    const loginForm = reactive({
      username: '',
      password: ''
    })
    
    const rules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
      ]
    }
    
    const handleLogin = async () => {
      if (!loginFormRef.value) return

      try {
        await loginFormRef.value.validate()
        loading.value = true

        // 调用后端登录API
        const response = await userApi.login({
          username: loginForm.username,
          password: loginForm.password
        })

        // 检查响应结构
        if (response && response.success && response.data) {
          const userData = response.data

          // 检查用户角色是否为管理员
          if (userData.role !== 'admin') {
            ElMessage.error('您没有管理员权限，无法访问后台管理系统！')
            return
          }

          // 保存登录状态和用户信息
          localStorage.setItem('isLoggedIn', 'true')
          localStorage.setItem('username', userData.username)
          localStorage.setItem('userId', userData.id.toString())
          localStorage.setItem('userRole', userData.role)
          localStorage.setItem('userFullName', userData.fullName || userData.username)
          localStorage.setItem('userEmail', userData.email || '')

          ElMessage.success(`欢迎回来，${userData.fullName || userData.username}！`)

          // 跳转到管理页面
          router.push('/admin')
        } else {
          // 处理登录失败的情况
          const errorMessage = response?.message || '登录失败，请检查用户名和密码'
          ElMessage.error(errorMessage)
        }
      } catch (error) {
        console.error('登录错误:', error)

        // 处理不同类型的错误
        if (error.response) {
          // 服务器返回错误状态码
          const status = error.response.status
          const errorData = error.response.data

          if (status === 401) {
            ElMessage.error('用户名或密码错误！')
          } else if (status === 403) {
            ElMessage.error('您没有管理员权限！')
          } else if (status === 500) {
            ElMessage.error('服务器内部错误，请稍后重试！')
          } else {
            ElMessage.error(errorData?.message || '登录失败，请重试！')
          }
        } else if (error.request) {
          // 网络错误
          ElMessage.error('网络连接失败，请检查网络设置！')
        } else {
          // 其他错误
          ElMessage.error('登录失败，请重试！')
        }
      } finally {
        loading.value = false
      }
    }
    
    return {
      loginForm,
      rules,
      loading,
      loginFormRef,
      handleLogin
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-box {
  width: 100%;
  max-width: 400px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.login-header {
  text-align: center;
  padding: 40px 30px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.login-header h2 {
  margin: 0 0 10px;
  font-size: 28px;
  font-weight: 600;
}

.login-header p {
  margin: 0;
  font-size: 16px;
  opacity: 0.9;
}

.login-form {
  padding: 30px;
}

.login-button {
  width: 100%;
  height: 45px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 6px;
}

.login-footer {
  text-align: center;
  padding: 0 30px 30px;
  color: #666;
  font-size: 14px;
}

.login-footer p {
  margin: 0 0 10px 0;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #e9ecef;
}

.login-footer p:last-child {
  margin-bottom: 0;
}

.login-footer .tip {
  font-size: 12px;
  color: #999;
  background: #fff3cd;
  border: 1px solid #ffeaa7;
  padding: 10px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-container {
    padding: 10px;
  }
  
  .login-box {
    margin: 0;
  }
  
  .login-header {
    padding: 30px 20px 15px;
  }
  
  .login-header h2 {
    font-size: 24px;
  }
  
  .login-form {
    padding: 20px;
  }
  
  .login-footer {
    padding: 0 20px 20px;
  }
}
</style>
