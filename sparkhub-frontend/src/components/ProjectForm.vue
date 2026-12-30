<template>
  <el-form
    :model="formData"
    :rules="formRules"
    ref="formRef"
    label-position="top"
    v-loading="loading || categoryLoading"
  >
    <el-divider content-position="left">
      <el-icon :size="16" style="margin-right: 8px"><Document /></el-icon>
      Thông tin cơ bản
    </el-divider>
    <el-form-item label="Tên dự án" prop="title">
      <el-input
        v-model="formData.title"
        placeholder="Đặt tên thật ấn tượng cho dự án"
        :prefix-icon="EditPen"
        size="large"
      ></el-input>
    </el-form-item>
    <el-form-item label="Giới thiệu dự án" prop="description">
      <el-input
        v-model="formData.description"
        type="textarea"
        :rows="3"
        placeholder="Mô tả ngắn gọn dự án (tối đa 200 chữ)"
        show-word-limit
        maxlength="200"
      ></el-input>
    </el-form-item>
    <el-form-item label="Ảnh bìa" prop="coverImage">
      <ImageUpload v-model="formData.coverImage" />
    </el-form-item>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="Số tiền mục tiêu (₫)" prop="goalAmount">
          <el-input-number
            v-model="formData.goalAmount"
            :min="1"
            :precision="2"
            :step="100"
            :prefix-icon="Money"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="Hạn chót" prop="endTime">
          <el-date-picker
            v-model="formData.endTime"
            type="datetime"
            placeholder="Chọn thời điểm kết thúc gọi vốn"
            value-format="YYYY-MM-DDTHH:mm:ss"
            :prefix-icon="Calendar"
            size="large"
            style="width: 100%"
          />
        </el-form-item>
      </el-col>
    </el-row>
    <el-form-item label="Danh mục" prop="categoryId">
      <el-select
        v-model="formData.categoryId"
        placeholder="Chọn danh mục"
        :prefix-icon="Grid"
        size="large"
        style="width: 100%"
        :loading="categoryLoading"
      >
        <el-option
          v-for="category in categoryList"
          :key="category.id"
          :label="category.name"
          :value="category.id"
        />
      </el-select>
    </el-form-item>

    <el-divider content-position="left">
      <el-icon :size="16" style="margin-right: 8px"><CollectionTag /></el-icon>
      Thiết lập gói thưởng
    </el-divider>

    <div v-if="formData.rewards.length === 0" style="text-align: center; margin: 20px 0">
      <el-empty description="Cần ít nhất một gói thưởng">
        <el-button type="primary" @click="addReward" :icon="Plus">Thêm gói thưởng đầu tiên</el-button>
      </el-empty>
    </div>

    <div v-for="(reward, index) in formData.rewards" :key="index" class="reward-form-card">
      <div class="reward-card-header">
        <span>Gói thưởng {{ index + 1 }}</span>
        <el-button type="danger" link @click="removeReward(index)" :icon="Delete">
          Xóa gói này
        </el-button>
      </div>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item
            label="Tên gói"
            :prop="'rewards.' + index + '.title'"
            :rules="{ required: true, message: 'Tên gói không được trống', trigger: 'blur' }"
          >
            <el-input v-model="reward.title" placeholder="Ví dụ: Ưu đãi đặt sớm"></el-input>
          </el-form-item>
        </el-col>

        <el-col :span="24">
          <el-form-item
            label="Mô tả gói"
            :prop="'rewards.' + index + '.description'"
            :rules="{ required: true, message: 'Mô tả gói không được trống', trigger: 'blur' }"
          >
            <el-input v-model="reward.description" type="textarea" :rows="2"></el-input>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item
            label="Số tiền ủng hộ (₫)"
            :prop="'rewards.' + index + '.amount'"
            :rules="[
              { required: true, message: 'Số tiền phải lớn hơn 0', trigger: 'blur' },
              { type: 'number', min: 1, message: 'Số tiền phải lớn hơn 0', trigger: 'blur' },
            ]"
          >
            <el-input-number v-model="reward.amount" :min="1" :precision="2" style="width: 100%" />
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item
            label="Số suất (0 là không giới hạn)"
            :prop="'rewards.' + index + '.stock'"
            :rules="[
              { required: true, message: 'Số suất phải từ 0 trở lên', trigger: 'blur' },
              { type: 'number', min: 0, message: 'Số suất phải từ 0 trở lên', trigger: 'blur' },
            ]"
          >
            <el-input-number v-model="reward.stock" :min="0" :step="1" style="width: 100%" />
          </el-form-item>
        </el-col>

        <el-col :span="24">
          <el-form-item
            label="Ảnh phần thưởng"
            :prop="'rewards.' + index + '.imageUrl'"
            :rules="{ required: true, message: 'Vui lòng tải ảnh phần thưởng', trigger: 'change' }"
          >
            <ImageUpload v-model="reward.imageUrl" />
          </el-form-item>
        </el-col>
      </el-row>
    </div>

    <el-form-item v-if="formData.rewards.length > 0">
      <el-button @click="addReward" style="width: 100%" :icon="Plus" dashed size="large">
        + Thêm gói thưởng
      </el-button>
    </el-form-item>
    <el-divider />
    <el-form-item>
      <el-button
        type="primary"
        @click="handleSubmit"
        :loading="loading"
        style="width: 100%"
        size="large"
      >
        {{ submitLabel }}
      </el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { PropType } from 'vue'
