<template>
  <div class="my-backings-view">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <el-icon><Collection /></el-icon>
          <span>Dự án tôi đã ủng hộ</span>
        </div>
      </template>

      <el-table :data="backingList" v-loading="loading" style="width: 100%">
        <el-table-column prop="projectTitle" label="Tên dự án" min-width="200">
          <template #default="{ row }">
            <el-link type="primary" :href="`/project/${row.projectId}`" target="_blank">
              {{ row.projectTitle }}
            </el-link>
          </template>
        </el-table-column>

        <el-table-column prop="rewardTitle" label="Gói thưởng" min-width="180" />

        <el-table-column prop="backingAmount" label="Số tiền ủng hộ (₫)" width="150" align="right">
          <template #default="{ row }">
            <span class="amount-raised">{{ row.backingAmount.toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="Trạng thái đơn" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTypeFormatter(row.status)">
              {{ statusFormatter(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="Thời điểm ủng hộ" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="Nhận quà" width="110">
          <template #default="{ row }">
            <el-button v-if="row.status <= 1" link type="primary" @click="openAddress(row.id)">Địa chỉ</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog v-model="dialog" title="Địa chỉ nhận quà" width="420px">
        <el-input v-model="form.recipientName" placeholder="Họ tên người nhận" maxlength="100" />
        <el-input v-model="form.phone" placeholder="Số điện thoại (10 số)" maxlength="10" />
        <el-input v-model="form.address" type="textarea" placeholder="Địa chỉ" maxlength="300" />
        <p>Thông tin này được gửi cho chủ dự án để giao quà.</p>
        <template #footer><el-button type="primary" @click="saveAddress">Lưu</el-button></template>
      </el-dialog>

      <el-empty v-if="!loading && backingList.length === 0" description="Bạn chưa ủng hộ dự án nào" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { shippingApi } from '@/api/shipping'
import { ElMessage } from 'element-plus'
import { getMyBackingsApi } from '@/api/backing'
import type { Backing } from '@/api/types/backing'
import { Collection } from '@element-plus/icons-vue'

const dialog = ref(false)
const currentId = ref(0)
const form = ref({ recipientName: '', phone: '', address: '' })
const openAddress = async (id: number) => {
  currentId.value = id
  const saved = await shippingApi<typeof form.value | null>(`my/${id}`)
  form.value = saved ?? { recipientName: '', phone: '', address: '' }
  dialog.value = true
}
const saveAddress = async () => {
  await shippingApi(`my/${currentId.value}`, form.value)
  ElMessage.success('Đã lưu địa chỉ nhận quà')
  dialog.value = false
}
const loading = ref(true)
const backingList = ref<Backing[]>([])

onMounted(() => {
  const result = new URLSearchParams(window.location.search).get('vnpay')
  if (result === 'success') ElMessage.success('Thanh toán VNPAY thành công')
  if (result === 'failed') ElMessage.error('Thanh toán VNPAY không thành công')
  if (result === 'refund') ElMessage.warning('Đơn đã quá hạn hoặc hết suất, đang chờ hoàn tiền')
  fetchMyBackings()
})

const fetchMyBackings = async () => {
  loading.value = true
  try {
    const res = await getMyBackingsApi()
    backingList.value = res
  } catch (err: any) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

const statusFormatter = (status: number) => {
  switch (status) {
    case 0:
      return 'Chờ thanh toán'
    case 1:
      return 'Đã thanh toán'
    case 2:
      return 'Đã hủy'
    case 3:
      return 'Chờ hoàn tiền'
    default:
      return 'Không rõ'
  }
}

const statusTypeFormatter = (status: number) => {
  switch (status) {
    case 0:
      return 'warning' // 待支付 (活力黄)
    case 1:
      return 'success' // 已支付 (绿色)
    case 2:
      return 'info' // 已取消 (灰色)
    default:
      return 'info'
  }
}

const formatDateTime = (dateTimeStr: string) => {
  if (!dateTimeStr) return '--'
  try {
    const date = new Date(dateTimeStr)
    return date.toLocaleString('vi-VN', { hour12: false })
  } catch (e) {
    return dateTimeStr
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
