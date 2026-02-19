<template>
  <div class="home-container">
    <!-- 欢迎信息 -->
    <div class="welcome-card">
      <div class="welcome-text">
        您好！<span class="user-name">{{ data.user?.name }}</span>
        <span class="role-tag">{{ getRoleLabel(data.user?.role) }}</span>
      </div>
      <div class="welcome-sub">欢迎使用智慧养老服务系统</div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem("xm-user") || "{}"),
});

// 获取角色标签
const getRoleLabel = (role) => {
  switch (role) {
    case "admin":
      return "系统管理员";
    case "teacher":
      return "教师";
    case "user":
      return "学生";
    default:
      return "";
  }
};
</script>

<style scoped>
.home-container {
  padding: 20px;
}

.welcome-card {
  background: linear-gradient(135deg, #1890ff 0%, #52c41a 100%);
  color: white;
  padding: 24px;
  border-radius: 8px;
  margin-bottom: 24px;
}

.welcome-text {
  font-size: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-weight: bold;
}

.role-tag {
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
}

.welcome-sub {
  margin-top: 8px;
  opacity: 0.8;
}
</style>

