<template>
  <div class="activity-page">
    <!-- 搜索区域 -->
    <div class="search-area">
      <el-input v-model="data.searchParams.title" placeholder="活动标题" clearable style="width: 200px" />
      <el-select v-model="data.searchParams.status" placeholder="活动状态" clearable style="width: 200px">
        <el-option :value="1" label="报名中" />
        <el-option :value="2" label="进行中" />
        <el-option :value="3" label="已结束" />
      </el-select>
      <div class="search-buttons">
        <el-button type="primary" @click="loadData">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </div>

    <!-- 活动列表 -->
    <div class="activity-list">
      <el-row :gutter="20">
        <el-col :span="8" v-for="activity in data.activities" :key="activity.id">
          <el-card class="activity-card" :body-style="{ padding: '0px' }">
            <img :src="activity.cover" class="activity-image">
            <div class="activity-info">
              <h3>{{ activity.title }}</h3>
              <p class="activity-desc">{{ activity.content }}</p>
              <div class="activity-meta">
                <p class="activity-admin">
                  <el-icon><User /></el-icon>
                  <span>负责人：{{ activity.adminName }}</span>
                </p>
                <p class="activity-time">
                  <el-icon><Calendar /></el-icon>
                  <span>开始时间：{{ formatDateTime(activity.startTime) }}</span>
                </p>
                <p class="activity-time">
                  <el-icon><Calendar /></el-icon>
                  <span>结束时间：{{ formatDateTime(activity.endTime) }}</span>
                </p>
                <p class="activity-location">
                  <el-icon><Location /></el-icon>
                  <span>活动地点：{{ activity.location }}</span>
                </p>
                <p class="activity-status">
                  <el-tag :type="getStatusType(activity.status)">{{ getStatusText(activity.status) }}</el-tag>
                </p>
              </div>
              <el-button 
                type="primary" 
                class="register-btn" 
                @click="handleRegister(activity)"
                :disabled="activity.status !== 1"
              >
                {{ getButtonText(activity.status) }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { Calendar, Location, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const data = reactive({
  searchParams: {
    title: '',
    status: null
  },
  activities: [],
  user: JSON.parse(localStorage.getItem('xm-user') || '{}')
})

// 加载活动数据
const loadData = () => {
  request.get('/community-activity/selectAll', {
    params: {
      title: data.searchParams.title,
      status: data.searchParams.status
    }
  }).then(res => {
    if (res.code === '200') {
      data.activities = res.data || []
    }
  })
}

// 重置搜索
const resetSearch = () => {
  data.searchParams.title = ''
  data.searchParams.status = null
  loadData()
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString()
}

// 获取状态类型
const getStatusType = (status) => {
  switch (status) {
    case 0: return 'danger'  // 已取消
    case 1: return 'success' // 报名中
    case 2: return 'info'    // 已结束
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 0: return '已取消'
    case 1: return '报名中'
    case 2: return '已结束'
    default: return '未知'
  }
}

// 获取按钮文本
const getButtonText = (status) => {
  switch (status) {
    case 0: return '活动已取消'
    case 1: return '立即报名'
    case 2: return '活动已结束'
    default: return '未知状态'
  }
}

// 处理报名
const handleRegister = (activity) => {
  if (!data.user.id) {
    ElMessage.warning('请先登录')
    return
  }
  
  // 先检查是否已经报名
  request.get('/activity-registration/check', {
    params: {
      activityId: activity.id,
      userId: data.user.id
    }
  }).then(res => {
    if (res.code === '200') {
      if (res.data) {
        ElMessage.warning('您已经报名过该活动了')
      } else {
        // 未报名，执行报名操作
        request.post('/activity-registration/add', {
          activityId: activity.id,
          userId: data.user.id
        }).then(res => {
          if (res.code === '200') {
            ElMessage.success('报名成功')
          } else {
            ElMessage.error(res.msg || '报名失败')
          }
        })
      }
    }
  })
}

// 页面加载时获取数据
loadData()
</script>

<style scoped>
.activity-page {
  padding: 20px;
}

.search-area {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.search-buttons {
  display: flex;
  gap: 10px;
}

.activity-list {
  margin-bottom: 20px;
}

.activity-card {
  margin-bottom: 20px;
  transition: all 0.3s;
}

.activity-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0,0,0,0.1);
}

.activity-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.activity-info {
  padding: 20px;
}

.activity-info h3 {
  margin: 0 0 10px;
  font-size: 18px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.activity-desc {
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-meta {
  margin-bottom: 15px;
}

.activity-admin,
.activity-time,
.activity-location {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 5px;
}

.activity-status {
  margin-top: 10px;
}

.register-btn {
  width: 100%;
  margin-top: 10px;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .el-col {
    width: 50%;
  }
}

@media (max-width: 768px) {
  .search-area {
    flex-direction: column;
  }
  
  .el-col {
    width: 100%;
  }
  
  .el-input,
  .el-select {
    width: 100% !important;
  }
}
</style> 