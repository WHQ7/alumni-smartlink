<template>
  <view class="match-hall-page">
    <!-- 顶部搜索栏 -->
    <view class="search-section">
      <view class="search-bar">
        <view class="search-wrapper">
          <Icon name="search" size="32" color="#9CA3AF" />
          <input
            class="search-input"
            type="text"
            placeholder="搜索需求或供给..."
            v-model="searchKeyword"
            @confirm="handleSearch"
          />
          <view class="search-clear" v-if="searchKeyword" @click="clearSearch">
            <Icon name="close" size="20" color="#9CA3AF" />
          </view>
        </view>
        <view class="search-btn" @click="handleSearch">
          <text class="search-btn-text">搜索</text>
        </view>
      </view>
    </view>

    <!-- 筛选面板 -->
    <view class="filter-panel">
      <!-- Tab切换 -->
      <view class="panel-tabs">
        <view
          class="panel-tab"
          :class="{ active: activeTab === 'need' }"
          @click="switchTab('need')"
        >
          <text class="panel-tab-text">需求大厅</text>
          <text class="panel-tab-count">{{ needCount }} 条</text>
          <view class="panel-tab-line" v-if="activeTab === 'need'"></view>
        </view>
        <view
          class="panel-tab"
          :class="{ active: activeTab === 'supply' }"
          @click="switchTab('supply')"
        >
          <text class="panel-tab-text">供给大厅</text>
          <text class="panel-tab-count">{{ supplyCount }} 条</text>
          <view class="panel-tab-line" v-if="activeTab === 'supply'"></view>
        </view>
      </view>

      <!-- 推荐标签栏 - 横向滑动 -->
      <view class="recommend-tags-bar">
        <scroll-view scroll-x class="recommend-tags-scroll">
          <view class="recommend-tags-list">
            <view
              class="recommend-tag"
              :class="{ active: activeCategory === 'all' }"
              @click="filterByCategory('all')"
            >
              <text class="recommend-tag-text">推荐</text>
            </view>
            <view
              v-for="cat in categories"
              :key="cat.value"
              class="recommend-tag"
              :class="{ active: activeCategory === cat.value }"
              @click="filterByCategory(cat.value)"
            >
              <text class="recommend-tag-text">{{ cat.label }}</text>
            </view>
          </view>
        </scroll-view>
        <view class="scroll-indicator">
          <Icon name="arrow-right" size="14" color="#3B82F6" />
        </view>
      </view>

      <!-- 快捷筛选行 -->
      <view class="quick-filter-row">
        <view
          class="quick-filter-btn"
          :class="{ active: filters.sort === 'newest' }"
          @click="selectSort('newest')"
        >
          <text class="quick-filter-text">综合</text>
        </view>
        <view
          class="quick-filter-btn"
          :class="{ active: filters.sort === 'oldest' }"
          @click="selectSort('oldest')"
        >
          <text class="quick-filter-text">最新发布</text>
        </view>
        <view class="quick-dropdown-btn" @click="showCityPicker = true">
          <text class="quick-dropdown-text">{{ filters.location || '城市' }}</text>
          <Icon name="chevron-down" size="14" :color="filters.location ? '#3B82F6' : '#6B7280'" />
        </view>
        <view class="quick-dropdown-btn" @click="showCollegePicker = true">
          <text class="quick-dropdown-text">{{ filters.college || '学院' }}</text>
          <Icon name="chevron-down" size="14" :color="filters.college ? '#3B82F6' : '#6B7280'" />
        </view>
        <view class="filter-icon-btn" @click="openDetailFilter">
          <view class="filter-icon-wrapper">
            <Icon name="filter" size="18" color="#6B7280" />
          </view>
          <text class="filter-icon-text">筛选</text>
          <view class="filter-badge" v-if="detailFilterCount > 0">
            <text class="badge-text">{{ detailFilterCount }}</text>
          </view>
        </view>
      </view>

      <!-- 已选条件 -->
      <view class="active-filters-bar" v-if="hasActiveFilters">
        <view class="active-filters-scroll">
          <view class="active-filters-list">
            <view class="active-filter-tag" v-if="activeCategory !== 'all'">
              <text class="active-filter-text">{{ getCategoryLabel(activeCategory) }}</text>
              <view class="active-filter-close" @click.stop="filterByCategory('all')">
                <Icon name="close" size="12" color="#3B82F6" />
              </view>
            </view>
            <view class="active-filter-tag" v-if="filters.location">
              <text class="active-filter-text">城市: {{ filters.location }}</text>
              <view class="active-filter-close" @click.stop="selectLocation('')">
                <Icon name="close" size="12" color="#3B82F6" />
              </view>
            </view>
            <view class="active-filter-tag" v-if="filters.college">
              <text class="active-filter-text">学院: {{ filters.college }}</text>
              <view class="active-filter-close" @click.stop="selectCollege('')">
                <Icon name="close" size="12" color="#3B82F6" />
              </view>
            </view>
            <view class="active-filter-tag" v-if="filters.year">
              <text class="active-filter-text">{{ filters.year }}届</text>
              <view class="active-filter-close" @click.stop="selectYear('')">
                <Icon name="close" size="12" color="#3B82F6" />
              </view>
            </view>
          </view>
        </view>
        <text class="clear-all-btn" @click="clearFilters">清空</text>
      </view>
    </view>

    <!-- 快捷选择器遮罩 -->
    <view class="picker-mask" v-if="showCollegePicker || showCityPicker" @click="closeAllPickers"></view>

    <!-- 学院快捷选择器 -->
    <view class="picker-popup" :class="{ show: showCollegePicker }">
      <view class="picker-header">
        <text class="picker-title">选择学院</text>
        <view class="picker-close" @click="showCollegePicker = false">
          <Icon name="close" size="28" color="#6B7280" />
        </view>
      </view>
      <scroll-view scroll-y class="picker-content">
        <view class="picker-option" @click="selectCollege('')">
          <text class="option-text">全部学院</text>
          <Icon v-if="!filters.college" name="check" size="24" color="#3B82F6" />
        </view>
        <view class="picker-option" v-for="college in collegeList" :key="college" @click="selectCollege(college)">
          <text class="option-text">{{ college }}</text>
          <Icon v-if="filters.college === college" name="check" size="24" color="#3B82F6" />
        </view>
      </scroll-view>
    </view>

    <!-- 城市快捷选择器 -->
    <view class="picker-popup" :class="{ show: showCityPicker }">
      <view class="picker-header">
        <text class="picker-title">选择城市</text>
        <view class="picker-close" @click="showCityPicker = false">
          <Icon name="close" size="28" color="#6B7280" />
        </view>
      </view>
      <scroll-view scroll-y class="picker-content">
        <view class="picker-option" @click="selectLocation('')">
          <text class="option-text">全部城市</text>
          <Icon v-if="!filters.location" name="check" size="24" color="#3B82F6" />
        </view>
        <view class="picker-option" v-for="loc in locationList" :key="loc" @click="selectLocation(loc)">
          <text class="option-text">{{ loc }}</text>
          <Icon v-if="filters.location === loc" name="check" size="24" color="#3B82F6" />
        </view>
      </scroll-view>
    </view>

    <!-- 高级筛选底部弹窗 -->
    <view class="detail-filter-mask" v-if="showDetailFilter" @click="closeDetailFilter"></view>
    <view class="detail-filter-sheet" :class="{ show: showDetailFilter }">
      <view class="detail-filter-handle"></view>

      <view class="detail-filter-header">
        <text class="detail-filter-title">高级筛选</text>
        <view class="detail-filter-reset" @click="resetDetailFilter">
          <text class="reset-text">重置</text>
        </view>
      </view>

      <scroll-view scroll-y class="detail-filter-body">
        <!-- 学院 -->
        <view class="filter-section">
          <text class="filter-section-title">学院</text>
          <view class="filter-options-wrap">
            <view
              class="filter-option-tag"
              :class="{ active: !tempFilters.college }"
              @click="tempFilters.college = ''"
            >
              <text class="option-tag-text">全部</text>
            </view>
            <view
              v-for="college in collegeList"
              :key="college"
              class="filter-option-tag"
              :class="{ active: tempFilters.college === college }"
              @click="tempFilters.college = college"
            >
              <text class="option-tag-text">{{ college }}</text>
            </view>
          </view>
        </view>

        <!-- 地区 -->
        <view class="filter-section">
          <text class="filter-section-title">地区</text>
          <view class="filter-options-wrap">
            <view
              class="filter-option-tag"
              :class="{ active: !tempFilters.location }"
              @click="tempFilters.location = ''"
            >
              <text class="option-tag-text">全部</text>
            </view>
            <view
              v-for="loc in locationList"
              :key="loc"
              class="filter-option-tag"
              :class="{ active: tempFilters.location === loc }"
              @click="tempFilters.location = loc"
            >
              <text class="option-tag-text">{{ loc }}</text>
            </view>
          </view>
        </view>

        <!-- 毕业年份 -->
        <view class="filter-section">
          <text class="filter-section-title">毕业年份</text>
          <view class="filter-options-wrap">
            <view
              class="filter-option-tag"
              :class="{ active: !tempFilters.year }"
              @click="tempFilters.year = ''"
            >
              <text class="option-tag-text">全部</text>
            </view>
            <view
              v-for="year in yearList.slice(0, 10)"
              :key="year"
              class="filter-option-tag"
              :class="{ active: tempFilters.year === year }"
              @click="tempFilters.year = year"
            >
              <text class="option-tag-text">{{ year }}届</text>
            </view>
          </view>
        </view>

        <!-- 专业分类 -->
        <view class="filter-section">
          <text class="filter-section-title">专业分类</text>
          <view class="filter-options-wrap">
            <view
              class="filter-option-tag"
              :class="{ active: tempCategory === 'all' }"
              @click="tempCategory = 'all'"
            >
              <text class="option-tag-text">不限</text>
            </view>
            <view
              v-for="cat in categories"
              :key="cat.value"
              class="filter-option-tag"
              :class="{ active: tempCategory === cat.value }"
              @click="tempCategory = cat.value"
            >
              <text class="option-tag-text">{{ cat.label }}</text>
            </view>
          </view>
        </view>

        <!-- 排序方式 -->
        <view class="filter-section">
          <text class="filter-section-title">排序方式</text>
          <view class="filter-options-wrap">
            <view
              class="filter-option-tag"
              :class="{ active: tempFilters.sort === 'newest' }"
              @click="tempFilters.sort = 'newest'"
            >
              <text class="option-tag-text">最新发布</text>
            </view>
            <view
              class="filter-option-tag"
              :class="{ active: tempFilters.sort === 'oldest' }"
              @click="tempFilters.sort = 'oldest'"
            >
              <text class="option-tag-text">最早发布</text>
            </view>
          </view>
        </view>
      </scroll-view>

      <view class="detail-filter-footer">
        <view class="footer-selected-info">
          <text class="selected-count-text">已选 {{ detailTempCount }} 个条件</text>
        </view>
        <view class="footer-btns">
          <view class="footer-btn footer-btn-clear" @click="resetDetailFilter">
            <text class="footer-btn-text-clear">清空筛选</text>
          </view>
          <view class="footer-btn footer-btn-confirm" @click="confirmDetailFilter">
            <text class="footer-btn-text-confirm">确认筛选</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 列表区域 -->
    <scroll-view 
      scroll-y 
      class="list-scroll"
      :refresher-enabled="true"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
      @scrolltolower="loadMore"
    >
      <view v-if="loading && !currentList.length" class="loading-state">
        <view class="loading-spinner"></view>
        <text class="loading-text">加载中</text>
      </view>

      <view v-else-if="currentList.length" class="data-list">
        <view
          v-for="(item, index) in currentList"
          :key="item.id"
          class="data-card"
          :class="activeTab"
          @click="goToDetail(item)"
        >
          <view class="card-main">
            <view class="card-header-row">
              <view class="card-type-tag" :class="activeTab">
                <text class="type-text">{{ activeTab === 'need' ? '需求' : '供给' }}</text>
              </view>
            </view>

            <text class="card-title">{{ item.title }}</text>

            <view class="card-info-row" v-if="item.tags && item.tags.length">
              <text class="info-tag" v-for="(tag, tagIndex) in item.tags.slice(0, 3)" :key="tagIndex">
                {{ tag }}
              </text>
            </view>

            <view class="card-desc">{{ item.description }}</view>

            <view class="card-footer-row">
              <view class="footer-left">
                <view class="user-avatar">
                  <image v-if="hasValidAvatar(item.publisher?.avatar)" class="avatar-image" :src="getAvatarUrl(item.publisher.avatar)" mode="aspectFill" />
                  <text v-else class="avatar-letter">{{ (item.publisher?.nickname || item.userName || 'U').charAt(0) }}</text>
                </view>
                <text class="user-name">{{ item.publisher?.nickname || item.userName || '匿名用户' }}</text>
              </view>
              <view class="footer-right">
                <text class="category-text">{{ getCategoryLabel(item.category) }}</text>
                <view class="footer-dot"></view>
                <text class="location-text" v-if="item.location">
                  <uni-icons type="location" size="12" color="#999"></uni-icons>
                  {{ item.location }}
                </text>
                <view class="footer-dot" v-if="item.location"></view>
                <text class="time-text">{{ formatTime(item.createdAt) }}</text>
              </view>
            </view>
          </view>

          <view class="card-action" v-if="activeTab === 'supply' && item.status === 'available'" @click.stop="handleMatch(item)">
            <text class="action-text">立即匹配</text>
          </view>
        </view>
      </view>

      <view v-else class="empty-state">
        <view class="empty-icon">
          <view class="icon-box"></view>
          <view class="icon-line"></view>
        </view>
        <text class="empty-title">{{ activeTab === 'need' ? '暂无需求' : '暂无供给' }}</text>
        <text class="empty-desc">成为第一个发布{{ activeTab === 'need' ? '需求' : '供给' }}的人吧</text>
        <view class="empty-action" @click="goToPublish">
          <text class="action-btn-text">立即发布</text>
        </view>
      </view>

      <view v-if="hasMore && !loading" class="load-more" @click="loadMore">
        <view class="more-line"></view>
        <text class="more-text">加载更多</text>
        <view class="more-line"></view>
      </view>

      <view class="bottom-space"></view>
    </scroll-view>
    
    <CustomTabBar />
  </view>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useNeedStore } from '@/stores/need.js'
