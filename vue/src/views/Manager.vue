<template>
  <div class="manager-container">
    <div class="manager-header">
      <div class="manager-header-left">
        <img style="border-radius: 50%" src="@/assets/imgs/logo.png" alt="" />
        <div class="title">智慧养老服务系统</div>
      </div>
      <div class="manager-header-center">
        <el-breadcrumb separator-class="el-icon-arrow-right">
          <el-breadcrumb-item to="/manager/home">首页</el-breadcrumb-item>
          <el-breadcrumb-item>{{
            router.currentRoute.value.meta.name
          }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="manager-header-right">
        <el-dropdown style="cursor: pointer">
          <div style="padding-right: 20px; display: flex; align-items: center">
            <img
              v-if="data.user.avatar"
              :src="data.user?.avatar"
              alt=""
              style="
                width: 40px;
                height: 40px;
                display: block;
                border-radius: 50%;
              "
            />
            <img
              v-else
              src="@/assets/imgs/avatar.png"
              alt=""
              style="
                width: 40px;
                height: 40px;
                display: block;
                border-radius: 50%;
              "
            />
            <span style="margin-left: 5px">{{ data.user?.name }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click.native="goToPerson"
                >个人资料</el-dropdown-item
              >
              <el-dropdown-item @click.native="router.push('/manager/password')"
                >修改密码</el-dropdown-item
              >
              <el-dropdown-item @click.native="logout"
                >退出登录</el-dropdown-item
              >
            </el-dropdown-menu>
          </template>
        </el-dropdown>

        <!-- 添加通知图标 -->
        <el-badge
          :value="data.notifications.length"
          :hidden="!data.notifications.length"
          class="notification-badge"
        >
          <el-popover
            placement="bottom-end"
            :width="300"
            trigger="click"
            popper-class="notification-popover"
            v-model:visible="data.notificationVisible"
          >
            <template #default>
              <div class="notification-list">
                <template v-if="data.notifications.length">
                  <div
                    v-for="(item, index) in data.notifications"
                    :key="index"
                    class="notification-item"
                  >
                    <div class="notification-title">{{ item.title }}</div>
                    <div class="notification-content">{{ item.content }}</div>
                    <div class="notification-footer">
                      <el-button type="text" @click="removeNotification(index)"
                        >关闭</el-button
                      >
                    </div>
                  </div>
                </template>
                <div v-else class="no-notification">暂无通知</div>
              </div>
            </template>
            <template #reference>
              <el-icon class="notification-icon"><Bell /></el-icon>
            </template>
          </el-popover>
        </el-badge>
      </div>
    </div>

    <div style="display: flex">
      <div class="manager-main-left">
        <el-menu
          :default-active="router.currentRoute.value.path"
          :default-openeds="['info', 'user', 'sys']"
          router
        >
          <el-menu-item index="/manager/home">
            <el-icon><home-filled /></el-icon><span>系统首页</span>
          </el-menu-item>

          <!-- 管理员菜单 -->
          <template v-if="data.user.role === 'admin'">

            <el-sub-menu index="user">
              <template #title>
                <el-icon><UserFilled /></el-icon><span>用户信息</span>
              </template>
              <el-menu-item index="/manager/admin">管理员</el-menu-item>
              <el-menu-item index="/manager/user">用户</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="health">
              <template #title>
                <el-icon><FirstAidKit /></el-icon><span>健康管理</span>
              </template>
              <el-menu-item index="/manager/health-record">健康记录</el-menu-item>
              <el-menu-item index="/manager/health-report">健康报告</el-menu-item>
              <el-menu-item index="/manager/appointment">预约管理</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="activity">
              <template #title>
                <el-icon><Calendar /></el-icon><span>活动管理</span>
              </template>
              <el-menu-item index="/manager/community-activity">社区活动</el-menu-item>
              <el-menu-item index="/manager/activity-registration">活动报名</el-menu-item>
              <el-menu-item index="/manager/notice">公告管理</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="org">
              <template #title>
                <el-icon><House /></el-icon><span>机构管理</span>
              </template>
              <el-menu-item index="/manager/service-org">服务机构</el-menu-item>
              <el-menu-item index="/manager/service-order">服务订单</el-menu-item>
            </el-sub-menu>

            <el-sub-menu index="forum">
              <template #title>
                <el-icon><ChatDotRound /></el-icon><span>论坛管理</span>
              </template>
              <el-menu-item index="/manager/forum">帖子管理</el-menu-item>
            </el-sub-menu>

          </template>

          <!-- 普通用户菜单 -->
          <template v-if="data.user.role === 'user'">

          </template>

          <!-- 系统管理菜单对所有用户可见 -->
          <el-sub-menu index="sys">
            <template #title>
              <el-icon><Setting /></el-icon><span>系统管理</span>
            </template>
            <el-menu-item index="/manager/password">修改密码</el-menu-item>
            <el-menu-item @click="logout">退出登录</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>

      <div class="manager-main-right">
        <router-view @updateUser="updateUser" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { HomeFilled, UserFilled, Bell, ShoppingCart, FirstAidKit, Calendar, Setting, House, ChatDotRound } from "@element-plus/icons-vue";
import { reactive, onMounted } from "vue";
import router from "@/router";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
  notifications: [],
  notificationVisible: false,
});
const goToPerson = () => {
  if (data.user.role === "admin") {
    router.push("/manager/pAdmin");
  }
  if (data.user.role === "user") {
    router.push("/manager/pUser");
  }

};
const logout = () => {
  localStorage.removeItem("xm-user");
  router.push("/login");
};

const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem("xm-user") || "{}"); // 重新获取下用户的最新信息
};

// 移除通知
const removeNotification = (index) => {
  data.notifications.splice(index, 1);
};

// 添加通知
const addNotification = (notification) => {
  data.notifications.push(notification);
};

// 监听WebSocket消息
onMounted(() => {
  if (data.user.role === "dispatcher") {
    const ws = new WebSocket("ws://localhost:9090/ws/notification");
    ws.onmessage = (event) => {
      const notification = JSON.parse(event.data);
      if (notification.role === "dispatcher") {
        addNotification(notification);
      }
    };
  }
});
</script>

<style scoped>
@import "@/assets/css/manager.css";

.notification-badge {
  margin-right: 20px;
}

.notification-icon {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.notification-list {
  max-height: 400px;
  overflow-y: auto;
}

.notification-item {
  padding: 12px;
  border-bottom: 1px solid #eee;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-title {
  font-weight: bold;
  margin-bottom: 8px;
  color: #f56c6c;
}

.notification-content {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.notification-footer {
  text-align: right;
}

.no-notification {
  text-align: center;
  padding: 20px;
  color: #909399;
}
</style>
