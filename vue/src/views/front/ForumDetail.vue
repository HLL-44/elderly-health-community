<template>
  <div class="forum-detail">
    <!-- 返回按钮 -->
    <div class="back-link" @click="router.push('/front/forum')">
      <el-icon><ArrowLeft /></el-icon>
      返回论坛
    </div>

    <!-- 帖子内容 -->
    <el-card class="post-card" v-if="post" shadow="never">
      <div class="post-header">
        <h1>{{ post.title }}</h1>
        <div class="author-info">
          <el-avatar :size="46" :src="post.avatar || '@/assets/imgs/avatar.png'" />
          <div class="post-meta">
            <div class="author-name">{{ post.userName }}</div>
            <div class="post-time">
              <el-icon><Clock /></el-icon>
              {{ formatDate(post.createTime) }}
              <el-button v-if="isAuthor" type="danger" link @click="deletePost" class="delete-btn">
                <el-icon><Delete /></el-icon>删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <div class="post-content">{{ post.content }}</div>
    </el-card>

    <!-- 回复区域 -->
    <div class="reply-section" v-if="post">
      <div class="reply-header">
        <h3>全部回复 <span class="reply-count">({{ post?.replyCount || 0 }})</span></h3>
        <el-button type="primary" @click="showReplyDialog()" plain>
          <el-icon><ChatDotRound /></el-icon>写回复
        </el-button>
      </div>

      <!-- 回复列表 -->
      <div class="reply-list">
        <el-card v-for="reply in post?.replies" :key="reply.id" class="reply-item" shadow="never">
          <div class="reply-header">
            <div class="author-info">
              <el-avatar :size="40" :src="reply.avatar || '@/assets/imgs/avatar.png'" />
              <div class="reply-meta">
                <div class="meta-header">
                  <span class="author-name">{{ reply.userName }}</span>
                  <span class="reply-time">{{ formatDate(reply.createTime) }}</span>
                </div>
                <div class="reply-content">{{ reply.content }}</div>
                <div class="reply-actions">
                  <el-button type="primary" link @click="showReplyDialog(reply.id)">
                    <el-icon><ChatDotRound /></el-icon>回复
                  </el-button>
                  <el-button v-if="reply.userId === userId" type="danger" link @click="deleteReply(reply.id)">
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </div>
              </div>
            </div>
          </div>

          <!-- 楼中楼回复 -->
          <div v-if="reply.children && reply.children.length > 0" class="sub-replies">
            <div v-for="subReply in reply.children" :key="subReply.id" class="sub-reply-item">
              <div class="author-info">
                <el-avatar :size="36" :src="subReply.avatar || '@/assets/imgs/avatar.png'" />
                <div class="reply-meta">
                  <div class="meta-header">
                    <span class="author-name">{{ subReply.userName }}</span>
                    <span class="reply-time">{{ formatDate(subReply.createTime) }}</span>
                  </div>
                  <div class="reply-content">{{ subReply.content }}</div>
                  <div class="reply-actions">
                    <el-button v-if="subReply.userId === userId" type="danger" link @click="deleteReply(subReply.id)">
                      <el-icon><Delete /></el-icon>删除
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 回复对话框 -->
    <el-dialog v-model="dialogVisible" :title="replyTitle" width="50%" destroy-on-close>
      <el-form :model="newReply">
        <el-form-item>
          <el-input v-model="newReply.content" type="textarea" rows="4" placeholder="请输入回复内容" maxlength="300" show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReply">发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Clock, ChatDotRound, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'
import storage from '@/utils/storage'

const route = useRoute()
const router = useRouter()
const post = ref(null)
const dialogVisible = ref(false)
const userId = computed(() => storage.getUser()?.id)
const isAuthor = computed(() => post.value?.userId === userId.value)

const newReply = ref({
  postId: route.params.id,
  userId: userId.value,
  content: '',
  parentId: null
})

const replyTitle = computed(() => newReply.value.parentId ? '回复评论' : '回复帖子')

// 加载帖子详情
const loadPost = async () => {
  const res = await request.get(`/forum/post/${route.params.id}`)
  if (res.code === '200') {
    post.value = res.data
  }
}

// 显示回复对话框
const showReplyDialog = (parentId = null) => {
  if (!storage.getUser()) {
    ElMessage.warning('请先登录')
    return
  }
  newReply.value.parentId = parentId
  dialogVisible.value = true
}

// 提交回复
const submitReply = async () => {
  if (!newReply.value.content) {
    ElMessage.warning('请输入回复内容')
    return
  }
  const res = await request.post('/forum/reply', newReply.value)
  if (res.code === '200') {
    ElMessage.success('回复成功')
    dialogVisible.value = false
    newReply.value.content = ''
    loadPost()
  }
}

// 删除帖子
const deletePost = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这个帖子吗？', '提示', {
      type: 'warning'
    })
    const res = await request.delete(`/forum/post/${post.value.id}`)
    if (res.code === '200') {
      ElMessage.success('删除成功')
      router.push('/front/forum')
    }
  } catch (e) {
    // 用户取消删除
  }
}

// 删除回复
const deleteReply = async (replyId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条回复吗？', '提示', {
      type: 'warning'
    })
    const res = await request.delete(`/forum/reply/${replyId}`)
    if (res.code === '200') {
      ElMessage.success('删除成功')
      loadPost()
    }
  } catch (e) {
    // 用户取消删除
  }
}

// 格式化日期
const formatDate = (date) => {
  return new Date(date).toLocaleString()
}

onMounted(() => {
  loadPost()
})
</script>

<style scoped>
.forum-detail {
  padding: 30px;
  max-width: 1000px;
  margin: 0 auto;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: #606266;
  font-size: 14px;
  margin-bottom: 20px;
  cursor: pointer;
  transition: color 0.3s;
}

.back-link:hover {
  color: var(--el-color-primary);
}

.post-card {
  margin-bottom: 30px;
  border-radius: 8px;
}

.post-header {
  margin-bottom: 20px;
}

.post-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
  line-height: 1.4;
}

.author-info {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
}

.post-meta, .reply-meta {
  flex: 1;
}

.author-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.post-time, .reply-time {
  color: #909399;
  font-size: 13px;
}

.delete-btn {
  margin-left: 15px;
}

.post-content {
  font-size: 16px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
  padding: 20px 0;
}

.reply-section {
  margin-top: 40px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.reply-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.reply-count {
  color: #909399;
  font-weight: normal;
}

.reply-list {
  display: grid;
  gap: 20px;
}

.reply-item {
  border-radius: 8px;
}

.reply-meta {
  flex: 1;
  width: 100%;
}

.meta-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.reply-content {
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
  white-space: pre-wrap;
  margin-bottom: 8px;
}

.reply-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sub-replies {
  margin: 15px 0 0 52px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.sub-reply-item {
  padding: 15px 0;
  border-bottom: 1px solid #ebeef5;
}

.sub-reply-item:first-child {
  padding-top: 0;
}

.sub-reply-item:last-child {
  padding-bottom: 0;
  border-bottom: none;
}

:deep(.el-button--primary.is-link),
:deep(.el-button--danger.is-link) {
  padding: 0;
  height: auto;
  font-size: 13px;
}

:deep(.el-button [class*=el-icon] + span) {
  margin-left: 4px;
}
</style> 