<template>
  <div class="my-favorites-view">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <el-icon><Star /></el-icon>
          <span>Yêu thích</span>
        </div>
      </template>

      <el-table :data="favoriteList" v-loading="loading" style="width: 100%">
        <el-table-column prop="title" label="Tên dự án" min-width="200">
          <template #default="{ row }">
            <el-link type="primary" :href="`/project/${row.id}`" target="_blank">
              {{ row.title }}
            </el-link>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="Trạng thái dự án" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTypeFormatter(row.status)">
              {{ statusFormatter(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="goalAmount" label="Số tiền mục tiêu (₫)" width="150" align="right">
          <template #default="{ row }">
            {{ row.goalAmount.toFixed(2) }}
          </template>
        </el-table-column>

        <el-table-column prop="currentAmount" label="Đã huy động (₫)" width="150" align="right">
          <template #default="{ row }">
            <span class="amount-raised">{{ row.currentAmount.toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" link size="small" @click="handleRemoveFavorite(row.id)">
              Bỏ yêu thích
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && favoriteList.length === 0" description="Bạn chưa có dự án yêu thích" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMyFavoritesApi, removeFavoriteApi } from '@/api/favorite'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { ProjectSummaryDTO } from '@/api/types/project'
import { Star } from '@element-plus/icons-vue'

const loading = ref(true)
const favoriteList = ref<ProjectSummaryDTO[]>([])

onMounted(() => {
  fetchMyFavorites()
})

const fetchMyFavorites = async () => {
  loading.value = true
  try {
    const res = await getMyFavoritesApi()
    favoriteList.value = res
  } catch (err: any) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const handleRemoveFavorite = async (projectId: number) => {
  try {
    await ElMessageBox.confirm('Bỏ dự án này khỏi danh sách yêu thích?', 'Bỏ yêu thích', {
      confirmButtonText: 'Đồng ý',
      cancelButtonText: 'Hủy',
      type: 'warning',
    })
    await removeFavoriteApi(projectId)
    ElMessage.success('Đã bỏ yêu thích')
    favoriteList.value = favoriteList.value.filter((p) => p.id !== projectId)
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || 'Thao tác thất bại')
    }
  }
}

const statusFormatter = (status: number) => {
  switch (status) {
    case 0:
      return 'Chờ duyệt'
    case 1:
      return 'Đang gọi vốn'
    case 2:
      return 'Thành công'
    case 3:
      return 'Thất bại'
    default:
      return 'Không rõ'
  }
}

/**
 * 格式化项目状态 (type)
 */
const statusTypeFormatter = (status: number) => {
  switch (status) {
    case 0:
      return 'info' // 审核中 (灰色)
    case 1:
      return 'primary' // 众筹中 (生机青)
    case 2:
      return 'success' // 成功 (绿色)
    case 3:
      return 'danger' // 失败 (红色)
    default:
      return 'info'
  }
}
</script>

<style scoped>
/* 卡片标题样式 (同 ProfileView) */
.card-header {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: var(--spark-text-primary);
}
.card-header .el-icon {
  margin-right: 8px;
  color: var(--spark-primary-color); /* 生机青 */
}

/* 高亮“已筹集”或“支持”金额 */
.amount-raised {
  color: var(--spark-accent-color); /* 活力黄 */
  font-weight: 600;
}
</style>
