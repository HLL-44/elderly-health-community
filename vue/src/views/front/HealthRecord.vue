<template>
  <div class="health-record-page">
    <!-- 健康数据录入表单 -->
    <div class="form-card">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>健康数据记录</span>
            <el-button type="primary" @click="handleSubmit">保存记录</el-button>
          </div>
        </template>
        <el-form :model="data.form" label-width="120px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="收缩压(mmHg)">
                <el-input-number v-model="data.form.bloodPressureHigh" :min="0" :max="300" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="舒张压(mmHg)">
                <el-input-number v-model="data.form.bloodPressureLow" :min="0" :max="200" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="血糖值(mmol/L)">
                <el-input-number v-model="data.form.bloodSugar" :min="0" :max="30" :precision="2" :step="0.1" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="心率(次/分)">
                <el-input-number v-model="data.form.heartRate" :min="0" :max="220" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="记录时间">
            <el-date-picker
              v-model="data.form.recordTime"
              type="datetime"
              placeholder="选择日期时间"
              format="YYYY-MM-DD HH:mm:ss"
              value-format="YYYY-MM-DDTHH:mm:ss.SSSZ"
              time-zone="Asia/Shanghai"
              :default-time="new Date(2000, 1, 1, 0, 0, 0)"
            />
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              v-model="data.form.note"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息"
            />
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 最近记录展示 -->
    <div class="history-card">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>历史记录</span>
            <el-button type="primary" link @click="loadData">刷新</el-button>
          </div>
        </template>
        <el-table :data="data.records" stripe style="width: 100%">
          <el-table-column prop="recordTime" label="记录时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.recordTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="bloodPressureHigh" label="收缩压" width="100">
            <template #default="scope">
              {{ scope.row.bloodPressureHigh }} mmHg
            </template>
          </el-table-column>
          <el-table-column prop="bloodPressureLow" label="舒张压" width="100">
            <template #default="scope">
              {{ scope.row.bloodPressureLow }} mmHg
            </template>
          </el-table-column>
          <el-table-column prop="bloodSugar" label="血糖值" width="100">
            <template #default="scope">
              {{ scope.row.bloodSugar }} mmol/L
            </template>
          </el-table-column>
          <el-table-column prop="heartRate" label="心率" width="100">
            <template #default="scope">
              {{ scope.row.heartRate }} 次/分
            </template>
          </el-table-column>
          <el-table-column prop="note" label="备注" />
          <el-table-column label="操作" width="150" align="center">
            <template #default="scope">
              <el-button type="danger" link @click="handleDelete(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  form: {
    userId: null,
    bloodPressureHigh: null,
    bloodPressureLow: null,
    bloodSugar: null,
    heartRate: null,
    recordTime: new Date().toISOString(),
    note: ''
  },
  records: []
})

// 加载历史记录
const loadData = () => {
  if (!data.user.id) {
    ElMessage.warning('请先登录')
    return
  }
  request.get('/health-record/selectAll', {
    params: {
      userId: data.user.id
    }
  }).then(res => {
    if (res.code === '200') {
      data.records = res.data || []
    }
  })
}

// 提交记录
const handleSubmit = () => {
  if (!data.user.id) {
    ElMessage.warning('请先登录')
    return
  }

  // 表单验证
  if (!data.form.bloodPressureHigh || !data.form.bloodPressureLow) {
    ElMessage.warning('请输入血压数据')
    return
  }
  if (!data.form.heartRate) {
    ElMessage.warning('请输入心率数据')
    return
  }
  if (!data.form.recordTime) {
    ElMessage.warning('请选择记录时间')
    return
  }

  const submitData = {
    ...data.form,
    userId: data.user.id
  }

  // 提交数据
  request.post('/health-record/add', submitData).then(res => {
    if (res.code === '200') {
      ElMessage.success('记录成功')
      // 重置表单
      data.form = {
        userId: null,
        bloodPressureHigh: null,
        bloodPressureLow: null,
        bloodSugar: null,
        heartRate: null,
        recordTime: new Date().toISOString(),
        note: ''
      }
      // 刷新数据
      loadData()
    }
  })
}

// 删除记录
const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除这条记录吗？', '提示', {
    type: 'warning'
  }).then(() => {
    request.delete('/health-record/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadData()
      }
    })
  })
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString()
}

// 页面加载时获取数据
onMounted(() => {
  if (data.user.id) {
    loadData()
  }
})
</script>

<style scoped>
.health-record-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.form-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-form-item {
  margin-bottom: 20px;
}

.history-card {
  margin-top: 20px;
}

@media (max-width: 768px) {
  .el-col {
    width: 100% !important;
  }
}
</style> 