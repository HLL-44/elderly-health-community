<template>
  <div class="service-org-detail">
    <el-card class="org-card">
      <div class="org-header">
        <div class="org-logo">
          <img :src="orgInfo.logo || defaultLogo" alt="机构logo">
        </div>
        <div class="org-info">
          <h1>{{ orgInfo.name }}</h1>
          <div class="org-type">
            <el-tag size="medium" type="success">{{ orgInfo.type }}</el-tag>
          </div>
          <div class="org-description">{{ orgInfo.description }}</div>
          <div class="org-contact">
            <div class="contact-item">
              <el-icon><Phone /></el-icon>
              <span>{{ orgInfo.phone }}</span>
            </div>
            <div class="contact-item">
              <el-icon><Location /></el-icon>
              <span>{{ orgInfo.address }}</span>
            </div>
          </div>
          <div class="action-buttons">
            <el-button type="primary" @click="showBookingDialog">
              {{ orgInfo.type === '医院' ? '预约就医' : '预约服务' }}
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 医院预约对话框 -->
    <el-dialog
      v-if="orgInfo.type === '医院'"
      v-model="dialogVisible"
      title="预约就医"
      width="500px"
    >
      <el-form :model="appointmentForm" label-width="100px">
        <el-form-item label="预约类型">
          <el-select v-model="appointmentForm.serviceType" placeholder="请选择预约类型">
            <el-option label="门诊" value="门诊" />
            <el-option label="体检" value="体检" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约时间">
          <el-date-picker
            v-model="appointmentForm.appointmentTime"
            type="datetime"
            placeholder="选择预约时间"
            :disabled-date="disabledDate"
            :disabled-hours="disabledHours"
          />
        </el-form-item>
        <el-form-item label="预约描述">
          <el-input
            v-model="appointmentForm.description"
            type="textarea"
            placeholder="请简要描述您的症状或需求"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppointment">确认预约</el-button>
      </template>
    </el-dialog>

    <!-- 养老院/家政服务预约对话框 -->
    <el-dialog
      v-else
      v-model="dialogVisible"
      :title="orgInfo.type === '养老院' ? '预约养老服务' : '预约家政服务'"
      width="500px"
    >
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="服务类型">
          <el-select v-model="orderForm.serviceType" placeholder="请选择服务类型">
            <el-option
              v-for="type in serviceTypes"
              :key="type"
              :label="type"
              :value="type"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="服务时间">
          <el-date-picker
            v-model="orderForm.serviceTime"
            type="datetime"
            placeholder="选择服务时间"
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="服务地址">
          <el-input v-model="orderForm.address" placeholder="请输入服务地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="orderForm.note"
            type="textarea"
            placeholder="请输入其他要求或说明"
          />
        </el-form-item>
        <el-form-item label="订单金额">
          <el-input-number v-model="orderForm.amount" :min="0" :precision="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Phone, Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

export default {
  name: 'ServiceOrgDetail',
  components: {
    Phone,
    Location
  },
  setup() {
    const route = useRoute()
    const orgInfo = ref({})
    const defaultLogo = '/path/to/default-logo.png'
    const dialogVisible = ref(false)

    // 医院预约表单
    const appointmentForm = ref({
      orgId: '',
      serviceType: '',
      appointmentTime: '',
      description: ''
    })

    // 服务订单表单
    const orderForm = ref({
      userId: JSON.parse(localStorage.getItem('xm-user'))?.id || '',
      orgId: '',
      serviceType: '',
      serviceTime: '',
      amount: 0,
      address: '',
      note: '',
      status: 0
    })

    // 根据机构类型显示不同的服务类型选项
    const serviceTypes = computed(() => {
      if (orgInfo.value.type === '养老院') {
        return ['护理', '送餐', '康复']
      } else if (orgInfo.value.type === '家政公司') {
        return ['保洁', '护工', '做饭']
      }
      return []
    })

    const loadOrgDetail = async () => {
      try {
        const { id } = route.params
        const res = await request.get(`/serviceOrg/selectById/${id}`)
        orgInfo.value = res.data
        appointmentForm.value.orgId = id
        orderForm.value.orgId = id
      } catch (error) {
        console.error('加载服务机构详情失败:', error)
      }
    }

    const showBookingDialog = () => {
      if (!localStorage.getItem('xm-user')) {
        ElMessage.warning('请先登录')
        return
      }
      dialogVisible.value = true
    }

    const disabledDate = (time) => {
      return time.getTime() < Date.now() - 8.64e7
    }

    const disabledHours = () => {
      return Array.from({ length: 24 }, (_, i) => i).filter(h => h < 8 || h > 17)
    }

    const submitAppointment = async () => {
      try {
        if (!appointmentForm.value.serviceType || !appointmentForm.value.appointmentTime) {
          ElMessage.warning('请填写完整信息')
          return
        }
        const params = {
          ...appointmentForm.value,
          userId: JSON.parse(localStorage.getItem('xm-user')).id,
          status: 0
        }
        await request.post('/appointment/add', params)
        ElMessage.success('预约成功')
        dialogVisible.value = false
        appointmentForm.value = {
          orgId: route.params.id,
          serviceType: '',
          appointmentTime: '',
          description: ''
        }
      } catch (error) {
        console.error('预约失败:', error)
        ElMessage.error('预约失败')
      }
    }

    const submitOrder = async () => {
      try {
        if (!orderForm.value.serviceType || !orderForm.value.serviceTime || !orderForm.value.address || !orderForm.value.amount) {
          ElMessage.warning('请填写完整信息')
          return
        }

        const params = {
          ...orderForm.value,
          serviceTime: orderForm.value.serviceTime
        }
        await request.post('/service-order/add', params)
        ElMessage.success('下单成功')
        dialogVisible.value = false
        orderForm.value = {
          userId: JSON.parse(localStorage.getItem('xm-user'))?.id || '',
          orgId: route.params.id,
          serviceType: '',
          serviceTime: '',
          amount: 0,
          address: '',
          note: '',
          status: 0
        }
      } catch (error) {
        console.error('下单失败:', error)
        ElMessage.error('下单失败')
      }
    }

    onMounted(() => {
      loadOrgDetail()
    })

    return {
      orgInfo,
      defaultLogo,
      dialogVisible,
      appointmentForm,
      orderForm,
      serviceTypes,
      showBookingDialog,
      disabledDate,
      disabledHours,
      submitAppointment,
      submitOrder
    }
  }
}
</script>

<style scoped>
.service-org-detail {
  padding: 20px;
}

.org-card {
  background-color: #fff;
  border-radius: 8px;
}

.org-header {
  display: flex;
  padding: 20px;
}

.org-logo {
  width: 200px;
  height: 200px;
  margin-right: 30px;
  flex-shrink: 0;
}

.org-logo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
}

.org-info {
  flex: 1;
}

.org-info h1 {
  margin: 0 0 15px;
  font-size: 24px;
  color: #303133;
}

.org-type {
  margin-bottom: 20px;
}

.org-description {
  color: #666;
  line-height: 1.8;
  font-size: 16px;
  margin-bottom: 20px;
}

.org-contact {
  color: #666;
  margin-bottom: 20px;
}

.contact-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 16px;
}

.contact-item .el-icon {
  margin-right: 8px;
  color: #909399;
}

.action-buttons {
  margin-top: 20px;
}

:deep(.el-dialog__body) {
  padding-top: 20px;
}
</style> 