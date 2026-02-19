<template>
  <div class="forum-page">
    <div class="forum-header">
      <div class="header-left">
        <h2>社区论坛</h2>
        <div class="forum-stats">
          <span class="stat-item">
            <el-icon><ChatLineRound /></el-icon>
            今日发帖: {{ posts.length }}
          </span>
        </div>
      </div>
      <el-button type="primary" size="large" @click="showCreateDialog">
        <el-icon><Plus /></el-icon>发布帖子
      </el-button>
    </div>

    <!-- 帖子列表 -->
    <div class="post-list">
      <el-card v-for="post in posts" :key="post.id" class="post-item" @click="goToDetail(post.id)" shadow="hover">
        <div class="post-header">
          <div class="user-info">
            <el-avatar :size="46" :src="post.avatar || '@/assets/imgs/avatar.png'" />
            <div class="post-meta">
              <div class="post-title">{{ post.title }}</div>
              <div class="post-info">
                <el-tag size="small" type="info" effect="plain">{{ post.userName }}</el-tag>
                <span class="time">
                  <el-icon><Clock /></el-icon>
                  {{ formatDate(post.createTime) }}
                </span>
                <span class="reply-count">
                  <el-icon><ChatDotRound /></el-icon>
                  {{ post.replyCount }} 回复
                </span>
              </div>
            </div>
          </div>
        </div>
        <div class="post-content">{{ post.content }}</div>
      </el-card>
    </div>

    <!-- 发帖对话框 -->
    <el-dialog v-model="dialogVisible" title="发布帖子" width="50%" destroy-on-close>
      <el-form :model="newPost" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="newPost.title" placeholder="请输入标题" maxlength="50" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="newPost.content" type="textarea" rows="6" placeholder="请输入内容" maxlength="500" show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="createPost">发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Clock, ChatDotRound, ChatLineRound } from '@element-plus/icons-vue'
import request from '@/utils/request'
import storage from '@/utils/storage'

const router = useRouter()
const posts = ref([])
const dialogVisible = ref(false)
const newPost = ref({
  title: '',
  content: '',
  userId: storage.getUser().id
})

// 获取帖子列表
const loadPosts = async () => {
  const res = await request.get('/forum/posts')
  if (res.code === '200') {
    posts.value = res.data
  }
}

// 显示发帖对话框
const showCreateDialog = () => {
  if (!storage.getUser()) {
    ElMessage.warning('请先登录')
    return
  }
  dialogVisible.value = true
}

// 发布帖子
const createPost = async () => {
  if (!newPost.value.title || !newPost.value.content) {
    ElMessage.warning('请填写完整信息')
    return
  }
  const res = await request.post('/forum/post', newPost.value)
  if (res.code === '200') {
    ElMessage.success('发布成功')
    dialogVisible.value = false
    newPost.value.title = ''
    newPost.value.content = ''
    loadPosts()
  }
}

// 跳转到详情页
const goToDetail = (id) => {
  router.push(`/front/forum/detail/${id}`)
}

// 格式化日期
const formatDate = (date) => {
  return new Date(date).toLocaleString()
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.forum-page {
  padding: 30px;
  max-width: 1000px;
  margin: 0 auto;
}

.forum-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-left h2 {
  font-size: 24px;
  margin: 0;
  color: #303133;
}

.forum-stats {
  display: flex;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #606266;
  font-size: 14px;
}

.post-list {
  display: grid;
  gap: 20px;
}

.post-item {
  cursor: pointer;
  transition: all 0.3s;
  border: none;
  border-radius: 8px;
}

.post-item:hover {
  transform: translateY(-2px);
}

.post-header {
  margin-bottom: 15px;
}

.user-info {
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.post-meta {
  flex: 1;
}

.post-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #303133;
  line-height: 1.4;
}

.post-info {
  display: flex;
  align-items: center;
  gap: 15px;
  color: #909399;
  font-size: 14px;
}

.post-info .time,
.post-info .reply-count {
  display: flex;
  align-items: center;
  gap: 4px;
}

.post-content {
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.6;
  font-size: 14px;
  padding-left: 61px;
}

:deep(.el-tag--info) {
  border-color: #e4e7ed;
}

:deep(.el-button--primary) {
  background-color: var(--el-color-primary);
  border-color: var(--el-color-primary);
}

.el-dialog :deep(.el-form-item__label) {
  font-weight: 600;
}
</style> 