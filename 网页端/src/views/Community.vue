<template>
  <div class="community page-container" ref="communityContainer" @scroll="handleScroll">
    <div class="community-wrapper">
      <!-- 下拉刷新提示 -->
      <div class="refresh-tip" :class="{ visible: isRefreshing }">
        <el-icon class="refresh-icon" :class="{ rotating: isRefreshing }"><Refresh /></el-icon>
        <span>{{ isRefreshing ? '刷新中...' : '下拉刷新' }}</span>
      </div>
      
      <div class="left-sidebar">
        <div class="profile-card">
          <div class="profile-avatar-container">
            <el-avatar :size="64" :src="getImageUrl(userStore.user?.avatar) || '/default-avatar.svg'" />
            <VerifiedBadge 
              v-if="userStore.user?.verified || userStore.user?.isVerified" 
              size="small"
              class="profile-verified"
            />
          </div>
          <h3>{{ userStore.user?.nickname || userStore.user?.username || '校友' }}</h3>
          <div class="stats">
            <div class="stat-item">
              <div class="stat-value">{{ myStats.friendCount }}</div>
              <div class="stat-label">好友</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ myStats.postCount }}</div>
              <div class="stat-label">动态</div>
            </div>
          </div>
        </div>
      </div>

      <div class="main-content">
        <div class="friends-bar">
          <div class="friends-header">
            <span class="title">校友动态</span>
            <el-button type="primary" size="small" round class="publish-btn" @click="showPublishDialog = true" v-if="userStore.isLoggedIn">
              + 发布
            </el-button>
          </div>
          <div class="friends-scroll">
            <button class="scroll-btn left" @click="scrollFriends('left')" v-if="canScrollLeft">
              ‹
            </button>
            <div class="friends-list" ref="friendsListRef">
              <div
                class="friend-item all-friends"
                :class="{ active: selectedFriendId === 'all' }"
                @click="selectFriend('all')"
              >
                <div class="friend-avatar all-avatar">全</div>
                <span class="friend-name">全部</span>
              </div>
              <div
                class="friend-item"
                v-for="friend in friendsList"
                :key="friend.id"
                :class="{ active: selectedFriendId === friend.id }"
                @click="selectFriend(friend.id)"
              >
                <div class="friend-avatar-container">
                  <el-avatar :size="40" :src="getImageUrl(friend.avatar)" />
                  <VerifiedBadge 
                    v-if="friend.verified" 
                    size="small"
                    class="friend-verified"
                  />
                </div>
                <span class="friend-name">{{ friend.nickname || friend.username | truncate(4) }}</span>
              </div>
            </div>
            <button class="scroll-btn right" @click="scrollFriends('right')" v-if="canScrollRight">
              ›
            </button>
          </div>
          <div class="current-view" v-if="selectedFriendId !== 'all'">
            当前查看: {{ getCurrentFriendName() }}
          </div>
        </div>

        <div class="post-list" v-loading="loading">
          <div class="post-item" v-for="post in filteredPosts" :key="post.id">
            <div class="post-header">
              <div class="post-avatar-container">
                <el-avatar :size="44" :src="getImageUrl(post.userAvatar) || '/default-avatar.svg'" />
                <VerifiedBadge 
                  v-if="post.userVerified || post.userIsVerified" 
                  size="small"
                  class="community-verified"
                />
              </div>
              <div class="post-info">
                <div class="username">
                  {{ post.username || '校友' }}
                  <el-tag 
                    v-if="post.userVerified || post.userIsVerified" 
                    type="success" 
                    size="small"
                    class="inline-verified-tag"
                  >
                    已认证
                  </el-tag>
                </div>
                <div class="post-time">{{ formatTime(post.createdAt) }}</div>
              </div>
              <el-dropdown v-if="userStore.isLoggedIn && post.userId && String(userStore.user?.id) === String(post.userId)">
                <el-icon class="more-icon"><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="editPost(post)">编辑</el-dropdown-item>
                    <el-dropdown-item @click="deletePost(post.id)" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>

            <div class="post-content">
              {{ post.content }}
            </div>

            <div class="post-images" v-if="post.images && post.images.length > 0">
              <div
                class="image-item"
                :class="{ 'single': post.images.length === 1, 'double': post.images.length === 2 }"
                v-for="(img, index) in post.images.slice(0, 9)"
                :key="index"
              >
                <el-image
                  :src="getImageUrl(img.imageUrl)"
                  :preview-src-list="post.images.map(i => getImageUrl(i.imageUrl))"
                  :initial-index="index"
                  fit="cover"
                />
              </div>
            </div>

            <div class="post-actions">
              <div
                class="action-item"
                :class="{ active: post.isLiked }"
                @click="toggleLike(post)"
              >
                <el-icon><Star /></el-icon>
                <span>{{ post.likeCount || 0 }}</span>
              </div>
              <div class="action-item" @click="showComments(post)">
                <el-icon><ChatDotRound /></el-icon>
                <span>{{ post.commentCount || 0 }}</span>
              </div>
            </div>

            <div class="comments-section" v-if="post.showComments">
              <div class="comments-list">
                <div class="comment-item" v-for="comment in post.comments" :key="comment.id">
                  <div class="comment-avatar-container">
                    <el-avatar :size="32" :src="getImageUrl(comment.userAvatar) || '/default-avatar.svg'" />
                    <VerifiedBadge 
                      v-if="comment.userVerified || comment.userIsVerified" 
                      size="small"
                      class="comment-verified"
                    />
                  </div>
                  <div class="comment-content">
                    <div class="comment-header-row">
                      <span class="comment-username">
                        {{ comment.username }}
                        <el-tag 
                          v-if="comment.userVerified || comment.userIsVerified" 
                          type="success" 
                          size="small"
                          class="inline-verified-tag-small"
                        >
                          已认证
                        </el-tag>
                      </span>
                      <span class="comment-time">{{ formatTime(comment.createdAt) }}</span>
                    </div>
                    <span class="comment-text">{{ comment.content }}</span>
                  </div>
                  <el-icon
                    class="delete-comment"
                    v-if="userStore.isLoggedIn && comment.userId === userStore.user?.id"
                    @click="deleteComment(post.id, comment.id)"
                  >
                    <Delete />
                  </el-icon>
                </div>
                <el-empty v-if="!post.comments || post.comments.length === 0" description="暂无评论" :image-size="60" />
              </div>
              <div class="comment-input" v-if="userStore.isLoggedIn">
                <el-input
                  v-model="post.newComment"
                  placeholder="写下你的评论..."
                  @keyup.enter="addComment(post)"
                >
                  <template #append>
                    <el-button @click="addComment(post)" :loading="post.commenting">发送</el-button>
                  </template>
                </el-input>
              </div>
            </div>
          </div>

          <el-empty v-if="!loading && filteredPosts.length === 0" description="暂无动态" />
        </div>

        <div class="load-more" v-if="hasMore && selectedFriendId === 'all'">
          <el-button @click="loadMore" :loading="loadingMore">加载更多</el-button>
        </div>
      </div>

      <div class="right-sidebar">
        <div class="sidebar-card community-center-card">
          <el-icon :size="32"><Connection /></el-icon>
          <h3>社区中心</h3>
          <p>校友智联</p>
        </div>

        <div class="sidebar-card">
          <h3>热门话题</h3>
          <div class="hot-topics">
            <div class="topic-item" v-for="(topic, index) in hotTopics" :key="index">
              <span class="topic-rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <span class="topic-name">{{ topic }}</span>
            </div>
          </div>
        </div>

        <button class="back-to-top" @click="scrollToTop">
          回到顶部 ↑
        </button>
      </div>
    </div>

    <el-dialog v-model="editDialogVisible" title="编辑动态" width="500px">
      <el-input
        v-model="editPostData.content"
        type="textarea"
        :rows="4"
        placeholder="分享你的想法..."
      />
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="updatePost" :loading="updating">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPublishDialog" title="发布动态" width="560px">
      <div class="publish-form">
        <el-input
          v-model="newPost.content"
          type="textarea"
          :rows="4"
          placeholder="分享你的想法、动态或生活..."
          maxlength="500"
          show-word-limit
        />
        <div class="publish-image-upload">
          <el-upload
            v-model:file-list="imageList"
            :action="uploadAction"
            list-type="picture-card"
            :auto-upload="true"
            :headers="uploadHeaders"
            :on-success="handleImageSuccess"
            :on-remove="handleImageRemove"
            :limit="9"
          >
            <el-icon><Picture /></el-icon>
          </el-upload>
        </div>
      </div>
      <template #footer>
        <el-button @click="showPublishDialog = false">取消</el-button>
        <el-button type="primary" @click="publishPost" :loading="publishing">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture, Star, ChatDotRound, Delete, MoreFilled, Connection, Refresh } from '@element-plus/icons-vue'
