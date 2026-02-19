<template>
  <div class="front-home">
    <!-- 轮播图 -->
    <div class="banner">
      <el-carousel height="400px">
        <el-carousel-item v-for="(item, index) in data.banners" :key="index">
          <img :src="item.imageUrl" :alt="item.title" class="banner-img">
          <div class="banner-text">
            <h2>{{ item.title }}</h2>
            <p>{{ item.description }}</p>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 健康数据 -->
    <div class="card health-data">
      <div class="emergency-help">
        <h2>紧急求助</h2>
        <p>遇到紧急情况，请点击右侧按钮寻呼帮助</p>
        <el-button type="danger" class="help-btn" @click="handleEmergencyHelp">
          <el-icon><Phone /></el-icon>
          一键求助
        </el-button>
      </div>
      <div class="health-indicators">
        <div class="indicator">
          <h3>血压</h3>
          <div class="value">{{ data.healthRecord.bloodPressureHigh }}/{{ data.healthRecord.bloodPressureLow }}</div>
          <div :class="['status', getHealthStatus('bloodPressure', `${data.healthRecord.bloodPressureHigh}/${data.healthRecord.bloodPressureLow}`).status]">
            {{ getHealthStatus('bloodPressure', `${data.healthRecord.bloodPressureHigh}/${data.healthRecord.bloodPressureLow}`).text }}
          </div>
        </div>
        <div class="indicator">
          <h3>心率</h3>
          <div class="value">{{ data.healthRecord.heartRate }} 次/分</div>
          <div :class="['status', getHealthStatus('heartRate', data.healthRecord.heartRate).status]">
            {{ getHealthStatus('heartRate', data.healthRecord.heartRate).text }}
          </div>
        </div>
        <div class="indicator">
          <h3>血糖</h3>
          <div class="value">{{ data.healthRecord.bloodSugar }} mmol/L</div>
          <div :class="['status', getHealthStatus('bloodSugar', data.healthRecord.bloodSugar).status]">
            {{ getHealthStatus('bloodSugar', data.healthRecord.bloodSugar).text }}
          </div>
        </div>
        <div class="indicator">
          <h3>最后更新</h3>
          <div class="value update-time">{{ data.healthRecord.recordTime ? formatDateTime(data.healthRecord.recordTime) : '暂无记录' }}</div>
        </div>
      </div>
    </div>

    <!-- 服务项目 -->
    <div class="card services">
      <div class="service-list">
        <div class="service-item" v-for="(service, index) in data.services" :key="index">
          <div class="service-img">
            <img :src="service.image" :alt="service.title">
          </div>
          <h3>{{ service.title }}</h3>
          <p>{{ service.desc }}</p>
        </div>
      </div>
    </div>

    <!-- 公告轮播 -->
    <div class="card notices">
      <div class="notice-header">
        <h2>最新公告</h2>
        <div class="notice-dots">
          <span 
            v-for="(_, index) in data.notices" 
            :key="index"
            :class="['dot', { active: index === data.noticePage - 1 }]"
          ></span>
        </div>
      </div>
      <div class="notice-content" v-if="data.notices.length">
        <el-icon class="notice-icon"><Calendar /></el-icon>
        <div class="notice-text">
          <span class="notice-type">{{ data.notices[data.noticePage - 1].title }}</span>
          <span class="notice-detail">{{ data.notices[data.noticePage - 1].content }}</span>
        </div>
      </div>
    </div>

    <!-- 天气显示 -->
    <div class="card weather">
      <div class="section-title">
        <h2>当地天气</h2>
        <p>实时天气信息</p>
      </div>
      <div class="weather-content">
        <iframe 
          scrolling="no" 
          src="https://widget.tianqiapi.com/?style=tg&skin=pitaya" 
          frameborder="0" 
          width="470" 
          height="40" 
          allowtransparency="true">
        </iframe>
      </div>
    </div>

    <!-- 紧急求助对话框 -->
    <el-dialog v-model="data.emergencyDialogVisible" title="紧急求助" width="500px">
      <el-form :model="data.emergencyForm" label-width="80px">
        <el-form-item label="姓名" required>
          <el-input v-model="data.emergencyForm.userName" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="电话" required>
          <el-input v-model="data.emergencyForm.phone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="地址" required>
          <el-input v-model="data.emergencyForm.address" placeholder="请输入详细地址"></el-input>
        </el-form-item>
        <el-form-item label="详细说明">
          <el-input v-model="data.emergencyForm.description" type="textarea" rows="4" placeholder="请描述紧急情况"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.emergencyDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="submitEmergencyHelp">确认求助</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onUnmounted } from 'vue'
