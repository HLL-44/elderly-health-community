const USER_KEY = 'xm-user'

export default {
  // 保存用户信息
  setUser(user) {
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  },

  // 获取用户信息
  getUser() {
    const userStr = localStorage.getItem(USER_KEY)
    return userStr ? JSON.parse(userStr) : {}
  },

  // 删除用户信息
  removeUser() {
    localStorage.removeItem(USER_KEY)
  },

  // 判断是否已登录
  isLogin() {
    return !!this.getUser().id
  }
} 