import api from '../api'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
import VerifiedBadge from '../components/VerifiedBadge.vue'
import { getImageUrl } from '../utils/image'
import { getUploadUrl } from '../config'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

// 动态上传地址
const uploadAction = getUploadUrl()

const userStore = useUserStore()
const communityContainer = ref(null)
const loading = ref(false)
const loadingMore = ref(false)
const isRefreshing = ref(false)
const publishing = ref(false)
const updating = ref(false)
const posts = ref([])
const currentPage = ref(0)
const hasMore = ref(true)
const imageList = ref([])
const imageUrls = ref([])
const showPublishDialog = ref(false)
const selectedFriendId = ref('all')
const friendsListRef = ref(null)
const canScrollLeft = ref(false)
const canScrollRight = ref(true)
const scrollTop = ref(0)

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const newPost = reactive({
  content: ''
})

const myStats = reactive({
  friendCount: 0,
  postCount: 0,
  likeCount: 0
})

const friendsList = ref([])

const hotTopics = ref([
  '2025校友创业大赛报名中',
  '校园回忆征集活动',
  '职场经验分享交流会',
  '校友企业招聘专场',
  '周末校友篮球赛'
])

const editDialogVisible = ref(false)
const editPostData = reactive({
  id: null,
  content: ''
})

const filteredPosts = computed(() => {
  if (selectedFriendId.value === 'all') {
    return posts.value
  }
  return posts.value.filter(post => String(post.userId) === String(selectedFriendId.value))
})

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).fromNow()
}

