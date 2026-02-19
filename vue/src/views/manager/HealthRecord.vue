<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-select v-model="data.search.userId" clearable filterable placeholder="请选择用户" style="width: 240px; margin-right: 10px; margin-bottom: 3px">
        <el-option v-for="item in data.userList" :key="item.id" :label="item.name" :value="item.id"></el-option>
      </el-select>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div v-if="data.user.role === 'admin'" class="card" style="margin-bottom: 5px">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column label="用户名称" prop="userName"></el-table-column>
        <el-table-column label="收缩压" prop="bloodPressureHigh"></el-table-column>
        <el-table-column label="舒张压" prop="bloodPressureLow"></el-table-column>
        <el-table-column label="血糖值" prop="bloodSugar"></el-table-column>
        <el-table-column label="心率" prop="heartRate"></el-table-column>
        <el-table-column label="记录时间" prop="recordTime">
          <template #default="scope">
            <el-text>{{ formatDate(scope.row.recordTime) }}</el-text>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="note"></el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template v-slot="scope">
            <el-button v-if="data.user.role === 'admin'" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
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

    <el-dialog 
      title="健康记录信息" 
      v-model="data.formVisible" 
      width="40%" 
      :close-on-click-modal="false" 
      destroy-on-close
    >
      <el-form :model="data.form" label-width="100px" style="padding: 20px 30px">
        <el-form-item label="用户" prop="userId">
          <el-select v-model="data.form.userId" filterable placeholder="请选择用户" style="width: 100%">
            <el-option v-for="item in data.userList" :key="item.id" :label="item.name" :value="item.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="收缩压" prop="bloodPressureHigh">
          <el-input v-model="data.form.bloodPressureHigh" placeholder="请输入收缩压"></el-input>
        </el-form-item>
        <el-form-item label="舒张压" prop="bloodPressureLow">
          <el-input v-model="data.form.bloodPressureLow" placeholder="请输入舒张压"></el-input>
        </el-form-item>
        <el-form-item label="血糖值" prop="bloodSugar">
          <el-input v-model="data.form.bloodSugar" placeholder="请输入血糖值"></el-input>
        </el-form-item>
        <el-form-item label="心率" prop="heartRate">
          <el-input v-model="data.form.heartRate" placeholder="请输入心率"></el-input>
        </el-form-item>
        <el-form-item label="记录时间" prop="recordTime">
          <el-date-picker
            v-model="data.form.recordTime"
            type="datetime"
            placeholder="请选择记录时间"
            style="width: 100%"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="备注" prop="note">
          <el-input v-model="data.form.note" type="textarea" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="save">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue"
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";

const baseApi = 'health-record'

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hour = String(date.getHours()).padStart(2, '0');
  const minute = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${minute}`;
}

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 5,
  formVisible: false,
  form: {},
  search: {},
  userList: []  // 用户列表
})

// 获取用户列表
const loadUserList = () => {
  request.get('/user/selectAll').then(res => {
    if (res.code === '200') {
      data.userList = res.data || []
    }
  })
}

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
  data.form = {}
  data.formVisible = true
}

// 打开编辑弹窗
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增
const add = () => {
  request.post(baseApi + '/add', data.form).then(res => {
    if (res.code === '200') {
      data.formVisible = false
      ElMessage.success('添加成功')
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
      data.formVisible = false
      ElMessage.success('更新成功')
      load()
    } else {
      ElMessage.error(res.msg)
    }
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

// 保存
const save = () => {
  if (!data.form.userId) {
    ElMessage.warning('请输入用户ID')
    return
  }
  if (!data.form.recordTime) {
    ElMessage.warning('请选择记录时间')
    return
  }
  data.form.id ? update() : add()
}

// 重置
const reset = () => {
  data.search = {}
  load()
}

// 初始化
onMounted(() => {
  loadUserList()
  load()
})
</script>

<style scoped>
.el-input {
  width: 100%;
}
</style> 