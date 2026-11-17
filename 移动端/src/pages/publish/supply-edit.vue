<template>
  <view class="edit-page">
    <view class="page-header">
      <view class="header-left" @click="navigateBack">
        <Icon name="arrow-left" size="36" color="#8B6914" />
        <text class="back-text">返回</text>
      </view>
      <view class="header-center">
        <text class="header-title">{{ isEdit ? '编辑供给' : '发布供给' }}</text>
        <text class="header-sub">{{ isEdit ? '编辑供给信息' : '发布供给信息' }}</text>
      </view>
      <view class="header-right" @click="handleSubmit">
        <text class="publish-text">发布</text>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <view class="intro-section">
        <view class="intro-card">
          <view class="intro-icon">
            <Icon name="supply" size="44" color="#FFFFFF" />
          </view>
          <view class="intro-content">
            <text class="intro-title">供给发布</text>
            <text class="intro-desc">展示您的资源和服务，帮助校友解决问题，创造合作价值</text>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <view class="header-line"></view>
          <text class="header-title">基本信息</text>
        </view>

        <view class="form-card">
          <view class="card-decoration">
            <view class="deco-corner top-left"></view>
            <view class="deco-corner top-right"></view>
            <view class="deco-corner bottom-left"></view>
            <view class="deco-corner bottom-right"></view>
          </view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon supply">
                <Icon name="edit" size="22" color="#FFFFFF" />
              </view>
              <text class="item-label">标题</text>
              <text class="item-required">*</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="formData.title"
                placeholder="请输入供给标题"
                placeholder-class="input-placeholder"
                maxlength="50"
              />
              <text class="char-count">{{ formData.title?.length || 0 }}/50</text>
            </view>
          </view>

          <view class="form-divider"></view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon supply">
                <Icon name="category" size="22" color="#FFFFFF" />
              </view>
              <text class="item-label">分类</text>
              <text class="item-required">*</text>
            </view>
            <view class="item-input">
              <picker mode="selector" :range="categories" range-key="label" @change="onCategoryChange">
                <view class="form-picker">
                  <text :class="{ placeholder: !formData.category }">
                    {{ formData.categoryName || '请选择分类' }}
                  </text>
                  <text class="picker-arrow">></text>
                </view>
              </picker>
            </view>
          </view>

          <view class="form-divider"></view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon supply">
                <uni-icons type="location" size="22" color="#FFFFFF"></uni-icons>
              </view>
              <text class="item-label">地区</text>
            </view>
            <view class="item-input">
              <picker mode="selector" :range="locations" @change="onLocationChange">
                <view class="form-picker">
                  <text :class="{ placeholder: !formData.location }">
                    {{ formData.location || '请选择地区' }}
                  </text>
                  <text class="picker-arrow">></text>
                </view>
              </picker>
            </view>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <view class="header-line supply"></view>
          <text class="header-title">详细描述</text>
        </view>

        <view class="form-card">
          <view class="card-decoration">
            <view class="deco-corner top-left supply"></view>
            <view class="deco-corner top-right supply"></view>
          </view>

          <view class="form-item textarea">
            <view class="item-header">
              <view class="item-icon supply">
                <Icon name="edit" size="22" color="#FFFFFF" />
              </view>
              <text class="item-label">供给描述</text>
              <text class="item-required">*</text>
              <text class="char-count">{{ formData.description?.length || 0 }}/500</text>
            </view>
            <view class="item-textarea">
              <textarea 
                class="form-textarea"
                v-model="formData.description"
                placeholder="请详细描述您能提供的资源或服务，包括具体内容、合作方式等"
                placeholder-class="input-placeholder"
                maxlength="500"
              />
            </view>
          </view>
        </view>
      </view>

      <view class="form-section">
        <view class="section-header">
          <view class="header-line supply"></view>
          <text class="header-title">标签设置</text>
          <text class="header-hint">可选</text>
        </view>

        <view class="form-card">
          <view class="card-decoration">
            <view class="deco-corner top-left supply"></view>
            <view class="deco-corner top-right supply"></view>
          </view>

          <view class="form-item">
            <view class="item-header">
              <view class="item-icon supply">
                <Icon name="tag" size="22" color="#FFFFFF" />
              </view>
              <text class="item-label">标签</text>
            </view>
            <view class="item-input">
              <input 
                class="form-input"
                v-model="tagsInput"
                placeholder="多个标签用逗号分隔，如：技术服务,资金支持"
                placeholder-class="input-placeholder"
              />
            </view>
            <view class="tag-preview" v-if="previewTags.length">
              <view class="tag-item" v-for="(tag, index) in previewTags" :key="index">
                <text class="tag-text">{{ tag }}</text>
              </view>
            </view>
            
            <view class="suggest-tags-section">
              <view 
                class="suggest-btn supply" 
                :class="{ disabled: !formData.title || !formData.category || suggestLoading }"
                @click="fetchSuggestTags"
              >
                <text class="suggest-btn-text">{{ suggestLoading ? '获取中...' : '获取推荐标签' }}</text>
              </view>
              <text class="suggest-hint" v-if="!formData.title || !formData.category">请先填写标题和分类</text>
              
              <view class="suggested-tags" v-if="suggestedTags.length > 0">
                <text class="suggested-tags-title">推荐标签（点击添加）：</text>
                <view class="suggested-tags-list">
                  <view 
                    class="suggested-tag supply" 
                    :class="{ selected: previewTags.includes(tag) }"
                    v-for="(tag, index) in suggestedTags" 
                    :key="index"
                    @click="toggleSuggestedTag(tag)"
                  >
                    <text class="suggested-tag-text">{{ tag }}</text>
                    <text class="check-icon" v-if="previewTags.includes(tag)">✓</text>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="tips-section">
        <view class="tips-card">
          <view class="tips-header">
            <view class="tips-icon supply">
              <Icon name="info" size="22" color="#FFFFFF" />
            </view>
            <text class="tips-title">发布提示</text>
          </view>
          <view class="tips-list">
            <view class="tip-item">
              <view class="tip-number supply">
                <text class="number-text">1</text>
              </view>
              <text class="tip-text">标题突出您的核心资源或服务</text>
            </view>
            <view class="tip-item">
              <view class="tip-number supply">
                <text class="number-text">2</text>
              </view>
              <text class="tip-text">描述具体详细，展示专业能力</text>
            </view>
            <view class="tip-item">
              <view class="tip-number supply">
                <text class="number-text">3</text>
              </view>
              <text class="tip-text">标签准确有助于精准匹配需求</text>
            </view>
          </view>
        </view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useSupplyStore } from '@/stores/supply.js'