import { useSupplyStore } from '@/stores/supply.js'
import { formatRelativeTime } from '@/utils/format.js'
import { CATEGORIES } from '@/config/constants.js'
import { getAvatarUrl } from '@/utils/image.js'
import Icon from '@/components/common/Icon.vue'
import * as commonApi from '@/api/common.js'
import CustomTabBar from '@/custom-tab-bar/index.vue'

export default {
  components: {
    Icon,
    CustomTabBar
  },
  setup() {
    const needStore = useNeedStore()
    const supplyStore = useSupplyStore()

    // 处理头像URL
    const hasValidAvatar = (avatar) => {
  return avatar && avatar !== '/default-avatar.png'
}

    const activeTab = ref('need')
    const activeCategory = ref('all')
    const searchKeyword = ref('')
    const currentPage = ref(0)
    const pageSize = 10
    const isRefreshing = ref(false)

    const categories = CATEGORIES.filter(c => c.value !== 'all')

    const collegeList = ref([])
    const locationList = ref([])
    const showCollegePicker = ref(false)
    const showCityPicker = ref(false)
    const showDetailFilter = ref(false)

    const filters = ref({
      college: '',
      location: '',
      year: '',
      sort: 'newest'
    })

    const tempFilters = ref({
      college: '',
      location: '',
      year: '',
      sort: 'newest'
    })
    const tempCategory = ref('all')

    const currentYear = new Date().getFullYear()
    const yearList = computed(() => {
      return Array.from({ length: 20 }, (_, i) => currentYear - i)
    })

    const sortOptions = [
      { value: 'newest', label: '最新发布' },
      { value: 'oldest', label: '最早发布' }
    ]

    const hasActiveFilters = computed(() => {
      return activeCategory.value !== 'all' || filters.value.college || filters.value.location || filters.value.year
    })

    const detailFilterCount = computed(() => {
      let count = 0
      if (filters.value.college) count++
      if (filters.value.location) count++
      if (filters.value.year) count++
      return count
    })

    const detailTempCount = computed(() => {
      let count = 0
      if (tempFilters.value.college) count++
      if (tempFilters.value.location) count++
      if (tempFilters.value.year) count++
      if (tempCategory.value !== 'all') count++
      if (tempFilters.value.sort !== 'newest') count++
      return count
    })

    const loading = computed(() => needStore.loading || supplyStore.loading)

    const currentList = computed(() => {
      const list = activeTab.value === 'need' ? needStore.needs : supplyStore.supplies
      return list || []
    })

    const needCount = computed(() => needStore.total || 0)
    const supplyCount = computed(() => supplyStore.total || 0)

    const hasMore = computed(() => {
      const currentTotal = activeTab.value === 'need' ? needStore.needs?.length : supplyStore.supplies?.length
      const totalCount = activeTab.value === 'need' ? needStore.total : supplyStore.total
      return currentTotal < totalCount
    })

    const fetchColleges = async () => {
      try {
        const res = await commonApi.getColleges()
        if (res.code === 200 && res.data) {
          collegeList.value = res.data
        }
      } catch (error) {
      }
    }

    const fetchLocations = async () => {
      try {
        const res = await commonApi.getLocations()
        if (res.code === 200 && res.data) {
          locationList.value = res.data
        }
      } catch (error) {
      }
    }

    const switchTab = (tab) => {
      activeTab.value = tab
      currentPage.value = 0
      loadData()
    }

    const filterByCategory = (category) => {
      activeCategory.value = category
      currentPage.value = 0
      loadData()
    }

    const handleSearch = () => {
      currentPage.value = 0
      loadData()
    }

    const clearSearch = () => {
      searchKeyword.value = ''
      currentPage.value = 0
      loadData()
    }

    const selectCollege = (college) => {
      filters.value.college = college
      showCollegePicker.value = false
      currentPage.value = 0
      loadData()
    }

    const selectLocation = (location) => {
      filters.value.location = location
      showLocationPicker.value = false
      currentPage.value = 0
      loadData()
    }

    const selectYear = (year) => {
      filters.value.year = year
      showYearPicker.value = false
      currentPage.value = 0
      loadData()
    }

    const selectSort = (sort) => {
      filters.value.sort = sort
      showSortPicker.value = false
      currentPage.value = 0
      loadData()
    }

    const closeAllPickers = () => {
      showCollegePicker.value = false
      showCityPicker.value = false
    }

    const openDetailFilter = () => {
      tempFilters.value = { ...filters.value }
      tempCategory.value = activeCategory.value
      showDetailFilter.value = true
    }

    const closeDetailFilter = () => {
      showDetailFilter.value = false
    }

    const resetDetailFilter = () => {
      tempFilters.value = { college: '', location: '', year: '', sort: 'newest' }
      tempCategory.value = 'all'
    }

    const confirmDetailFilter = () => {
      filters.value = { ...tempFilters.value }
      if (tempCategory.value !== activeCategory.value) {
        activeCategory.value = tempCategory.value
      }
      showDetailFilter.value = false
      currentPage.value = 0
      loadData()
    }

    const clearFilters = () => {
      filters.value = {
        college: '',
        location: '',
        year: '',
        sort: 'newest'
      }
      currentPage.value = 0
      loadData()
    }

    const getSortLabel = (sort) => {
      const found = sortOptions.find(s => s.value === sort)
      return found ? found.label : '排序'
    }

    const loadData = async (append = false) => {
      const params = {
        page: currentPage.value,
        size: pageSize,
        category: activeCategory.value === 'all' ? undefined : activeCategory.value,
        keyword: searchKeyword.value || undefined,
        college: filters.value.college || undefined,
        location: filters.value.location || undefined,
        year: filters.value.year || undefined,
        sort: filters.value.sort || undefined
      }

      try {
        if (activeTab.value === 'need') {
          await needStore.fetchNeeds(params, append)
        } else {
          await supplyStore.fetchSupplies(params, append)
        }
      } catch (error) {
      }
    }

    const loadMore = () => {
      currentPage.value++
      loadData(true)
    }

    const onRefresh = async () => {
      isRefreshing.value = true
      currentPage.value = 0
      await loadData(false)
      isRefreshing.value = false
    }

    const goToDetail = (item) => {
      uni.navigateTo({
        url: `/pages/match-hall/item-detail?id=${item.id}&type=${activeTab.value}`
      })
    }

    const goToPublish = () => {
      uni.navigateTo({
        url: `/pages/publish/publish?type=${activeTab.value}`
      })
    }

    const handleMatch = async (item) => {
      try {
        uni.showToast({ title: '匹配成功', icon: 'success' })
        loadData()
      } catch (error) {
        uni.showToast({ title: error.message || '匹配失败', icon: 'none' })
      }
    }

    const getStatusText = (status) => {
      const statusMap = {
        pending: '待处理',
        processing: '进行中',
        available: '可匹配',
        matched: '已匹配',
        completed: '已完成',
        cancelled: '已取消'
      }
      return statusMap[status] || status
    }

    const getCategoryLabel = (category) => {
      const found = categories.find(c => c.value === category)
      return found ? found.label : category
    }

    const formatTime = (time) => formatRelativeTime(time)

    const handleShowSearch = () => {
      const searchInput = document.querySelector('.search-input')
      if (searchInput) {
        searchInput.focus()
      }
    }

    onMounted(() => {
      fetchColleges()
      fetchLocations()
      loadData()
      uni.$on('showSearch', handleShowSearch)
    })

    onUnmounted(() => {
      uni.$off('showSearch', handleShowSearch)
    })

    return {
      activeTab,
      activeCategory,
      searchKeyword,
      categories,
      loading,
      currentList,
      needCount,
      supplyCount,
      hasMore,
      collegeList,
      locationList,
      yearList,
      showCollegePicker,
      showCityPicker,
      showDetailFilter,
      filters,
      tempFilters,
      tempCategory,
      hasActiveFilters,
      detailFilterCount,
      detailTempCount,
      isRefreshing,
      switchTab,
      filterByCategory,
      handleSearch,
      clearSearch,
      loadMore,
      onRefresh,
      goToDetail,
      goToPublish,
      handleMatch,
      getStatusText,
      getCategoryLabel,
      formatTime,
      selectCollege,
      selectLocation,
      selectYear,
      selectSort,
      closeAllPickers,
      openDetailFilter,
      closeDetailFilter,
      resetDetailFilter,
      confirmDetailFilter,
      clearFilters,
      getSortLabel,
      hasValidAvatar,
      getAvatarUrl
    }
  }
}
</script>