import type { ProjectCreateDTO } from '@/api/types/project'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import ImageUpload from '@/components/ImageUpload.vue'
import {
  EditPen,
  Document,
  Money,
  Calendar,
  Grid,
  CollectionTag,
  Plus,
  Delete,
} from '@element-plus/icons-vue'
import { getCategoryListApi } from '@/api/category'
import type { CategoryDTO } from '@/api/types/category'

// --- 1. Props & Emits (不变) ---
const props = defineProps({
  formData: {
    type: Object as PropType<ProjectCreateDTO>,
    required: true,
  },
  loading: {
    type: Boolean,
    default: false,
  },
  submitLabel: {
    type: String,
    default: 'Gửi',
  },
})
const emit = defineEmits(['submit'])

// --- 2. 内部逻辑 (不变) ---
const formRef = ref<FormInstance>()
const formRules = reactive<FormRules>({
  title: [{ required: true, message: 'Nhập tên dự án', trigger: 'blur' }],
  description: [{ required: true, message: 'Nhập giới thiệu dự án', trigger: 'blur' }],
  coverImage: [{ required: true, message: 'Tải ảnh bìa', trigger: 'blur' }],
  goalAmount: [
    { required: true, message: 'Nhập số tiền mục tiêu', trigger: 'blur' },
    { type: 'number', min: 1, message: 'Mục tiêu phải lớn hơn 0', trigger: 'blur' },
  ],
  endTime: [{ required: true, message: 'Chọn hạn chót', trigger: 'change' }],
  categoryId: [{ required: true, message: 'Chọn danh mục', trigger: 'change' }],
})

// --- 3. 加载分类 (不变) ---
const categoryList = ref<CategoryDTO[]>([])
const categoryLoading = ref(true)

onMounted(async () => {
  try {
    categoryList.value = await getCategoryListApi()
  } catch (err: any) {
    ElMessage.error(err.message || 'Không tải được danh mục')
  } finally {
    categoryLoading.value = false
  }
})

// --- 4. 回报档位 (修改) ---

/**
 * [修改] 添加一个新的回报档位
 */
const addReward = () => {
  props.formData.rewards.push({
    title: '',
    description: '',
    amount: 10,
    stock: 100,
    imageUrl: '', // <-- [新增] 必须添加 imageUrl 字段
  })
}

/**
 * 移除一个回报档位 (不变)
 */
const removeReward = (index: number) => {
  props.formData.rewards.splice(index, 1)
}

// --- 5. 提交 (不变) ---
const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (err) {
    ElMessage.error('Biểu mẫu có lỗi, vui lòng kiểm tra.')
    return
  }
  if (props.formData.rewards.length === 0) {
    ElMessage.warning('Thêm ít nhất một gói thưởng.')
    return
  }
  emit('submit')
}
</script>

<style scoped>
/* (样式不变) */
:deep(.el-form-item__label) {
  font-size: 14px;
  font-weight: 500;
}
:deep(.el-divider__text) {
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
}
.reward-form-card {
  margin-bottom: 20px;
  background-color: var(--spark-bg-color);
  border: 1px solid var(--spark-border-color);
  border-radius: 8px;
  padding: 20px;
}
.reward-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--spark-border-color);
}
.reward-card-header span {
  font-size: 16px;
  font-weight: 600;
  color: var(--spark-primary-color);
}
</style>