import { navigateBack, getCurrentPageOptions } from '@/utils/router.js'
import { CATEGORIES } from '@/config/constants.js'
import { suggestTags } from '@/api/common.js'
import Icon from '@/components/common/Icon.vue'

const supplyStore = useSupplyStore()
const options = getCurrentPageOptions()

const isEdit = computed(() => !!options.id)

const categories = CATEGORIES.filter(c => c.value !== 'all')

const locations = [
  '北京', '上海', '广州', '深圳', '杭州',
  '南京', '成都', '武汉', '西安', '重庆',
  '天津', '苏州', '长沙', '郑州', '青岛',
  '大连', '宁波', '厦门', '无锡', '济南'
]

const formData = reactive({
  title: '',
  category: '',
  categoryName: '',
  location: '',
  description: '',
  tags: []
})

const tagsInput = ref('')
const suggestedTags = ref([])
const suggestLoading = ref(false)

const previewTags = computed(() => {
  return tagsInput.value.split(',').map(t => t.trim()).filter(t => t)
})

const onCategoryChange = (e) => {
  const index = e.detail.value
  formData.category = categories[index].value
  formData.categoryName = categories[index].label
}

const onLocationChange = (e) => {
  const index = e.detail.value
  formData.location = locations[index]
}

const fetchSuggestTags = async () => {
  if (!formData.title || !formData.category) {
    uni.showToast({ title: '请先填写标题和分类', icon: 'none' })
    return
  }
  
  suggestLoading.value = true
  try {
    const res = await suggestTags({
      title: formData.title,
      content: formData.description || '',
      category: formData.categoryName
    })
    
    const tags = res.data?.tags || res.tags
    if (tags) {
      if (Array.isArray(tags)) {
        suggestedTags.value = tags.map(t => t.trim()).filter(t => t)
      } else if (typeof tags === 'string') {
        suggestedTags.value = tags.split(',').map(t => t.trim()).filter(t => t)
      }
    }
  } catch (error) {
    uni.showToast({ title: '获取推荐标签失败', icon: 'none' })
  } finally {
    suggestLoading.value = false
  }
}

const toggleSuggestedTag = (tag) => {
  const currentTags = tagsInput.value.split(',').map(t => t.trim()).filter(t => t)
  const index = currentTags.indexOf(tag)
  if (index > -1) {
    currentTags.splice(index, 1)
  } else {
    currentTags.push(tag)
  }
  tagsInput.value = currentTags.join(',')
}

