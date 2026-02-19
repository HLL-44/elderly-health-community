<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.search.userName" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入用户名称"></el-input>
      <el-input v-model="data.search.orgName" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入机构名称"></el-input>
      <el-select v-model="data.search.serviceType" placeholder="预约类型" clearable style="width: 240px; margin-right: 10px; margin-bottom: 3px">
        <el-option label="门诊" value="门诊" />
        <el-option label="体检" value="体检" />
      </el-select>
      <el-select v-model="data.search.status" placeholder="预约状态" clearable style="width: 240px; margin-right: 10px; margin-bottom: 3px">
        <el-option label="待确认" :value="0" />
        <el-option label="已确认" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="已取消" :value="3" />
      </el-select>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column label="用户名称" prop="userName"></el-table-column>
        <el-table-column label="机构名称" prop="orgName"></el-table-column>
        <el-table-column label="预约类型" prop="serviceType"></el-table-column>
        <el-table-column label="预约时间" prop="appointmentTime">
          <template #default="scope">
            {{ formatDateTime(scope.row.appointmentTime) }}
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预约描述" prop="description" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" align="center" width="280" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 0"
              type="success" 
              plain 
              @click="handleConfirm(scope.row)"
            >确认</el-button>
            <el-button 
              v-if="scope.row.status === 1"
              type="primary" 
              plain 
              @click="handleComplete(scope.row)"
            >完成</el-button>
            <el-button 
              v-if="scope.row.status === 0 || scope.row.status === 1"
              type="warning" 
              plain 
              @click="handleCancel(scope.row)"
            >取消</el-button>
            <el-button 
              type="danger" 
              plain 
              @click="del(scope.row.id)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card" v-if="data.total">
      <el-pagination 
        @current-change="load" 
        background 
        layout="total, prev, pager, next" 
        :page-size="data.pageSize" 
        v-model:current-page="data.pageNum" 
        :total="data.total"
      />
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue"
import request from "@/utils/request"
import { ElMessage, ElMessageBox } from "element-plus"

const baseApi = 'appointment'

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  search: {},
})

// 加载表格数据
const load = () => {
  data.search.pageNum = data.pageNum
  data.search.pageSize = data.pageSize
  request.get(baseApi + '/selectPage', {
    params: data.search
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total
  })
}

// 重置搜索
const reset = () => {
  data.search = {}
  load()
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString()
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '待确认',
    1: '已确认',
    2: '已完成',
    3: '已取消'
  }
  return statusMap[status] || '未知'
}

// 获取状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || ''
}

// 确认预约
const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确认此预约吗？')
    const res = await request.put(baseApi + '/update', {
      ...row,
      status: 1
    })
    if (res.code === '200') {
      ElMessage.success('操作成功')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    console.error('确认预约失败:', error)
  }
}

// 完成预约
const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm('确认完成此预约吗？')
    const res = await request.put(baseApi + '/update', {
      ...row,
      status: 2
    })
    if (res.code === '200') {
      ElMessage.success('操作成功')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    console.error('完成预约失败:', error)
  }
}

// 取消预约
const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确认取消此预约吗？', '提示', {
      type: 'warning'
    })
    const res = await request.put(baseApi + '/update', {
      ...row,
      status: 3
    })
    if (res.code === '200') {
      ElMessage.success('操作成功')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    console.error('取消预约失败:', error)
  }
}

// 删除
const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete(baseApi + '/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}

// 页面加载时获取数据
load()
</script>

<style scoped>
.appointment-container {
  padding: 20px;
}

.search-area {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.pagination-area {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-table {
  margin-top: 20px;
}

.el-button {
  margin-right: 10px;
}

.el-button:last-child {
  margin-right: 0;
}
</style> 