<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.search.title" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入公告标题"></el-input>
      <el-input v-model="data.search.adminName" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入发布人"></el-input>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div v-if="data.user.role === 'admin'" class="card" style="margin-bottom: 5px">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="公告标题" />
        <el-table-column prop="adminName" label="发布人" width="120" />
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button v-if="data.user.role === 'admin'" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="primary" plain @click="handleView(scope.row)">查看</el-button>
            <el-button v-if="data.user.role === 'admin'" type="danger" plain @click="del(scope.row.id)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog 
      :title="data.form.id ? '编辑公告' : '新增公告'" 
      v-model="data.formVisible" 
      width="40%" 
      :close-on-click-modal="false" 
      destroy-on-close
    >
      <el-form :model="data.form" label-width="80px" style="padding: 20px 30px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="data.form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="data.form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="save">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看对话框 -->
    <el-dialog title="查看公告" v-model="data.viewVisible" width="40%">
      <div class="view-content">
        <h2>{{ data.viewForm.title }}</h2>
        <div class="info">
          <span>发布人：{{ data.viewForm.adminName }}</span>
          <span>发布时间：{{ formatDateTime(data.viewForm.createTime) }}</span>
        </div>
        <div class="content">{{ data.viewForm.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const baseApi = 'notice'

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 5,
  formVisible: false,
  viewVisible: false,
  form: {},
  viewForm: {},
  search: {}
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

// 打开新增弹窗
const handleAdd = () => {
  data.form = {
    adminId: data.user.id,
    adminName: data.user.name
  }
  data.formVisible = true
}

// 打开编辑弹窗
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 查看按钮
const handleView = (row) => {
  data.viewForm = JSON.parse(JSON.stringify(row))
  data.viewVisible = true
}

// 新增
const add = () => {
  request.post(baseApi + '/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('新增成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 更新
const update = () => {
  request.put(baseApi + '/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('更新成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 删除
const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(() => {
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

const save = () => {
  if (!data.form.title?.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!data.form.content?.trim()) {
    ElMessage.warning('请输入公告内容')
    return
  }
  data.form.id ? update() : add()
}

const reset = () => {
  data.search = {}
  load()
}

// 格式化日期时间
const formatDateTime = (val) => {
  if (!val) return ''
  const date = new Date(val)
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hour = date.getHours().toString().padStart(2, '0')
  const minute = date.getMinutes().toString().padStart(2, '0')
  const second = date.getSeconds().toString().padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}

// 加载模块数据
load()
</script>

<style scoped>
.view-content {
  padding: 20px;
}

.view-content h2 {
  text-align: center;
  margin-bottom: 20px;
}

.view-content .info {
  color: #666;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
}

.view-content .content {
  line-height: 1.8;
  white-space: pre-wrap;
}
</style> 