const handleSubmit = async () => {
  if (!formData.title.trim()) {
    uni.showToast({ title: '请输入标题', icon: 'none' })
    return
  }
  if (!formData.category) {
    uni.showToast({ title: '请选择分类', icon: 'none' })
    return
  }
  if (!formData.description.trim()) {
    uni.showToast({ title: '请输入描述', icon: 'none' })
    return
  }

  const tags = tagsInput.value.split(',').map(t => t.trim()).filter(t => t)

  try {
    const data = {
      ...formData,
      tags
    }

    if (isEdit.value) {
      await supplyStore.updateSupply({ ...data, id: options.id })
    } else {
      await supplyStore.createSupply(data)
    }

    uni.showToast({ title: isEdit.value ? '更新成功' : '发布成功', icon: 'success' })
    setTimeout(() => navigateBack(), 1000)
  } catch (error) {
    uni.showToast({ title: error.message || '操作失败', icon: 'none' })
  }
}
</script>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.edit-page {
  min-height: 100vh;
  background-color: $background;
}

.page-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $spacing-base $page-padding;
  background: $surface;
  box-shadow: $shadow-xs;
  z-index: 10;
  
  .header-left {
    display: flex;
    align-items: center;
    padding: $spacing-sm;
    margin-left: -$spacing-sm;
    
    .back-text {
      font-size: $font-size-sm;
      color: $gold-dark;
      margin-left: $spacing-xs;
    }
  }
  
  .header-center {
    text-align: center;
    
    .header-title {
      display: block;
      font-family: $font-family-serif;
      font-size: $font-size-lg;
      font-weight: $font-weight-semibold;
      color: $text-primary;
    }
    
    .header-sub {
      display: block;
      font-size: $font-size-xs;
      color: $text-muted;
      margin-top: $spacing-2xs;
    }
  }
  
  .header-right {
    padding: $spacing-sm $spacing-base;
    background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
    border-radius: $radius-full;
    
    .publish-text {
      font-size: $font-size-sm;
      font-weight: $font-weight-medium;
      color: $text-inverse;
    }
  }
}

.content-scroll {
  height: calc(100vh - 100rpx);
}

.intro-section {
  padding: $spacing-md $page-padding;
}

.intro-card {
  display: flex;
  align-items: center;
  padding: $spacing-md;
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-sm;
  
  .intro-icon {
    width: 72rpx;
    height: 72rpx;
    background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
    border-radius: $radius-base;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: $spacing-base;
  }
  
  .intro-content {
    flex: 1;
    
    .intro-title {
      display: block;
      font-size: $font-size-md;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .intro-desc {
      display: block;
      font-size: $font-size-sm;
      color: $text-tertiary;
      margin-top: $spacing-2xs;
    }
  }
}

.form-section {
  padding: 0 $page-padding $spacing-md;
}

.section-header {
  display: flex;
  align-items: center;
  padding: $spacing-base 0;
  
  .header-line {
    width: 4rpx;
    height: 24rpx;
    background: $primary;
    margin-right: $spacing-sm;
    
    &.supply {
      background: $gold;
    }
  }
  
  .header-title {
    font-size: $font-size-base;
    font-weight: $font-weight-medium;
    color: $text-secondary;
  }
  
  .header-hint {
    font-size: $font-size-xs;
    color: $text-muted;
    margin-left: $spacing-sm;
  }
}

.form-card {
  position: relative;
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-xs;
  overflow: hidden;
  
  .card-decoration {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    pointer-events: none;
    
    .deco-corner {
      position: absolute;
      width: 24rpx;
      height: 24rpx;
      border-color: $primary;
      border-style: solid;
      border-width: 0;
      
      &.supply {
        border-color: $gold;
      }
      
      &.top-left {
        top: 0;
        left: 0;
        border-top-width: 3rpx;
        border-left-width: 3rpx;
        border-top-left-radius: $radius-md;
      }
      
      &.top-right {
        top: 0;
        right: 0;
        border-top-width: 3rpx;
        border-right-width: 3rpx;
        border-top-right-radius: $radius-md;
      }
      
      &.bottom-left {
        bottom: 0;
        left: 0;
        border-bottom-width: 3rpx;
        border-left-width: 3rpx;
        border-bottom-left-radius: $radius-md;
      }
      
      &.bottom-right {
        bottom: 0;
        right: 0;
        border-bottom-width: 3rpx;
        border-right-width: 3rpx;
        border-bottom-right-radius: $radius-md;
      }
    }
  }
}

.form-item {
  padding: $spacing-base;
  
  &.textarea {
    .item-header {
      margin-bottom: $spacing-sm;
    }
  }
  
  .item-header {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .item-icon {
      width: 36rpx;
      height: 36rpx;
      background: $primary;
      border-radius: $radius-xs;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: $spacing-sm;
      
      &.supply {
        background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
      }
    }
    
    .item-label {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
    
    .item-required {
      font-size: $font-size-base;
      color: $error;
      margin-left: $spacing-xs;
    }
    
    .char-count {
      margin-left: auto;
      font-size: $font-size-xs;
      color: $text-muted;
    }
  }
  
  .item-input {
    padding-left: 52rpx;
    position: relative;
  }
  
  .item-textarea {
    padding-left: 52rpx;
  }
}

.form-divider {
  height: 1rpx;
  background: $border-light;
  margin: 0 $spacing-base;
}

.form-input {
  width: 100%;
  height: 80rpx;
  padding: 0 $spacing-base;
  font-size: $font-size-base;
  color: $text-primary;
  background: $bg-level-2;
  border: 1rpx solid $border-light;
  border-radius: $radius-base;
}

.form-picker {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 80rpx;
  padding: 0 $spacing-base;
  background: $bg-level-2;
  border: 1rpx solid $border-light;
  border-radius: $radius-base;

  text {
    font-size: $font-size-base;
    color: $text-primary;

    &.placeholder {
      color: $text-placeholder;
    }
  }
  
  .picker-arrow {
    font-size: $font-size-sm;
    color: $text-muted;
  }
}

.form-textarea {
  width: 100%;
  height: 200rpx;
  padding: $spacing-base;
  font-size: $font-size-base;
  color: $text-primary;
  background: $bg-level-2;
  border: 1rpx solid $border-light;
  border-radius: $radius-base;
  line-height: $line-height-normal;
}

.input-placeholder {
  color: $text-placeholder;
}

.tag-preview {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
  margin-top: $spacing-sm;
  padding-left: 52rpx;
  
  .tag-item {
    padding: $spacing-xs $spacing-sm;
    background: $gold-surface;
    border-radius: $radius-xs;
    
    .tag-text {
      font-size: $font-size-xs;
      color: $gold-dark;
    }
  }
}

.suggest-tags-section {
  margin-top: $spacing-sm;
  padding-left: 52rpx;
}

.suggest-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: $spacing-xs $spacing-base;
  background: $primary;
  border-radius: $radius-full;
  
  &.supply {
    background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
  }
  
  &.disabled {
    opacity: 0.5;
  }
  
  .suggest-btn-text {
    font-size: $font-size-xs;
    color: $text-inverse;
  }
}

.suggest-hint {
  font-size: $font-size-xs;
  color: $text-muted;
  margin-left: $spacing-xs;
}

.suggested-tags {
  margin-top: $spacing-sm;
  padding: $spacing-sm;
  background: $bg-level-2;
  border-radius: $radius-base;
}

.suggested-tags-title {
  font-size: $font-size-xs;
  color: $text-secondary;
  margin-bottom: $spacing-xs;
  display: block;
}

.suggested-tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-xs;
}

