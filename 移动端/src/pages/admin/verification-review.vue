<template>
  <view class="admin-verification-page">
    <view class="header">
      <view class="header-content">
        <text class="title">认证审核</text>
        <text class="subtitle">审核校友认证申请</text>
      </view>
    </view>

    <view class="tabs">
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'pending' }" 
        @click="switchTab('pending')"
      >
        <text class="tab-text">待审核</text>
        <view class="badge" v-if="pendingCount > 0">{{ pendingCount }}</view>
      </view>
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'approved' }" 
        @click="switchTab('approved')"
      >
        <text class="tab-text">已通过</text>
      </view>
      <view 
        class="tab-item" 
        :class="{ active: activeTab === 'rejected' }" 
        @click="switchTab('rejected')"
      >
        <text class="tab-text">已驳回</text>
      </view>
    </view>

    <view class="content">
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>

      <view v-else-if="verifications.length === 0" class="empty">
        <text class="empty-text">{{ emptyText }}</text>
      </view>

      <view v-else class="list">
        <view 
          v-for="item in verifications" 
          :key="item.id" 
          class="verification-card"
        >
          <view class="card-header">
            <view class="user-info">
              <image 
                class="avatar" 
                :src="item.user?.avatar || '/static/icons/default-avatar.png'" 
                mode="aspectFill"
              />
              <view class="user-detail">
                <text class="username">{{ item.user?.nickname || item.user?.username || '未知用户' }}</text>
                <text class="user-status" :class="item.user?.status === 'verified' ? 'verified' : ''">
                  {{ item.user?.status === 'verified' ? '已认证' : '未认证' }}
                </text>
              </view>
            </view>
            <view class="status-badge" :class="getStatusClass(item.status)">
              {{ getStatusText(item.status) }}
            </view>
          </view>

          <view class="card-content">
            <view class="proof-image" v-if="item.idCardImage" @click="previewImage(item.idCardImage)">
              <image 
                class="image" 
                :src="getImageUrl(item.idCardImage)" 
                mode="aspectFill"
              />
              <text class="preview-hint">点击查看大图</text>
            </view>
            <view class="no-image" v-else>
              <text>无证明材料</text>
            </view>
          </view>

          <view class="card-footer">
            <view class="time-info">
              <text class="label">提交时间：</text>
              <text class="value">{{ formatDate(item.createdAt) }}</text>
            </view>
            <view class="time-info" v-if="item.reviewedAt">
              <text class="label">审核时间：</text>
              <text class="value">{{ formatDate(item.reviewedAt) }}</text>
            </view>
            <view class="review-note" v-if="item.reviewNote">
              <text class="label">审核备注：</text>
              <text class="value">{{ item.reviewNote }}</text>
            </view>
          </view>

          <view class="card-actions" v-if="activeTab === 'pending'">
            <view class="action-btn approve" @click="handleApprove(item)">
              <text>通过</text>
            </view>
            <view class="action-btn reject" @click="handleReject(item)">
              <text>驳回</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="back-btn" @click="goBack">
      <text>返回</text>
    </view>
  </view>
</template>

<script>
import config from '@/config/index.js'
import { staticBaseURL } from '@/config/env.js'

export default {
  data() {
    return {
      activeTab: 'pending',
      verifications: [],
      loading: false,
      pendingCount: 0
    }
  },
  computed: {
    emptyText() {
      const texts = {
        pending: '当前没有需要审核的认证记录',
        approved: '当前没有已通过的认证记录',
        rejected: '当前没有已驳回的认证记录'
      }
      return texts[this.activeTab]
    }
  },
  onLoad() {
    this.checkAdmin()
    this.fetchVerifications()
    this.fetchPendingCount()
  },
  methods: {
    checkAdmin() {
      try {
        const userInfoStr = uni.getStorageSync('alumni_user_info')
        const userInfo = userInfoStr ? JSON.parse(userInfoStr) : null
        if (!userInfo || !userInfo.isAdmin) {
          uni.showToast({
            title: '无权限访问',
            icon: 'none'
          })
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
        }
      } catch (e) {
        uni.showToast({
          title: '无权限访问',
          icon: 'none'
        })
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      }
    },
    
    switchTab(tab) {
      this.activeTab = tab
      this.fetchVerifications()
    },

    async fetchVerifications() {
      this.loading = true
      try {
        const token = uni.getStorageSync('token')
        let url = ''
        let options = {
          url: '',
          method: 'GET',
          header: {
            'Authorization': `Bearer ${token}`
          }
        }

        if (this.activeTab === 'pending') {
          options.url = `${config.baseUrl}/api/admin/verifications/pending`
        } else {
          options.url = `${config.baseUrl}/api/admin/verifications?status=${this.activeTab}`
        }

        const res = await new Promise((resolve, reject) => {
          uni.request({
            ...options,
            success: (response) => resolve(response.data),
            fail: (err) => reject(err)
          })
        })

        if (this.activeTab === 'pending') {
          this.verifications = res || []
        } else {
          this.verifications = res.content || []
        }
      } catch (err) {
        uni.showToast({
          title: '获取数据失败',
          icon: 'none'
        })
      } finally {
        this.loading = false
      }
    },

    async fetchPendingCount() {
      try {
        const token = uni.getStorageSync('token')
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: `${config.baseUrl}/api/admin/verifications/pending`,
            method: 'GET',
            header: {
              'Authorization': `Bearer ${token}`
            },
            success: (response) => resolve(response.data),
            fail: (err) => reject(err)
          })
        })
        this.pendingCount = res ? res.length : 0
      } catch (err) {
      }
    },

    handleApprove(item) {
      uni.showModal({
        title: '确认通过',
        content: `确认批准用户 [${item.user?.nickname || item.user?.username}] 的校友认证吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              const token = uni.getStorageSync('token')
              await new Promise((resolve, reject) => {
                uni.request({
                  url: `${config.baseUrl}/api/admin/verifications/${item.id}/approve`,
                  method: 'POST',
                  header: {
                    'Authorization': `Bearer ${token}`
                  },
                  success: (response) => resolve(response.data),
                  fail: (err) => reject(err)
                })
              })
              uni.showToast({
                title: '已认证该校友',
                icon: 'success'
              })
              this.fetchVerifications()
              this.fetchPendingCount()
            } catch (err) {
              uni.showToast({
                title: '操作失败',
                icon: 'none'
              })
            }
          }
        }
      })
    },

    handleReject(item) {
      uni.showModal({
        title: '确认驳回',
        content: `确认驳回用户 [${item.user?.nickname || item.user?.username}] 的认证请求吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              const token = uni.getStorageSync('token')
              await new Promise((resolve, reject) => {
                uni.request({
                  url: `${config.baseUrl}/api/admin/verifications/${item.id}/reject`,
                  method: 'POST',
                  header: {
                    'Authorization': `Bearer ${token}`
                  },
                  success: (response) => resolve(response.data),
                  fail: (err) => reject(err)
                })
              })
              uni.showToast({
                title: '已驳回该请求',
                icon: 'success'
              })
              this.fetchVerifications()
              this.fetchPendingCount()
            } catch (err) {
              uni.showToast({
                title: '操作失败',
                icon: 'none'
              })
            }
          }
        }
      })
    },

    getImageUrl(path) {
      if (!path) return ''
      if (path.startsWith('http')) return path
      return staticBaseURL + path
    },

    previewImage(path) {
      uni.previewImage({
        urls: [this.getImageUrl(path)]
      })
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
    },

    getStatusClass(status) {
      const classes = {
        approved: 'success',
        rejected: 'danger',
        pending: 'warning'
      }
      return classes[status] || 'info'
    },

    getStatusText(status) {
      const texts = {
        approved: '已通过',
        rejected: '已驳回',
        pending: '待审核'
      }
      return texts[status] || status
    },

    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style scoped>