<style lang="scss" scoped>
.match-hall-page {
  min-height: 100vh;
  background-color: #FAFAF8;
  display: flex;
  flex-direction: column;
}

.search-section {
  background-color: #FFFFFF;
  padding: 16rpx 24rpx;
  padding-top: calc(var(--status-bar-height, 44rpx) + 16rpx);
  border-bottom: 1rpx solid #E8E6E1;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.search-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  background-color: #F7FAFC;
  border-radius: 8rpx;
  padding: 0 20rpx;
  height: 72rpx;
  border: 1rpx solid #E8E6E1;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #1A1F2C;
  margin-left: 12rpx;

  &::placeholder {
    color: #9CA3AF;
  }
}

.search-clear {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  background-color: #E8E6E1;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: 8rpx;
}

.search-btn {
  background-color: #B8860B;
  border-radius: 8rpx;
  padding: 0 28rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 12rpx rgba(184, 134, 11, 0.3);
}

.search-btn-text {
  font-size: 28rpx;
  font-weight: 500;
  color: #FFFFFF;
}

.filter-panel {
  margin: 20rpx 24rpx;
  background-color: #FFFFFF;
  border-radius: 14rpx;
  padding: 20rpx 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  border: 1rpx solid #E8E6E1;
}

.panel-tabs {
  display: flex;
  border-bottom: 1rpx solid #E8E6E1;
  margin-bottom: 20rpx;
}

