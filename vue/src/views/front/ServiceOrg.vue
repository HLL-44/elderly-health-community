<template>
  <div class="service-org-container">
    <div class="search-bar">
      <el-input
        v-model="searchQuery"
        placeholder="搜索服务机构"
        prefix-icon="el-icon-search"
        @input="handleSearch"
        clearable
      />
    </div>
    
    <el-row :gutter="20" class="org-list">
      <el-col :span="8" v-for="org in orgList" :key="org.id">
        <el-card class="org-card" @click="viewDetail(org.id)">
          <div class="org-logo">
            <img :src="org.logo || defaultLogo" alt="机构logo">
          </div>
          <div class="org-info">
            <h3>{{ org.name }}</h3>
            <div class="org-type">
              <el-tag size="small" type="success">{{ org.type }}</el-tag>
            </div>
            <p class="org-desc">{{ org.description }}</p>
            <div class="org-contact-info">
              <div class="phone">
                <el-icon><Phone /></el-icon>
                {{ org.phone }}
              </div>
              <div class="address">
                <el-icon><Location /></el-icon>
                {{ org.address }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Phone, Location } from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'ServiceOrg',
  components: {
    Phone,
    Location
  },
  setup() {
    const router = useRouter()
    const searchQuery = ref('')
    const orgList = ref([])
    const defaultLogo = '/path/to/default-logo.png'

    const loadOrgList = async () => {
      try {
        const params = {
          name: searchQuery.value
        }
        const res = await request.get('/serviceOrg/selectAll', { params })
        orgList.value = res.data
      } catch (error) {
        console.error('加载服务机构列表失败:', error)
      }
    }

    const handleSearch = () => {
      loadOrgList()
    }

    const viewDetail = (id) => {
      router.push(`/front/service-org-detail/${id}`)
    }

    onMounted(() => {
      loadOrgList()
    })

    return {
      searchQuery,
      orgList,
      defaultLogo,
      handleSearch,
      viewDetail
    }
  }
}
</script>

<style scoped>
.service-org-container {
  padding: 20px;
}

.search-bar {
  margin-bottom: 20px;
}

.org-list {
  margin-bottom: 20px;
}

.org-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  height: 100%;
}

.org-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1);
}

.org-logo {
  text-align: center;
  margin-bottom: 15px;
}

.org-logo img {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
}

.org-info h3 {
  margin: 0 0 10px;
  font-size: 18px;
  color: #303133;
}

.org-type {
  margin-bottom: 10px;
}

.org-desc {
  margin: 10px 0;
  color: #666;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  line-height: 1.5;
}

.org-contact-info {
  color: #666;
  font-size: 14px;
}

.org-contact-info .phone,
.org-contact-info .address {
  display: flex;
  align-items: center;
  margin-top: 8px;
}

.org-contact-info .el-icon {
  margin-right: 5px;
  color: #909399;
}

.org-contact-info .address {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 1;
  overflow: hidden;
}
</style> 