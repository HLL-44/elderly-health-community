<template>
  <div class="activity-record">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="header-text">我的活动报名记录</span>
        </div>
      </template>

      <el-table :data="data.records" stripe style="width: 100%">
        <el-table-column prop="activityTitle" label="活动名称" show-overflow-tooltip />
        <el-table-column prop="registerTime" label="报名时间">
          <template #default="scope">
            {{ formatDateTime(scope.row.registerTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 1" 
              type="danger" 
              link
              @click="handleCancel(scope.row)"
            >
              取消报名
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

// 获取活动报名记录
const loadRecords = () => {
  const userId = JSON.parse(localStorage.getItem('xm-user')).id
  const params = {
    pageNum: data.pageNum,
    pageSize: data.pageSize,
    userId: userId  // 添加用户ID作为查询条件
  }
  request.get('/activity-registration/selectPage', { params }).then(res => {
    if (res.code === '200') {
      data.records = res.data.list
      data.total = res.data.total
    }
  })
}

// 状态映射
const getStatusType = (status) => {
  const map = {
    0: 'info',      // 已结束
    1: 'success',   // 已报名
    2: 'danger'     // 已取消
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    0: '已结束',
    1: '已报名',
    2: '已取消'
  }
  return map[status] || '未知'
}

// 取消报名
const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消报名吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const params = {
      id: row.id,
      status: 2  // 设置状态为已取消
    }
    request.put('/activity-registration/update', params).then(() => {
      ElMessage.success('取消报名成功')
      loadRecords()
    })
  })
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

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.activity-record {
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