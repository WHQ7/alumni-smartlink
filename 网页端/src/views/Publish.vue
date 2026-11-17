<template>
  <div class="publish page-container">
    <div class="container">
      <div class="page-header">
        <h1>发布信息</h1>
        <p>分享你的需求或供给，连接校友资源</p>
      </div>

      <div class="publish-container">
        <div class="type-selector">
          <div 
            class="type-option demand" 
            :class="{ active: form.type === 'demand' }"
            @click="form.type = 'demand'"
          >
            <div class="option-icon"><img src="/image/1.jpg" class="icon-img" /></div>
            <div class="option-content">
              <span class="option-title">发布需求</span>
              <span class="option-desc">我需要帮助或资源</span>
            </div>
            <div class="option-check" v-if="form.type === 'demand'">✓</div>
          </div>
          <div 
            class="type-option supply" 
            :class="{ active: form.type === 'supply' }"
            @click="form.type = 'supply'"
          >
            <div class="option-icon"><img src="/image/2.jpg" class="icon-img" /></div>
            <div class="option-content">
              <span class="option-title">发布供给</span>
              <span class="option-desc">我可以提供帮助或资源</span>
            </div>
            <div class="option-check" v-if="form.type === 'supply'">✓</div>
          </div>
        </div>
        
        <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="publish-form">
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入标题，简洁明了地描述你的需求或供给" maxlength="100" show-word-limit />
          </el-form-item>
          
          <el-form-item label="类别" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择类别" style="width: 100%">
              <el-option 
                v-for="cat in categories" 
                :key="cat.id" 
                :label="cat.name" 
                :value="cat.id"
              >
                <span class="category-option">
                  <span class="category-icon">{{ cat.icon }}</span>
                  <span class="category-name">{{ cat.name }}</span>
                </span>
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="地区" prop="location">
            <el-select v-model="form.location" placeholder="请选择地区" style="width: 100%" clearable>
              <el-option 
                v-for="loc in locations" 
                :key="loc" 
                :label="loc" 
                :value="loc"
              >
                <span class="location-option">
                  <el-icon class="location-icon"><Location /></el-icon>
                  <span class="location-name">{{ loc }}</span>
                </span>
              </el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="详细描述" prop="description">
            <el-input 
              v-model="form.description" 
              type="textarea" 
              :rows="6"
              placeholder="请详细描述您的需求或供给内容，包括具体要求、时间安排、预算等信息"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>
          
          <el-form-item label="标签">
            <div class="tags-input">
              <span 
                v-for="tag in form.tags" 
                :key="tag" 
                class="tag-item"
              >
                {{ tag }}
                <span class="tag-close" @click="removeTag(tag)">×</span>
              </span>
              <input 
                v-model="tagInput"
                placeholder="输入标签后回车"
                class="tag-input"
                @keyup.enter="addTag"
              />
            </div>
            <div class="tags-hint">添加标签可以让更多人找到你的发布</div>
            
            <!-- 推荐标签区域 -->
            <div class="suggest-tags-section">
              <el-button 
                type="primary" 
                plain 
                size="small" 
                @click="fetchSuggestTags"
                :loading="suggestLoading"
                :disabled="!form.title || !form.categoryId"
              >
                获取推荐标签
              </el-button>
              <span class="suggest-hint" v-if="!form.title || !form.categoryId">
                （请先填写标题和类别）
              </span>
              
              <div class="suggested-tags" v-if="suggestedTags.length > 0">
                <div class="suggested-tags-title">推荐标签（点击添加）：</div>
                <div class="suggested-tags-list">
                  <span 
                    v-for="tag in suggestedTags" 
                    :key="tag"
                    class="suggested-tag"
                    :class="{ selected: form.tags.includes(tag) }"
                    @click="toggleSuggestedTag(tag)"
                  >
                    <span v-if="form.tags.includes(tag)" class="check-icon">✓</span>
                    {{ tag }}
                  </span>
                </div>
              </div>
            </div>
          </el-form-item>
          
          <div class="form-row">
            <el-form-item label="联系方式" class="form-col">
              <el-input v-model="form.contactInfo" placeholder="微信、邮箱或电话（选填）" />
            </el-form-item>
            
            <el-form-item label="有效期" class="form-col">
              <el-date-picker 
                v-model="form.expiresAt"
                type="date"
                placeholder="选择过期时间"
                style="width: 100%"
              />
            </el-form-item>
          </div>
          
          <el-form-item>
            <el-button type="primary" size="large" @click="handleSubmit" :loading="loading" class="submit-btn">
              提交发布
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import { Location } from '@element-plus/icons-vue'
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const categories = ref([])
const tagInput = ref('')
const suggestedTags = ref([])
const suggestLoading = ref(false)

const locations = [
  '北京', '上海', '广州', '深圳', '杭州',
  '南京', '成都', '武汉', '西安', '重庆',
  '天津', '苏州', '长沙', '郑州', '青岛',
  '大连', '宁波', '厦门', '无锡', '济南'
]

const form = reactive({
  type: route.query.type || 'demand',
  title: '',
  categoryId: '',
  location: '',
  description: '',
  tags: [],
  contactInfo: '',
  expiresAt: null
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择类别', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入详细描述', trigger: 'blur' }
  ]
}

const fetchCategories = async () => {
  try {
    const res = await api.getCategories()
    categories.value = res
  } catch (error) {
  }
}

const addTag = () => {
  if (tagInput.value.trim() && !form.tags.includes(tagInput.value.trim())) {
    form.tags.push(tagInput.value.trim())
  }
  tagInput.value = ''
}

