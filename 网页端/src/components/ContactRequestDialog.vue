<template>
  <el-dialog 
    v-model="visible" 
    title="申请联系" 
    width="520px" 
    :close-on-click-modal="false"
    class="contact-request-dialog"
  >
    <!-- 装饰元素 -->
    <div class="dialog-decoration">
      <div class="deco-line-top"></div>
      <div class="deco-corner top-left"></div>
      <div class="deco-corner top-right"></div>
      <div class="deco-corner bottom-left"></div>
      <div class="deco-corner bottom-right"></div>
    </div>

    <!-- 图标头部 -->
    <div class="dialog-icon-header">
      <div class="icon-wrapper">
        <el-icon :size="24"><UserFilled /></el-icon>
      </div>
      <div class="header-text">
        <h4>发送联系申请</h4>
        <p>请填写申请理由，让对方更了解您的需求</p>
      </div>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="request-form">
      <el-form-item label="申请理由" prop="reason">
        <el-input 
          v-model="form.reason" 
          type="textarea" 
          :rows="4" 
          placeholder="请说明您为什么想联系对方..."
          maxlength="500"
          show-word-limit
          class="form-textarea"
        />
      </el-form-item>
      <el-form-item label="自我介绍" prop="selfIntro">
        <el-input 
          v-model="form.selfIntro" 
          type="textarea" 
          :rows="4" 
          placeholder="请简要介绍自己，让对方更了解您..."
          maxlength="500"
          show-word-limit
          class="form-textarea"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button class="cancel-btn" @click="visible = false">取消</el-button>
        <el-button type="primary" class="submit-btn" :loading="loading" @click="submitForm">
          <el-icon v-if="!loading"><Check /></el-icon>
          提交申请
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Check } from '@element-plus/icons-vue'
import api from '@/api'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  postId: {
    type: Number,
    default: null
  },
  postType: {
    type: String,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const formRef = ref(null)
const loading = ref(false)
const form = ref({
  reason: '',
  selfIntro: ''
})

const rules = {
  reason: [
    { required: true, message: '请填写申请理由', trigger: 'blur' },
    { min: 10, message: '申请理由至少10个字符', trigger: 'blur' }
  ],
  selfIntro: [
    { required: true, message: '请填写自我介绍', trigger: 'blur' },
    { min: 10, message: '自我介绍至少10个字符', trigger: 'blur' }
  ]
}

watch(visible, (val) => {
  if (!val) {
    form.value = { reason: '', selfIntro: '' }
    formRef.value?.resetFields()
  }
})

const submitForm = async () => {
  if (!props.postId) {
    ElMessage.error('帖子信息缺失')
    return
  }

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const result = await api.createContactRequest({
      postId: props.postId,
      postType: props.postType,
      reason: form.value.reason,
      selfIntro: form.value.selfIntro
    })
    
    if (result.status === 'approved') {
      ElMessage.success('申请已自动通过，您现在可以联系对方了')
    } else {
      ElMessage.success('申请已提交，请等待对方审核')
    }
    
    visible.value = false
    emit('success', result)
  } catch (error) {
    const errorMsg = error.response?.data?.message || error.response?.data?.error || '提交失败'
    ElMessage.error(errorMsg)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.contact-request-dialog {
  --dialog-radius: var(--radius-xl);
}

/* 对话框样式 */
:deep(.el-dialog) {
  border-radius: var(--radius-xl) !important;
  background: var(--bg-secondary) !important;
  border: 1px solid var(--border-color) !important;
  box-shadow: var(--shadow-xl) !important;
  overflow: hidden;
  position: relative;
}

:deep(.el-dialog__header) {
  display: none;
}

:deep(.el-dialog__body) {
  padding: 0 !important;
  color: var(--text-secondary) !important;
}

:deep(.el-dialog__footer) {
  padding: 20px 28px 28px !important;
  border-top: 1px solid var(--border-light) !important;
  background: var(--bg-tertiary);
}

/* 装饰元素 */
.dialog-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.deco-line-top {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gradient-gold);
}

.deco-corner {
  position: absolute;
  width: 16px;
  height: 16px;
  border-color: var(--border-color);
  border-style: solid;
}

.deco-corner.top-left {
  top: 16px;
  left: 16px;
  border-width: 2px 0 0 2px;
}

.deco-corner.top-right {
  top: 16px;
  right: 16px;
  border-width: 2px 2px 0 0;
}

.deco-corner.bottom-left {
  bottom: 16px;
  left: 16px;
  border-width: 0 0 2px 2px;
}

.deco-corner.bottom-right {
  bottom: 16px;
  right: 16px;
  border-width: 0 2px 2px 0;
}

/* 图标头部 */
.dialog-icon-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 28px 28px 20px;
  background: linear-gradient(135deg, var(--primary-surface) 0%, transparent 100%);
  border-bottom: 1px solid var(--border-light);
}

.icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-lg);
  background: var(--gradient-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-primary);
  position: relative;
}

.icon-wrapper::after {
  content: '';
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  border: 2px solid var(--gold);
  border-radius: calc(var(--radius-lg) + 2px);
  opacity: 0.3;
}

.header-text h4 {
  margin: 0 0 4px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  font-family: 'Noto Serif SC', Georgia, serif;
}

.header-text p {
  margin: 0;
  font-size: 13px;
  color: var(--text-muted);
}

/* 表单样式 */
.request-form {
  padding: 24px 28px;
}

:deep(.el-form-item__label) {
  color: var(--text-primary) !important;
  font-weight: 500;
  font-size: 14px;
  padding-bottom: 8px;
}

:deep(.el-textarea__inner) {
  background: var(--bg-tertiary) !important;
  border: 1px solid var(--border-color) !important;
  border-radius: var(--radius-md) !important;
  color: var(--text-primary) !important;
  font-size: 14px;
  line-height: 1.6;
  padding: 12px 16px;
  transition: all 0.2s ease;
}

:deep(.el-textarea__inner:hover) {
  border-color: var(--primary-color) !important;
}

:deep(.el-textarea__inner:focus) {
  border-color: var(--primary-color) !important;
  box-shadow: 0 0 0 3px var(--primary-surface) !important;
}

:deep(.el-textarea__inner::placeholder) {
  color: var(--text-placeholder) !important;
}

:deep(.el-input__count) {
  color: var(--text-muted) !important;
  background: transparent !important;
}

/* 底部按钮 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-btn {
  background: var(--bg-secondary) !important;
  border: 1px solid var(--border-color) !important;
  color: var(--text-secondary) !important;
  border-radius: var(--radius-md) !important;
  padding: 10px 24px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.cancel-btn:hover {
  border-color: var(--text-muted) !important;
  color: var(--text-primary) !important;
  background: var(--bg-tertiary) !important;
}

.submit-btn {
  background: var(--gradient-primary) !important;
  border: none !important;
  color: white !important;
  border-radius: var(--radius-md) !important;
  padding: 10px 28px;
  font-weight: 500;
  transition: all 0.2s ease;
  box-shadow: var(--shadow-sm);
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-primary) !important;
}

.submit-btn:active {
  transform: translateY(0);
}

/* 动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.dialog-icon-header {
  animation: fadeIn 0.3s ease;
}

.request-form {
  animation: fadeIn 0.3s ease 0.1s both;
}
</style>
