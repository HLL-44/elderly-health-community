<template>
  <div>
    <div class="card" style="margin-bottom: 5px">
      <el-input v-model="data.search.title" prefix-icon="Search" style="width: 240px; margin-right: 10px; margin-bottom: 3px" placeholder="请输入帖子标题"></el-input>
      <el-button type="info" plain @click="load">查询</el-button>
      <el-button type="warning" plain style="margin-right: 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" strip>
        <el-table-column label="标题" prop="title"></el-table-column>
        <el-table-column label="内容" prop="content" :show-overflow-tooltip="true"></el-table-column>
        <el-table-column label="发帖人" prop="userName"></el-table-column>
        <el-table-column label="发帖时间" prop="createTime">
          <template #default="scope">
            {{ formatDateTime(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button v-if="data.user.role === 'admin'" type="danger" plain @click="del(scope.row.id)">删除</el-button>
            <el-button type="primary" plain @click="viewDetail(scope.row.id)">查看</el-button>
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

    <!-- 帖子详情对话框 -->
    <el-dialog 
      title="帖子详情" 
      v-model="data.detailVisible" 
      width="60%" 
      :close-on-click-modal="false">
      <div v-if="data.currentPost">
        <h2>{{ data.currentPost.title }}</h2>
        <p class="post-info">
          <span>发帖人：{{ data.currentPost.userName }}</span>
          <span style="margin-left: 20px">发帖时间：{{ formatDateTime(data.currentPost.createTime) }}</span>
        </p>
        <div class="post-content">{{ data.currentPost.content }}</div>
        
        <div class="reply-list" v-if="data.currentPost.replies?.length">
          <h3>回复列表</h3>
          <div v-for="reply in data.currentPost.replies" :key="reply.id" class="reply-item">
            <div class="reply-header">
              <span>{{ reply.userName }}</span>
              <span>{{ formatDateTime(reply.createTime) }}</span>
            </div>
            <div class="reply-content">{{ reply.content }}</div>
            <div class="reply-actions">
              <el-button 
                v-if="data.user.role === 'admin'" 
                type="danger" 
                size="small" 
                plain 
                @click="deleteReply(reply.id)">
                删除回复
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive } from "vue"
import request from "@/utils/request"
import { ElMessage, ElMessageBox } from "element-plus"
import { useRouter } from 'vue-router'

const router = useRouter()
const baseApi = 'forum-manage'

const data = reactive({
  user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  search: {},
  detailVisible: false,
  currentPost: null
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
  request.get(baseApi + '/selectPage', {
    params: data.search
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total
  })
}

// 查看帖子详情
const viewDetail = (id) => {
  request.get(`/forum/post/${id}`).then(res => {
    if (res.code === '200') {
      data.currentPost = res.data
      data.detailVisible = true
    }
  })
}

// 删除帖子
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

// 删除回复
const deleteReply = (id) => {
  ElMessageBox.confirm('确定要删除这条回复吗？', '删除确认', { type: 'warning' }).then(() => {
    request.delete(`/forum/reply/${id}`).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        // 重新加载帖子详情
        viewDetail(data.currentPost.id)
      } else {
        ElMessage.error(res.msg)
      }
    })
  })
}

const reset = () => {
  data.search = {}
  load()
}

// 加载模块数据
load()
</script>

<style scoped>
.post-info {
  color: #666;
  margin: 10px 0;
}

.post-content {
  margin: 20px 0;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 4px;
  min-height: 100px;
}

.reply-list {
  margin-top: 30px;
}

.reply-item {
  border-bottom: 1px solid #eee;
  padding: 15px 0;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  color: #666;
  margin-bottom: 10px;
}

.reply-content {
  margin: 10px 0;
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}
</style> 