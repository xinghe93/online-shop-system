<template>
  <section class="detail-page-v2" v-loading="loading">
    <div class="detail-topline">
      <button class="back-link-v2" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </button>
      <span v-if="product?.categoryName">{{ product.categoryName }}</span>
    </div>

    <div v-if="loading" class="detail-shell">
      <div class="skeleton-card">
        <div class="skeleton-image detail-skeleton-image"></div>
      </div>
      <div class="detail-panel skeleton-panel">
        <div class="skeleton-line skeleton-title"></div>
        <div class="skeleton-line"></div>
        <div class="skeleton-line short"></div>
        <div class="skeleton-line skeleton-price"></div>
      </div>
    </div>

    <div v-else-if="!product" class="empty-state">
      <el-icon><Goods /></el-icon>
      <h3>商品不存在</h3>
      <p>该商品可能已下架或链接无效</p>
      <el-button @click="router.push('/')">返回首页</el-button>
    </div>

    <div v-else class="detail-shell">
      <div class="product-media">
        <div class="media-frame">
          <img :src="product.imageUrl" :alt="product.name" />
          <span v-if="product.categoryName" class="media-badge">{{ product.categoryName }}</span>
        </div>
      </div>

      <aside class="detail-panel">
        <div class="detail-badges-v2">
          <span>商品编号 {{ product.id }}</span>
          <strong :class="{ off: product.stock <= 0 }">
            {{ product.stock > 0 ? '现货可购' : '暂时缺货' }}
          </strong>
        </div>

        <h1>{{ product.name }}</h1>
        <p class="detail-desc">{{ product.description }}</p>

        <div class="price-block">
          <div>
            <span>当前价格</span>
            <strong>¥{{ product.price }}</strong>
          </div>
          <div class="stock-pill">
            <el-icon><Box /></el-icon>
            库存 {{ product.stock }} 件
          </div>
        </div>

        <div class="purchase-block">
          <span class="block-label">购买数量</span>
          <div class="detail-purchase-row">
            <div class="qty-selector">
              <button
                class="qty-btn"
                :disabled="quantity <= 1"
                @click="quantity--"
              >
                <el-icon><Minus /></el-icon>
              </button>
              <span class="qty-display">{{ quantity }}</span>
              <button
                class="qty-btn"
                :disabled="quantity >= product.stock"
                @click="quantity++"
              >
                <el-icon><Plus /></el-icon>
              </button>
            </div>
            <el-button
              type="primary"
              size="large"
              :icon="ShoppingCart"
              :disabled="product.stock <= 0"
              @click="handleAdd"
            >
              加入购物车
            </el-button>
          </div>
        </div>

      </aside>
    </div>
  </section>
</template>

<script setup>
import { inject, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Box, Goods, Minus, Plus, ShoppingCart } from '@element-plus/icons-vue'
import { addToCart, fetchProductDetail } from '../api/shop'

const route = useRoute()
const router = useRouter()
const currentUser = inject('currentUser')
const refreshCartCount = inject('refreshCartCount')

const loading = ref(false)
const product = ref(null)
const quantity = ref(1)

async function loadProduct() {
  loading.value = true
  try {
    const res = await fetchProductDetail(route.params.id)
    product.value = res.data
    quantity.value = 1
  } catch {
    product.value = null
  } finally {
    loading.value = false
  }
}

async function handleAdd() {
  if (!currentUser.value) {
    ElMessage.info('请先登录后再加入购物车')
    router.push('/login')
    return
  }
  try {
    await addToCart({ productId: product.value.id, quantity: quantity.value })
    ElMessage.success('已加入购物车')
    refreshCartCount?.()
  } catch {
    // handled by interceptor
  }
}

onMounted(loadProduct)
</script>

<style scoped>
.detail-page-v2 {
  animation: card-rise 320ms ease both;
}

.detail-topline {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
  color: #827a71;
  font-size: 13px;
}

.back-link-v2 {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 34px;
  padding: 0 12px;
  border: 1px solid rgba(34, 38, 35, 0.1);
  border-radius: 999px;
  background: #fff;
  color: #49443e;
  font-weight: 700;
}

.detail-shell {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(360px, 0.95fr);
  gap: 28px;
  align-items: start;
}

.product-media {
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background:
    radial-gradient(circle at 22% 18%, rgba(119, 142, 124, 0.16), transparent 26%),
    #f6f1e8;
  padding: 18px;
}

.media-frame {
  position: relative;
  aspect-ratio: 1.08;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 24px 58px rgba(37, 40, 35, 0.12);
  overflow: hidden;
}

.media-frame img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.media-badge {
  position: absolute;
  top: 16px;
  left: 16px;
  max-width: calc(100% - 32px);
  padding: 6px 11px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.88);
  color: #20231f;
  font-size: 12px;
  font-weight: 800;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.detail-panel {
  padding: 28px;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 18px 46px rgba(37, 40, 35, 0.08);
}

.detail-badges-v2 {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  margin-bottom: 18px;
}

.detail-badges-v2 span,
.detail-badges-v2 strong {
  display: inline-flex;
  align-items: center;
  min-height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  font-size: 12px;
}

.detail-badges-v2 span {
  background: #f3eee6;
  color: #746c64;
}

.detail-badges-v2 strong {
  background: rgba(119, 142, 124, 0.14);
  color: #587161;
}

.detail-badges-v2 strong.off {
  background: rgba(193, 102, 75, 0.1);
  color: var(--price);
}

.detail-panel h1 {
  color: #20231f;
  font-family: var(--font-display);
  font-size: 38px;
  font-weight: 900;
  line-height: 1.16;
}

.detail-desc {
  margin-top: 14px;
  color: #756f67;
  font-size: 15px;
  line-height: 1.85;
}

.price-block {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin: 26px 0;
  padding: 20px;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background: #fbf8f3;
}

.price-block span {
  display: block;
  margin-bottom: 4px;
  color: #827a71;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.price-block strong {
  color: var(--price);
  font-size: 38px;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.stock-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 12px;
  border-radius: 999px;
  background: #fff;
  color: #587161;
  font-size: 13px;
  font-weight: 800;
  white-space: nowrap;
}

.purchase-block {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.block-label {
  color: #20231f;
  font-size: 14px;
  font-weight: 800;
}

.detail-purchase-row {
  display: grid;
  grid-template-columns: auto minmax(180px, 1fr);
  gap: 12px;
  align-items: center;
}

.detail-purchase-row .el-button {
  min-height: 40px;
}

.detail-skeleton-image {
  aspect-ratio: 1.08;
}

.skeleton-panel {
  min-height: 360px;
}

.skeleton-title {
  width: 70%;
  height: 34px;
}

.skeleton-price {
  width: 42%;
  height: 46px;
}

@media (max-width: 1100px) {
  .detail-shell {
    grid-template-columns: 1fr;
  }

  .media-frame {
    aspect-ratio: 16 / 10;
  }
}

@media (max-width: 640px) {
  .detail-panel {
    padding: 20px;
  }

  .detail-panel h1 {
    font-size: 30px;
  }

  .price-block,
  .detail-purchase-row {
    grid-template-columns: 1fr;
  }

  .price-block {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
