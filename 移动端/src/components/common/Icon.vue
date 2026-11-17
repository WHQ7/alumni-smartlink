<template>
  <image 
    class="icon-image" 
    :src="svgDataUri" 
    :style="{ width: sizePx, height: sizePx }"
    mode="aspectFit"
  />
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  name: {
    type: String,
    required: true
  },
  size: {
    type: [Number, String],
    default: 24
  },
  color: {
    type: String,
    default: 'currentColor'
  }
})

const sizePx = computed(() => {
  const s = typeof props.size === 'number' ? props.size : parseInt(props.size)
  return s + 'rpx'
})

const icons = {
  home: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M3 12L5 10M5 10L12 3L19 10M5 10V20C5 20.5523 5.44772 21 6 21H9M19 10L21 12M19 10V20C19 20.5523 18.5523 21 18 21H15M9 21C9.55228 21 10 20.5523 10 20V16C10 15.4477 10.4477 15 11 15H13C13.5523 15 14 15.4477 14 16V20C14 20.5523 14.4477 21 15 21M9 21H15" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  'home-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12.9873 2.30928C12.4086 1.89024 11.5914 1.89024 11.0127 2.30928L3.01273 8.10928C2.52415 8.46453 2.25 9.03468 2.25 9.62894V19.5C2.25 20.7426 3.25736 21.75 4.5 21.75H8.5C9.4665 21.75 10.25 20.9665 10.25 20V16C10.25 15.3096 10.8096 14.75 11.5 14.75H12.5C13.1904 14.75 13.75 15.3096 13.75 16V20C13.75 20.9665 14.5335 21.75 15.5 21.75H19.5C20.7426 21.75 21.75 20.7426 21.75 19.5V9.62894C21.75 9.03468 21.4759 8.46453 20.9873 8.10928L12.9873 2.30928Z" fill="${props.color}"/></svg>`,
  
  match: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M4 6C4 4.89543 4.89543 4 6 4H8C9.10457 4 10 4.89543 10 6V8C10 9.10457 9.10457 10 8 10H6C4.89543 10 4 9.10457 4 8V6Z" stroke="${props.color}" stroke-width="1.5"/><path d="M14 6C14 4.89543 14.8954 4 16 4H18C19.1046 4 20 4.89543 20 6V8C20 9.10457 19.1046 10 18 10H16C14.8954 10 14 9.10457 14 8V6Z" stroke="${props.color}" stroke-width="1.5"/><path d="M4 16C4 14.8954 4.89543 14 6 14H8C9.10457 14 10 14.8954 10 16V18C10 19.1046 9.10457 20 8 20H6C4.89543 20 4 19.1046 4 18V16Z" stroke="${props.color}" stroke-width="1.5"/><path d="M14 16C14 14.8954 14.8954 14 16 14H18C19.1046 14 20 14.8954 20 16V18C20 19.1046 19.1046 20 18 20H16C14.8954 20 14 19.1046 14 18V16Z" stroke="${props.color}" stroke-width="1.5"/><path d="M10 7H14M7 10V14M17 10V14M10 17H14" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
  
  circle: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M17 20C17 18.3431 14.7614 17 12 17C9.23858 17 7 18.3431 7 20M21 17.0004C21 15.1362 19.7252 13.5319 18 13M3 17.0004C3 15.1362 4.27477 13.5319 6 13M18 10.2361C18.6137 9.68679 19 8.8885 19 8C19 6.34315 17.6569 5 16 5C15.2316 5 14.5308 5.28885 14 5.76389M6 10.2361C5.38625 9.68679 5 8.8885 5 8C5 6.34315 6.34315 5 8 5C8.76835 5 9.46924 5.28885 10 5.76389M15 8C15 9.65685 13.6569 11 12 11C10.3431 11 9 9.65685 9 8C9 6.34315 10.3431 5 12 5C13.6569 5 15 6.34315 15 8Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  profile: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M16 7C16 9.20914 14.2091 11 12 11C9.79086 11 8 9.20914 8 7C8 4.79086 9.79086 3 12 3C14.2091 3 16 4.79086 16 7Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M12 14C8.13401 14 5 17.134 5 21H19C19 17.134 15.866 14 12 14Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  'profile-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 11C14.2091 11 16 9.20914 16 7C16 4.79086 14.2091 3 12 3C9.79086 3 8 4.79086 8 7C8 9.20914 9.79086 11 12 11Z" fill="${props.color}"/><path d="M12 14C8.13401 14 5 17.134 5 21H19C19 17.134 15.866 14 12 14Z" fill="${props.color}"/></svg>`,
  
  search: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><circle cx="11" cy="11" r="6" stroke="${props.color}" stroke-width="1.5"/><path d="M20 20L15.5 15.5" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
  
  back: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M19 12H5M5 12L12 19M5 12L12 5" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  'chevron-right': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M9 18L15 12L9 6" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  close: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M18 6L6 18M6 6L18 18" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
  
  check: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M5 13L9 17L19 7" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  edit: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M4 20H20M4 20V16L13.5 6.5M4 20L13.5 10.5M13.5 6.5L16 4L20 8L17.5 10.5M13.5 6.5L17.5 10.5M13.5 10.5L17.5 10.5" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  share: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M18 8C19.6569 8 21 6.65685 21 5C21 3.34315 19.6569 2 18 2C16.3431 2 15 3.34315 15 5C15 6.65685 16.3431 8 18 8Z" stroke="${props.color}" stroke-width="1.5"/><path d="M6 15C7.65685 15 9 13.6569 9 12C9 10.3431 7.65685 9 6 9C4.34315 9 3 10.3431 3 12C3 13.6569 4.34315 15 6 15Z" stroke="${props.color}" stroke-width="1.5"/><path d="M18 22C19.6569 22 21 20.6569 21 19C21 17.3431 19.6569 16 18 16C16.3431 16 15 17.3431 15 19C15 20.6569 16.3431 22 18 22Z" stroke="${props.color}" stroke-width="1.5"/><path d="M8.59 13.51L15.42 17.49M15.41 6.51L8.59 10.49" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
  
  like: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 21C12 21 4 14.5 4 9C4 5.68629 6.68629 3 10 3C11.5 3 12.5 3.5 12 5C11.5 3.5 12.5 3 14 3C17.3137 3 20 5.68629 20 9C20 14.5 12 21 12 21Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  'like-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 21C12 21 4 14.5 4 9C4 5.68629 6.68629 3 10 3C11.5 3 12.5 3.5 12 5C11.5 3.5 12.5 3 14 3C17.3137 3 20 5.68629 20 9C20 14.5 12 21 12 21Z" fill="${props.color}"/></svg>`,
  
  comment: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M8 10H8.01M12 10H12.01M16 10H16.01M21 12C21 16.4183 16.9706 20 12 20C10.4607 20 9.01172 19.6565 7.74467 19.0511L3 20L4.39499 16.28C3.51156 15.0423 3 13.5743 3 12C3 7.58172 7.02944 4 12 4C16.9706 4 21 7.58172 21 12Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  message: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M8 10H8.01M12 10H12.01M16 10H16.01M21 12C21 16.4183 16.9706 20 12 20C10.4607 20 9.01172 19.6565 7.74467 19.0511L3 20L4.39499 16.28C3.51156 15.0423 3 13.5743 3 12C3 7.58172 7.02944 4 12 4C16.9706 4 21 7.58172 21 12Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  send: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M22 2L11 13M22 2L15 22L11 13M22 2L2 9L11 13" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  verified: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M9 12L11 14L15 10M21 12C21 16.9706 16.9706 21 12 21C7.02944 21 3 16.9706 3 12C3 7.02944 7.02944 3 12 3C16.9706 3 21 7.02944 21 12Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  contact: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M22 16.92V19.92C22 20.48 21.56 20.93 21 20.97C20.62 21 20.24 21 19.86 20.96C16.72 20.56 13.76 19.38 11.22 17.62C8.87 16.02 6.86 13.99 5.27 11.64C3.5 9.08 2.32 6.1 1.93 2.94C1.89 2.56 1.93 2.18 2.03 1.82C2.13 1.46 2.41 1.18 2.77 1.07C2.97 1.01 3.18 0.98 3.39 1H6.39C6.95 1 7.41 1.44 7.46 1.99C7.55 2.96 7.72 3.9 7.97 4.8C8.08 5.17 7.98 5.57 7.7 5.84L6.27 7.27C7.77 9.85 9.85 11.93 12.43 13.43L13.86 12C14.13 11.72 14.53 11.62 14.9 11.73C15.8 11.98 16.74 12.15 17.71 12.24C18.26 12.29 18.71 12.76 18.71 13.31V16.31C18.71 16.87 18.27 17.33 17.71 17.38L17.08 17.44C16.7 17.48 16.32 17.52 15.94 17.52C14.95 17.52 13.98 17.41 13.04 17.21" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  settings: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="3" stroke="${props.color}" stroke-width="1.5"/><path d="M19.4 15C19.2669 15.3016 19.2272 15.6362 19.286 15.9606C19.3448 16.285 19.4995 16.5843 19.73 16.82L19.79 16.88C19.976 17.0657 20.1235 17.2863 20.2241 17.5291C20.3248 17.7719 20.3766 18.0322 20.3766 18.295C20.3766 18.5578 20.3248 18.8181 20.2241 19.0609C20.1235 19.3037 19.976 19.5243 19.79 19.71C19.6043 19.896 19.3837 20.0435 19.1409 20.1441C18.8981 20.2448 18.6378 20.2966 18.375 20.2966C18.1122 20.2966 17.8519 20.2448 17.6091 20.1441C17.3663 20.0435 17.1457 19.896 16.96 19.71L16.9 19.65C16.6643 19.4195 16.365 19.2648 16.0406 19.206C15.7162 19.1472 15.3816 19.1869 15.08 19.32C14.7842 19.4468 14.532 19.6572 14.3543 19.9255C14.1766 20.1938 14.0813 20.5082 14.08 20.83V21C14.08 21.5304 13.8693 22.0391 13.4942 22.4142C13.1191 22.7893 12.6104 23 12.08 23C11.5496 23 11.0409 22.7893 10.6658 22.4142C10.2907 22.0391 10.08 21.5304 10.08 21V20.91C10.0723 20.579 9.96512 20.258 9.77251 19.9887C9.5799 19.7194 9.31074 19.5143 9 19.4C8.69838 19.2669 8.36381 19.2272 8.03941 19.286C7.71502 19.3448 7.41568 19.4995 7.18 19.73L7.12 19.79C6.93425 19.976 6.71368 20.1235 6.47088 20.2241C6.22808 20.3248 5.96783 20.3766 5.705 20.3766C5.44217 20.3766 5.18192 20.3248 4.93912 20.2241C4.69632 20.1235 4.47575 19.976 4.29 19.79C4.10405 19.6043 3.95653 19.3837 3.85588 19.1409C3.75523 18.8981 3.70343 18.6378 3.70343 18.375C3.70343 18.1122 3.75523 17.8519 3.85588 17.6091C3.95653 17.3663 4.10405 17.1457 4.29 16.96L4.35 16.9C4.58054 16.6643 4.73519 16.365 4.794 16.0406C4.85282 15.7162 4.81312 15.3816 4.68 15.08C4.55324 14.7842 4.34276 14.532 4.07447 14.3543C3.80618 14.1766 3.49179 14.0813 3.17 14.08H3C2.46957 14.08 1.96086 13.8693 1.58579 13.4942C1.21071 13.1191 1 12.6104 1 12.08C1 11.5496 1.21071 11.0409 1.58579 10.6658C1.96086 10.2907 2.46957 10.08 3 10.08H3.09C3.42099 10.0723 3.742 9.96512 4.0113 9.77251C4.28059 9.5799 4.48572 9.31074 4.68 9C4.81312 8.69838 4.85282 8.36381 4.794 8.03941C4.73519 7.71502 4.58054 7.41568 4.35 7.18L4.29 7.12C4.10405 6.93425 3.95653 6.71368 3.85588 6.47088C3.75523 6.22808 3.70343 5.96783 3.70343 5.705C3.70343 5.44217 3.75523 5.18192 3.85588 4.93912C3.95653 4.69632 4.10405 4.47575 4.29 4.29C4.47575 4.10405 4.69632 3.95653 4.93912 3.85588C5.18192 3.75523 5.44217 3.70343 5.705 3.70343C5.96783 3.70343 6.22808 3.75523 6.47088 3.85588C6.71368 3.95653 6.93425 4.10405 7.12 4.29L7.18 4.35C7.41568 4.58054 7.71502 4.73519 8.03941 4.794C8.36381 4.85282 8.69838 4.81312 9 4.68C9.31074 4.48572 9.5799 4.28059 9.77251 4.0113C9.96512 3.742 10.0723 3.42099 10.08 3.09V3C10.08 2.46957 10.2907 1.96086 10.6658 1.58579C11.0409 1.21071 11.5496 1 12.08 1C12.6104 1 13.1191 1.21071 13.4942 1.58579C13.8693 1.96086 14.08 2.46957 14.08 3V3.09C14.0813 3.49179 14.1766 3.80618 14.3543 4.07447C14.532 4.34276 14.7842 4.55324 15.08 4.68C15.3816 4.81312 15.7162 4.85282 16.0406 4.794C16.365 4.73519 16.6643 4.58054 16.9 4.35L16.96 4.29C17.1457 4.10405 17.3663 3.95653 17.6091 3.85588C17.8519 3.75523 18.1122 3.70343 18.375 3.70343C18.6378 3.70343 18.8981 3.75523 19.1409 3.85588C19.3837 3.95653 19.6043 4.10405 19.79 4.29C19.976 4.47575 20.1235 4.69632 20.2241 4.93912C20.3248 5.18192 20.3766 5.44217 20.3766 5.705C20.3766 5.96783 20.3248 6.22808 20.2241 6.47088C20.1235 6.71368 19.976 6.93425 19.79 7.12L19.73 7.18C19.4995 7.41568 19.3448 7.71502 19.286 8.03941C19.2272 8.36381 19.2669 8.69838 19.4 9C19.5143 9.31074 19.7194 9.5799 19.9887 9.77251C20.258 9.96512 20.579 10.0723 20.91 10.08H21C21.5304 10.08 22.0391 10.2907 22.4142 10.6658C22.7893 11.0409 23 11.5496 23 12.08C23 12.6104 22.7893 13.1191 22.4142 13.4942C22.0391 13.8693 21.5304 14.08 21 14.08H20.91C20.579 14.0813 20.258 14.1766 19.9887 14.3543C19.7194 14.532 19.5143 14.7842 19.4 15.08" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  logout: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M9 21H5C4.46957 21 3.96086 20.7893 3.58579 20.4142C3.21071 20.0391 3 19.5304 3 19V5C3 4.46957 3.21071 3.96086 3.58579 3.58579C3.96086 3.21071 4.46957 3 5 3H9" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M16 17L21 12L16 7M21 12H9" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  ai: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="3" stroke="${props.color}" stroke-width="1.5"/><path d="M12 2V4M12 20V22M2 12H4M20 12H22M4.93 4.93L6.34 6.34M17.66 17.66L19.07 19.07M4.93 19.07L6.34 17.66M17.66 6.34L19.07 4.93" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
  
  history: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="9" stroke="${props.color}" stroke-width="1.5"/><path d="M12 6V12L16 14" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  info: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="12" r="9" stroke="${props.color}" stroke-width="1.5"/><path d="M12 11V16M12 8H12.01" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round"/></svg>`,
  
  document: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M14 2H6C5.46957 2 4.96086 2.21071 4.58579 2.58579C4.21071 2.96086 4 3.46957 4 4V20C4 20.5304 4.21071 21.0391 4.58579 21.4142C4.96086 21.7893 5.46957 22 6 22H18C18.5304 22 19.0391 21.7893 19.4142 21.4142C19.7893 21.0391 20 20.5304 20 20V8L14 2Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M14 2V8H20M16 13H8M16 17H8M10 9H8" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,
  
  eye: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M1 12C1 12 5 4 12 4C19 4 23 12 23 12C23 12 19 20 12 20C5 20 1 12 1 12Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><circle cx="12" cy="12" r="3" stroke="${props.color}" stroke-width="1.5"/></svg>`,
  
  user: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><circle cx="12" cy="8" r="4" stroke="${props.color}" stroke-width="1.5"/><path d="M6 21V19C6 17.9391 6.42143 16.9217 7.17157 16.1716C7.92172 15.4214 8.93913 15 10 15H14C15.0609 15 16.0783 15.4214 16.8284 16.1716C17.5786 16.9217 18 17.9391 18 19V21" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,

  my: `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M12 11C14.2091 11 16 9.20914 16 7C16 4.79086 14.2091 3 12 3C9.79086 3 8 4.79086 8 7C8 9.20914 9.79086 11 12 11Z" stroke="${props.color}" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`,

  'user-filled': `<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 11C14.2091 11 16 9.20914 16 7C16 4.79086 14.2091 3 12 3C9.79086 3 8 4.79086 8 7C8 9.20914 9.79086 11 12 11Z" fill="${props.color}"/><path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" fill="${props.color}"/></svg>`
}

const svgDataUri = computed(() => {
  const svg = icons[props.name] || ''
  if (!svg) return ''
  const encoded = encodeURIComponent(svg)
  return `data:image/svg+xml,${encoded}`
})
</script>

<style lang="scss" scoped>
.icon-image {
  display: inline-block;
  vertical-align: middle;
}
</style>