.panel-tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx 0;
  position: relative;
}

.panel-tab-text {
  font-family: 'Noto Serif SC', serif;
  font-size: 30rpx;
  font-weight: 600;
  color: #6B7280;
}

.panel-tab-count {
  font-size: 22rpx;
  color: #9CA3AF;
  margin-top: 4rpx;
}

.panel-tab.active .panel-tab-text {
  color: #1E3A5F;
}

.panel-tab.active .panel-tab-count {
  color: #B8860B;
}

.panel-tab-line {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60rpx;
  height: 4rpx;
  background-color: #B8860B;
  border-radius: 2rpx;
}

.recommend-tags-bar {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
  position: relative;
}

.recommend-tags-scroll {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
}

.recommend-tags-list {
  display: inline-flex;
  gap: 12rpx;
  padding-right: 36rpx;
}

.recommend-tag {
  display: inline-flex;
  padding: 10rpx 24rpx;
  border-radius: 8rpx;
  background-color: #F7FAFC;
  border: 1rpx solid #E8E6E1;
  transition: all 0.15s ease;
  flex-shrink: 0;

  &.active {
    background-color: #1E3A5F;
    border-color: #1E3A5F;

    .recommend-tag-text {
      color: #FFFFFF;
      font-weight: 600;
    }
  }
}

