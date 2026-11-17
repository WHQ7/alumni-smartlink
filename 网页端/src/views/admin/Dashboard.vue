<template>
  <div class="admin-dashboard">
    <AdminSidebar />
    <div class="admin-content">
      <div class="dashboard-header">
        <div class="header-content">
          <h1 class="dashboard-title">数据概览</h1>
          <p class="dashboard-subtitle">实时监控平台运营数据</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" @click="refreshData">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 4 23 10 17 10"/>
              <polyline points="1 20 1 14 7 14"/>
              <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
            </svg>
            <span>刷新数据</span>
          </button>
        </div>
      </div>

      <div class="stats-grid">
        <div class="stat-card" v-for="(stat, index) in statsCards" :key="index" :class="stat.class">
          <div class="stat-icon">
            <component :is="stat.icon" />
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
            <div class="stat-trend" :class="stat.trendClass">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline :points="stat.trendIcon"/>
              </svg>
              <span>{{ stat.trend }}</span>
            </div>
          </div>
          <div class="stat-glow"></div>
        </div>
      </div>

      <div class="charts-section" v-loading="chartsLoading">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                <circle cx="9" cy="7" r="4"/>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
              </svg>
              <h3>用户增长趋势</h3>
            </div>
            <span class="chart-period">近30天</span>
          </div>
          <div ref="userGrowthChart" class="chart-container"></div>
        </div>

        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21.21 15.89A10 10 0 1 1 8 2.83"/>
                <path d="M22 12A10 10 0 0 0 12 2v10z"/>
              </svg>
              <h3>帖子分类统计</h3>
            </div>
          </div>
          <div ref="postCategoryChart" class="chart-container"></div>
        </div>

        <div class="chart-card full-width">
          <div class="chart-header">
            <div class="chart-title">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/>
              </svg>
              <h3>匹配趋势分析</h3>
            </div>
            <span class="chart-period">近30天</span>
          </div>
          <div ref="matchTrendChart" class="chart-container"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed, h } from 'vue'
import api from '../../api'
import AdminSidebar from '../../components/AdminSidebar.vue'

const stats = ref({
  userCount: 0,
  postCount: 0,
  matchCount: 0,
  pendingCount: 0
})

const chartsLoading = ref(false)
const userGrowthChart = ref(null)
const postCategoryChart = ref(null)
const matchTrendChart = ref(null)

const statsCards = computed(() => [
  {
    label: '用户总数',
    value: stats.value.userCount,
    class: 'primary',
    trend: '+12%',
    trendClass: 'up',
    trendIcon: '18 15 12 9 6 15',
    icon: h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('path', { d: 'M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2' }),
      h('circle', { cx: 9, cy: 7, r: 4 }),
      h('path', { d: 'M23 21v-2a4 4 0 0 0-3-3.87' }),
      h('path', { d: 'M16 3.13a4 4 0 0 1 0 7.75' })
    ])
  },
  {
    label: '发布总数',
    value: stats.value.postCount,
    class: 'success',
    trend: '+8%',
    trendClass: 'up',
    trendIcon: '18 15 12 9 6 15',
    icon: h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('path', { d: 'M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z' }),
      h('polyline', { points: '14 2 14 8 20 8' }),
      h('line', { x1: 16, y1: 13, x2: 8, y2: 13 }),
      h('line', { x1: 16, y1: 17, x2: 8, y2: 17 })
    ])
  },
  {
    label: '匹配成功',
    value: stats.value.matchCount,
    class: 'accent',
    trend: '+15%',
    trendClass: 'up',
    trendIcon: '18 15 12 9 6 15',
    icon: h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('polyline', { points: '22 12 18 12 15 21 9 3 6 12 2 12' })
    ])
  },
  {
    label: '待审核',
    value: stats.value.pendingCount,
    class: 'warning',
    trend: '-5%',
    trendClass: 'down',
    trendIcon: '6 9 12 15 18 9',
    icon: h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('circle', { cx: 12, cy: 12, r: 10 }),
      h('polyline', { points: '12 6 12 12 16 14' })
    ])
  }
])

