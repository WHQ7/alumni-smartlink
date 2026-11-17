<template>
  <div class="register page-container">
    <div class="register-background">
      <div class="bg-gradient"></div>
      <div class="deco-line"></div>
      <div class="deco-corner top-left"></div>
      <div class="deco-corner top-right"></div>
      <div class="deco-corner bottom-left"></div>
      <div class="deco-corner bottom-right"></div>
    </div>
    
    <div class="register-container">
      <div class="card-decoration">
        <div class="deco-corner top-left"></div>
        <div class="deco-corner top-right"></div>
        <div class="deco-corner bottom-left"></div>
        <div class="deco-corner bottom-right"></div>
      </div>
      
      <div class="register-header">
        <div class="brand-wrapper">
          <div class="brand-mark"></div>
          <div class="brand-info">
            <h1>校友智联</h1>
            <span class="subtitle">Alumni Connect</span>
          </div>
        </div>
        <p class="welcome-text">填写信息，开启校友之旅</p>
      </div>
      
      <el-form :model="form" :rules="rules" ref="formRef" class="register-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="用户名"
            size="large"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="密码"
            size="large"
            show-password
            prefix-icon="Lock"
          />
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码"
            size="large"
            show-password
            prefix-icon="Lock"
          />
        </el-form-item>
        
        <el-form-item prop="nickname">
          <el-input 
            v-model="form.nickname" 
            placeholder="昵称"
            size="large"
            prefix-icon="UserFilled"
          />
        </el-form-item>
        
        <el-form-item prop="email">
          <el-input 
            v-model="form.email" 
            placeholder="邮箱（选填）"
            size="large"
            prefix-icon="Message"
          />
        </el-form-item>
        
        <el-form-item prop="graduationYear">
          <el-select 
            v-model="form.graduationYear" 
            placeholder="毕业年份"
            size="large"
            style="width: 100%"
            prefix-icon="Calendar"
          >
            <el-option 
              v-for="year in years" 
              :key="year" 
              :label="`${year}届`" 
              :value="year"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item prop="universityId">
          <el-select 
            v-model="form.universityId" 
            placeholder="请选择学校（注册后不可修改）"
            size="large"
            style="width: 100%"
            filterable
            :loading="universitiesLoading"
          >
            <el-option 
              v-for="university in universities" 
              :key="university.id" 
              :label="university.name" 
              :value="university.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item prop="majorId">
          <el-select 
            v-model="form.majorId" 
            placeholder="请选择专业（注册后不可修改）"
            size="large"
            style="width: 100%"
            filterable
            :loading="majorsLoading"
          >
            <el-option-group
              v-for="category in majorCategories"
              :key="category"
              :label="category"
            >
              <el-option 
                v-for="major in getMajorsByCategory(category)" 
                :key="major.id" 
                :label="major.name" 
                :value="major.id"
              />
            </el-option-group>
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            立即注册
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="register-footer">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import api from '../api'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const universitiesLoading = ref(false)
const majorsLoading = ref(false)

const universities = ref([])
const majors = ref([])

const currentYear = new Date().getFullYear()
const years = computed(() => {
  return Array.from({ length: 20 }, (_, i) => currentYear - i)
})

const majorCategories = computed(() => {
  const categories = [...new Set(majors.value.map(m => m.category))]
  return categories.sort()
})

const getMajorsByCategory = (category) => {
  return majors.value.filter(m => m.category === category)
}

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: '',
  graduationYear: null,
  universityId: null,
  majorId: null
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  graduationYear: [
    { required: true, message: '请选择毕业年份', trigger: 'change' }
  ],
  universityId: [
    { required: true, message: '请选择学校', trigger: 'change' }
  ],
  majorId: [
    { required: true, message: '请选择专业', trigger: 'change' }
  ]
}

const loadUniversities = async () => {
  universitiesLoading.value = true
  try {
    const res = await api.getUniversities()
    universities.value = res || []
  } catch (error) {
  } finally {
    universitiesLoading.value = false
  }
}

const loadMajors = async () => {
  majorsLoading.value = true
  try {
    const res = await api.getMajors()
    majors.value = res || []
  } catch (error) {
  } finally {
    majorsLoading.value = false
  }
}

onMounted(() => {
  loadUniversities()
  loadMajors()
})