const fetchPosts = async (page = 0) => {
  loading.value = true
  try {
    const res = await api.getCommunityPosts({ page, size: 10 })
    const content = res.list || res.content || []
    
    for (const post of content) {
      post.showComments = false
      post.comments = []
      post.newComment = ''
      post.commenting = false
      if (post.commentCount === undefined) {
        post.commentCount = 0
      }
      post.isLiked = post.liked || false
      post.username = post.userNickname || post.username || '校友'
      if (post.images && Array.isArray(post.images) && post.images.length > 0) {
        post.images = post.images.map(img => {
          if (typeof img === 'string') {
            return { imageUrl: img }
          }
          return img
        })
      }
      
      if (userStore.isLoggedIn) {
        try {
          const likeRes = await api.checkCommunityLike(post.id)
          post.isLiked = likeRes.liked || likeRes.isLiked || false
        } catch (e) {
        }
      }
    }
    
    if (page === 0) {
      posts.value = content
    } else {
      posts.value.push(...content)
    }
    
    hasMore.value = content.length === 10
    currentPage.value = page
    
    extractFriendsFromPosts()
  } catch (error) {
    ElMessage.error('获取动态失败')
  } finally {
    loading.value = false
  }
}

const extractFriendsFromPosts = () => {
  const friendMap = new Map()
  
  for (const post of posts.value) {
    if (post.userId && !friendMap.has(String(post.userId))) {
      friendMap.set(String(post.userId), {
        id: post.userId,
        username: post.username || '校友',
        nickname: post.userNickname || post.username || '校友',
        avatar: post.userAvatar || '/default-avatar.svg',
        verified: post.userVerified || post.userIsVerified || false
      })
    }
  }
  
  friendsList.value = Array.from(friendMap.values()).slice(0, 20)
}

