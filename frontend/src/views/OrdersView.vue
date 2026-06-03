<template>
  <section class="orders-page">
    <h1>我的订单</h1>

    <!-- Loading -->
    <div v-if="loading" style="display:flex;flex-direction:column;gap:12px">
      <div v-for="n in 3" :key="n" class="skeleton-card" style="padding:24px">
        <div class="skeleton-line" style="height:20px;width:40%"></div>
        <div style="display:flex;gap:8px;margin-top:16px">
          <div style="width:56px;height:42px;border-radius:6px;background:#f0ece6"></div>
          <div style="width:56px;height:42px;border-radius:6px;background:#f0ece6"></div>
        </div>
        <div class="skeleton-line" style="height:18px;width:30%;margin-top:16px"></div>
      </div>
    </div>

    <!-- Empty -->
    <div v-else-if="orders.length === 0" class="empty-state">
      <el-icon><Document /></el-icon>
      <h3>还没有订单</h3>
      <p>去挑选一些喜欢的商品吧</p>
      <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
    </div>

    <!-- Order List -->
    <div v-else>
      <article v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-card-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <span class="order-date">{{ formatDate(order.createdAt) }}</span>
        </div>

        <div class="order-items">
          <router-link
            v-for="item in order.items"
            :key="item.id"
            class="order-item-link"
            :to="`/product/${item.productId}`"
          >
            <img
              :src="item.productImageUrl"
              :alt="item.productName"
              class="order-item-thumb"
            />
            <span>{{ item.productName }}</span>
          </router-link>
        </div>

        <div class="order-card-footer">
          <span class="total">
            共 {{ order.items?.length || 0 }} 件，合计
            <strong>¥{{ order.totalAmount }}</strong>
          </span>
        </div>
      </article>

      <div class="pager-row" v-if="page.totalPages > 1">
        <el-pagination
          background
          layout="prev, pager, next"
          :current-page="query.page"
          :page-size="query.pageSize"
          :total="page.total"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </section>
</template>

<script setup>
import { inject, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Document } from '@element-plus/icons-vue'
import { fetchOrders } from '../api/shop'

const router = useRouter()
const currentUser = inject('currentUser')

const loading = ref(false)
const orders = ref([])
const query = reactive({ page: 1, pageSize: 10 })
const page = reactive({ total: 0, totalPages: 0 })

async function loadOrders() {
  if (!currentUser.value) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    const res = await fetchOrders(query)
    const data = res.data
    orders.value = data.records || []
    page.total = data.total || 0
    page.totalPages = data.totalPages || 0
  } finally {
    loading.value = false
  }
}

function handlePageChange(p) {
  query.page = p
  loadOrders()
}

function formatDate(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}`
}

onMounted(loadOrders)
</script>