.admin-verification-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 100rpx;
}

.header {
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
  padding: 60rpx 30rpx 40rpx;
}

.header-content {
  color: #fff;
}

.title {
  font-size: 44rpx;
  font-weight: 700;
  display: block;
  margin-bottom: 10rpx;
}

.subtitle {
  font-size: 26rpx;
  opacity: 0.8;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 20rpx;
  margin: -20rpx 20rpx 20rpx;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20rpx 0;
  border-radius: 12rpx;
  position: relative;
}

.tab-item.active {
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
}

.tab-text {
  font-size: 28rpx;
  color: #4a5568;
}

.tab-item.active .tab-text {
  color: #fff;
  font-weight: 600;
}

.badge {
  position: absolute;
  top: 10rpx;
  right: 20rpx;
  min-width: 36rpx;
  height: 36rpx;
  background: #e53e3e;
  color: #fff;
  font-size: 22rpx;
  border-radius: 18rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 10rpx;
}

.content {
  padding: 0 20rpx;
}

.loading {
  display: flex;
  justify-content: center;
  padding: 60rpx 0;
  color: #718096;
}

.empty {
  display: flex;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-text {
  color: #a0aec0;
  font-size: 28rpx;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.verification-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #e2e8f0;
}

.user-detail {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.username {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a202c;
}

.user-status {
  font-size: 24rpx;
  color: #718096;
}

.user-status.verified {
  color: #38a169;
}

.status-badge {
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-size: 24rpx;
  font-weight: 500;
}

.status-badge.success {
  background: rgba(56, 161, 105, 0.1);
  color: #38a169;
}

.status-badge.danger {
  background: rgba(229, 62, 62, 0.1);
  color: #e53e3e;
}

.status-badge.warning {
  background: rgba(214, 158, 46, 0.1);
  color: #d69e2e;
}

.card-content {
  margin-bottom: 20rpx;
}

.proof-image {
  position: relative;
  border-radius: 12rpx;
  overflow: hidden;
}

.image {
  width: 100%;
  height: 300rpx;
  border-radius: 12rpx;
}

.preview-hint {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  font-size: 24rpx;
  text-align: center;
  padding: 16rpx 0;
}

.no-image {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200rpx;
  background: #f7fafc;
  border-radius: 12rpx;
  color: #a0aec0;
  font-size: 28rpx;
}

.card-footer {
  border-top: 1rpx solid #e2e8f0;
  padding-top: 20rpx;
}

.time-info, .review-note {
  display: flex;
  margin-bottom: 10rpx;
}

.label {
  color: #718096;
  font-size: 26rpx;
  width: 160rpx;
}

.value {
  color: #2d3748;
  font-size: 26rpx;
  flex: 1;
}

.card-actions {
  display: flex;
  gap: 20rpx;
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #e2e8f0;
}

.action-btn {
  flex: 1;
  padding: 24rpx 0;
  border-radius: 12rpx;
  text-align: center;
  font-size: 28rpx;
  font-weight: 500;
}

.action-btn.approve {
  background: linear-gradient(135deg, #38a169 0%, #48bb78 100%);
  color: #fff;
}

.action-btn.reject {
  background: linear-gradient(135deg, #e53e3e 0%, #fc8181 100%);
  color: #fff;
}

.back-btn {
  position: fixed;
  bottom: 40rpx;
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
  color: #fff;
  padding: 24rpx 80rpx;
  border-radius: 40rpx;
  font-size: 28rpx;
  font-weight: 500;
  box-shadow: 0 8rpx 30rpx rgba(26, 54, 93, 0.3);
}
</style>
