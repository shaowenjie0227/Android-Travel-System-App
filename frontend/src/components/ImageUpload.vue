<template>
  <div class="image-upload">
    <el-upload
      class="image-uploader"
      action="#"
      :auto-upload="false"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-change="handleFileChange"
      accept="image/*"
      :disabled="uploading"
    >
      <div v-if="imageUrl" class="image-preview">
        <img :src="getFullImageUrl(imageUrl)" class="uploaded-image" />
        <div class="image-overlay">
          <el-icon class="upload-icon"><Plus /></el-icon>
          <span>重新上传</span>
        </div>
      </div>
      <div v-else class="upload-placeholder">
        <el-icon class="upload-icon" v-if="!uploading"><Plus /></el-icon>
        <el-icon class="upload-icon uploading" v-else><Loading /></el-icon>
        <div class="upload-text">{{ uploading ? '上传中...' : '点击上传图片' }}</div>
        <div class="upload-hint" v-if="!uploading">支持 jpg, png, gif 格式，大小不超过 5MB</div>
      </div>
    </el-upload>
    
    <div v-if="imageUrl" class="image-actions">
      <el-button size="small" @click="previewImage">预览</el-button>
      <el-button size="small" type="danger" @click="removeImage">删除</el-button>
    </div>
    
    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="60%">
      <div class="preview-container">
        <img :src="getFullImageUrl(imageUrl)" class="preview-image" />
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Loading } from '@element-plus/icons-vue'
import { uploadApi } from '../api'

export default {
  name: 'ImageUpload',
  components: {
    Plus,
    Loading
  },
  props: {
    modelValue: {
      type: String,
      default: ''
    }
  },
  emits: ['update:modelValue'],
  setup(props, { emit }) {
    const imageUrl = ref(props.modelValue)
    const previewVisible = ref(false)
    const uploading = ref(false)
    
    // 监听外部值变化
    watch(() => props.modelValue, (newValue) => {
      imageUrl.value = newValue
    })
    
    // 监听内部值变化，向外发射
    watch(imageUrl, (newValue) => {
      emit('update:modelValue', newValue)
    })
    
    const beforeUpload = (file) => {
      // 检查文件类型
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        ElMessage.error('只能上传图片文件!')
        return false
      }

      // 检查文件大小
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        ElMessage.error('图片大小不能超过 5MB!')
        return false
      }

      return true
    }

    const handleFileChange = async (file) => {
      if (!beforeUpload(file.raw)) {
        return
      }

      uploading.value = true

      try {
        const response = await uploadApi.uploadImage(file.raw)
        const data = response.data || response

        if (data && data.success) {
          imageUrl.value = data.url
          ElMessage.success(data.message || '图片上传成功!')
        } else {
          ElMessage.error(data?.message || '上传失败')
        }
      } catch (error) {
        if (error.response) {
          ElMessage.error(`上传失败: ${error.response.data?.message || error.response.statusText}`)
        } else if (error.request) {
          ElMessage.error('无法连接到服务器，请检查后端服务是否启动')
        } else {
          ElMessage.error('图片上传失败: ' + error.message)
        }
      } finally {
        uploading.value = false
      }
    }
    
    const previewImage = () => {
      previewVisible.value = true
    }
    
    const removeImage = async () => {
      try {
        if (imageUrl.value) {
          // 如果是我们服务器上的图片，尝试删除
          if (imageUrl.value.startsWith('/api/files/images/')) {
            const filename = imageUrl.value.split('/').pop()
            await uploadApi.deleteImage(filename)
          }
        }
        imageUrl.value = ''
        ElMessage.success('图片删除成功!')
      } catch (error) {
        console.error('删除图片失败:', error)
        // 即使删除失败，也清空显示
        imageUrl.value = ''
        ElMessage.warning('图片已从表单中移除')
      }
    }

    // 获取完整的图片URL用于显示
    const getFullImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return `http://localhost:8080${url}`
    }

    return {
      imageUrl,
      previewVisible,
      uploading,
      beforeUpload,
      handleFileChange,
      previewImage,
      removeImage,
      getFullImageUrl
    }
  }
}
</script>

<style scoped>
.image-upload {
  display: inline-block;
}

.image-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.image-uploader:hover {
  border-color: #409EFF;
}

.upload-placeholder {
  width: 200px;
  height: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #fafafa;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 16px;
}

.upload-text {
  color: #606266;
  font-size: 14px;
  margin-bottom: 8px;
}

.upload-hint {
  color: #909399;
  font-size: 12px;
  text-align: center;
  line-height: 1.4;
}

.image-preview {
  position: relative;
  width: 200px;
  height: 200px;
}

.uploaded-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: white;
}

.image-preview:hover .image-overlay {
  opacity: 1;
}

.image-overlay .upload-icon {
  color: white;
  margin-bottom: 8px;
}

.image-overlay span {
  font-size: 14px;
}

.image-actions {
  margin-top: 10px;
  text-align: center;
}

.preview-container {
  text-align: center;
}

.preview-image {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
}

.uploading {
  animation: rotate 2s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
