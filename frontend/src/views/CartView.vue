<template>
  <section class="cart-page-v2">
    <div class="cart-heading-v2">
      <div>
        <span>SHOPPING CART</span>
        <h1>购物车</h1>
        <p>{{ cartPage.total }} 件商品，合计 ¥{{ totalAmount }}</p>
      </div>
      <el-button :icon="Refresh" @click="loadCart">刷新</el-button>
    </div>

    <div v-if="!loading && items.length === 0" class="empty-state">
      <el-icon><ShoppingCart /></el-icon>
      <h3>购物车是空的</h3>
      <p>去挑选一些喜欢的商品吧</p>
      <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
    </div>

    <div v-else class="cart-layout">
      <div class="cart-main-v2" v-loading="loading">
        <div class="cart-list-head">
          <span>
            <el-checkbox
              v-model="allVisibleSelected"
              :indeterminate="partiallySelected"
            >
              商品
            </el-checkbox>
          </span>
          <span>数量</span>
          <span>小计</span>
        </div>

        <article v-for="item in items" :key="item.id" class="cart-line">
          <div class="cart-product">
            <el-checkbox
              :model-value="isSelected(item.id)"
              @change="checked => handleSelectItem(item.id, checked)"
            />
            <img :src="item.productImageUrl" :alt="item.productName" />
            <div class="cart-product-copy">
              <strong>{{ item.productName }}</strong>
              <span>单价 ¥{{ item.productPrice }} · 库存 {{ item.productStock }}</span>
            </div>
          </div>

          <div class="qty-selector cart-qty">
            <button
              class="qty-btn"
              :disabled="item.quantity <= 1"
              @click="handleQuantityChange(item, item.quantity - 1)"
            >
              <el-icon><Minus /></el-icon>
            </button>
            <span class="qty-display">{{ item.quantity }}</span>
            <button
              class="qty-btn"
              :disabled="item.quantity >= item.productStock"
              @click="handleQuantityChange(item, item.quantity + 1)"
            >
              <el-icon><Plus /></el-icon>
            </button>
          </div>

          <div class="cart-line-total">
            <strong>¥{{ item.subtotal }}</strong>
            <el-tooltip content="删除商品" placement="top">
              <el-button
                type="danger"
                circle
                size="small"
                :icon="Delete"
                @click="handleDelete(item)"
              />
            </el-tooltip>
          </div>
        </article>

        <div class="pager-row" v-if="cartPage.totalPages > 1">
          <el-pagination
            background
            layout="prev, pager, next"
            :page-sizes="[8, 12]"
            :current-page="query.page"
            :page-size="query.pageSize"
            :total="cartPage.total"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </div>

      <aside class="cart-summary-v2">
        <span class="summary-icon">
          <el-icon><ShoppingCart /></el-icon>
        </span>
        <h3>订单摘要</h3>
        <div class="summary-row">
          <span>已选商品</span>
          <strong>{{ selectedCount }}</strong>
        </div>
        <div class="summary-total">
          <span>应付金额</span>
          <strong>¥{{ selectedAmount }}</strong>
        </div>
        <div class="summary-note">
          仅结算已勾选商品，提交订单后会从购物车移除。
        </div>
        <el-button
          type="primary"
          class="full-button"
          size="large"
          :disabled="selectedItems.length === 0"
          @click="handleCheckout"
        >
          去结算
        </el-button>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { computed, inject, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Delete, Minus, Plus, Refresh, ShoppingCart } from '@element-plus/icons-vue'
import { deleteCartItem, fetchCart, updateCart } from '../api/shop'

const router = useRouter()
const currentUser = inject('currentUser')
const refreshCartCount = inject('refreshCartCount')

const loading = ref(false)
const items = ref([])
const totalAmount = ref('0.00')
const selectedIds = ref([])
const query = reactive({ page: 1, pageSize: 8 })
const cartPage = reactive({ total: 0, totalPages: 0 })

const visibleItemIds = computed(() => items.value.map(item => item.id))
const selectedItems = computed(() => items.value.filter(item => isSelected(item.id)))
const selectedCount = computed(() => selectedItems.value.reduce((sum, item) => sum + Number(item.quantity || 0), 0))
const selectedAmount = computed(() => formatAmount(
  selectedItems.value.reduce((sum, item) => sum + Number(item.subtotal || 0), 0)
))
const partiallySelected = computed(() => selectedIds.value.length > 0 && selectedIds.value.length < items.value.length)
const allVisibleSelected = computed({
  get() {
    return items.value.length > 0 && visibleItemIds.value.every(id => selectedIds.value.includes(id))
  },
  set(checked) {
    selectedIds.value = checked ? [...visibleItemIds.value] : []
  }
})