const mapStatsData = (data) => {
  return {
    userCount: data.totalUsers || 0,
    postCount: data.totalPosts || 0,
    matchCount: data.successfulMatches || data.totalMatches || 0,
    pendingCount: data.pendingPosts || 0
  }
}

const fetchStats = async () => {
  try {
    const data = await api.getAdminStats()
    if (!data) return
    const mappedStats = mapStatsData(data)
    stats.value = mappedStats
  } catch (error) {
  }
}

const getDateRange = () => {
  const end = new Date()
  const start = new Date()
  start.setDate(end.getDate() - 29)
  return {
    start: start.toISOString().split('T')[0],
    end: end.toISOString().split('T')[0]
  }
}

const refreshData = async () => {
  chartsLoading.value = true
  await Promise.all([fetchStats(), initCharts()])
  chartsLoading.value = false
}

const initCharts = async () => {
  chartsLoading.value = true
  try {
    const { start, end } = getDateRange()

    const userGrowthRes = await api.getUserGrowthStats(start, end)
    const postCategoryRes = await api.getPostCategoryStats()
    const matchTrendRes = await api.getMatchTrendStats(start, end)

    await nextTick()

    renderUserGrowthChart(userGrowthRes)
    renderPostCategoryChart(postCategoryRes)
    renderMatchTrendChart(matchTrendRes)
  } catch (error) {
  } finally {
    chartsLoading.value = false
  }
}

const renderUserGrowthChart = (data) => {
  const container = userGrowthChart.value
  if (!container || !data?.dates) return

  const canvas = document.createElement('canvas')
  canvas.width = container.clientWidth
  canvas.height = container.clientHeight
  container.innerHTML = ''
  container.appendChild(canvas)

  const ctx = canvas.getContext('2d')
  const dates = data.dates.slice(-7)
  const values = data.dailyNew.slice(-7)
  const max = Math.max(...values, 1)

  const barWidth = (canvas.width - 80) / dates.length
  const barGap = 15
  const chartHeight = canvas.height - 80

  ctx.clearRect(0, 0, canvas.width, canvas.height)

  values.forEach((value, i) => {
    const barHeight = (value / max) * chartHeight
    const x = 50 + i * (barWidth + barGap)
    const y = canvas.height - 40 - barHeight

    const gradient = ctx.createLinearGradient(0, y, 0, y + barHeight)
    gradient.addColorStop(0, '#2C4F7C')
    gradient.addColorStop(1, '#1E3A5F')

    ctx.fillStyle = gradient
    ctx.beginPath()
    ctx.roundRect(x, y, barWidth - barGap, barHeight, 6)
    ctx.fill()

    ctx.shadowColor = 'rgba(30, 58, 95, 0.15)'
    ctx.shadowBlur = 10
    ctx.shadowOffsetY = 4

    ctx.fillStyle = '#1A1F2C'
    ctx.font = '12px Inter, sans-serif'
    ctx.textAlign = 'center'
    ctx.fillText(value.toString(), x + (barWidth - barGap) / 2, y - 10)

    const dateLabel = dates[i].substring(5)
    ctx.fillStyle = '#6B7280'
    ctx.fillText(dateLabel, x + (barWidth - barGap) / 2, canvas.height - 15)
  })
}