import { Calendar, Location, FirstAidKit, Service, Bell, House, Phone } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import banner1 from '@/assets/imgs/1.jpg'
import banner2 from '@/assets/imgs/2.jpg'
import banner3 from '@/assets/imgs/3.jpg'

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  banners: [
    {
      imageUrl: banner1,
      title: '智慧养老服务系统',
      description: '为您提供全方位的养老服务解决方案'
    },
    {
      imageUrl: banner2,
      title: '健康生活',
      description: '关注健康，享受生活'
    },
    {
      imageUrl: banner3,
      title: '社区活动',
      description: '丰富多彩的社区文化生活'
    }
  ],
  services: [
    {
      title: '上门送餐',
      desc: '专业营养配餐，按时送达',
      image: 'https://ai-public.mastergo.com/ai/img_res/feafb14e0af64ad320366fb4515df1cd.jpg'
    },
    {
      title: '家政服务',
      desc: '专业保洁，贴心照料',
      image: 'https://ai-public.mastergo.com/ai/img_res/08cfccfd2f08b40759c3647edd9cc1c4.jpg'
    },
    {
      title: '健康体检',
      desc: '定期体检，预防保健',
      image: 'https://ai-public.mastergo.com/ai/img_res/49ee157a94ff6ff3a51446a004e899dd.jpg'
    },
    {
      title: '康复理疗',
      desc: '专业康复，科学指导',
      image: 'https://ai-public.mastergo.com/ai/img_res/3435e8d61c76e434ae9a7fb2a5df0312.jpg'
    }
  ],
  notices: [],
  noticePage: 1,
  healthRecord: {
    bloodPressureHigh: '--',
    bloodPressureLow: '--',
    heartRate: '--',
    bloodSugar: '--',
    recordTime: null
  },
  emergencyDialogVisible: false,
  emergencyForm: {
    userName: '',
    phone: '',
    address: '',
    description: ''
  }
})

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString()
}

// 获取最新健康记录
const loadLatestHealthRecord = () => {
  if (!data.user.id) return
  
  request.get('/health-record/latest', {
    params: {
      userId: data.user.id
    }
  }).then(res => {
    if (res.code === '200' && res.data) {
      data.healthRecord = res.data
    }
  })
}

// 自动轮播公告
let noticeTimer = null

const startNoticeRotation = () => {
  if (noticeTimer) clearInterval(noticeTimer)
  noticeTimer = setInterval(() => {
    if (data.notices.length > 0) {
      data.noticePage = data.noticePage % data.notices.length + 1
    }
  }, 3000) // 每3秒切换一次
}

// 在组件卸载时清除定时器
onUnmounted(() => {
  if (noticeTimer) clearInterval(noticeTimer)
})

// 获取公告列表
const loadNotices = () => {
  request.get('/notice/selectAll').then(res => {
    if (res.code === '200') {
      data.notices = res.data || []
      // 加载完公告后启动轮播
      startNoticeRotation()
    }
  })
}

// 判断健康指标状态
const getHealthStatus = (type, value) => {
  if (!value || value === '--') return { status: 'normal', text: '暂无数据' }
  
  switch (type) {
    case 'bloodPressure':
      const high = parseInt(value.split('/')[0])
      const low = parseInt(value.split('/')[1])
      if (high > 140 || low > 90) return { status: 'warning', text: '偏高' }
      if (high < 90 || low < 60) return { status: 'warning', text: '偏低' }
      return { status: 'normal', text: '正常' }
    case 'heartRate':
      if (value > 100) return { status: 'warning', text: '偏快' }
      if (value < 60) return { status: 'warning', text: '偏慢' }
      return { status: 'normal', text: '正常' }
    case 'bloodSugar':
      if (value > 6.1) return { status: 'warning', text: '偏高' }
      if (value < 3.9) return { status: 'warning', text: '偏低' }
      return { status: 'normal', text: '正常' }
    default:
      return { status: 'normal', text: '正常' }
  }
}

