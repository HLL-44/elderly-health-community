<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.search.title" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入活动标题"></el-input>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div v-if="data.user.role === 'admin'" class="card" style="margin-bottom: 5px">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column label="活动标题" prop="title"></el-table-column>
        <el-table-column label="发布人" prop="adminName"></el-table-column>
        <el-table-column label="封面" prop="cover">
          <template #default="scope">
            <el-image 
              style="width: 100px; height: 60px" 
              :src="scope.row.cover" 
              :preview-src-list="[scope.row.cover]"
              fit="cover"
              preview-teleported
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column label="开始时间">
          <template #default="scope">
            <el-text>{{ formatDate(scope.row.startTime) }}</el-text>
          </template>
        </el-table-column>
        <el-table-column label="结束时间">
          <template #default="scope">
            <el-text>{{ formatDate(scope.row.endTime) }}</el-text>
          </template>
        </el-table-column>
        <el-table-column label="活动地点" prop="location"></el-table-column>
        <el-table-column label="状态" prop="status">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'danger' : scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 0 ? '已取消' : scope.row.status === 1 ? '报名中' : '已结束' }}
            </el-tag>
          </template>
        </el-table-column>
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
      title="社区活动信息" 
      v-model="data.formVisible" 
      width="60%" 
      :close-on-click-modal="false" 
      destroy-on-close
    >
      <el-form :model="data.form" label-width="100px" style="padding: 20px 30px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="data.form.title" placeholder="请输入活动标题"></el-input>
        </el-form-item>
        <el-form-item label="活动内容" prop="content">
          <el-input v-model="data.form.content" type="textarea" :rows="4" placeholder="请输入活动内容"></el-input>
        </el-form-item>
        <el-form-item label="活动封面" prop="cover">
          <el-upload 
            class="avatar-uploader" 
            :action="'http://localhost:9090/files/upload'" 
            :show-file-list="false"
            :on-success="coverSuccessUpload"
          >
            <img v-if="data.form.cover" :src="data.form.cover" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动时间" required>
          <el-col :span="11">
            <el-form-item prop="startTime">
              <el-date-picker
                v-model="data.form.startTime"
                type="datetime"
                placeholder="开始时间"
                style="width: 100%"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="2" class="text-center">
            <span class="text-gray-500">-</span>
          </el-col>
          <el-col :span="11">
            <el-form-item prop="endTime">
              <el-date-picker
                v-model="data.form.endTime"
                type="datetime"
                placeholder="结束时间"
                style="width: 100%"
              ></el-date-picker>
            </el-form-item>
          </el-col>
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="data.form.location" placeholder="请输入活动地点"></el-input>
        </el-form-item>
        <el-form-item label="活动状态" prop="status">
          <el-select v-model="data.form.status" placeholder="请选择活动状态" style="width: 100%">
            <el-option :value="1" label="报名中"></el-option>
            <el-option :value="0" label="已取消"></el-option>
            <el-option :value="2" label="已结束"></el-option>
          </el-select>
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
import { Plus } from '@element-plus/icons-vue'

const baseApi = 'community-activity'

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
    status: 1
  }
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
  if (!data.form.title) {
    ElMessage.warning('请输入活动标题')
    return
  }
  if (!data.form.startTime || !data.form.endTime) {
    ElMessage.warning('请选择活动时间')
    return
  }
  if (!data.form.location) {
    ElMessage.warning('请输入活动地点')
    return
  }
  data.form.id ? update() : add()
}

// 重置
const reset = () => {
  data.search = {}
  load()
}

// 封面上传成功回调
const coverSuccessUpload = (res) => {
  data.form.cover = res.data;
}

// 初始加载
load()
</script>

<style scoped>
.avatar-uploader {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader:hover {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 100px;
  text-align: center;
  line-height: 100px;
}

.avatar {
  width: 178px;
  height: 100px;
  display: block;
  object-fit: cover;
}

.text-center {
  text-align: center;
  line-height: 32px;
}
</style> 