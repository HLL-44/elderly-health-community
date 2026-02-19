<template>
  <div class="password">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="header-text">修改密码</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref()

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const user = JSON.parse(localStorage.getItem('xm-user'))
      const params = {
        id: user.id,
        username: user.username,
        password: form.oldPassword,
        newPassword: form.newPassword,
        role: user.role
      }
      request.put('/updatePassword', params).then(res => {
        if (res.code === '200') {
          ElMessage.success('密码修改成功，请重新登录')
          localStorage.removeItem('xm-user')
          router.push('/login')
        } else {
          ElMessage.error(res.msg || '密码修改失败')
        }
      })
    }
  })
}
</script>

<style scoped>
.password {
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

.el-form {
  max-width: 500px;
  margin: 0 auto;
}
</style> 