// 处理紧急求助
const handleEmergencyHelp = () => {
  if (!data.user.id) {
    ElMessage.warning('请先登录')
    return
  }
  data.emergencyForm.userName = data.user.name || ''
  data.emergencyForm.phone = data.user.phone || ''
  data.emergencyForm.address = data.user.address || ''
  data.emergencyDialogVisible = true
}

// 提交紧急求助
const submitEmergencyHelp = async () => {
  if (!data.emergencyForm.userName || !data.emergencyForm.phone || !data.emergencyForm.address) {
    ElMessage.warning('请填写必要信息')
    return
  }
  
  try {
    const res = await request.post('/emergency/help', data.emergencyForm)
    if (res.code === '200') {
      ElMessage.success('紧急求助已发送')
      data.emergencyDialogVisible = false
      // 重置表单
      data.emergencyForm = {
        userName: '',
        phone: '',
        address: '',
        description: ''
      }
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('发送失败，请稍后重试')
  }
}

// 页面加载时获取数据
loadLatestHealthRecord()
loadNotices()
</script>

<style scoped>
.front-home {
  min-height: 100vh;
}

.banner {
  margin-bottom: 40px;
}

.banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-text {
  position: absolute;
  bottom: 50px;
  left: 50px;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.banner-text h2 {
  font-size: 36px;
  margin-bottom: 10px;
}

.services {
  margin-bottom: 40px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.service-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
  margin-top: 30px;
}

.service-item {
  text-align: center;
  transition: all 0.3s;
}

.service-item:hover {
  transform: translateY(-5px);
}

.service-img {
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: 8px;
  margin-bottom: 15px;
}

.service-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.3s;
}

.service-item:hover .service-img img {
  transform: scale(1.05);
}

.service-item h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 10px;
}

.service-item p {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}

.health-data {
  margin-bottom: 40px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.emergency-help {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background-color: #f56c6c;
  color: white;
  border-radius: 8px;
  margin-bottom: 20px;
}

.emergency-help h2 {
  margin: 0;
  font-size: 24px;
}

.emergency-help p {
  margin: 0;
  color: rgba(255,255,255,0.9);
}

.help-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  padding: 12px 24px;
  background-color: white;
  color: #f56c6c;
}

.help-btn:hover {
  background-color: #f9f9f9;
}

.health-indicators {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding: 20px 0;
}

.indicator {
  text-align: center;
  padding: 20px;
  border-radius: 8px;
  background-color: #f8f9fa;
}

.indicator h3 {
  color: #606266;
  margin: 0 0 10px;
  font-size: 16px;
}

.indicator .value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.indicator .status {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
}

.indicator .status.normal {
  background-color: #e1f3d8;
  color: #67c23a;
}

.indicator .status.warning {
  background-color: #fdf6ec;
  color: #e6a23c;
}

@media (max-width: 1200px) {
  .service-list {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .emergency-help {
    flex-direction: column;
    text-align: center;
    gap: 15px;
  }
}

@media (max-width: 768px) {
  .banner-text {
    left: 20px;
    bottom: 20px;
  }

  .banner-text h2 {
    font-size: 24px;
  }

  .service-list {
    grid-template-columns: 1fr;
  }

  .health-indicators {
    grid-template-columns: 1fr;
  }
}

.notices {
  margin-bottom: 40px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.notice-header h2 {
  font-size: 18px;
  color: #303133;
  margin: 0;
}

.notice-content {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.notice-icon {
  font-size: 24px;
  color: #409eff;
}

.notice-text {
  flex: 1;
  display: flex;
  gap: 20px;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
}

.notice-type {
  color: #409eff;
  font-weight: 500;
}

.notice-detail {
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
}

@media (max-width: 768px) {
  .notice-text {
    flex-direction: column;
    gap: 5px;
  }
  
  .notice-type {
    white-space: normal;
  }
  
  .notice-detail {
    white-space: normal;
  }
}

.weather {
  margin-bottom: 40px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.weather-content {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .weather-content iframe {
    width: 100%;
  }
}

.section-title {
  text-align: center;
}

.section-title h2 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.section-title p {
  color: #909399;
  font-size: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style> 