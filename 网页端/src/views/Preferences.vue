<template>
  <div class="preferences-page">
    <el-card class="preferences-card">
      <template #header>
        <div class="card-header">
          <span>我的偏好设置</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="showAIDiagnosis" :loading="diagnosisLoading">
              <el-icon><MagicStick /></el-icon>
              AI 诊断
            </el-button>
            <el-button size="small" @click="recalculate">
              重新分析
            </el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="24">
        <el-col :span="12">
          <div class="preference-section">
            <div class="section-header">
              <h3>长期偏好</h3>
              <el-tag type="info" size="small">手动设置</el-tag>
            </div>
            <p class="section-desc">设置您长期关注的领域，系统会优先推荐相关内容</p>
            
            <el-form label-position="top" class="preference-form">
              <el-form-item label="行业领域">
                <el-select
                  v-model="longTerm.industries"
                  multiple
                  filterable
                  allow-create
                  placeholder="选择或输入感兴趣的行业"
                  style="width: 100%"
                >
                  <el-option v-for="item in industryOptions" :key="item" :label="item" :value="item" />
                </el-select>
              </el-form-item>

              <el-form-item label="合作类型">
                <el-checkbox-group v-model="longTerm.cooperationTypes">
                  <el-checkbox v-for="item in cooperationOptions" :key="item" :value="item">
                    {{ item }}
                  </el-checkbox>
                </el-checkbox-group>
              </el-form-item>

              <el-form-item label="地域偏好">
                <el-select
                  v-model="longTerm.regions"
                  multiple
                  filterable
                  allow-create
                  placeholder="选择或输入关注的城市"
                  style="width: 100%"
                >
                  <el-option v-for="item in regionOptions" :key="item" :label="item" :value="item" />
                </el-select>
              </el-form-item>

              <el-form-item label="校友优先">
                <el-switch v-model="longTerm.preferAlumni" />
                <span class="switch-label">优先展示校友发布的内容</span>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="saveLongTermPreference" :loading="saveLoading">
                  保存设置
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-col>

        <el-col :span="12">
          <div class="preference-section">
            <div class="section-header">
              <h3>短期需求</h3>
              <el-tag type="warning" size="small">自动学习</el-tag>
            </div>
            <p class="section-desc">系统根据您的近期行为自动分析，7天后逐渐衰减</p>

            <div v-if="shortTerm.recentKeywords && shortTerm.recentKeywords.length > 0" class="keyword-section">
              <h4>近期关注关键词</h4>
              <div class="keyword-list">
                <div v-for="item in shortTerm.recentKeywords" :key="item.keyword" class="keyword-item">
                  <span class="keyword-name">{{ item.keyword }}</span>
                  <el-progress 
                    :percentage="Math.round(item.weight * 100)" 
                    :stroke-width="8"
                    :color="getProgressColor(item.weight)"
                  />
                </div>
              </div>
            </div>

            <div v-if="shortTerm.temporaryInterests && shortTerm.temporaryInterests.length > 0" class="temp-interest-section">
              <h4>临时兴趣</h4>
              <div class="temp-interest-list">
                <el-tag 
                  v-for="item in shortTerm.temporaryInterests" 
                  :key="item.categoryId"
                  closable
                  @close="removeTempInterest(item.categoryId)"
                  type="success"
                >
                  {{ item.categoryName }}
                </el-tag>
              </div>
            </div>

            <el-empty v-if="!shortTerm.recentKeywords?.length" description="暂无短期偏好数据，浏览更多内容后系统将自动分析" />
          </div>
        </el-col>
      </el-row>

      <el-divider />

      <div class="exploration-section">
        <div class="section-header">
          <h3>探索新领域</h3>
          <el-tag type="success" size="small">AI 推荐</el-tag>
        </div>
        <p class="section-desc">系统推荐您可能感兴趣但尚未探索的领域</p>

        <div v-if="exploration.suggestions && exploration.suggestions.length > 0" class="exploration-list">
          <div v-for="item in exploration.suggestions" :key="item.categoryId" class="exploration-item">
            <div class="exploration-info">
              <span class="exploration-name">{{ item.categoryName }}</span>
              <el-tag :type="getReasonType(item.reasonType)" size="small">
                {{ item.reason }}
              </el-tag>
            </div>
            <div class="exploration-actions">
              <el-button size="small" type="primary" plain @click="feedbackExploration(item.categoryId, true)">
                感兴趣
              </el-button>
              <el-button size="small" plain @click="feedbackExploration(item.categoryId, false)">
                不感兴趣
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="您已经探索了大部分领域，继续保持！" />
      </div>
    </el-card>

    <el-dialog v-model="diagnosisVisible" title="AI 偏好诊断报告" width="600px">
      <div v-if="diagnosisLoading" class="diagnosis-loading">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>AI 正在分析您的偏好...</span>
      </div>
      <div v-else-if="diagnosis" class="diagnosis-content">
        <div class="diagnosis-section">
          <h4>核心兴趣领域</h4>
          <div class="diagnosis-tags">
            <el-tag v-for="item in diagnosis.coreInterests" :key="item" type="primary">
              {{ item }}
            </el-tag>
          </div>
        </div>

        <div class="diagnosis-section">
          <h4>AI 建议</h4>
          <ul class="diagnosis-list">
            <li v-for="(item, index) in diagnosis.suggestions" :key="index">{{ item }}</li>
          </ul>
        </div>

        <div class="diagnosis-section">
          <h4>推荐标签</h4>
          <div class="diagnosis-tags">
            <el-tag 
              v-for="item in diagnosis.recommendedTags" 
              :key="item"
              type="success"
              class="clickable-tag"
              @click="addTagToLongTerm(item)"
            >
              + {{ item }}
            </el-tag>
          </div>
          <p class="tag-hint">点击标签可添加到您的行业偏好</p>
        </div>

        <div v-if="diagnosis.explorationSuggestions && diagnosis.explorationSuggestions.length > 0" class="diagnosis-section">
          <h4>探索建议</h4>
          <ul class="diagnosis-list">
            <li v-for="(item, index) in diagnosis.explorationSuggestions" :key="index">{{ item }}</li>
          </ul>
        </div>
      </div>
      <template #footer>
        <el-button @click="diagnosisVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, Loading } from '@element-plus/icons-vue'
