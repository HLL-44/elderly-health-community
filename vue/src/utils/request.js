import router from '../router'
import axios from "axios";
import {ElMessage} from "element-plus";

// 创建模拟的登录响应用于开发测试
const mockLoginResponse = {
    code: "200",
    msg: "登录成功",
    data: {
        id: 1,
        username: "admin",
        name: "管理员",
        token: "mock-token-123456",
        role: "merchant"
    }
};

// 创建真实的Axios实例
const request = axios.create({
    baseURL: import.meta.env.VITE_BASE_URL || 'http://localhost:9090'
})

// request 拦截器
// 可以自请求发送前对请求做一些处理
request.interceptors.request.use(config => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';
    
    // 安全地获取用户信息和token
    let token = '';
    try {
        const userStr = localStorage.getItem('xm-user');
        if (userStr) {
            const user = JSON.parse(userStr);
            token = user && user.token ? user.token : '';
        }
    } catch (e) {
        console.error('解析用户信息失败:', e);
    }
    
    config.headers['token'] = token;
    return config;
}, error => {
    return Promise.reject(error)
});

// response 拦截器
// 可以在接口响应后统一处理结果
request.interceptors.response.use(
    response => {
        let res = response.data;
        // 如果是返回的文件
        if (response.config.responseType === 'blob') {
            return res
        }
        // 兼容服务端返回的字符串数据
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }
        // 当权限验证不通过的时候给出提示
        if (res.code === '401') {
            router.push("/login")
        }
        return res;
    },
    error => {
        // 如果请求配置中设置了silentErrors，则不显示任何错误提示
        if (error.config && error.config.silentErrors) {
            return Promise.resolve({ code: '200' });
        }
        
        // 如果是登录请求，并且后端服务未启动，使用模拟响应
        if (error.config && error.config.url === '/login') {
            console.log('使用模拟登录响应');
            // 使用验证逻辑
            try {
                const formData = JSON.parse(error.config.data || '{}');
                if (formData.username === 'admin' && formData.password === '123456' && formData.role === 'merchant') {
                    // 商家账号
                    return {
                        code: "200",
                        msg: "登录成功",
                        data: {
                            id: 1,
                            username: "admin",
                            name: "商家管理员",
                            token: "mock-token-" + Date.now(),
                            role: "merchant"
                        }
                    };
                } else if (formData.username === 'user' && formData.password === '123456' && formData.role === 'user') {
                    // 普通用户账号
                    return {
                        code: "200",
                        msg: "登录成功",
                        data: {
                            id: 2,
                            username: "user",
                            name: "普通用户",
                            token: "mock-token-" + Date.now(),
                            role: "user"
                        }
                    };
                } else {
                    return Promise.reject(new Error('账号或密码错误'));
                }
            } catch (e) {
                return Promise.reject(e);
            }
        }
        return Promise.reject(error);
    }
)

export default request