.recommend-tag-text {
  font-size: 25rpx;
  color: #4A5060;
  white-space: nowrap;
}

.scroll-indicator {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 32rpx;
  height: 100%;
  background: linear-gradient(to right, transparent, #FFFFFF 40%);
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 4rpx;
}

.quick-filter-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  flex-wrap: nowrap;
}

.quick-filter-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10rpx 20rpx;
  border-radius: 8rpx;
  background-color: #F7FAFC;
  border: 1rpx solid #E8E6E1;
  flex-shrink: 0;
  transition: all 0.15s ease;

  &.active {
    background-color: rgba(184, 134, 11, 0.1);
    border-color: #B8860B;

    .quick-filter-text {
      color: #B8860B;
      font-weight: 600;
    }
  }

  &:active {
    transform: scale(0.96);
  }
}

.quick-filter-text {
  font-size: 24rpx;
  color: #4A5060;
  white-space: nowrap;
}

.quick-dropdown-btn {
  display: flex;
  align-items: center;
  gap: 4rpx;
  padding: 10rpx 16rpx;
  border-radius: 8rpx;
  background-color: #F7FAFC;
  border: 1rpx solid #E8E6E1;
  flex-shrink: 0;
  transition: all 0.15s ease;

  &:active {
    transform: scale(0.96);
  }
}