async function loadCart() {
  if (!currentUser.value) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    const res = await fetchCart(query)
    const summary = res.data
    items.value = summary.page?.records || []
    totalAmount.value = summary.totalAmount || '0.00'
    cartPage.total = summary.page?.total || 0
    cartPage.totalPages = summary.page?.totalPages || 0
    syncSelection()
  } catch {
    items.value = []
    totalAmount.value = '0.00'
    cartPage.total = 0
    cartPage.totalPages = 0
    selectedIds.value = []
  } finally {
    loading.value = false
  }
}

function syncSelection() {
  const ids = visibleItemIds.value
  selectedIds.value = selectedIds.value.filter(id => ids.includes(id))
  if (selectedIds.value.length === 0) {
    selectedIds.value = [...ids]
  }
}

function isSelected(id) {
  return selectedIds.value.includes(id)
}

function handleSelectItem(id, checked) {
  if (checked && !selectedIds.value.includes(id)) {
    selectedIds.value = [...selectedIds.value, id]
    return
  }
  if (!checked) {
    selectedIds.value = selectedIds.value.filter(itemId => itemId !== id)
  }
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}

async function handleQuantityChange(row, newQty) {
  if (!newQty || newQty < 1 || newQty > row.productStock || newQty === row.quantity) return
  try {
    await updateCart({ cartItemId: row.id, quantity: newQty })
    loadCart()
  } catch {
    // handled by interceptor
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确认删除「${row.productName}」吗？`, '删除商品', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await deleteCartItem(row.id)
    ElMessage.success('已删除')
    selectedIds.value = selectedIds.value.filter(id => id !== row.id)
    refreshCartCount?.()
    loadCart()
  } catch {
    // cancelled or error
  }
}

function handleCheckout() {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  sessionStorage.setItem('checkoutCartItemIds', JSON.stringify(selectedItems.value.map(item => item.id)))
  router.push('/checkout')
}

function handlePageChange(page) {
  query.page = page
  loadCart()
}

function handleSizeChange(pageSize) {
  query.pageSize = pageSize
  query.page = 1
  loadCart()
}

onMounted(loadCart)
</script>

<style scoped>
.cart-page-v2 {
  animation: card-rise 320ms ease both;
}

.cart-heading-v2 {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 22px;
}

.cart-heading-v2 span {
  display: block;
  margin-bottom: 8px;
  color: #778e7c;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.cart-heading-v2 h1 {
  color: #20231f;
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 900;
  line-height: 1.12;
}

.cart-heading-v2 p {
  margin-top: 8px;
  color: #756f67;
  font-size: 14px;
}

.cart-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 24px;
  align-items: start;
}

.cart-main-v2 {
  min-height: 260px;
  padding: 18px;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 14px 36px rgba(37, 40, 35, 0.07);
}

.cart-list-head {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 150px 150px;
  gap: 16px;
  padding: 0 8px 12px;
  color: #8a8178;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.cart-list-head span:nth-child(2),
.cart-list-head span:nth-child(3) {
  text-align: center;
}

.cart-line {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 150px 150px;
  gap: 16px;
  align-items: center;
  padding: 16px 8px;
  border-top: 1px solid rgba(34, 38, 35, 0.07);
}

.cart-product {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.cart-product img {
  width: 92px;
  height: 78px;
  flex: 0 0 auto;
  border-radius: 8px;
  object-fit: cover;
  background: #f0ebe2;
}

.cart-product-copy {
  min-width: 0;
}

.cart-product-copy strong {
  display: block;
  color: #20231f;
  font-size: 15px;
  line-height: 1.45;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cart-product-copy span {
  display: block;
  margin-top: 6px;
  color: #827a71;
  font-size: 13px;
}

.cart-qty {
  justify-self: center;
}

.cart-qty .qty-display {
  min-width: 42px;
  font-size: 14px;
}

.cart-line-total {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
}

.cart-line-total strong {
  color: var(--price);
  font-size: 18px;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.cart-summary-v2 {
  position: sticky;
  top: calc(var(--header-h) + 24px);
  padding: 24px;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(250, 247, 241, 0.96)),
    #fff;
  box-shadow: 0 20px 48px rgba(37, 40, 35, 0.1);
}

.summary-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 8px;
  background: rgba(119, 142, 124, 0.14);
  color: #587161;
  font-size: 22px;
}

.cart-summary-v2 h3 {
  margin: 16px 0 18px;
  color: #20231f;
  font-size: 19px;
}

.summary-note {
  margin: 2px 0 18px;
  padding: 12px;
  border-radius: 8px;
  background: #f4efe6;
  color: #746c64;
  font-size: 13px;
  line-height: 1.6;
}

@media (max-width: 1100px) {
  .cart-layout {
    grid-template-columns: 1fr;
  }

  .cart-summary-v2 {
    position: static;
  }
}

@media (max-width: 760px) {
  .cart-heading-v2 {
    align-items: stretch;
    flex-direction: column;
  }

  .cart-list-head {
    display: none;
  }

  .cart-line {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .cart-qty {
    justify-self: start;
  }

  .cart-line-total {
    justify-content: space-between;
  }
}
</style>
