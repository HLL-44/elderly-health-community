<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-left">
        <div class="overlay">
          <div class="system-title">
            <h1>智慧养老服务系统</h1>
            <p>Smart Elderly Care Service System</p>
          </div>
          <div class="system-features">
            <div class="feature-item">
              <el-icon><Calendar /></el-icon>
              <span>活动报名</span>
            </div>
            <div class="feature-item">
              <el-icon><Clock /></el-icon>
              <span>预约服务</span>
            </div>
            <div class="feature-item">
              <el-icon><FirstAidKit /></el-icon>
              <span>健康记录</span>
            </div>
            <div class="feature-item">
              <el-icon><Service /></el-icon>
              <span>生活服务</span>
            </div>
            <div class="feature-item">
              <el-icon><User /></el-icon>
              <span>个人中心</span>
            </div>
          </div>
        </div>
      </div>
      <div class="register-right">
        <div class="register-form">
          <div class="form-header">
            <div class="logo">
              <el-icon><School /></el-icon>
            </div>
            <h2>欢迎注册</h2>
            <p>请填写以下信息完成注册</p>
          </div>
          <el-form :model="data.form" ref="formRef" :rules="data.rules">
            <el-form-item prop="username">
              <el-input
                size="large"
                :prefix-icon="User"
                placeholder="请输入账号"
                v-model="data.form.username"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                size="large"
                :prefix-icon="Lock"
                show-password
                placeholder="请输入密码"
                v-model="data.form.password"
              />
            </el-form-item>
            <el-form-item prop="name">
              <el-input
                size="large"
                :prefix-icon="User"
                placeholder="请输入姓名"
                v-model="data.form.name"
              />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input
                size="large"
                :prefix-icon="Phone"
                placeholder="请输入手机号"
                v-model="data.form.phone"
              />
            </el-form-item>
            <el-form-item>
              <el-button
                size="large"
                type="primary"
                class="register-btn"
                @click="register()"
                :loading="data.loading"
              >
                注 册
              </el-button>
            </el-form-item>
            <el-form-item class="login-link">
              已有账号？去 <router-link to="/login">登录</router-link>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
    <div class="footer">
      © {{ new Date().getFullYear() }} 智慧养老服务系统 - 版权所有
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { User, Lock, Phone, School, Calendar, Clock, FirstAidKit, Service } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import router from "@/router";

const data = reactive({
  form: {
    sex: "男",
    role: "user"
  },
  rules: {
    username: [{ required: true, message: "请输入账号", trigger: "blur" }],
    password: [{ required: true, message: "请输入密码", trigger: "blur" }],
    phone: [{ required: true, message: "请输入手机号", trigger: "blur" }],
    name: [{ required: true, message: "请输入姓名", trigger: "blur" }],
  },
  loading: false
});

const formRef = ref();

const register = () => {
  if (!data.form.username || !data.form.password || !data.form.name || !data.form.phone) {
    ElMessage.warning("请填写完整的注册信息");
    return;
  }

  formRef.value.validate((valid) => {
    if (valid) {
      data.loading = true;
      request.post("/register", data.form).then((res) => {
        if (res.code === "200") {
          ElMessage.success("注册成功");
          router.push("/login");
        } else {
          ElMessage.error(res.msg || "注册失败");
        }
      }).finally(() => {
        data.loading = false;
      });
    }
  }).catch((error) => {
    console.error(error);
    data.loading = false;
  });
};
</script>

<style scoped>
.register-container {
  height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}

.register-box {
  width: 1000px;
  height: 600px;
  background: #fff;
  border-radius: 12px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.register-left {
  flex: 1.2;
  background-image: url('@/assets/imgs/VCG41N1408837996.jpg');
  background-size: cover;
  background-position: center;
  position: relative;
}

.overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(64, 158, 255, 0.9) 0%, rgba(100, 181, 246, 0.8) 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px;
  color: white;
}

.system-title {
  text-align: center;
  margin-bottom: 40px;
}

.system-title h1 {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.system-title p {
  font-size: 16px;
  opacity: 0.9;
}

.system-features {
  width: 100%;
}

.feature-item {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  background: rgba(255, 255, 255, 0.1);
  padding: 12px 20px;
  border-radius: 8px;
  transition: all 0.3s;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(5px);
}

.feature-item .el-icon {
  font-size: 20px;
  margin-right: 12px;
}

.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 40px;
}

.register-form {
  width: 100%;
}

.form-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  width: 60px;
  height: 60px;
  background-color: #409EFF;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.logo .el-icon {
  font-size: 30px;
  color: white;
}

.form-header h2 {
  font-size: 24px;
  color: #1f2937;
  margin-bottom: 8px;
}

.form-header p {
  font-size: 14px;
  color: #6b7280;
}

.el-form-item {
  margin-bottom: 20px;
}

.register-btn {
  width: 100%;
  background-color: #409EFF;
  border: none;
  height: 45px;
  font-size: 16px;
  transition: all 0.3s;
}

.register-btn:hover {
  background-color: #66b1ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.login-link {
  text-align: center;
  margin-top: 10px;
  color: #6b7280;
}

.login-link a {
  color: #409EFF;
  text-decoration: none;
  font-weight: 500;
}

.login-link a:hover {
  text-decoration: underline;
}

.footer {
  position: absolute;
  bottom: 20px;
  color: #6b7280;
  font-size: 14px;
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .register-box {
    width: 90%;
    height: auto;
    flex-direction: column;
  }
  
  .register-left {
    height: 200px;
  }
  
  .system-features {
    display: none;
  }
  
  .register-right {
    padding: 30px;
  }
}
</style>