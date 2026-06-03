<template>
  <el-config-provider>
    <div class="app-shell">
      <!-- ===== Header ===== -->
      <header class="topbar">
        <div class="topbar-inner">
          <!-- Logo -->
          <router-link class="brand" to="/">
            <span class="brand-icon">
              <el-icon><ShoppingBag /></el-icon>
            </span>
            <span class="brand-text">
              <strong>栖物集</strong>
              <small>Curated Market</small>
            </span>
          </router-link>

          <!-- Center Search -->
          <div class="header-center">
            <el-input
              v-model="searchKeyword"
              class="header-search"
              size="default"
              placeholder="搜索商品"
              :prefix-icon="Search"
              clearable
              @keyup.enter="handleSearch"
            />
          </div>

          <!-- Right Zone -->
          <div class="header-right">
            <!-- Cart -->
            <router-link to="/cart" class="cart-nav-btn">
              <el-icon><ShoppingCart /></el-icon>
              <span v-if="cartCount > 0" class="cart-badge">{{ cartCount > 99 ? '99+' : cartCount }}</span>
            </router-link>

            <!-- User -->
            <div class="user-area">
              <template v-if="currentUser">
                <router-link class="user-pill" to="/orders">
                  <el-icon><User /></el-icon>
                  <span>{{ currentUser.nickname || currentUser.username }}</span>
                </router-link>
                <el-tooltip content="退出登录" placement="bottom">
                  <el-button circle :icon="SwitchButton" size="small" @click="handleLogout" />
                </el-tooltip>
              </template>
              <el-button v-else size="small" :icon="User" @click="$router.push('/login')">
                登录
              </el-button>
            </div>
          </div>
        </div>
      </header>

      <!-- ===== Main Content ===== -->
      <main class="page-main">
        <router-view @user-change="loadCurrentUser" />
      </main>

      <!-- ===== Footer ===== -->
      <footer class="app-footer">
        栖物集 Curated Market © 2026
      </footer>
    </div>
  </el-config-provider>
</template>

<script setup>
import { onMounted, provide, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, ShoppingBag, ShoppingCart, SwitchButton, User } from '@element-plus/icons-vue'
import { fetchCartCount, fetchCurrentUser, logout } from './api/shop'

const router = useRouter()
const currentUser = ref(null)
const cartCount = ref(0)
const searchKeyword = ref('')

async function loadCurrentUser() {
  try {
    const res = await fetchCurrentUser()
    currentUser.value = res.data || null
    if (currentUser.value) {
      loadCartCount()
    }
  } catch {
    currentUser.value = null
  }
}

async function loadCartCount() {
  try {
    const res = await fetchCartCount()
    cartCount.value = res.data || 0
  } catch {
    cartCount.value = 0
  }
}

function handleSearch() {
  const kw = searchKeyword.value.trim()
  router.push({ path: '/', query: kw ? { keyword: kw } : {} })
}

async function handleLogout() {
  await logout()
  currentUser.value = null
  cartCount.value = 0
  ElMessage.success('已退出登录')
  router.push('/')
}

provide('currentUser', currentUser)
provide('reloadUser', loadCurrentUser)
provide('refreshCartCount', loadCartCount)

onMounted(loadCurrentUser)
</script>