const renderPostCategoryChart = (data) => {
  const container = postCategoryChart.value
  if (!container || !data?.typeStats) return

  const canvas = document.createElement('canvas')
  canvas.width = container.clientWidth
  canvas.height = container.clientHeight
  container.innerHTML = ''
  container.appendChild(canvas)

  const ctx = canvas.getContext('2d')
  const centerX = canvas.width / 2
  const centerY = canvas.height / 2 - 10
  const radius = Math.min(centerX, centerY) - 50

  const types = data.typeStats
  const total = Object.values(types).reduce((a, b) => a + b, 0)
  const colors = ['#1E3A5F', '#2D7D46', '#B7791F', '#C53030', '#3182CE']

  let currentAngle = -Math.PI / 2

  Object.entries(types).forEach(([type, count], i) => {
    const angle = (count / total) * 2 * Math.PI

    ctx.beginPath()
    ctx.moveTo(centerX, centerY)
    ctx.arc(centerX, centerY, radius, currentAngle, currentAngle + angle)
    ctx.closePath()

    const gradient = ctx.createRadialGradient(centerX, centerY, 0, centerX, centerY, radius)
    gradient.addColorStop(0, colors[i % colors.length])
    gradient.addColorStop(1, colors[i % colors.length] + '99')
    ctx.fillStyle = gradient
    ctx.fill()

    ctx.strokeStyle = 'rgba(30, 58, 95, 0.1)'
    ctx.lineWidth = 2
    ctx.stroke()

    const labelAngle = currentAngle + angle / 2
    const labelX = centerX + Math.cos(labelAngle) * (radius + 35)
    const labelY = centerY + Math.sin(labelAngle) * (radius + 35)

    ctx.fillStyle = '#1A1F2C'
    ctx.font = '13px Inter, sans-serif'
    ctx.textAlign = 'center'
    const label = type === 'demand' ? '需求' : type === 'supply' ? '供给' : type
    ctx.fillText(`${label}`, labelX, labelY - 8)
    ctx.fillStyle = '#6B7280'
    ctx.font = '11px Inter, sans-serif'
    ctx.fillText(`${count}`, labelX, labelY + 8)

    currentAngle += angle
  })
}

const renderMatchTrendChart = (data) => {
  const container = matchTrendChart.value
  if (!container || !data?.dates) return

  const canvas = document.createElement('canvas')
  canvas.width = container.clientWidth
  canvas.height = container.clientHeight
  container.innerHTML = ''
  container.appendChild(canvas)

  const ctx = canvas.getContext('2d')
  const dates = data.dates.slice(-7)
  const completed = data.completed.slice(-7)
  const pending = data.pending.slice(-7)

  const max = Math.max(...completed.map((v, i) => v + pending[i]), 1)
  const barWidth = (canvas.width - 80) / dates.length
  const barGap = 15
  const chartHeight = canvas.height - 80

  dates.forEach((date, i) => {
    const x = 50 + i * (barWidth + barGap)
    const completedHeight = (completed[i] / max) * chartHeight
    const pendingHeight = (pending[i] / max) * chartHeight
    const totalHeight = completedHeight + pendingHeight

    const yCompleted = canvas.height - 40 - totalHeight
    
    const gradientCompleted = ctx.createLinearGradient(0, yCompleted, 0, yCompleted + completedHeight)
    gradientCompleted.addColorStop(0, '#2D7D46')
    gradientCompleted.addColorStop(1, '#236B3A')
    ctx.fillStyle = gradientCompleted
    ctx.beginPath()
    ctx.roundRect(x, yCompleted, barWidth - barGap, completedHeight, [6, 6, 0, 0])
    ctx.fill()

    const yPending = yCompleted + completedHeight
    const gradientPending = ctx.createLinearGradient(0, yPending, 0, yPending + pendingHeight)
    gradientPending.addColorStop(0, '#B7791F')
    gradientPending.addColorStop(1, '#92610F')
    ctx.fillStyle = gradientPending
    ctx.beginPath()
    ctx.roundRect(x, yPending, barWidth - barGap, pendingHeight, [0, 0, 6, 6])
    ctx.fill()

    ctx.fillStyle = '#1A1F2C'
    ctx.font = '12px Inter, sans-serif'
    ctx.textAlign = 'center'
    ctx.fillText((completed[i] + pending[i]).toString(), x + (barWidth - barGap) / 2, yCompleted - 10)

    const dateLabel = date.substring(5)
    ctx.fillStyle = '#6B7280'
    ctx.fillText(dateLabel, x + (barWidth - barGap) / 2, canvas.height - 15)
  })

  ctx.fillStyle = '#2D7D46'
  ctx.fillRect(canvas.width - 160, 15, 12, 12)
  ctx.fillStyle = '#1A1F2C'
  ctx.font = '12px Inter, sans-serif'
  ctx.textAlign = 'left'
  ctx.fillText('已完成', canvas.width - 142, 25)

  ctx.fillStyle = '#B7791F'
  ctx.fillRect(canvas.width - 80, 15, 12, 12)
  ctx.fillStyle = '#1A1F2C'
  ctx.fillText('待处理', canvas.width - 62, 25)
}