.suggested-tag {
  display: inline-flex;
  align-items: center;
  gap: 4rpx;
  padding: $spacing-xs $spacing-sm;
  background: $surface;
  border: 1rpx solid $border-light;
  border-radius: $radius-full;
  
  &.supply.selected {
    background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
    border-color: $gold;
    
    .suggested-tag-text {
      color: $text-inverse;
    }
    
    .check-icon {
      color: $text-inverse;
    }
  }
  
  &.selected {
    background: $primary;
    border-color: $primary;
    
    .suggested-tag-text {
      color: $text-inverse;
    }
    
    .check-icon {
      color: $text-inverse;
    }
  }
  
  .suggested-tag-text {
    font-size: $font-size-xs;
    color: $text-primary;
  }
  
  .check-icon {
    font-size: 20rpx;
    color: $primary;
  }
}

.tips-section {
  padding: 0 $page-padding;
}

.tips-card {
  padding: $spacing-base;
  background: $surface;
  border-radius: $radius-md;
  box-shadow: $shadow-xs;
  
  .tips-header {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-sm;
    
    .tips-icon {
      width: 36rpx;
      height: 36rpx;
      background: $primary;
      border-radius: $radius-xs;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: $spacing-sm;
      
      &.supply {
        background: linear-gradient(135deg, $gold-light 0%, $gold 100%);
      }
    }
    
    .tips-title {
      font-size: $font-size-base;
      font-weight: $font-weight-medium;
      color: $text-primary;
    }
  }
  
  .tips-list {
    padding-left: 52rpx;
    
    .tip-item {
      display: flex;
      align-items: flex-start;
      margin-bottom: $spacing-sm;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .tip-number {
        width: 28rpx;
        height: 28rpx;
        background: $bg-level-3;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: $spacing-sm;
        flex-shrink: 0;
        
        &.supply {
          background: $gold-surface;
          
          .number-text {
            color: $gold-dark;
          }
        }
        
        .number-text {
          font-size: $font-size-xs;
          font-weight: $font-weight-medium;
          color: $text-secondary;
        }
      }
      
      .tip-text {
        font-size: $font-size-sm;
        color: $text-tertiary;
        line-height: $line-height-normal;
      }
    }
  }
}

.bottom-space {
  height: $spacing-3xl;
}
</style>