const handleRegister = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    
    const data = {
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      email: form.email,
      graduationYear: form.graduationYear,
      universityId: form.universityId,
      majorId: form.majorId
    }
    
    await userStore.register(data)
    ElMessage.success('注册成功')
    router.push('/')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || error.response?.data?.error || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-primary);
  padding: 40px 20px;
  position: relative;
  overflow: hidden;
}

.register-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  z-index: 0;
}

.bg-gradient {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: 
    radial-gradient(circle at 20% 20%, rgba(30, 58, 95, 0.03) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(184, 134, 11, 0.03) 0%, transparent 50%);
}

.deco-line {
  position: absolute;
  top: 40px;
  left: 40px;
  right: 40px;
  bottom: 40px;
  border: 1px solid rgba(184, 134, 11, 0.1);
  border-radius: var(--radius-lg);
}

.deco-corner {
  position: absolute;
  width: 32px;
  height: 32px;
  border-color: var(--gold);
  border-style: solid;
  opacity: 0.3;
}

.deco-corner.top-left {
  top: 32px;
  left: 32px;
  border-width: 2px 0 0 2px;
}

.deco-corner.top-right {
  top: 32px;
  right: 32px;
  border-width: 2px 2px 0 0;
}

.deco-corner.bottom-left {
  bottom: 32px;
  left: 32px;
  border-width: 0 0 2px 2px;
}

.deco-corner.bottom-right {
  bottom: 32px;
  right: 32px;
  border-width: 0 2px 2px 0;
}

.register-container {
  width: 440px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 40px 36px;
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--border-color);
  position: relative;
  z-index: 1;
  max-height: 90vh;
  overflow-y: auto;
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.card-decoration .deco-corner {
  width: 20px;
  height: 20px;
  opacity: 1;
}

.card-decoration .deco-corner.top-left {
  top: 12px;
  left: 12px;
}

.card-decoration .deco-corner.top-right {
  top: 12px;
  right: 12px;
}

.card-decoration .deco-corner.bottom-left {
  bottom: 12px;
  left: 12px;
}

.card-decoration .deco-corner.bottom-right {
  bottom: 12px;
  right: 12px;
}

.register-header {
  text-align: center;
  margin-bottom: 28px;
}

.brand-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  margin-bottom: 16px;
}

.brand-mark {
  width: 4px;
  height: 40px;
  background: var(--gradient-gold);
  border-radius: 2px;
}

.brand-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.register-header h1 {
  font-family: 'Noto Serif SC', 'Source Han Serif SC', Georgia, serif;
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
  letter-spacing: 2px;
  line-height: 1.2;
}

.subtitle {
  font-size: 10px;
  color: var(--text-muted);
  letter-spacing: 1px;
  text-transform: uppercase;
}

.welcome-text {
  color: var(--text-secondary);
  font-size: 14px;
}

.register-form {
  margin-bottom: 20px;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  box-shadow: none;
  border: 1px solid var(--border-color);
  transition: all 0.2s ease;
  background: var(--bg-secondary);
}

.register-form :deep(.el-input__wrapper:hover) {
  border-color: var(--primary-light);
}

.register-form :deep(.el-input__wrapper.is-focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px var(--primary-surface);
}

.register-form :deep(.el-input__inner) {
  height: 44px;
}

.register-form :deep(.el-select .el-input__wrapper) {
  height: 46px;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: 15px;
  font-weight: 600;
  border-radius: var(--radius-md);
  background: var(--primary-color) !important;
  border-color: var(--primary-color) !important;
  transition: all 0.2s ease;
  margin-top: 8px;
}

.register-btn:hover {
  background: var(--primary-light) !important;
  border-color: var(--primary-light) !important;
  transform: translateY(-2px);
  box-shadow: var(--shadow-primary);
}

.register-footer {
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
}

.register-footer a {
  color: var(--gold);
  font-weight: 500;
  text-decoration: none;
  margin-left: 4px;
  transition: color 0.2s ease;
}

.register-footer a:hover {
  color: var(--gold-light);
}

::-webkit-scrollbar {
  width: 6px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: var(--radius-full);
}

::-webkit-scrollbar-thumb:hover {
  background: var(--text-muted);
}
</style>