const selectFriend = (friendId) => {
  selectedFriendId.value = friendId
}

const getCurrentFriendName = () => {
  if (selectedFriendId.value === 'all') return '全部动态'
  const friend = friendsList.value.find(f => f.id === selectedFriendId.value)
  return friend ? (friend.nickname || friend.username) : '未知用户'
}

const scrollFriends = (direction) => {
  if (!friendsListRef.value) return
  
  const scrollAmount = 200
  const newScrollLeft = direction === 'left' 
    ? friendsListRef.value.scrollLeft - scrollAmount
    : friendsListRef.value.scrollLeft + scrollAmount
  
  friendsListRef.value.scrollTo({
    left: newScrollLeft,
    behavior: 'smooth'
  })
}

const updateScrollButtons = () => {
  if (!friendsListRef.value) return
  
  const el = friendsListRef.value
  canScrollLeft.value = el.scrollLeft > 10
  canScrollRight.value = el.scrollLeft < (el.scrollWidth - el.clientWidth - 10)
}

const loadMore = async () => {
  loadingMore.value = true
  try {
    await fetchPosts(currentPage.value + 1)
  } finally {
    loadingMore.value = false
  }
}

const handleRefresh = async () => {
  isRefreshing.value = true
  currentPage.value = 0
  await fetchPosts(0)
  isRefreshing.value = false
}

const handleScroll = (e) => {
  const target = e.target
  scrollTop.value = target.scrollTop
  
  if (target.scrollTop === 0 && !isRefreshing.value && !loading.value) {
    isRefreshing.value = true
    setTimeout(() => {
      handleRefresh()
    }, 300)
  }
}

const handleImageSuccess = (response, file) => {
  if (response && response.code === 200 && response.data && response.data.url) {
    imageUrls.value.push(response.data.url)
  } else if (response && response.url) {
    imageUrls.value.push(response.url)
  } else {
    ElMessage.error('图片上传失败')
  }
}

const handleImageRemove = (file) => {
  const url = file.response?.data?.url || file.response?.url
  const index = imageUrls.value.findIndex(u => u === url)
  if (index > -1) {
    imageUrls.value.splice(index, 1)
  }
}

const publishPost = async () => {
  if (!newPost.content.trim() && imageUrls.value.length === 0) {
    ElMessage.warning('请输入内容或上传图片')
    return
  }

  publishing.value = true
  try {
    await api.createCommunityPost({
      content: newPost.content,
      images: imageUrls.value
    })
    ElMessage.success('发布成功')
    newPost.content = ''
    imageList.value = []
    imageUrls.value = []
    showPublishDialog.value = false
    await fetchPosts(0)
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    publishing.value = false
  }
}

const toggleLike = async (post) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    const res = await api.toggleCommunityLike(post.id)
    const isLiked = res.liked !== undefined ? res.liked : res.isLiked
    post.isLiked = isLiked
    post.likeCount = isLiked ? post.likeCount + 1 : post.likeCount - 1
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const showComments = async (post) => {
  post.showComments = !post.showComments
  if (post.showComments && post.comments.length === 0) {
    try {
      const res = await api.getCommunityComments(post.id)
      const comments = res.list || res || []
      post.comments = comments.map(c => ({
        ...c,
        username: c.userNickname || c.username || '校友'
      }))
      post.commentCount = post.comments.length
    } catch (error) {
    }
  }
}

