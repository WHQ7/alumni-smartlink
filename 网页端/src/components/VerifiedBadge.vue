<template>
  <el-tooltip 
    :content="tooltipText" 
    placement="top" 
    :disabled="!showTooltip"
  >
    <span class="verified-badge" :class="[size, { 'badge-corner': corner }]" :style="badgeStyle">
      <span class="badge-inner">
        <span class="badge-v">V</span>
        <span class="badge-shine"></span>
      </span>
    </span>
  </el-tooltip>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  size: {
    type: String,
    default: 'default',
    validator: (value) => ['small', 'default', 'large'].includes(value)
  },
  showTooltip: {
    type: Boolean,
    default: true
  },
  tooltipText: {
    type: String,
    default: '已认证校友'
  },
  customStyle: {
    type: Object,
    default: () => ({})
  },
  corner: {
    type: Boolean,
    default: true
  }
})

const badgeStyle = computed(() => props.customStyle)
</script>

<style scoped>
.verified-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.badge-inner {
  background: var(--gradient-gold);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 
    0 2px 6px rgba(184, 134, 11, 0.4),
    inset 0 1px 2px rgba(255, 255, 255, 0.3);
  border: 1.5px solid #FFFFFF;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.badge-inner:hover {
  transform: scale(1.1);
  box-shadow: 
    0 3px 10px rgba(184, 134, 11, 0.5),
    inset 0 1px 2px rgba(255, 255, 255, 0.4);
}

.badge-v {
  color: #FFFFFF;
  font-weight: 800;
  font-style: italic;
  line-height: 1;
  text-shadow: 0 1px 1px rgba(0, 0, 0, 0.2);
  position: relative;
  z-index: 2;
}

/* 光泽动画 */
.badge-shine {
  position: absolute;
  top: 0;
  left: -100%;
  width: 50%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(255, 255, 255, 0.4),
    transparent
  );
  animation: shine 3s ease-in-out infinite;
}

@keyframes shine {
  0%, 100% {
    left: -100%;
  }
  50% {
    left: 150%;
  }
}

/* 尺寸变体 */
.verified-badge.small .badge-inner {
  width: 14px;
  height: 14px;
}

.verified-badge.small .badge-v {
  font-size: 9px;
}

.verified-badge.default .badge-inner {
  width: 18px;
  height: 18px;
}

.verified-badge.default .badge-v {
  font-size: 11px;
}

.verified-badge.large .badge-inner {
  width: 24px;
  height: 24px;
}

.verified-badge.large .badge-v {
  font-size: 14px;
}

/* 角落定位 */
.badge-corner {
  position: absolute !important;
  bottom: -2px !important;
  right: -2px !important;
  z-index: 10;
}
</style>
