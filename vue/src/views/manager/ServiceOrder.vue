<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.search.userName" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入用户名称"></el-input>
      <el-input v-model="data.search.orgName" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入机构名称"></el-input>
      <el-select v-model="data.search.serviceType" clearable placeholder="请选择服务类型" style="width: 240px; margin-right: 10px">
        <el-option label="家政" value="家政"></el-option>
        <el-option label="送餐" value="送餐"></el-option>
        <el-option label="护理" value="护理"></el-option>
      </el-select>
      <el-select v-model="data.search.status" clearable placeholder="请选择状态" style="width: 240px; margin-right: 10px">
        <el-option label="待确认" :value="0"></el-option>
        <el-option label="已确认" :value="1"></el-option>
        <el-option label="已完成" :value="2"></el-option>
        <el-option label="已取消" :value="3"></el-option>
      </el-select>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column label="用户名称" prop="userName"></el-table-column>
        <el-table-column label="机构名称" prop="orgName"></el-table-column>
        <el-table-column label="服务类型" prop="serviceType"></el-table-column>
        <el-table-column label="下单时间" prop="orderTime">
          <template #default="scope">
            {{ formatDate(scope.row.orderTime) }}
          </template>
        </el-table-column>
        <el-table-column label="服务时间" prop="serviceTime">
          <template #default="scope">
            {{ formatDate(scope.row.serviceTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" prop="status">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="info">待确认</el-tag>
            <el-tag v-if="scope.row.status === 1" type="warning">已确认</el-tag>
            <el-tag v-if="scope.row.status === 2" type="success">已完成</el-tag>
            <el-tag v-if="scope.row.status === 3" type="danger">已取消</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" prop="amount"></el-table-column>
        <el-table-column label="服务地址" prop="address"></el-table-column>
        <el-table-column label="备注" prop="note"></el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button v-if="scope.row.status === 0" type="success" plain @click="handleStatus(scope.row, 1)">确认</el-button>
            <el-button v-if="scope.row.status === 1" type="success" plain @click="handleStatus(scope.row, 2)">完成</el-button>
            <el-button v-if="scope.row.status === 0" type="danger" plain @click="handleStatus(scope.row, 3)">取消</el-button>
            <el-button type="danger" plain @click="del(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div class="card" v-if="data.total">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue"
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";
const baseApi = 'service-order'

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

// 更新状态
const handleStatus = (row, status) => {
  ElMessageBox.confirm('确认要执行此操作吗?', '操作确认', { type: 'warning' }).then(res => {
    row.status = status
    request.put(baseApi + '/update', row).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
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

const reset = () => {
  data.search = {}
  load()
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString()
}

// 加载模块数据
load()
</script> 