import api from '@/api'

const saveLoading = ref(false)
const diagnosisLoading = ref(false)
const diagnosisVisible = ref(false)
const diagnosis = ref(null)

const longTerm = reactive({
  industries: [],
  cooperationTypes: [],
  regions: [],
  preferAlumni: true,
  identityTags: []
})

const shortTerm = reactive({
  recentKeywords: [],
  currentNeeds: [],
  temporaryInterests: []
})

const exploration = reactive({
  suggestions: [],
  lastExplorationAt: null
})

const industryOptions = [
  '互联网', '金融', '教育', '医疗健康', '制造业', '房地产', '零售', '传媒',
  '法律', '咨询', '能源', '环保', '农业', '物流', '旅游', '文化娱乐'
]

const cooperationOptions = [
  '资源对接', '项目合作', '求职招聘', '投资融资', '技术交流', '商务合作'
]

const regionOptions = [
  '北京', '上海', '广州', '深圳', '杭州', '南京', '成都', '武汉',
  '西安', '苏州', '天津', '重庆', '长沙', '郑州', '青岛', '厦门'
]

const loadData = async () => {
  try {
    const result = await api.getFullPreference()
    
    if (result.longTerm) {
      Object.assign(longTerm, {
        industries: result.longTerm.industries || [],
        cooperationTypes: result.longTerm.cooperationTypes || [],
        regions: result.longTerm.regions || [],
        preferAlumni: result.longTerm.preferAlumni !== false,
        identityTags: result.longTerm.identityTags || []
      })
    }

    if (result.shortTerm) {
      Object.assign(shortTerm, result.shortTerm)
    }

    if (result.exploration) {
      Object.assign(exploration, result.exploration)
    }

    if (result.aiDiagnosis) {
      diagnosis.value = result.aiDiagnosis
    }
  } catch (error) {
  }
}

