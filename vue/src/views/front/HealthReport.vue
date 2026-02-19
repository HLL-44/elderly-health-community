<template>
  <div class="health-report">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="header-text">我的健康报告</span>
          <el-button
            type="primary"
            :loading="generating"
            :disabled="!data.records.length"
            @click="generateReport"
          >生成分析报告</el-button>
        </div>
      </template>

      <!-- 报告列表 -->
      <div class="report-list">
        <el-table :data="reports" stripe style="width: 100%">
          <el-table-column prop="recordTime" label="生成时间" width="180">
            <template #default="scope">
              {{ formatDate(scope.row.recordTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="reportContent" label="报告内容" show-overflow-tooltip>
            <template #default="scope">
              {{ scope.row.reportContent.substring(0, 50) + '...' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button link type="primary" @click="showReportDetail(scope.row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 报告详情对话框 -->
      <el-dialog
        v-model="dialogVisible"
        title="健康报告详情"
        width="60%"
      >
        <div class="report-detail" v-if="currentReport">
          <div class="report-time">生成时间：{{ formatDate(currentReport.recordTime) }}</div>
          <div class="report-content">{{ currentReport.reportContent }}</div>
        </div>
      </el-dialog>

      <!-- 图表区域 -->
      <div class="charts-container">
        <div class="chart-item">
          <div ref="bloodPressureChart" style="width: 100%; height: 300px"></div>
        </div>
        <div class="chart-item">
          <div ref="bloodSugarChart" style="width: 100%; height: 300px"></div>
        </div>
        <div class="chart-item">
          <div ref="heartRateChart" style="width: 100%; height: 300px"></div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, onUnmounted } from 'vue'
import request from '@/utils/request'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'

const bloodPressureChart = ref(null)
const bloodSugarChart = ref(null)
const heartRateChart = ref(null)
const reports = ref([])
const dialogVisible = ref(false)
const currentReport = ref(null)
const generating = ref(false)
const POLL_INTERVAL = 4000
const MAX_POLL_ATTEMPTS = 20
const ALERT_EVENT = 'xm-health-alert'
const ALERT_STORAGE_KEY = 'xm-health-alert'
const polling = reactive({
  timer: null,
  attempts: 0,
  jobId: null
})

const data = reactive({
  records: [],
  dates: [],
  bloodPressureHigh: [],
  bloodPressureLow: [],
  bloodSugar: [],
  heartRate: []
})

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
}

// 显示报告详情
const showReportDetail = (report) => {
  currentReport.value = report;
  dialogVisible.value = true;
}

// 加载所有报告
const loadReports = async () => {
  try {
    const userId = JSON.parse(localStorage.getItem('xm-user')).id;
    const res = await request.get('/health-record/getAllReports', {
      params: { userId }
    });
    if (res.code === '200') {
      reports.value = res.data || [];
    }
  } catch (error) {
    console.error('加载报告失败:', error);
  }
}

// 初始化图表
const initCharts = () => {
  // 血压图表
  const bpChart = echarts.init(bloodPressureChart.value)
  bpChart.setOption({
    title: { text: '血压趋势' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['收缩压', '舒张压'] },
    xAxis: { type: 'category', data: data.dates },
    yAxis: { type: 'value', name: 'mmHg' },
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: data.bloodPressureHigh,
        itemStyle: { color: '#FF4949' }
      },
      {
        name: '舒张压',
        type: 'line',
        data: data.bloodPressureLow,
        itemStyle: { color: '#13CE66' }
      }
    ]
  })

  // 血糖图表
  const bsChart = echarts.init(bloodSugarChart.value)
  bsChart.setOption({
    title: { text: '血糖趋势' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.dates },
    yAxis: { type: 'value', name: 'mmol/L' },
    series: [{
      data: data.bloodSugar,
      type: 'line',
      itemStyle: { color: '#409EFF' }
    }]
  })

  // 心率图表
  const hrChart = echarts.init(heartRateChart.value)
  hrChart.setOption({
    title: { text: '心率趋势' },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.dates },
    yAxis: { type: 'value', name: '次/分' },
    series: [{
      data: data.heartRate,
      type: 'line',
      itemStyle: { color: '#F7BA2A' }
    }]
  })

  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    bpChart.resize()
    bsChart.resize()
    hrChart.resize()
  })
}