const addComment = async (post) => {
  if (!post.newComment.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  post.commenting = true
  try {
    const res = await api.addCommunityComment(post.id, post.newComment)
    const comment = {
      ...res,
      username: res.userNickname || res.username || '校友'
    }
    post.comments.unshift(comment)
    post.commentCount++
    post.newComment = ''
    ElMessage.success('评论成功')
  } catch (error) {
    ElMessage.error('评论失败')
  } finally {
    post.commenting = false
  }
}

const deleteComment = async (postId, commentId) => {
  try {
    await ElMessageBox.confirm('确定删除这条评论吗？', '提示', {
      type: 'warning'
    })
    await api.deleteCommunityComment(commentId)
    const post = posts.value.find(p => p.id === postId)
    if (post) {
      post.comments = post.comments.filter(c => c.id !== commentId)
      post.commentCount--
    }
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const editPost = (post) => {
  editPostData.id = post.id
  editPostData.content = post.content
  editDialogVisible.value = true
}

const updatePost = async () => {
  if (!editPostData.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  updating.value = true
  try {
    await api.updateCommunityPost(editPostData.id, { content: editPostData.content })
    const post = posts.value.find(p => p.id === editPostData.id)
    if (post) {
      post.content = editPostData.content
    }
    editDialogVisible.value = false
    ElMessage.success('更新成功')
  } catch (error) {
    ElMessage.error('更新失败')
  } finally {
    updating.value = false
  }
}

const deletePost = async (postId) => {
  try {
    await ElMessageBox.confirm('确定删除这条动态吗？', '提示', {
      type: 'warning'
    })
    await api.deleteCommunityPost(postId)
    posts.value = posts.value.filter(p => p.id !== postId)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const fetchMyStats = async () => {
  if (!userStore.isLoggedIn) return
  
  try {
    const res = await api.getMyCommunityPosts()
    const myPosts = Array.isArray(res) ? res : (res.content || res.list || [])
    myStats.postCount = myPosts.length || 0
    myStats.likeCount = myPosts.reduce((sum, post) => sum + (post.likeCount || 0), 0)
    
    const contactsRes = await api.getContacts()
    myStats.friendCount = Array.isArray(contactsRes) ? contactsRes.length : 0
  } catch (error) {
  }
}

onMounted(() => {
  fetchPosts(0)
  fetchMyStats()
  
  if (friendsListRef.value) {
    friendsListRef.value.addEventListener('scroll', updateScrollButtons)
  }
})
</script>

<style scoped>
.community {
  padding-bottom: 60px;
  min-height: 100vh;
  background: #FAFBFF;
  overflow-y: auto;
  height: calc(100vh - 60px);
}

.refresh-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 0;
  color: var(--text-secondary);
  font-size: 14px;
  opacity: 0;
  transform: translateY(-20px);
  transition: all 0.3s ease;
  position: absolute;
  top: 0;
  left: 50%;
  transform: translateX(-50%) translateY(-20px);
  z-index: 100;
}

.refresh-tip.visible {
  opacity: 1;
  transform: translateX(-50%) translateY(0);
}

.refresh-icon {
  font-size: 16px;
}

.refresh-icon.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.community-wrapper {
  display: grid;
  grid-template-columns: 220px 1fr 240px;
  gap: 16px;
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.left-sidebar {
  position: sticky;
  top: 80px;
  height: fit-content;
}

.profile-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: 24px 16px;
  text-align: center;
  box-shadow: var(--shadow-sm);
  border: 2px solid transparent;
  background-image: linear-gradient(white, white), var(--gradient-gold);
  background-origin: border-box;
  background-clip: padding-box, border-box;
}

.profile-avatar-container {
  position: relative;
  display: inline-block;
  margin-bottom: 12px;
}

.profile-card .el-avatar {
  border: 3px solid var(--gold);
}

.profile-verified {
  position: absolute !important;
  bottom: -2px !important;
  right: -2px !important;
  z-index: 10;
}

.profile-card h3 {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 6px 0;
}

.stats {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 2px solid var(--gold-surface);
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-color);
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.main-content {
  min-width: 0;
}

.friends-bar {
  background: white;
  border-radius: var(--radius-lg);
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: var(--shadow-sm);
  border: 2px solid transparent;
  background-image: linear-gradient(white, white), var(--gradient-gold);
  background-origin: border-box;
  background-clip: padding-box, border-box;
}

.friends-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.friends-header .title {
  font-size: 15px;
  font-weight: 600;
  color: var(--primary-color);
}

.friends-header .publish-btn {
  background: var(--gold);
  border-color: var(--gold);
  color: white;
  font-weight: 500;
}

.friends-header .publish-btn:hover {
  background: var(--gold-dark);
  border-color: var(--gold-dark);
}

.friends-header .publish-btn:active {
  background: #8B6914;
  border-color: #8B6914;
}

.friends-scroll {
  position: relative;
}

.scroll-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: white;
  border: 2px solid var(--gold);
  color: var(--gold);
  font-size: 18px;
  cursor: pointer;
  z-index: 10;
  transition: all 0.3s;
  line-height: 24px;
  text-align: center;
  padding: 0;
}

.scroll-btn:hover {
  background: var(--gold);
  color: white;
  border-color: var(--gold);
}

.scroll-btn.left {
  left: 4px;
}

.scroll-btn.right {
  right: 4px;
}

.friends-list {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  scroll-behavior: smooth;
  padding: 8px 36px;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.friends-list::-webkit-scrollbar {
  display: none;
}

.friend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 8px 6px;
  border-radius: var(--radius-md);
  transition: all 0.3s;
  flex-shrink: 0;
  min-width: 56px;
}

.friend-item:hover {
  background: var(--primary-surface);
}

.friend-item.active {
  background: var(--gold-surface);
}

.friend-item.active .friend-avatar,
.friend-item.active .all-avatar {
  box-shadow: 0 0 0 3px var(--gold);
}

.friend-avatar {
  width: 40px !important;
  height: 40px !important;
  border-radius: 50% !important;
}

.friend-avatar-container {
  position: relative;
  display: inline-block;
}

.friend-avatar-container :deep(.el-avatar) {
  border: 2px solid var(--gold);
}

.friend-verified {
  position: absolute !important;
  bottom: -2px !important;
  right: -2px !important;
  z-index: 10;
}

.all-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--gradient-primary);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
}

.friend-name {
  font-size: 11px;
  color: var(--text-secondary);
  text-align: center;
  max-width: 48px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.friend-item.active .friend-name {
  color: var(--gold-dark);
  font-weight: 500;
}

.current-view {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid var(--gold-surface);
  font-size: 13px;
  color: var(--text-secondary);
}

.current-view::before {
  content: '当前查看: ';
  color: var(--text-hint);
}

.post-list {
  min-height: 400px;
}

.post-item {
  position: relative;
  background: white;
  border-radius: var(--radius-lg);
  padding: 20px;
  margin-bottom: 12px;
  box-shadow: var(--shadow-sm);
  border: 2px solid transparent;
  background-image: linear-gradient(white, white), var(--gradient-gold);
  background-origin: border-box;
  background-clip: padding-box, border-box;
  transition: all 0.3s ease;
}

.post-item:hover {
  box-shadow: var(--shadow-md);
  border-color: var(--gold-light);
}

.post-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.post-header :deep(.el-avatar) {
  border: 2px solid var(--gold);
}

.post-avatar-container {
  position: relative;
  display: inline-block;
}

.community-verified {
  position: absolute !important;
  bottom: -2px !important;
  right: -2px !important;
  z-index: 10;
}

.post-info {
  flex: 1;
}

.username {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 14px;
}

.inline-verified-tag {
  margin-left: 6px;
}

.post-time {
  color: var(--text-hint);
  font-size: 12px;
  margin-top: 2px;
}

.more-icon {
  color: var(--text-hint);
  cursor: pointer;
  font-size: 18px;
}

.more-icon:hover {
  color: var(--gold);
}

.post-content {
  color: var(--text-primary);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 14px;
  word-break: break-all;
}

.post-images {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin-bottom: 14px;
}

.image-item {
  aspect-ratio: 1;
  overflow: hidden;
  border-radius: var(--radius-md);
  background: var(--bg-tertiary);
}

.image-item.single {
  grid-column: span 2;
  grid-row: span 2;
  max-width: 400px;
}

.image-item.double {
  grid-column: span 1;
}

.image-item :deep(.el-image) {
  width: 100%;
  height: 100%;
}

.post-actions {
  display: flex;
  gap: 24px;
  padding-top: 12px;
  border-top: 1px solid var(--gold-surface);
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: var(--text-secondary);
  font-size: 13px;
  transition: color 0.3s;
}

.action-item:hover {
  color: var(--primary-color);
}

.action-item.active {
  color: var(--gold);
}

.comments-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--gold-surface);
}

.comments-list {
  max-height: 300px;
  overflow-y: auto;
  margin-bottom: 12px;
}

.comment-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid var(--bg-tertiary);
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar-container {
  position: relative;
  flex-shrink: 0;
}

.comment-avatar-container :deep(.el-avatar) {
  border: 2px solid var(--gold);
}

.comment-verified {
  position: absolute !important;
  bottom: -2px !important;
  right: -2px !important;
  z-index: 10;
}

.comment-content {
  flex: 1;
  min-width: 0;
}

.comment-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.comment-username {
  font-weight: 600;
  color: var(--text-primary);
  font-size: 13px;
}

.inline-verified-tag-small {
  margin-left: 4px;
  transform: scale(0.85);
  display: inline-block;
}

.comment-text {
  color: var(--text-secondary);
  font-size: 13px;
  margin-top: 4px;
  word-break: break-all;
}

.comment-time {
  color: var(--text-hint);
  font-size: 11px;
  flex-shrink: 0;
}

.delete-comment {
  color: var(--border-color);
  cursor: pointer;
  font-size: 16px;
  flex-shrink: 0;
}

.delete-comment:hover {
  color: var(--danger-color);
}

.load-more {
  text-align: center;
  padding: 20px 0;
}

.right-sidebar {
  position: sticky;
  top: 80px;
  height: fit-content;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.sidebar-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-sm);
  border: 2px solid transparent;
  background-image: linear-gradient(white, white), var(--gradient-gold);
  background-origin: border-box;
  background-clip: padding-box, border-box;
}

