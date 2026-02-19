import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/front',
      name: 'Front',
      component: () => import('@/views/Front.vue'),
      redirect: '/front/home',
      children: [
        { path: 'home', component: () => import('@/views/front/Home.vue') },
        { path: 'activity', component: () => import('@/views/front/Activity.vue') },
        { path: 'forum', component: () => import('@/views/front/Forum.vue') },
        { path: 'forum/detail/:id', component: () => import('@/views/front/ForumDetail.vue') },
        { path: 'health-record', component: () => import('@/views/front/HealthRecord.vue') },
        { path: 'health-report', meta: { name: '我的健康报告' }, component: () => import('@/views/front/HealthReport.vue') },
        { path: 'service-org', component: () => import('@/views/front/ServiceOrg.vue') },
        { path: 'service-org-detail/:id', component: () => import('@/views/front/ServiceOrgDetail.vue') },
        { path: 'appointment-record', meta: { name: '我的预约记录' }, component: () => import('@/views/front/AppointmentRecord.vue') },
        { path: 'service-record', meta: { name: '我的服务记录' }, component: () => import('@/views/front/ServiceRecord.vue') },
        { path: 'activity-record', meta: { name: '我的活动报名记录' }, component: () => import('@/views/front/ActivityRecord.vue') },
        { path: 'person', meta: { name: '个人中心' }, component: () => import('@/views/front/Person.vue') },
        { path: 'password', meta: { name: '修改密码' }, component: () => import('@/views/front/Password.vue') },
        // { path: 'health', component: () => import('@/views/front/Health.vue') },
        // { path: 'service', component: () => import('@/views/front/Service.vue') },
      ]
    },
    {
      path: '/manager',
      name: 'Manager',
      component: () => import('@/views/Manager.vue'),
      redirect: '/manager/home',
      children: [
        { path: 'password', meta: { name: '修改密码' }, component: () => import('@/views/manager/Password.vue') },
        { path: 'home', meta: { name: '系统首页' }, component: () => import('@/views/manager/Home.vue') },
        { path: 'admin', meta: { name: '管理员' }, component: () => import("@/views/manager/Admin.vue") },
        { path: 'user', meta: { name: '用户' }, component: () => import("@/views/manager/User.vue") },
        { path: 'pAdmin', meta: { name: '个人信息' }, component: () => import("@/views/manager/pAdmin.vue") },
        { path: 'health-record', meta: { name: '健康记录' }, component: () => import("@/views/manager/HealthRecord.vue") },
        { path: 'health-report', meta: { name: '健康报告' }, component: () => import("@/views/manager/HealthReport.vue") },
        { path: 'community-activity', meta: { name: '社区活动' }, component: () => import("@/views/manager/CommunityActivity.vue") },
        { path: 'notice', meta: { name: '公告管理' }, component: () => import("@/views/manager/Notice.vue") },
        { path: 'service-org', meta: { name: '服务机构' }, component: () => import("@/views/manager/ServiceOrg.vue") },
        { path: 'service-order', meta: { name: '服务订单' }, component: () => import("@/views/manager/ServiceOrder.vue") },
        { path: 'appointment', meta: { name: '预约管理' }, component: () => import("@/views/manager/Appointment.vue") },
        { path: 'activity-registration', meta: { name: '活动报名' }, component: () => import("@/views/manager/ActivityRegistration.vue") },
        { path: 'forum', meta: { name: '论坛管理' }, component: () => import("@/views/manager/Forum.vue") },
      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue') },
    { path: '/register', component: () => import("@/views/Register.vue") },
    { path: '/404', component: () => import('@/views/404.vue') },
    { path: '/:pathMatch(.*)', redirect: '/404', hidden: true }
  ]
})

export default router
