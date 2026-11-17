<template>
  <div class="profile page-container">
    <div class="container">
      <div class="page-header">
        <div class="header-decoration">
          <div class="deco-line-left"></div>
          <div class="deco-line-right"></div>
        </div>
        <div class="header-content">
          <h1 class="header-title">个人中心</h1>
          <span class="header-sub">Personal Center</span>
        </div>
      </div>

      <div class="user-card">
        <div class="card-decoration">
          <div class="deco-corner top-left"></div>
          <div class="deco-corner top-right"></div>
          <div class="deco-corner bottom-left"></div>
          <div class="deco-corner bottom-right"></div>
        </div>
        
        <div class="user-header">
          <div class="user-avatar-wrapper">
            <div class="user-avatar">
              <img v-if="userStore.user?.avatar" class="avatar-image" :src="getImageUrl(userStore.user.avatar)" alt="avatar" />
              <span v-else class="avatar-letter">{{ (userStore.user?.nickname || 'U').charAt(0) }}</span>
              <div class="avatar-ring"></div>
            </div>
            <div class="verified-badge-wrapper" v-if="userStore.user?.isVerified || userStore.user?.status === 'verified'">
              <VerifiedBadge size="default" class="avatar-verified" />
            </div>
          </div>
          <div class="user-info">
            <div class="user-name-row">
              <span class="user-name">{{ userStore.user?.nickname || '未登录' }}</span>
              <el-tag v-if="userStore.user?.isVerified || userStore.user?.status === 'verified'" type="success" size="small" class="verified-tag">
                已认证
              </el-tag>
            </div>
            <div class="user-meta">
              <span class="meta-text">{{ userStore.user?.email || '暂无邮箱' }}</span>
            </div>
          </div>
          <el-button class="edit-btn" @click="showEditDialog = true" circle>
            <el-icon><Edit /></el-icon>
          </el-button>
        </div>
        
        <div class="user-stats">
          <div class="stat-item" @click="$router.push('/hall?type=demand')">
            <span class="stat-value">{{ myPostsCount.demand }}</span>
            <span class="stat-label">我的需求</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item" @click="$router.push('/hall?type=supply')">
            <span class="stat-value">{{ myPostsCount.supply }}</span>
            <span class="stat-label">我的供给</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item" @click="$router.push('/smart-match')">
            <span class="stat-value">{{ myPostsCount.match }}</span>
            <span class="stat-label">匹配记录</span>
          </div>
        </div>
        
        <div class="user-bio" v-if="userStore.user?.bio">
          <div class="bio-header">
            <div class="bio-line"></div>
            <span class="bio-title">个人简介</span>
          </div>
          <p class="bio-content">{{ userStore.user?.bio }}</p>
        </div>
      </div>

      <div class="menu-section">
        <div class="section-header">
          <div class="header-line"></div>
          <span class="section-title">功能菜单</span>
        </div>
        
        <div class="menu-list">
          <div class="menu-item" @click="goToMyPosts">
            <div class="menu-icon posts">
              <el-icon><Document /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">我的帖子</span>
              <span class="menu-desc">查看发布的供需帖子</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item" @click="$router.push('/messages')">
            <div class="menu-icon message">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">消息中心</span>
              <span class="menu-desc">查看通知和私信</span>
            </div>
            <div class="menu-badge" v-if="unreadCount > 0">
              <span class="badge-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item" @click="$router.push('/smart-match')">
            <div class="menu-icon match">
              <el-icon><MagicStick /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">智能匹配</span>
              <span class="menu-desc">AI驱动的供需匹配</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item" @click="$router.push('/auto-match')">
            <div class="menu-icon automatch">
              <el-icon><Search /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">关键词匹配</span>
              <span class="menu-desc">输入关键词智能匹配</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item" @click="$router.push('/contact-requests')">
            <div class="menu-icon history">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">联系记录</span>
              <span class="menu-desc">查看历史联系</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item" @click="$router.push('/messages')">
            <div class="menu-icon friends">
              <el-icon><Connection /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">我的好友</span>
              <span class="menu-desc">查看已建立的好友关系</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item" @click="$router.push('/community/my')">
            <div class="menu-icon community">
              <el-icon><UserFilled /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">我的动态</span>
              <span class="menu-desc">查看发布的社区动态</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item verification-item" @click="handleVerificationClick">
            <div class="menu-icon verification">
              <el-icon><Stamp /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">校友认证</span>
              <span class="menu-desc">{{ verificationStatusText }}</span>
            </div>
            <div class="menu-status" :class="verificationStatusClass">
              <span class="status-text">{{ verificationStatusTag }}</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <!-- 驳回原因显示区域 -->
          <div class="rejection-reason-box" v-if="verificationStatus?.status === 'rejected'">
            <div class="rejection-header">
              <el-icon class="rejection-icon"><WarningFilled /></el-icon>
              <span class="rejection-title">驳回原因</span>
            </div>
            <p class="rejection-text">{{ verificationStatus.reviewNote || '未提供驳回原因' }}</p>
            <el-button type="primary" size="small" class="reapply-btn" @click="showVerificationDialog = true">
              重新申请认证
            </el-button>
          </div>
          
          <div class="menu-item" @click="$router.push('/preferences')">
            <div class="menu-icon pref">
              <el-icon><Setting /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">偏好设置</span>
              <span class="menu-desc">个性化推荐设置</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item" @click="showEditDialog = true">
            <div class="menu-icon edit">
              <el-icon><Edit /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">编辑资料</span>
              <span class="menu-desc">修改个人信息</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>

      <div class="settings-section">
        <div class="section-header">
          <div class="header-line"></div>
          <span class="section-title">账户设置</span>
        </div>
        
        <div class="menu-list">
          <div class="menu-item" @click="showAbout">
            <div class="menu-icon about">
              <el-icon><InfoFilled /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">关于我们</span>
              <span class="menu-desc">版本信息与帮助</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          
          <div class="menu-item logout" @click="handleLogout">
            <div class="menu-icon logout-icon">
              <el-icon><SwitchButton /></el-icon>
            </div>
            <div class="menu-content">
              <span class="menu-text">退出登录</span>
              <span class="menu-desc">退出当前账号</span>
            </div>
            <div class="menu-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog 
      v-model="showVerificationDialog" 
      title="申请校友认证" 
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="verification-dialog-content">
        <el-alert 
          type="info" 
          :closable="false"
          class="verify-tips"
        >
          <template #title>
            <div class="tips-title">
              <el-icon><InfoFilled /></el-icon>
              认证说明
            </div>
          </template>
          <p>请上传能够证明您校友身份的材料，如毕业证书、学位证书、学生证或校友卡等。</p>
          <p>支持上传多张图片，审核通过后将显示认证标识。</p>
        </el-alert>
        
        <el-form :model="verificationForm" label-position="top" class="verification-form">
          <el-form-item label="证明材料" required>
            <el-upload
              v-model:file-list="verificationFiles"
              :action="uploadAction"
              list-type="picture-card"
              :auto-upload="true"
              :headers="uploadHeaders"
              :on-success="handleVerificationUpload"
              :on-remove="handleVerificationRemove"
              :limit="5"
              accept="image/*"
            >
              <el-icon><Plus /></el-icon>
              <template #tip>
                <div class="upload-tip">最多上传5张图片</div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item label="补充说明">
            <el-input 
              v-model="verificationForm.description" 
              type="textarea" 
              :rows="3"
              placeholder="可补充说明您的校友身份信息（选填）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="showVerificationDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="submitVerification" 
          :loading="submittingVerification"
          :disabled="verificationForm.proofImages.length === 0"
        >
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="showVerificationHistoryDialog" 
      title="我的认证记录" 
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="verification-history-content">
        <div v-if="verificationHistory.length === 0" class="empty-history">
          <el-empty description="暂无认证记录" />
        </div>
        <div v-else class="history-list">
          <div 
            v-for="record in verificationHistory" 
            :key="record.id" 
            class="history-item"
          >
            <div class="history-header">
              <span class="history-id">申请单 #{{ record.id }}</span>
              <el-tag :type="getHistoryStatusType(record.status)" size="small">
                {{ getHistoryStatusText(record.status) }}
              </el-tag>
            </div>
            <div class="history-body">
              <div class="history-image" v-if="record.idCardImage">
                <el-image 
                  :src="getImageUrl(record.idCardImage)" 
                  :preview-src-list="[getImageUrl(record.idCardImage)]"
                  fit="cover"
                  class="proof-image"
                />
              </div>
              <div class="history-info">
                <div class="info-row">
                  <span class="info-label">提交时间：</span>
                  <span class="info-value">{{ formatDate(record.createdAt) }}</span>
                </div>
                <div class="info-row" v-if="record.reviewedAt">
                  <span class="info-label">审核时间：</span>
                  <span class="info-value">{{ formatDate(record.reviewedAt) }}</span>
                </div>
                <div class="info-row" v-if="record.reviewNote">
                  <span class="info-label">审核备注：</span>
                  <span class="info-value">{{ record.reviewNote }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showVerificationHistoryDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="showEditDialog" 
      title="编辑资料" 
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="editForm" label-position="top" class="edit-form">
        <div class="form-section">
          <h3>头像</h3>
          <div class="avatar-upload-section">
            <div class="avatar-preview">
              <el-avatar :size="80" :src="getImageUrl(editForm.avatar)" class="preview-avatar">
                {{ (editForm.nickname || 'U').charAt(0) }}
              </el-avatar>
            </div>
            <el-upload
              class="avatar-uploader"
              :action="uploadAction"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarUpload"
              :before-upload="beforeAvatarUpload"
              accept="image/*"
            >
              <el-button type="primary" size="small">更换头像</el-button>
            </el-upload>
          </div>
        </div>
        
        <div class="form-section">
          <h3>基本信息</h3>
          <div class="form-grid">
            <el-form-item label="昵称">
              <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="editForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="电话">
              <el-input v-model="editForm.phone" placeholder="请输入电话" />
            </el-form-item>
          </div>
        </div>
        
        <div class="form-section">
          <h3>校友信息</h3>
          <div class="form-grid">
            <el-form-item label="毕业年份">
              <el-input v-model="editForm.graduationYear" disabled />
            </el-form-item>
            <el-form-item label="学院">
              <el-input v-model="editForm.college" disabled />
            </el-form-item>
            <el-form-item label="专业">
              <el-input v-model="editForm.major" placeholder="请输入专业" />
            </el-form-item>
          </div>
        </div>
        
        <div class="form-section">
          <h3>职业信息</h3>
          <div class="form-grid">
            <el-form-item label="公司">
              <el-input v-model="editForm.company" placeholder="请输入公司名称" />
            </el-form-item>
            <el-form-item label="职位">
              <el-input v-model="editForm.position" placeholder="请输入职位" />
            </el-form-item>
          </div>
          <el-form-item label="个人简介">
            <el-input v-model="editForm.bio" type="textarea" :rows="4" placeholder="介绍一下自己吧..." />
          </el-form-item>
        </div>
      </el-form>
      
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="updateProfile" 
          :loading="savingProfile"
        >
          保存修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ChatDotRound, MagicStick, Search, Clock, UserFilled, 
  Stamp, Setting, Edit, ArrowRight, InfoFilled, 
  SwitchButton, Plus, Document, Connection, WarningFilled
} from '@element-plus/icons-vue'
import VerifiedBadge from '../components/VerifiedBadge.vue'
import { getImageUrl } from '../utils/image'
import { getUploadUrl } from '../config'