.quick-dropdown-text {
  font-size: 24rpx;
  color: #4A5060;
  max-width: 80rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.filter-icon-btn {
  display: flex;
  align-items: center;
  gap: 4rpx;
  padding: 8rpx 14rpx;
  margin-left: auto;
  border-radius: 8rpx;
  background-color: #F7FAFC;
  border: 1rpx solid #E8E6E1;
  position: relative;
  flex-shrink: 0;
  transition: all 0.15s ease;

  &:active {
    transform: scale(0.96);
    background-color: #E8E6E1;
  }
}

.filter-icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
}

.filter-icon-text {
  font-size: 23rpx;
  color: #4A5060;
}

.filter-badge {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  min-width: 28rpx;
  height: 28rpx;
  background-color: #B8860B;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
}

.badge-text {
  font-size: 18rpx;
  color: #FFFFFF;
  font-weight: 600;
  line-height: 1;
}

.active-filters-bar {
  display: flex;
  align-items: center;
  margin-top: 12rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #E8E6E1;
  gap: 12rpx;
}

.active-filters-scroll {
  flex: 1;
  overflow: hidden;
}

.active-filters-list {
  display: flex;
  gap: 10rpx;
  overflow-x: auto;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    display: none;
  }
}

.active-filter-tag {
  display: flex;
  align-items: center;
  gap: 4rpx;
  padding: 6rpx 12rpx;
  background-color: rgba(30, 58, 95, 0.08);
  border-radius: 6rpx;
  border: 1rpx solid rgba(30, 58, 95, 0.15);
}

.active-filter-text {
  font-size: 22rpx;
  color: #1E3A5F;
}

.active-filter-close {
  width: 24rpx;
  height: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.clear-all-btn {
  font-size: 24rpx;
  color: #6B7280;
  white-space: nowrap;
  flex-shrink: 0;
}

.detail-filter-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 200;
}