const saveLongTermPreference = async () => {
  saveLoading.value = true
  try {
    await api.updateLongTermPreference({
      industries: longTerm.industries,
      cooperationTypes: longTerm.cooperationTypes,
      regions: longTerm.regions,
      preferAlumni: longTerm.preferAlumni,
      identityTags: longTerm.identityTags
    })
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const recalculate = async () => {
  try {
    await api.recalculatePreference()
    ElMessage.success('偏好重新计算完成')
    loadData()
  } catch (error) {
    ElMessage.error('重新计算失败')
  }
}

const showAIDiagnosis = async () => {
  diagnosisVisible.value = true
  diagnosisLoading.value = true
  
  try {
    const result = await api.performAIDiagnosis()
    diagnosis.value = result
  } catch (error) {
    ElMessage.error('AI 诊断失败，请稍后重试')
    diagnosisVisible.value = false
  } finally {
    diagnosisLoading.value = false
  }
}

const addTagToLongTerm = (tag) => {
  if (!longTerm.industries.includes(tag)) {
    longTerm.industries.push(tag)
    ElMessage.success(`已添加"${tag}"到行业偏好`)
  }
}

const feedbackExploration = async (categoryId, interested) => {
  try {
    await api.recordExplorationFeedback(categoryId, interested)
    ElMessage.success(interested ? '已记录您的兴趣' : '感谢反馈')
    loadData()
  } catch (error) {
    ElMessage.error('反馈失败')
  }
}

const removeTempInterest = async (categoryId) => {
  shortTerm.temporaryInterests = shortTerm.temporaryInterests.filter(
    item => item.categoryId !== categoryId
  )
}

const getProgressColor = (weight) => {
  if (weight >= 0.7) return '#f56c6c'
  if (weight >= 0.4) return '#e6a23c'
  return '#67c23a'
}

const getReasonType = (reasonType) => {
  const typeMap = {
    'unexplored': 'info',
    'similar_alumni': 'success',
    'trending': 'warning'
  }
  return typeMap[reasonType] || 'info'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.preferences-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.preferences-card {
  border: 1px solid #dcdfe6;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.preference-section {
  padding: 10px 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.section-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
}

.section-desc {
  color: #909399;
  font-size: 13px;
  margin-bottom: 20px;
}

.preference-form {
  margin-top: 15px;
}

.switch-label {
  margin-left: 10px;
  color: #909399;
  font-size: 13px;
}

.keyword-section h4,
.temp-interest-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #606266;
}

.keyword-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.keyword-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.keyword-name {
  min-width: 80px;
  font-size: 13px;
  color: #303133;
}

.keyword-item .el-progress {
  flex: 1;
}

.temp-interest-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.exploration-section {
  padding: 20px 0;
}

.exploration-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.exploration-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.exploration-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.exploration-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.exploration-actions {
  display: flex;
  gap: 8px;
}

.diagnosis-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #909399;
}

.diagnosis-loading .el-icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.diagnosis-content {
  padding: 10px 0;
}

.diagnosis-section {
  margin-bottom: 20px;
}

.diagnosis-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #303133;
}

.diagnosis-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.diagnosis-list {
  margin: 0;
  padding-left: 20px;
  color: #606266;
  font-size: 13px;
  line-height: 1.8;
}

.clickable-tag {
  cursor: pointer;
  transition: transform 0.2s;
}

.clickable-tag:hover {
  transform: scale(1.05);
}

.tag-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

:deep(.el-button--primary) {
  background-color: #303133;
  border-color: #303133;
}

:deep(.el-button--primary:hover) {
  background-color: #606266;
  border-color: #606266;
}

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #303133;
  border-color: #303133;
}

:deep(.el-switch.is-checked .el-switch__core) {
  background-color: #303133;
  border-color: #303133;
}
</style>
