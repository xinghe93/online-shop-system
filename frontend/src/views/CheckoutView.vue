<template>
  <section class="checkout-page">
    <h1>结算</h1>

    <div class="checkout-layout">
      <!-- Left Column -->
      <div>
        <!-- Shipping Address -->
        <div class="checkout-section">
          <h3>收货信息</h3>
          <el-form :model="address" label-position="top">
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="收货人">
                  <el-input v-model="address.contact" placeholder="收货人姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="联系电话">
                  <el-input v-model="address.phone" placeholder="手机号码" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="收货地址">
              <el-input v-model="address.address" placeholder="详细地址" />
            </el-form-item>
          </el-form>
        </div>

      </div>

      <!-- Right: Order Summary -->
      <aside class="checkout-sidebar">
        <h3>订单商品</h3>

        <div v-if="items.length === 0" style="text-align:center;padding:20px;color:var(--text-secondary)">
          暂无商品
        </div>

        <div v-else class="checkout-items">
          <div v-for="item in items" :key="item.id" class="checkout-item">
            <img :src="item.productImageUrl" :alt="item.productName" />
            <div class="checkout-item-info">
              <div class="name">{{ item.productName }}</div>
              <div class="meta">¥{{ item.productPrice }} × {{ item.quantity }}</div>
            </div>
            <span class="subtotal">¥{{ item.subtotal }}</span>
          </div>
        </div>

        <div class="summary-total" style="border-top:1px solid var(--border);margin-top:16px">
          <span>合计</span>
          <strong>¥{{ totalAmount }}</strong>
        </div>

        <el-button
          type="primary"
          class="full-button"
          size="large"
          :disabled="items.length === 0"
          :loading="submitting"
          @click="handleSubmit"
        >
          支付
        </el-button>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { inject, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchCart, submitOrder } from '../api/shop'

const router = useRouter()
const currentUser = inject('currentUser')
const refreshCartCount = inject('refreshCartCount')

const items = ref([])
const totalAmount = ref('0.00')
const submitting = ref(false)
const address = reactive({
  contact: '',
  phone: '',
  address: ''
})

async function loadCheckout() {
  if (!currentUser.value) {
    router.push('/login')
    return
  }
  try {
    const selectedIds = getSelectedCartItemIds()
    if (selectedIds.length === 0) {
      ElMessage.warning('请选择要结算的商品')
      router.push('/cart')
      return
    }
    const res = await fetchCart({ page: 1, pageSize: 100 })
    const summary = res.data
    const allItems = summary.page?.records || []
    items.value = allItems.filter(item => selectedIds.includes(item.id))
    totalAmount.value = formatAmount(
      items.value.reduce((sum, item) => sum + Number(item.subtotal || 0), 0)
    )

    if (items.value.length === 0) {
      ElMessage.warning('所选商品已不在购物车中')
      router.push('/cart')
      return
    }

    // Pre-fill contact info from user profile.
    const user = currentUser.value
    if (user) {
      address.contact = user.nickname || user.username || ''
      address.phone = user.phone || ''
    }
  } catch {
    items.value = []
  }
}

function getSelectedCartItemIds() {
  try {
    const raw = sessionStorage.getItem('checkoutCartItemIds')
    const ids = raw ? JSON.parse(raw) : []
    return Array.isArray(ids) ? ids : []
  } catch {
    return []
  }
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}

async function handleSubmit() {
  if (!address.contact || !address.phone || !address.address) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  submitting.value = true
  try {
    await submitOrder({
      cartItemIds: items.value.map(item => item.id),
      contact: address.contact,
      phone: address.phone,
      address: address.address
    })
    sessionStorage.removeItem('checkoutCartItemIds')
    ElMessage.success('下单成功！')
    refreshCartCount?.()
    router.push('/orders')
  } catch {
    // handled by interceptor
  } finally {
    submitting.value = false
  }
}

onMounted(loadCheckout)
</script>