.detail-filter-sheet {
  position: fixed;
  left: 0;
  right: 0;
  bottom: calc(50px + 16px + constant(safe-area-inset-bottom));
  bottom: calc(50px + 16px + env(safe-area-inset-bottom));
  background-color: #FFFFFF;
  border-radius: 14rpx 14rpx 0 0;
  z-index: 201;
  transform: translateY(calc(100% + 50px + 16px + constant(safe-area-inset-bottom)));
  transform: translateY(calc(100% + 50px + 16px + env(safe-area-inset-bottom)));
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  max-height: calc(100vh - 50px - 16px - constant(safe-area-inset-bottom));
  max-height: calc(100vh - 50px - 16px - env(safe-area-inset-bottom));
  display: flex;
  flex-direction: column;

  &.show {
    transform: translateY(0);
  }
}

.detail-filter-handle {
  width: 64rpx;
  height: 8rpx;
  background-color: #E8E6E1;
  border-radius: 4rpx;
  margin: 16rpx auto 12rpx;
  flex-shrink: 0;
}

.detail-filter-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8rpx 32rpx 20rpx;
  flex-shrink: 0;
}

.detail-filter-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 34rpx;
  font-weight: 700;
  color: #1A1F2C;
}

.detail-filter-reset {
  padding: 10rpx 20rpx;
  border-radius: 8rpx;

  &:active {
    background-color: #F7FAFC;
  }
}

.reset-text {
  font-size: 27rpx;
  color: #B8860B;
  font-weight: 500;
}

.detail-filter-body {
  flex: 1;
  overflow-y: auto;
  padding: 0 24rpx 24rpx;
  -webkit-overflow-scrolling: touch;
}

.filter-section {
  margin-bottom: 28rpx;
}

.filter-section-title {
  font-size: 27rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 16rpx;
  display: block;
}

.filter-options-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
}

.filter-option-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 14rpx 26rpx;
  border-radius: 8rpx;
  background-color: #F7FAFC;
  border: 1rpx solid #E8E6E1;
  transition: all 0.15s ease;

  &.active {
    background-color: rgba(184, 134, 11, 0.1);
    border-color: #B8860B;

    .option-tag-text {
      color: #B8860B;
      font-weight: 600;
    }
  }

  &:active {
    transform: scale(0.96);
  }
}

.option-tag-text {
  font-size: 25rpx;
  color: #4A5060;
  white-space: nowrap;
}

.detail-filter-footer {
  padding: 16rpx 24rpx;
  padding-bottom: calc(16rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background-color: #FFFFFF;
  border-top: 1rpx solid #E8E6E1;
  flex-shrink: 0;
  position: sticky;
  bottom: 0;
  z-index: 10;
}

.footer-selected-info {
  margin-bottom: 14rpx;
}

.selected-count-text {
  font-size: 24rpx;
  color: #6B7280;
}

.footer-btns {
  display: flex;
  gap: 16rpx;
}

.footer-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 84rpx;
  border-radius: 8rpx;
  transition: all 0.15s ease;

  &:active {
    opacity: 0.85;
  }
}

.footer-btn-clear {
  background-color: #F7FAFC;
  border: 1rpx solid #E8E6E1;
}

.footer-btn-text-clear {
  font-size: 28rpx;
  color: #4A5060;
  font-weight: 500;
}

.footer-btn-confirm {
  background-color: #B8860B;
  box-shadow: 0 4rpx 12rpx rgba(184, 134, 11, 0.3);
}

.footer-btn-text-confirm {
  font-size: 28rpx;
  color: #FFFFFF;
  font-weight: 600;
}

.picker-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 100;
}

.picker-popup {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #FFFFFF;
  border-radius: 14rpx 14rpx 0 0;
  z-index: 101;
  transform: translateY(100%);
  transition: transform 0.3s ease;
  max-height: 70vh;
  display: flex;
  flex-direction: column;
}

.picker-popup.show {
  transform: translateY(0);
}

.picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid #E8E6E1;
}

.picker-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
}

.picker-close {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #F7FAFC;
  border-radius: 50%;
}

.picker-content {
  flex: 1;
  overflow-y: auto;
  max-height: 60vh;
}

.picker-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid #E8E6E1;

  &:active {
    background-color: #F7FAFC;
  }
}

.option-text {
  font-size: 28rpx;
  color: #1A1F2C;
}

.list-scroll {
  flex: 1;
  padding: 0 24rpx;
  margin-left: -20px;
  margin-right: -20px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}

.loading-spinner {
  width: 40rpx;
  height: 40rpx;
  border: 3rpx solid #E8E6E1;
  border-top-color: #B8860B;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin-bottom: 16rpx;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 26rpx;
  color: #6B7280;
}

.data-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: 0;
  width: 100%;
  box-sizing: border-box;
}

