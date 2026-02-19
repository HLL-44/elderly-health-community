<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-left">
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
      <div class="login-right">
        <div class="login-form">
          <div class="form-header">
            <div class="logo">
              <el-icon><School /></el-icon>
            </div>
            <h2>欢迎登录</h2>
            <p>请使用您的账号密码登录系统</p>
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
                @keyup.enter="login"
              />
            </el-form-item>
            <el-form-item prop="role">
              <el-select
                size="large"
                style="width: 100%"
                placeholder="请选择角色"
                v-model="data.form.role"
              >
                <el-option value="admin" label="管理员" />
                <el-option value="user" label="用户" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button
                size="large"
                type="primary"
                class="login-btn"
                @click="login()"
                :loading="data.loading"
              >
                登 录
              </el-button>
            </el-form-item>
            <el-form-item class="register-link">
              还没有账号？去 <router-link to="/register">注册</router-link>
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
import { User, Lock, School, Calendar, Clock, FirstAidKit, Service } from "@element-plus/icons-vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import router from "@/router";

const data = reactive({
  form: {
    role: "user" // 默认选择普通用户角色
  },
  rules: {
    username: [{ required: true, message: "请输入账号", trigger: "blur" }],
    password: [{ required: true, message: "请输入密码", trigger: "blur" }],
    role: [{ required: true, message: "请选择角色", trigger: "change" }]
  },
  loading: false
});

const formRef = ref();

// 点击登录按钮的时候会触发这个方法
const login = () => {
  if (!data.form.username || !data.form.password || !data.form.role) {
    ElMessage.warning("请填写完整的登录信息");
    return;
  }
  
  formRef.value.validate((valid) => {
    if (valid) {
      data.loading = true;
      // 调用后台的接口
      request.post("/login", data.form).then((res) => {
        if (res.code === "200" && res.data) {
          // 处理返回数据为null的情况
          if (!res.data) {
            ElMessage.error("用户数据获取失败");
            data.loading = false;
            return;
          }
          
          // 先设置用户菜单缓存
          localStorage.setItem("xm-user", JSON.stringify(res.data));
          ElMessage.success("登录成功");
          
          // 根据角色跳转到不同页面
          if (res.data.role === 'admin') {
            router.push("/manager/home");
          } else {
            router.push("/front/home");
          }
        } else {
          ElMessage.error(res.msg || "登录失败");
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
.login-container {
  height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
}

.login-box {
  width: 1000px;
  height: 600px;
  background: #fff;
  border-radius: 12px;
  display: flex;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.login-left {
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

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 40px;
}

.login-form {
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

.login-btn {
  width: 100%;
  background-color: #409EFF;
  border: none;
  height: 45px;
  font-size: 16px;
  transition: all 0.3s;
}

.login-btn:hover {
  background-color: #66b1ff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.register-link {
  text-align: center;
  margin-top: 10px;
  color: #6b7280;
}

.register-link a {
  color: #409EFF;
  text-decoration: none;
  font-weight: 500;
}

.register-link a:hover {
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
  .login-box {
    width: 90%;
    height: auto;
    flex-direction: column;
  }
  
  .login-left {
    height: 200px;
  }
  
  .system-features {
    display: none;
  }
  
  .login-right {
    padding: 30px;
  }
}
</style>