const router = useRouter()
const userStore = useUserStore()

// 动态上传地址
const uploadAction = getUploadUrl()

const unreadCount = ref(0)
const verificationStatus = ref(null)
const showVerificationDialog = ref(false)
const showVerificationHistoryDialog = ref(false)
const submittingVerification = ref(false)
const verificationFiles = ref([])
const verificationHistory = ref([])
const showEditDialog = ref(false)
const savingProfile = ref(false)

const myPostsCount = ref({
  demand: 0,
  supply: 0,
  match: 0
})

const verificationForm = reactive({
  proofImages: [],
  description: ''
})

const editForm = reactive({
  avatar: '',
  nickname: '',
  email: '',
  phone: '',
  graduationYear: '',
  college: '',
  major: '',
  company: '',
  position: '',
  bio: ''
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const verificationStatusText = computed(() => {
  if (userStore.user?.isVerified || userStore.user?.status === 'verified') {
    return '已通过认证'
  }
  if (verificationStatus.value?.status === 'pending') {
    return '审核中，请耐心等待'
  }
  if (verificationStatus.value?.status === 'rejected') {
    return '认证未通过，请重新申请'
  }
  return '申请校友身份认证'
})

const verificationStatusTag = computed(() => {
  if (userStore.user?.isVerified || userStore.user?.status === 'verified') {
    return '已认证'
  }
  if (verificationStatus.value?.status === 'pending') {
    return '审核中'
  }
  if (verificationStatus.value?.status === 'rejected') {
    return '未通过'
  }
  return '未认证'
})

const verificationStatusClass = computed(() => {
  if (userStore.user?.isVerified || userStore.user?.status === 'verified') {
    return 'verified'
  }
  if (verificationStatus.value?.status === 'pending') {
    return 'pending'
  }
  if (verificationStatus.value?.status === 'rejected') {
    return 'rejected'
  }
  return ''
})

const fetchUnreadCount = async () => {
  try {
    const res = await api.getUnreadCount()
    unreadCount.value = res.count || 0
  } catch (error) {
    unreadCount.value = 0
  }
}

const fetchMyPosts = async () => {
  try {
    const res = await api.getMyPosts()
    const myPosts = res.list || []
    myPostsCount.value = {
      demand: myPosts.filter(p => p.type === 'demand').length,
      supply: myPosts.filter(p => p.type === 'supply').length,
      match: 0
    }
  } catch (error) {
  }
}

const fetchVerificationStatus = async () => {
  try {
    const res = await api.getMyVerificationStatus()
    if (res) {
      verificationStatus.value = res
    }
  } catch (error) {
  }
}

const fetchVerificationHistory = async () => {
  try {
    const res = await api.getVerificationHistory()
    verificationHistory.value = res || []
  } catch (error) {
    verificationHistory.value = []
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString()
}

const getHistoryStatusType = (status) => {
  const types = {
    approved: 'success',
    rejected: 'danger',
    pending: 'warning'
  }
  return types[status] || 'info'
}

const getHistoryStatusText = (status) => {
  const texts = {
    approved: '已通过',
    rejected: '已驳回',
    pending: '待审核'
  }
  return texts[status] || status
}

const initEditForm = () => {
  const user = userStore.user
  if (user) {
    editForm.avatar = user.avatar || ''
    editForm.nickname = user.nickname || ''
    editForm.email = user.email || ''
    editForm.phone = user.phone || ''
    editForm.graduationYear = user.graduationYear || ''
    editForm.college = user.college || ''
    editForm.major = user.major || ''
    editForm.company = user.company || ''
    editForm.position = user.position || ''
    editForm.bio = user.bio || ''
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const handleAvatarUpload = (response) => {
  if (response && response.code === 200 && response.data && response.data.url) {
    editForm.avatar = response.data.url
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('头像上传失败')
  }
}

const updateProfile = async () => {
  savingProfile.value = true
  try {
    await api.updateProfile(editForm)
    await userStore.fetchProfile()
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    savingProfile.value = false
  }
}

const handleVerificationClick = async () => {
  if (userStore.user?.isVerified || userStore.user?.status === 'verified') {
    await fetchVerificationHistory()
    showVerificationHistoryDialog.value = true
    return
  }
  showVerificationDialog.value = true
}

const handleVerificationUpload = (response, file) => {
  if (response && response.code === 200 && response.data && response.data.url) {
    verificationForm.proofImages.push(response.data.url)
  } else if (response && response.url) {
    verificationForm.proofImages.push(response.url)
  } else {
    ElMessage.error('图片上传失败')
  }
}

const handleVerificationRemove = (file) => {
  const url = file.response?.data?.url || file.response?.url
  const index = verificationForm.proofImages.findIndex(u => u === url)
  if (index > -1) {
    verificationForm.proofImages.splice(index, 1)
  }
}

const submitVerification = async () => {
  if (verificationForm.proofImages.length === 0) {
    ElMessage.warning('请上传证明材料')
    return
  }
  
  submittingVerification.value = true
  try {
    await api.applyForVerification({
      proofImages: verificationForm.proofImages,
      description: verificationForm.description
    })
    ElMessage.success('认证申请已提交，请等待审核')
    showVerificationDialog.value = false
    verificationStatus.value = { status: 'pending' }
    verificationForm.proofImages = []
    verificationForm.description = ''
    verificationFiles.value = []
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '提交失败')
  } finally {
    submittingVerification.value = false
  }
}

const showAbout = () => {
  ElMessageBox.alert(
    '版本：1.0.0\n\n连接校友资源，共创合作价值\n\n为校友提供供需匹配、资源共享、交流互动的平台',
    '关于校友智联',
    {
      confirmButtonText: '我知道了',
      type: 'info'
    }
  )
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  }).catch(() => {})
}

const goToMyPosts = () => {
  if (userStore.user?.id) {
    router.push(`/user/${userStore.user.id}/posts`)
  }
}

onMounted(async () => {
  await userStore.fetchProfile()
  fetchUnreadCount()
  fetchMyPosts()
  fetchVerificationStatus()
  initEditForm()
})
</script>

<style scoped>
.profile {
  padding-bottom: 60px;
}

.page-header {
  background-color: var(--bg-secondary);
  padding: 24px 0;
  margin: -80px -24px 24px;
  position: relative;
  border-bottom: 1px solid var(--border-color);
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  display: flex;
  justify-content: space-between;
  padding: 0 24px;
}

.deco-line-left,
.deco-line-right {
  width: 80px;
  height: 4px;
  background: var(--gradient-gold);
}

.header-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header-title {
  font-family: 'Noto Serif SC', serif;
  font-size: 28px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 2px;
  margin: 0;
}

.header-sub {
  font-size: 12px;
  color: var(--text-muted);
  letter-spacing: 1px;
  margin-top: 4px;
}

.user-card {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 28px;
  position: relative;
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
  margin-bottom: 24px;
}

.card-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.deco-corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border-color: var(--gold);
  border-style: solid;
}

.deco-corner.top-left {
  top: 0;
  left: 0;
  border-width: 2px 0 0 2px;
  border-top-left-radius: var(--radius-lg);
}

.deco-corner.top-right {
  top: 0;
  right: 0;
  border-width: 2px 2px 0 0;
  border-top-right-radius: var(--radius-lg);
}

.deco-corner.bottom-left {
  bottom: 0;
  left: 0;
  border-width: 0 0 2px 2px;
  border-bottom-left-radius: var(--radius-lg);
}

.deco-corner.bottom-right {
  bottom: 0;
  right: 0;
  border-width: 0 2px 2px 0;
  border-bottom-right-radius: var(--radius-lg);
}

.user-header {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}

.user-avatar-wrapper {
  position: relative;
}

.user-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: var(--gradient-hero);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.avatar-letter {
  font-family: 'Noto Serif SC', serif;
  font-size: 32px;
  color: #fff;
  font-weight: 600;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.avatar-ring {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 2px solid var(--gold);
  border-radius: 50%;
  opacity: 0.4;
}

.verified-badge-wrapper {
  position: absolute;
  bottom: -4px;
  right: -4px;
}

.user-info {
  flex: 1;
  margin-left: 20px;
  display: flex;
  flex-direction: column;
}

.user-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-name {
  font-family: 'Noto Serif SC', serif;
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
}

.verified-tag {
  font-size: 12px;
}

.user-meta {
  margin-top: 6px;
}

.meta-text {
  font-size: 14px;
  color: var(--text-tertiary);
}

.edit-btn {
  background: var(--bg-tertiary) !important;
  border: none !important;
  color: var(--text-secondary) !important;
  width: 44px;
  height: 44px;
}

.edit-btn:hover {
  background: var(--primary-surface) !important;
  color: var(--primary-color) !important;
}

.user-stats {
  display: flex;
  align-items: center;
  padding: 20px 0;
  border-top: 1px solid var(--border-light);
  border-bottom: 1px solid var(--border-light);
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.stat-item:hover {
  opacity: 0.8;
}

.stat-value {
  font-family: 'Noto Serif SC', serif;
  font-size: 28px;
  font-weight: 600;
  color: var(--primary-color);
}

.stat-label {
  font-size: 13px;
  color: var(--text-tertiary);
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: var(--border-light);
}

.user-bio {
  margin-top: 20px;
}

.bio-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.bio-line {
  width: 4px;
  height: 16px;
  background: var(--gold);
  border-radius: 2px;
  margin-right: 10px;
}

.bio-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
}

.bio-content {
  font-size: 14px;
  color: var(--text-tertiary);
  line-height: 1.6;
  margin: 0;
  padding-left: 14px;
}

.menu-section,
.settings-section {
  margin-bottom: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  padding-left: 4px;
}

.header-line {
  width: 4px;
  height: 18px;
  background: var(--gold);
  border-radius: 2px;
  margin-right: 10px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.menu-list {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 18px 20px;
  border-bottom: 1px solid var(--border-light);
  cursor: pointer;
  transition: all 0.2s ease;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item:hover {
  background: var(--bg-tertiary);
}

.menu-item.logout .menu-text {
  color: var(--danger-color);
}

.menu-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  color: #fff;
  font-size: 20px;
}

.menu-icon.message {
  background: linear-gradient(135deg, #1E3A5F 0%, #2D4A6F 100%);
}

.menu-icon.posts {
  background: linear-gradient(135deg, #6366F1 0%, #818CF8 100%);
}

.menu-icon.match {
  background: linear-gradient(135deg, #2D7D46 0%, #3D8D56 100%);
}

.menu-icon.automatch {
  background: linear-gradient(135deg, #3182CE 0%, #4192DE 100%);
}

.menu-icon.history {
  background: linear-gradient(135deg, #B7791F 0%, #C7892F 100%);
}

.menu-icon.friends {
  background: linear-gradient(135deg, #38A169 0%, #48BB78 100%);
}

.menu-icon.community {
  background: linear-gradient(135deg, #0284C7 0%, #1294D7 100%);
}

.menu-icon.verification {
  background: linear-gradient(135deg, #3182CE 0%, #4192DE 100%);
}

.menu-icon.pref {
  background: linear-gradient(135deg, #6B7280 0%, #7B8290 100%);
}

.menu-icon.edit {
  background: linear-gradient(135deg, #3182CE 0%, #4192DE 100%);
}

.menu-icon.about {
  background: linear-gradient(135deg, #6B7280 0%, #7B8290 100%);
}

.menu-icon.logout-icon {
  background: linear-gradient(135deg, #C53030 0%, #D54040 100%);
}

.menu-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.menu-text {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
}

.menu-desc {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.menu-badge {
  background: var(--danger-color);
  padding: 4px 12px;
  border-radius: var(--radius-full);
  margin-right: 12px;
}

.badge-text {
  font-size: 12px;
  color: #fff;
  font-weight: 500;
}

.menu-status {
  padding: 4px 12px;
  border-radius: var(--radius-full);
  margin-right: 12px;
}

.menu-status.verified {
  background: rgba(45, 125, 70, 0.1);
}

.menu-status.verified .status-text {
  color: #2D7D46;
}

.menu-status.pending {
  background: rgba(183, 121, 31, 0.1);
}

.menu-status.pending .status-text {
  color: #B7791F;
}

.menu-status.rejected {
  background: rgba(197, 48, 48, 0.1);
}

.menu-status.rejected .status-text {
  color: #C53030;
}

.status-text {
  font-size: 12px;
  font-weight: 500;
}

.menu-arrow {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
}

/* 驳回原因显示区域 */
.rejection-reason-box {
  margin: 0 20px 16px;
  padding: 16px;
  background: rgba(197, 48, 48, 0.05);
  border: 1px solid rgba(197, 48, 48, 0.2);
  border-radius: var(--radius-md);
}

.rejection-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.rejection-icon {
  color: #C53030;
  font-size: 16px;
}

.rejection-title {
  font-size: 14px;
  font-weight: 600;
  color: #C53030;
}

.rejection-text {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0 0 12px;
}

.reapply-btn {
  width: 100%;
}

.verification-dialog-content {
  padding: 10px 0;
}

.verify-tips {
  margin-bottom: 20px;
  border-radius: var(--radius-md);
}

.tips-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
}

.verify-tips p {
  margin: 8px 0 0;
  font-size: 13px;
  line-height: 1.6;
}

.verification-form {
  margin-top: 16px;
}

.upload-tip {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 8px;
}

.edit-form {
  max-width: 100%;
}

.avatar-upload-section {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px 0;
}

.avatar-preview {
  flex-shrink: 0;
}

.preview-avatar {
  background: var(--primary-color) !important;
  color: #fff !important;
  font-weight: 600;
  font-size: 28px;
}

.form-section {
  margin-bottom: 24px;
}

.form-section h3 {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-light);
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.edit-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--text-primary);
}

.edit-form :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
  box-shadow: none;
  border: 1px solid var(--border-color);
  transition: all var(--transition-fast);
}

.edit-form :deep(.el-input__wrapper:hover) {
  border-color: var(--primary-light);
}

.edit-form :deep(.el-input__wrapper.is-focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(30, 58, 95, 0.1);
}

.edit-form :deep(.el-textarea__inner) {
  border-radius: var(--radius-md);
  border-color: var(--border-color);
}

.edit-form :deep(.el-textarea__inner:focus) {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(30, 58, 95, 0.1);
}

.verification-history-content {
  max-height: 500px;
  overflow-y: auto;
}

.empty-history {
  padding: 40px 0;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.history-item {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  padding: 20px;
  border: 1px solid var(--border-color);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.history-id {
  font-weight: 600;
  color: var(--text-primary);
}

.history-body {
  display: flex;
  gap: 20px;
}

.history-image {
  flex-shrink: 0;
}

.proof-image {
  width: 120px;
  height: 80px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
}

.history-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-row {
  display: flex;
  align-items: flex-start;
}

.info-label {
  color: var(--text-muted);
  font-size: 13px;
  width: 80px;
  flex-shrink: 0;
}

.info-value {
  color: var(--text-primary);
  font-size: 13px;
}

@media (max-width: 768px) {
  .user-stats {
    flex-direction: column;
    gap: 16px;
  }
  
  .stat-divider {
    width: 60%;
    height: 1px;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
  }
  
  .history-body {
    flex-direction: column;
  }
  
  .proof-image {
    width: 100%;
    height: 150px;
  }
}
</style>
