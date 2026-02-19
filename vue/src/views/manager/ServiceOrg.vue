<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.search.name" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入机构名称"></el-input>
      <el-select v-model="data.search.type" style="width: 240px; margin-right: 10px" placeholder="请选择机构类型" clearable>
        <el-option label="医院" value="医院"></el-option>
        <el-option label="养老院" value="养老院"></el-option>
        <el-option label="家政公司" value="家政公司"></el-option>
      </el-select>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div v-if="data.user.role === 'admin'" class="card" style="margin-bottom: 5px">
      <el-button type="primary" plain @click="handleAdd">新增</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column label="机构名称" prop="name"></el-table-column>
        <el-table-column prop="logo" label="机构Logo">
          <template v-slot="scope">
            <el-image style="width: 40px; height: 40px; border-radius: 50%; display: block" v-if="scope.row.logo" :src="scope.row.logo" :preview-src-list="[scope.row.logo]" preview-teleported></el-image>
          </template>
        </el-table-column>
        <el-table-column label="联系电话" prop="phone"></el-table-column>
        <el-table-column label="机构地址" prop="address"></el-table-column>
        <el-table-column label="机构类型" prop="type"></el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template v-slot="scope">
            <el-button v-if="data.user.role === 'admin'" type="primary" plain @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="data.user.role === 'admin'" type="danger" plain @click="del(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card" v-if="data.total">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" :page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="请填写信息" v-model="data.formVisible" width="40%" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="data.form" label-width="80px" style="padding: 20px 30px">
        <el-form-item label="机构名称" prop="name">
          <el-input v-model="data.form.name" placeholder="请输入机构名称"></el-input>
        </el-form-item>
        <el-form-item label="Logo" prop="logo">
          <el-upload class="avatar-uploader" :action="'http://localhost:9090/files/upload'" :on-success="logoSuccessUpload" list-type="picture">
            <el-button type="primary">点击上传</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="data.form.phone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="机构地址" prop="address">
          <el-input v-model="data.form.address" placeholder="请输入机构地址"></el-input>
        </el-form-item>
        <el-form-item label="机构类型" prop="type">
          <el-select v-model="data.form.type" style="width: 100%" placeholder="请选择机构类型">
            <el-option label="医院" value="医院"></el-option>
            <el-option label="养老院" value="养老院"></el-option>
            <el-option label="家政公司" value="家政公司"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="机构介绍" prop="description">
          <el-input type="textarea" v-model="data.form.description" placeholder="请输入机构介绍"></el-input>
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
import { reactive } from "vue"
import request from "@/utils/request";
import {ElMessage, ElMessageBox} from "element-plus";
const baseApi = 'serviceOrg'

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

const save = () => {
  data.form.id ? update() : add()
}

const reset = () => {
  data.search = {}
  load()
}

const logoSuccessUpload = (res) => {
  data.form.logo = res.data;
}

// 加载模块数据
load()
</script> 