// 加载数据
const loadData = async () => {
  try {
    const userId = JSON.parse(localStorage.getItem('xm-user')).id
    const res = await request.get('/health-record/selectByUserId', {
      params: { userId }
    })
    if (res.code === '200') {
      data.records = res.data
      // 处理数据
      data.dates = res.data.map(item => item.recordTime.substring(0, 10))
      data.bloodPressureHigh = res.data.map(item => item.bloodPressureHigh)
      data.bloodPressureLow = res.data.map(item => item.bloodPressureLow)
      data.bloodSugar = res.data.map(item => item.bloodSugar)
      data.heartRate = res.data.map(item => item.heartRate)
      // 初始化图表
      initCharts()
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

// 生成AI分析报告
const clearPolling = () => {
  if (polling.timer) {
    clearTimeout(polling.timer)
    polling.timer = null
  }
  polling.attempts = 0
  polling.jobId = null
}

const broadcastGlobalAlert = (payload) => {
  const detail = {
    title: '健康预警',
    message: payload.message,
    anomalies: payload.anomalies || [],
    appointment: payload.autoAppointment || null,
    helpMessage: payload.helpMessage || '',
    timestamp: Date.now()
  }
  window.dispatchEvent(new CustomEvent(ALERT_EVENT, { detail }))
  localStorage.setItem(ALERT_STORAGE_KEY, JSON.stringify(detail))
}

const handleGenerationResult = async (payload) => {
  if (!payload) {
    ElMessage.info('报告生成完成，请稍后查看列表')
    return
  }

  ElMessage.success(payload.message || '报告生成成功')

  if (payload.anomalyDetected) {
    const anomalies = (payload.anomalies || []).join('\n')
    let alertMsg = anomalies ? `检测到异常指标：\n${anomalies}` : '检测到多项健康数据异常'
    if (payload.autoAppointment) {
      const appt = payload.autoAppointment
      const apptTime = appt.appointmentTime ? formatDate(appt.appointmentTime) : '请关注通知'
      alertMsg += `\n\n系统已自动为您挂号：\n- 服务类型：${appt.serviceType || '门诊'}\n- 就诊时间：${apptTime}`
    }
    if (payload.helpMessage) {
      alertMsg += `\n\n${payload.helpMessage}`
    }

    broadcastGlobalAlert(payload)
    await ElMessageBox.alert(alertMsg, '健康预警', { type: 'warning' })
  }
}

const scheduleNextPoll = (jobId, pollFn) => {
  if (polling.attempts >= MAX_POLL_ATTEMPTS) {
    clearPolling()
    generating.value = false
    ElMessage.warning('生成任务仍在执行，请稍后手动刷新')
    return
  }
  polling.attempts += 1
  polling.timer = setTimeout(pollFn, POLL_INTERVAL)
}

const pollJobStatus = (jobId) => {
  const poll = async () => {
    try {
      const res = await request.get('/health-record/generateReport/status', { params: { jobId } })
      if (res.code === '200') {
        const status = res.data || {}
        const state = status.state
        if (state === 'SUCCESS') {
          clearPolling()
          generating.value = false
          await handleGenerationResult(status.result)
          await loadReports()
          return
        }
        if (state === 'FAILED') {
          clearPolling()
          generating.value = false
          ElMessage.error(status.message || '报告生成失败')
          return
        }
        scheduleNextPoll(jobId, poll)
      } else {
        scheduleNextPoll(jobId, poll)
      }
    } catch (error) {
      console.error('轮询生成状态失败:', error)
      scheduleNextPoll(jobId, poll)
    }
  }

  clearPolling()
  polling.jobId = jobId
  polling.attempts = 0
  poll()
}

const generateReport = async () => {
  if (data.records.length === 0 || generating.value) {
    return
  }

  try {
    generating.value = true
    const userId = JSON.parse(localStorage.getItem('xm-user')).id
    const res = await request.get('/health-record/generateReport', { params: { userId } })
    if (res.code === '200') {
      const payload = res.data || {}
      if (!payload.jobId) {
        throw new Error('任务ID为空')
      }
      if (payload.message) {
        ElMessage.success(payload.message)
      }
      pollJobStatus(payload.jobId)
    } else {
      throw new Error(res.msg || '生成任务提交失败')
    }
  } catch (error) {
    console.error('生成报告失败:', error)
    generating.value = false
    ElMessage.error(error.message || '生成报告失败，请稍后重试')
  }
}

onUnmounted(() => {
  clearPolling()
})

onMounted(() => {
  loadData()
  loadReports()
})
</script>

<style scoped>
.health-report {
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

.report-list {
  margin-bottom: 30px;
}

.report-detail {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 4px;
}

.report-time {
  color: #666;
  margin-bottom: 15px;
  font-size: 14px;
}

.report-content {
  white-space: pre-line;
  line-height: 1.6;
}

.charts-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 20px;
}

.chart-item {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style> 