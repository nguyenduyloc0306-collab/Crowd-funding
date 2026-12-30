<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <el-icon><User /></el-icon>
        <span>Quản lý người dùng</span>
      </div>
    </template>

    <el-table :data="userList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="Tên đăng nhập" />
      <el-table-column prop="email" label="Email" />

      <el-table-column label="Vai trò cơ bản" width="100">
        <template #default="{ row }">
          <el-tag v-if="hasRole(row, 'ROLE_USER')" type="info">Người dùng</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="Người tạo (Creator)" width="150" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="hasRole(row, 'ROLE_CREATOR')"
            :loading="row.loading"
            :before-change="() => handleRoleChange(row, 'ROLE_CREATOR')"
          />
        </template>
      </el-table-column>

      <el-table-column label="Quản trị (Admin)" width="150" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="hasRole(row, 'ROLE_ADMIN')"
            :loading="row.loading"
            :before-change="() => handleRoleChange(row, 'ROLE_ADMIN')"
            :disabled="isSelf(row)"
          />
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && userList.length === 0" description="Chưa có người dùng" />
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAdminUserListApi, updateUserRoleApi } from '@/api/admin'
import type { UserAdminDTO } from '@/api/types/admin'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User } from '@element-plus/icons-vue'

const loading = ref(true)
const userStore = useUserStore()
type UserAdminDTOWithLoading = UserAdminDTO & { loading?: boolean }
const userList = ref<UserAdminDTOWithLoading[]>([])

const listParams = ref({
  pageNum: 1,
  pageSize: 10,
})

onMounted(() => {
  fetchUsers()
})

const fetchUsers = async () => {
  loading.value = true
  try {
    const res = await getAdminUserListApi(listParams.value)
    userList.value = res.list
  } catch (err: any) {
    ElMessage.error(err.message || 'Tải thất bại')
  } finally {
    loading.value = false
  }
}

const hasRole = (user: UserAdminDTO, roleName: string) => {
  if (!user.roles || !Array.isArray(user.roles)) return false
  return user.roles.some((r: any) => (r.name || r) === roleName)
}
const isSelf = (user: UserAdminDTO) => {
  return user.username === userStore.userInfo?.username
}
const handleRoleChange = async (user: UserAdminDTOWithLoading, roleName: string) => {
  const isAdd = !hasRole(user, roleName)
  const actionText = isAdd ? 'Cấp' : 'Gỡ'
  if (isSelf(user) && roleName === 'ROLE_ADMIN' && !isAdd) {
    ElMessage.error('Không thể tự gỡ quyền quản trị của mình')
    return false
  }
  try {
    await ElMessageBox.confirm(
      `Bạn chắc chắn muốn ${actionText} [${user.username}] quyền ${translateRole(roleName)} không?`,
      'Xác nhận đổi quyền',
      { type: 'warning' },
    )
    user.loading = true
    const res = await updateUserRoleApi(user.id, {
      roleName: roleName,
      isAdd: isAdd,
    })
    user.roles = res.roles
    ElMessage.success('Đã cập nhật quyền')
    return true
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || 'Thao tác thất bại')
    }
    return false
  } finally {
    user.loading = false
  }
}
const translateRole = (role: string) => {
  switch (role) {
    case 'ROLE_ADMIN':
      return 'Quản trị viên'
    case 'ROLE_CREATOR':
      return 'Người tạo'
    case 'ROLE_USER':
      return 'Người dùng'
    default:
      return role
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-color-primary); /* 标题使用“专业蓝” */
}
.card-header .el-icon {
  margin-right: 8px;
}
</style>