.sidebar-card h3 {
  font-size: 15px;
  font-weight: 600;
  color: var(--primary-color);
  margin: 0 0 16px 0;
}

.community-center-card {
  background: var(--gradient-hero);
  color: white;
  text-align: center;
  padding: 30px 20px;
  border: none;
}

.community-center-card :deep(.el-icon) {
  color: var(--gold);
  margin-bottom: 8px;
}

.community-center-card h3 {
  color: white;
  font-size: 18px;
  margin: 12px 0 6px 0;
}

.community-center-card p {
  color: rgba(255, 255, 255, 0.85);
  font-size: 13px;
  margin: 0;
}

.card-icon {
  font-size: 32px;
}

.hot-topics {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.topic-item {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.3s;
  padding: 4px;
  border-radius: var(--radius-sm);
}

.topic-item:hover {
  background: var(--gold-surface);
}

.topic-rank {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-hint);
  min-width: 20px;
}

.topic-rank.top {
  color: var(--gold);
}

.topic-name {
  font-size: 13px;
  color: var(--text-primary);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.back-to-top {
  background: white;
  border: 2px solid var(--gold);
  border-radius: var(--radius-md);
  padding: 12px;
  color: var(--gold);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: var(--shadow-sm);
  font-weight: 500;
}

.back-to-top:hover {
  background: var(--gold);
  color: white;
  border-color: var(--gold);
}

.publish-form {
  padding: 10px 0;
}

.publish-image-upload {
  margin-top: 16px;
}

.publish-image-upload :deep(.el-upload--picture-card) {
  width: 72px;
  height: 72px;
  border-radius: var(--radius-md);
  border: 2px dashed var(--border-color);
}

.publish-image-upload :deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 72px;
  height: 72px;
  border-radius: var(--radius-md);
}

@media (max-width: 1200px) {
  .community-wrapper {
    grid-template-columns: 200px 1fr 200px;
    gap: 12px;
  }
}

@media (max-width: 992px) {
  .community-wrapper {
    grid-template-columns: 1fr;
  }
  
  .left-sidebar,
  .right-sidebar {
    display: none;
  }
}
</style>