const removeTag = (tag) => {
  form.tags = form.tags.filter(t => t !== tag)
}

const fetchSuggestTags = async () => {
  if (!form.title || !form.categoryId) {
    ElMessage.warning('请先填写标题和类别')
    return
  }
  
  suggestLoading.value = true
  try {
    const categoryName = categories.value.find(c => c.id === form.categoryId)?.name || ''
    const res = await api.suggestTags({
      title: form.title,
      description: form.description || '',
      category: categoryName
    })
    
    if (res.tags) {
      if (Array.isArray(res.tags)) {
        suggestedTags.value = res.tags.map(t => t.trim()).filter(t => t)
      } else if (typeof res.tags === 'string') {
        suggestedTags.value = res.tags.split(',').map(t => t.trim()).filter(t => t)
      }
    }
  } catch (error) {
    ElMessage.error('获取推荐标签失败')
  } finally {
    suggestLoading.value = false
  }
}

const toggleSuggestedTag = (tag) => {
  if (form.tags.includes(tag)) {
    form.tags = form.tags.filter(t => t !== tag)
  } else {
    form.tags.push(tag)
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    
    const categoryName = categories.value.find(c => c.id === form.categoryId)?.name || ''
    
    const postData = {
      type: form.type,
      title: form.title,
      category: categoryName,
      location: form.location,
      description: form.description,
      tags: form.tags,
      contactInfo: form.contactInfo
    }
    
    if (form.expiresAt) {
      postData.expiresAt = form.expiresAt
    }
    
    await api.createPost(postData)
    ElMessage.success('发布成功，等待审核')
    router.push('/hall')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || error.response?.data?.error || '发布失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.publish {
  padding-bottom: 60px;
}

.page-header {
  text-align: center;
  padding: 40px 0 30px;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.page-header p {
  color: var(--text-secondary);
  font-size: 15px;
}

.publish-container {
  max-width: 720px;
  margin: 0 auto;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 32px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-light);
}

.type-selector {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 32px;
}

.type-option {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border: 2px solid var(--border-color);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.type-option:hover {
  border-color: var(--primary-light);
  background: var(--bg-tertiary);
}

.type-option.demand.active {
  border-color: var(--danger-color);
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.05) 0%, rgba(239, 68, 68, 0.1) 100%);
}

.type-option.supply.active {
  border-color: var(--success-color);
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.05) 0%, rgba(16, 185, 129, 0.1) 100%);
}

.option-icon {
  font-size: 36px;
  flex-shrink: 0;
}

.option-icon .icon-img {
  width: 36px;
  height: 36px;
  object-fit: contain;
}

.option-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.option-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.option-desc {
  font-size: 13px;
  color: var(--text-secondary);
}

.option-check {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 24px;
  height: 24px;
  background: var(--primary-color);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.type-option.demand.active .option-check {
  background: var(--danger-color);
}

.type-option.supply.active .option-check {
  background: var(--success-color);
}

.publish-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.publish-form :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  box-shadow: none;
  border: 1px solid var(--border-color);
  transition: all var(--transition-fast);
}

.publish-form :deep(.el-input__wrapper:hover) {
  border-color: var(--primary-light);
}

.publish-form :deep(.el-input__wrapper.is-focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(30, 58, 95, 0.1);
}

.publish-form :deep(.el-textarea__inner) {
  border-radius: var(--radius-md);
  border-color: var(--border-color);
  transition: all var(--transition-fast);
}

.publish-form :deep(.el-textarea__inner:hover) {
  border-color: var(--primary-light);
}

.publish-form :deep(.el-textarea__inner:focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(30, 58, 95, 0.1);
}

.tags-input {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  padding: 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  min-height: 48px;
  transition: all var(--transition-fast);
}

.tags-input:focus-within {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(30, 58, 95, 0.1);
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: var(--primary-color);
  color: #fff;
  border-radius: var(--radius-full);
  font-size: 13px;
  font-weight: 500;
}

.tag-close {
  cursor: pointer;
  font-size: 16px;
  opacity: 0.7;
  transition: opacity var(--transition-fast);
}

.tag-close:hover {
  opacity: 1;
}

.tag-input {
  border: none;
  outline: none;
  flex: 1;
  min-width: 120px;
  font-size: 14px;
  background: transparent;
  color: var(--text-primary);
}

.tag-input::placeholder {
  color: var(--text-muted);
}

.tags-hint {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 8px;
}

.suggest-tags-section {
  margin-top: 12px;
}

.suggest-hint {
  font-size: 12px;
  color: var(--text-muted);
  margin-left: 8px;
}

.suggested-tags {
  margin-top: 12px;
  padding: 12px;
  background: var(--bg-tertiary);
  border-radius: var(--radius-md);
}

.suggested-tags-title {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.suggested-tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.suggested-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-full);
  font-size: 13px;
  color: var(--text-primary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.suggested-tag:hover {
  border-color: var(--primary-color);
  background: rgba(30, 58, 95, 0.05);
}

.suggested-tag.selected {
  background: var(--primary-color);
  color: #fff;
  border-color: var(--primary-color);
}

.suggested-tag .check-icon {
  font-size: 12px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  border: none;
  transition: all var(--transition-normal);
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(30, 58, 95, 0.3);
}

.category-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-icon {
  font-size: 16px;
}

.category-name {
  color: var(--text-primary);
}

.location-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.location-icon {
  font-size: 16px;
  color: var(--text-secondary);
}

.location-name {
  color: var(--text-primary);
}

@media (max-width: 768px) {
  .type-selector {
    grid-template-columns: 1fr;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