.data-card {
  background-color: #FFFFFF;
  border-radius: 14rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  margin: 0 auto;
  width: calc(100% - 48rpx);
  max-width: calc(100% - 48rpx);
  box-sizing: border-box;
  border: 1rpx solid #E8E6E1;

  &.need {
    border-left: 6rpx solid #1E3A5F;
  }

  &.supply {
    border-left: 6rpx solid #B8860B;
  }
}

.card-main {
  padding: 24rpx;
}

.card-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.card-type-tag {
  padding: 6rpx 14rpx;
  border-radius: 6rpx;

  &.need {
    background-color: rgba(30, 58, 95, 0.08);
    border: 1rpx solid rgba(30, 58, 95, 0.15);

    .type-text { color: #1E3A5F; }
  }

  &.supply {
    background-color: rgba(184, 134, 11, 0.1);
    border: 1rpx solid rgba(184, 134, 11, 0.2);

    .type-text { color: #B8860B; }
  }
}

.type-text {
  font-size: 22rpx;
  font-weight: 600;
}

.card-status-tag {
  padding: 6rpx 14rpx;
  border-radius: 6rpx;
  background-color: #F7FAFC;
  border: 1rpx solid #E8E6E1;

  &.available, &.pending {
    background-color: rgba(184, 134, 11, 0.1);
    border-color: rgba(184, 134, 11, 0.2);

    .status-text { color: #B8860B; }
  }

  &.processing, &.matched {
    background-color: rgba(30, 58, 95, 0.08);
    border-color: rgba(30, 58, 95, 0.15);

    .status-text { color: #1E3A5F; }
  }

  &.completed {
    background-color: rgba(52, 211, 153, 0.1);
    border-color: rgba(52, 211, 153, 0.2);

    .status-text { color: #34D399; }
  }
}

.status-text {
  font-size: 20rpx;
  font-weight: 500;
}

.card-title {
  display: block;
  font-family: 'Noto Serif SC', serif;
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 12rpx;
  line-height: 1.4;
}

.card-info-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.info-tag {
  font-size: 22rpx;
  color: #4A5060;
  background-color: #F7FAFC;
  padding: 6rpx 14rpx;
  border-radius: 6rpx;
  border: 1rpx solid #E8E6E1;
}

.card-desc {
  display: block;
  font-size: 26rpx;
  color: #6B7280;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  margin-bottom: 16rpx;
}

.card-footer-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16rpx;
  border-top: 1rpx solid #E8E6E1;
}

.footer-left {
  display: flex;
  align-items: center;
}

.user-avatar {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  background-color: #1E3A5F;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12rpx;
  overflow: hidden;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-letter {
  font-size: 26rpx;
  font-weight: 600;
  color: #FFFFFF;
}

.user-name {
  font-size: 24rpx;
  color: #4A5060;
}

.footer-right {
  display: flex;
  align-items: center;
}

.category-text {
  font-size: 22rpx;
  color: #6B7280;
}

.footer-dot {
  width: 4rpx;
  height: 4rpx;
  border-radius: 50%;
  background-color: #D1D5DB;
  margin: 0 12rpx;
}

.time-text {
  font-size: 22rpx;
  color: #9CA3AF;
}

.card-action {
  padding: 16rpx 24rpx;
  border-top: 1rpx solid #E8E6E1;
  display: flex;
  justify-content: flex-end;
}

.action-text {
  font-size: 26rpx;
  font-weight: 600;
  color: #FFFFFF;
  background-color: #B8860B;
  padding: 12rpx 28rpx;
  border-radius: 8rpx;
  box-shadow: 0 4rpx 12rpx rgba(184, 134, 11, 0.3);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 40rpx;
  background-color: #FFFFFF;
  border-radius: 14rpx;
  margin-top: 20rpx;
  border: 1rpx solid #E8E6E1;
}

.empty-icon {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 28rpx;
}

.icon-box {
  width: 64rpx;
  height: 64rpx;
  border: 2rpx solid #E8E6E1;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
}

.icon-line {
  width: 80rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background-color: #E8E6E1;
}

.empty-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 32rpx;
  font-weight: 600;
  color: #1A1F2C;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #9CA3AF;
  margin-bottom: 32rpx;
}

.empty-action {
  background-color: #B8860B;
  padding: 18rpx 48rpx;
  border-radius: 8rpx;
  box-shadow: 0 4rpx 12rpx rgba(184, 134, 11, 0.3);
}

.action-btn-text {
  font-size: 28rpx;
  font-weight: 600;
  color: #FFFFFF;
}

.load-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx 0;
  gap: 20rpx;
}

.more-line {
  width: 60rpx;
  height: 1rpx;
  background-color: #E8E6E1;
}

.more-text {
  font-size: 26rpx;
  color: #6B7280;
}

.bottom-space {
  height: 120rpx;
}
</style>
