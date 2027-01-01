<template>
  <el-card style="max-width: 1200px; margin: 24px auto">
    <template #header>
      Người ủng hộ đã thanh toán
      <el-button style="float: right" :disabled="!rows.length" @click="exportCsv">Xuất CSV</el-button>
    </template>
    <el-table :data="rows">
      <el-table-column prop="username" label="Tài khoản" width="110" />
      <el-table-column prop="rewardTitle" label="Gói thưởng" min-width="150" />
      <el-table-column prop="recipientName" label="Người nhận" width="140" />
      <el-table-column prop="phone" label="Điện thoại" width="120" />
      <el-table-column prop="address" label="Địa chỉ" min-width="180" />
      <el-table-column label="Trạng thái" width="140">
        <template #default="{ row }">
          <el-select v-model="row.shippingStatus">
            <el-option v-for="(t, i) in labels" :key="i" :label="t" :value="i" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="Đơn vị, mã vận đơn" width="170">
        <template #default="{ row }">
          <el-input v-model="row.carrier" placeholder="Đơn vị" maxlength="50" />
          <el-input v-model="row.trackingCode" placeholder="Mã vận đơn" maxlength="50" />
        </template>
      </el-table-column>
      <el-table-column width="80">
        <template #default="{ row }">
          <el-button link type="primary" @click="save(row)">Lưu</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { shippingApi } from '@/api/shipping'

interface Row {
  backingId: number
  username: string
  rewardTitle: string
  amount: number
  recipientName?: string
  phone?: string
  address?: string
  shippingStatus: number
  carrier?: string
  trackingCode?: string
}
const labels = ['Chưa gửi', 'Đã gửi', 'Đã giao']
const projectId = useRoute().params.id
const rows = ref<Row[]>([])
const load = async () => {
  rows.value = await shippingApi<Row[]>(`project/${projectId}`)
}
onMounted(load)

const save = async (row: Row) => {
  try {
    await shippingApi(`project/${projectId}/${row.backingId}`, row)
    ElMessage.success('Đã cập nhật')
  } finally {
    await load()
  }
}

// Chặn ô bắt đầu bằng = + - @ để Excel không chạy như công thức
const cell = (v: unknown) => {
  const s = String(v ?? '')
  return `"${(/^[=+\-@]/.test(s) ? "'" + s : s).replace(/"/g, '""')}"`
}
const exportCsv = () => {
  const data = [
    ['Tài khoản', 'Gói thưởng', 'Số tiền', 'Người nhận', 'Điện thoại', 'Địa chỉ', 'Trạng thái', 'Mã vận đơn'],
    ...rows.value.map((r) => [r.username, r.rewardTitle, r.amount, r.recipientName, r.phone, r.address,
      labels[r.shippingStatus], r.trackingCode]),
  ]
  const blob = new Blob(['\ufeff' + data.map((l) => l.map(cell).join(',')).join('\r\n')], { type: 'text/csv' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = `nguoi-ung-ho-${projectId}.csv`
  a.click()
  URL.revokeObjectURL(a.href)
}
</script>
