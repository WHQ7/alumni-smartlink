<template>
  <div id="app" :class="{ 'admin-page': isAdminRoute }">
    <Navbar v-if="!isAdminRoute" />
    <AdminNavbar v-if="isAdminRoute" />
    <router-view />
    <AIAssistant v-if="!isAdminRoute" />
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from './components/Navbar.vue'
import AdminNavbar from './components/AdminNavbar.vue'
import AIAssistant from './components/AIAssistant.vue'
import { useUserStore } from './stores/user'

const route = useRoute()
const userStore = useUserStore()

const isAdminRoute = computed(() => {
  return route.path.startsWith('/admin')
})

onMounted(async () => {
  if (userStore.isLoggedIn) {
    try {
      await userStore.fetchProfile()
    } catch (error) {
      if (error.response?.status === 401 || error.response?.status === 403) {
        userStore.logout()
      }
    }
  }
})
</script>

<style>
#app {
  min-height: 100vh;
}
</style>
