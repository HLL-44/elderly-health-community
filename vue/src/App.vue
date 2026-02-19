<template>
    <RouterView />
  </template>
  
<script setup>
import { onMounted, onUnmounted } from 'vue'
import { ElNotification } from 'element-plus'

const ALERT_EVENT = 'xm-health-alert'
const ALERT_STORAGE_KEY = 'xm-health-alert'

const formatAlertMessage = (detail = {}) => {
  const anomalies = Array.isArray(detail.anomalies) ? detail.anomalies : []
  const lines = []
  if (anomalies.length) {
    lines.push(anomalies.join('\n'))
  }
  if (detail.appointment) {
    lines.push(
      `系统已自动挂号：${detail.appointment.serviceType || '门诊'} / ${detail.appointment.appointmentTime || '请关注通知'}`
    )
  }
  if (detail.helpMessage) {
    lines.push(detail.helpMessage)
  }
  return lines.join('\n') || detail.message || '检测到健康异常'
}

const showAlertNotification = (detail = {}) => {
  ElNotification({
    title: detail.title || '健康预警',
    message: formatAlertMessage(detail),
    type: 'warning',
    duration: 0,
    position: 'bottom-right',
    showClose: true
  })
}

const handleAlertEvent = (event) => {
  showAlertNotification(event.detail)
}

const handleStorageEvent = (event) => {
  if (event.key !== ALERT_STORAGE_KEY || !event.newValue) {
    return
  }
  try {
    const payload = JSON.parse(event.newValue)
    showAlertNotification(payload)
  } catch (e) {
    // ignore malformed payload
  }
}

onMounted(() => {
  window.addEventListener(ALERT_EVENT, handleAlertEvent)
  window.addEventListener('storage', handleStorageEvent)
})

onUnmounted(() => {
  window.removeEventListener(ALERT_EVENT, handleAlertEvent)
  window.removeEventListener('storage', handleStorageEvent)
})
</script>