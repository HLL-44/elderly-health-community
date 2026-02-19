<template>
  <div>
    <div class="front-header">
      <div class="front-header-left">
        <img src="@/assets/imgs/logo.png" alt="">
        <span class="system-title">智慧养老服务系统</span>
      </div>
      <div class="front-header-center">
        <el-menu :default-active="router.currentRoute.value.path" router mode="horizontal" class="orange-theme-menu">
          <el-menu-item index="/front/home">首页</el-menu-item>
          <el-menu-item index="/front/activity">社区活动</el-menu-item>
          <el-menu-item index="/front/forum">论坛交流</el-menu-item>
          <el-menu-item index="/front/health-record">健康记录</el-menu-item>
          <el-menu-item index="/front/service-org">服务机构</el-menu-item>
          
          <el-sub-menu index="notice" class="notice-menu">
            <template #title>
              <el-badge is-dot :hidden="!data.noticeData.length">
                <div class="notice-title">
                  <el-icon><Bell /></el-icon>
                  <span>公告</span>
                </div>
              </el-badge>
            </template>
            <div class="notice-dropdown">
              <div v-if="data.noticeData.length === 0" class="empty-notice">
                暂无公告
              </div>
              <div v-else class="notice-list">
                <div v-for="(notice, index) in data.noticeData" :key="index" class="notice-item">
                  <div class="notice-content">{{ notice.content }}</div>
                  <div class="notice-time" v-if="notice.createTime">{{ notice.createTime }}</div>
                </div>
              </div>
            </div>
          </el-sub-menu>
        </el-menu>
      </div>
      <div class="front-header-right">
        <div v-if="!data.user.id">
          <el-button type="primary" @click="router.push('/login')">登录</el-button>
          <el-button @click="router.push('/register')">注册</el-button>
        </div>
        <div v-else>
          <el-dropdown style="cursor: pointer; height: 60px">
            <div style="display: flex; align-items: center">
              <img style="width: 40px; height: 40px; border-radius: 50%;" :src="data.user.avatar || '@/assets/imgs/avatar.png'" alt="">
              <span style="margin-left: 5px;">{{ data.user.name }}</span>
              <el-icon><arrow-down /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/front/person')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/front/health-report')">我的健康报告</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/front/appointment-record')">我的预约记录</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/front/service-record')">我的服务记录</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/front/activity-record')">我的活动报名记录</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/front/password')">修改密码</el-dropdown-item>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>
    <div class="main-body">
      <RouterView @updateUser="updateUser" />
      <Footer />
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, ArrowDown } from '@element-plus/icons-vue'
import request from '@/utils/request'
import Footer from '@/components/Footer.vue'

const router = useRouter()

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  noticeData: []
})

const logout = () => {
  localStorage.removeItem('xm-user')
  router.push('/login')
}

const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('xm-user') || '{}')
}

const loadNotice = () => {
  request.get('/notice/selectAll').then(res => {
    data.noticeData = res.data || []
  })
}

loadNotice()
</script>

<style scoped>
@import "@/assets/css/front.css";

.front-header {
  box-shadow: 0 2px 10px rgba(255, 125, 0, 0.1);
}

.system-title {
  color: #333;
  font-size: 20px;
  font-weight: bold;
  margin-left: 10px;
}

.orange-theme-menu.el-menu--horizontal .el-menu-item {
  color: #333 !important;
  background-color: white !important;
  transition: all 0.3s;
}

.orange-theme-menu.el-menu--horizontal .el-menu-item:not(.is-active):hover {
  background-color: white !important;
  color: #ff7d00 !important;
  border-bottom: 2px solid #ff7d00;
}

.orange-theme-menu.el-menu--horizontal .is-active {
  border: none;
  background-color: #ff7d00 !important;
  color: white !important;
}

/* 公告菜单样式 */
.notice-menu {
  margin-left: 15px;
}

.notice-title {
  display: flex;
  align-items: center;
  gap: 5px;
}

.notice-dropdown {
  width: 300px;
  max-height: 400px;
  overflow-y: auto;
  padding: 0;
}

.empty-notice {
  padding: 20px;
  text-align: center;
  color: #999;
}

.notice-list {
  padding: 0;
}

.notice-item {
  padding: 12px 15px;
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.3s;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-item:hover {
  background-color: #fff8f0;
}

.notice-content {
  font-size: 14px;
  color: #333;
  margin-bottom: 5px;
  line-height: 1.5;
}

.notice-time {
  font-size: 12px;
  color: #999;
}

/* 按钮样式 */
.el-button--primary {
  background-color: #ff7d00;
  border-color: #ff7d00;
}

.el-button--primary:hover, .el-button--primary:focus {
  background-color: #ff9933;
  border-color: #ff9933;
}

.el-dropdown-menu__item:hover {
  background-color: #fff8f0;
  color: #ff7d00;
}

.el-dropdown-menu__item:focus {
  color: #ff7d00;
}

/* 子菜单样式 */
:deep(.el-sub-menu__title) {
  color: #333 !important;
  background-color: white !important;
  transition: all 0.3s;
}

:deep(.el-sub-menu__title:hover) {
  background-color: white !important;
  color: #ff7d00 !important;
  border-bottom: 2px solid #ff7d00;
}

:deep(.el-sub-menu.is-active .el-sub-menu__title) {
  border-bottom: 2px solid #ff7d00;
  color: #ff7d00 !important;
}
</style> 