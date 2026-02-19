<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.search.userName" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入用户名"></el-input>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column label="用户名" prop="userName"></el-table-column>
        <el-table-column label="生成时间" prop="recordTime">
          <template #default="scope">
            {{ formatDateTime(scope.row.recordTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" plain @click="showReport(scope.row)">查看报告</el-button>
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
        :total="data.total"/>
    </div>

    <!-- 报告详情对话框 -->
    <el-dialog 
      title="健康报告详情" 
      v-model="data.dialogVisible" 
      width="60%" 
      :close-on-click-modal="false">
      <div v-if="data.currentReport" style="white-space: pre-wrap; padding: 20px;">
        {{ data.currentReport.reportContent }}
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.dialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive } from "vue"
import request from "@/utils/request"
import { ElMessage } from "element-plus"

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  search: {},
  dialogVisible: false,
  currentReport: null
})

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString()
}

// 加载表格数据
const load = () => {
  data.search.pageNum = data.pageNum
  data.search.pageSize = data.pageSize
  request.get('/health-record/selectPage01', {
    params: data.search
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data?.list || []
      data.total = res.data?.total || 0
    }
  })
}

// 重置搜索
const reset = () => {
  data.search = {}
  load()
}

// 查看报告详情
const showReport = (row) => {
  data.currentReport = row
  data.dialogVisible = true
}

// 加载模块数据
load()
</script>

<style scoped>
.dialog-footer {
  padding: 20px 0 0;
  text-align: right;
}
</style> 