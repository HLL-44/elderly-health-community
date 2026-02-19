<template>
  <div class="person">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="header-text">个人中心</span>
        </div>
      </template>

      <el-form :model="form" label-width="100px">
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            action="http://localhost:9090/files/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
          >
            <img v-if="form.avatar" :src="form.avatar" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const form = reactive({
  id: '',
  username: '',
  name: '',
  phone: '',
  email: '',
  address: '',
  avatar: ''
})

const loadData = () => {
  const user = JSON.parse(localStorage.getItem('xm-user') || '{}')
  Object.assign(form, user)
}

const handleAvatarSuccess = (res) => {
  form.avatar = res.data
}

const save = () => {
  request.put('/user/update', form).then(res => {
    ElMessage.success('保存成功')
    localStorage.setItem('xm-user', JSON.stringify(form))
    // 通知父组件更新用户信息
    emit('updateUser')
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.person {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-text {
  font-size: 18px;
  font-weight: bold;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
}
</style> 