onMounted(() => {
  fetchStats()
  initCharts()
})
</script>

<style scoped>
.admin-dashboard {
  display: flex;
  min-height: 100vh;
  padding-top: 60px;
  background: var(--admin-bg-primary);
}

.admin-content {
  flex: 1;
  padding: 32px;
  background: var(--admin-bg-primary);
  overflow-y: auto;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.header-content {
  flex: 1;
}

.dashboard-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--admin-text-primary);
  margin-bottom: 8px;
  background: var(--admin-gradient-primary);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.dashboard-subtitle {
  font-size: 14px;
  color: var(--admin-text-muted);
  font-weight: 400;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-md);
  color: var(--admin-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.refresh-btn:hover {
  background: var(--admin-gradient-primary);
  border-color: transparent;
  color: white;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.stat-card {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-xl);
  padding: 24px;
  position: relative;
  overflow: hidden;
  transition: border-color 0.2s ease;
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--admin-gradient-primary);
  opacity: 0;
  transition: opacity 0.2s ease;
}

.stat-card:hover::before {
  opacity: 1;
}

.stat-card:hover {
  border-color: var(--admin-border-accent);
}

.stat-card.primary::before {
  background: var(--admin-gradient-primary);
}

.stat-card.success::before {
  background: var(--admin-gradient-success);
}

.stat-card.accent::before {
  background: var(--admin-gradient-accent);
}

.stat-card.warning::before {
  background: var(--admin-gradient-warning);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--admin-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  color: var(--admin-text-primary);
  flex-shrink: 0;
}

.stat-card.primary .stat-icon {
  background: rgba(30, 58, 95, 0.1);
  border-color: rgba(30, 58, 95, 0.3);
  color: var(--admin-primary);
}

.stat-card.success .stat-icon {
  background: rgba(45, 125, 70, 0.1);
  border-color: rgba(45, 125, 70, 0.3);
  color: var(--admin-success);
}

.stat-card.accent .stat-icon {
  background: rgba(184, 134, 11, 0.1);
  border-color: rgba(184, 134, 11, 0.3);
  color: var(--admin-accent);
}

.stat-card.warning .stat-icon {
  background: rgba(183, 121, 31, 0.1);
  border-color: rgba(183, 121, 31, 0.3);
  color: var(--admin-warning);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--admin-text-primary);
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: var(--admin-text-muted);
  margin-bottom: 8px;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 500;
  padding: 4px 8px;
  border-radius: var(--admin-radius-sm);
}

.stat-trend.up {
  background: rgba(45, 125, 70, 0.1);
  color: var(--admin-success);
}

.stat-trend.down {
  background: rgba(197, 48, 48, 0.1);
  color: var(--admin-danger);
}

.charts-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.chart-card {
  background: var(--admin-bg-secondary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-xl);
  padding: 24px;
  transition: border-color 0.2s ease;
}

.chart-card:hover {
  border-color: var(--admin-border-accent);
}

.chart-card.full-width {
  grid-column: 1 / -1;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chart-title svg {
  color: var(--admin-primary);
}

.chart-title h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--admin-text-primary);
  margin: 0;
}

.chart-period {
  font-size: 12px;
  color: var(--admin-text-muted);
  padding: 4px 12px;
  background: var(--admin-bg-tertiary);
  border: 1px solid var(--admin-border);
  border-radius: var(--admin-radius-sm);
}

.chart-container {
  height: 280px;
  width: 100%;
}

.chart-card.full-width .chart-container {
  height: 320px;
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 992px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .charts-section {
    grid-template-columns: 1fr;
  }

  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
}
</style>
