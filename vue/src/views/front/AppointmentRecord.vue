<template>
  <div class="appointment-record">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="header-text">我的预约记录</span>
        </div>
      </template>

      <el-table :data="data.records" stripe style="width: 100%">
        <el-table-column prop="orgName" label="医院名称" />
        <el-table-column prop="serviceType" label="预约类型" />
        <el-table-column prop="appointmentTime" label="预约时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.appointmentTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 1"
              type="success"
              size="small"
              @click="handleComplete(scope.row)"
            >
              完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="data.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { formatDateTime } from '@/utils/format'
import { ElMessageBox, ElMessage } from 'element-plus'

const data = reactive({
  records: [],
  pageNum: 1,
  pageSize: 10,
  total: 0
})

// 获取预约记录
const loadRecords = () => {
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    userId: JSON.parse(localStorage.getItem('xm-user')).id
  }
  request.get('/appointment/selectPage', { params }).then(res => {
    data.records = res.data.list
    data.total = res.data.total
  })
}

// 状态映射
const getStatusType = (status) => {
  const map = {
    0: 'warning',   // 待确认
    1: 'success',   // 已确认
    2: 'info',      // 已完成
    3: 'danger'     // 已取消
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    0: '待确认',
    1: '已确认',
    2: '已完成',
    3: '已取消'
  }
  return map[status] || '未知'
}

// 分页
const handleSizeChange = (val) => {
  data.pageSize = val
  loadRecords()
}

const handleCurrentChange = (val) => {
  data.pageNum = val
  loadRecords()
}

const handleComplete = (row) => {
  ElMessageBox.confirm('确认完成该预约?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.put('/appointment/update', {
      id: row.id,
      status: 2  // 更新状态为已完成
    }).then(() => {
      ElMessage.success('操作成功')
      loadRecords()
    })
  })
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.appointment-record {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-text {
  font-size: 18px;
  font-weight: bold;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style> 