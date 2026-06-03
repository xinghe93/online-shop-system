<template>
  <section class="shop-home-v2">
    <div class="home-hero">
      <div class="hero-copy">
        <span class="eyebrow">NEW SEASON CURATION</span>
        <h1>把日常需要，挑得更有质感</h1>
        <p>从生活方式、数码配件到居家好物，聚合当前可售商品，用更清晰的浏览和加购流程完成每一次选择。</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="scrollToGrid">
            浏览商品
            <el-icon><ArrowRight /></el-icon>
          </el-button>
          <el-button size="large" @click="handleReset">查看全部</el-button>
        </div>
      </div>

      <div class="hero-showcase">
        <el-carousel
          class="hero-carousel"
          height="316px"
          indicator-position="outside"
          arrow="hover"
          :interval="4200"
        >
          <el-carousel-item
            v-for="item in carouselItems"
            :key="item.id"
          >
            <router-link
              v-if="item.id !== 'placeholder'"
              class="carousel-slide"
              :to="`/product/${item.id}`"
            >
              <img :src="item.imageUrl" :alt="item.name" />
              <span v-if="item.categoryName" class="slide-tag">{{ item.categoryName }}</span>
              <div class="slide-caption">
                <span>Featured</span>
                <strong>{{ item.name }}</strong>
                <em>¥{{ item.price }}</em>
              </div>
            </router-link>
            <div v-else class="carousel-slide placeholder-slide">
              <el-icon><Goods /></el-icon>
              <div class="slide-caption">
                <span>Featured</span>
                <strong>{{ item.name }}</strong>
                <em>{{ item.price }}</em>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

    <div class="category-strip">
      <button
        v-for="cat in categoryTabs"
        :key="cat"
        class="category-chip"
        :class="{ active: activeCategory === cat }"
        @click="activeCategory = cat"
      >
        {{ cat }}
      </button>
    </div>

    <div id="catalog" class="catalog-toolbar" ref="gridRef">
      <div>
        <span class="section-kicker">CATALOG</span>
        <h2>为你精选</h2>
      </div>
    </div>

    <div v-if="loading" class="catalog-grid">
      <div v-for="n in skeletonCount" :key="n" class="skeleton-card">
        <div class="skeleton-image"></div>
        <div class="skeleton-body">
          <div class="skeleton-line"></div>
          <div class="skeleton-line short"></div>
        </div>
      </div>
    </div>

    <div v-else-if="!loading && products.length === 0" class="empty-state">
      <el-icon><Goods /></el-icon>
      <h3>暂无商品</h3>
      <p>试试换个关键词或分类</p>
      <el-button @click="handleReset">查看全部商品</el-button>
    </div>

    <div v-else class="catalog-grid">
      <article v-for="product in visibleProducts" :key="product.id" class="catalog-card">
        <router-link :to="`/product/${product.id}`" class="catalog-image">
          <img :src="product.imageUrl" :alt="product.name" loading="lazy" />
          <span v-if="product.categoryName" class="image-label">{{ product.categoryName }}</span>
        </router-link>
        <div class="catalog-card-body">
          <router-link :to="`/product/${product.id}`" class="product-title-link">
            <h3>{{ product.name }}</h3>
          </router-link>
          <p>{{ product.description }}</p>
          <div class="catalog-meta">
            <strong>¥{{ product.price }}</strong>
            <span :class="{ muted: product.stock <= 0 }">
              <el-icon><Box /></el-icon>
              {{ product.stock > 0 ? `库存 ${product.stock}` : '暂缺' }}
            </span>
          </div>
          <div class="catalog-actions">
            <div class="card-qty">
              <button
                :disabled="(quantities[product.id] || 1) <= 1"
                @click="decreaseQuantity(product)"
              >
                -
              </button>
              <span>{{ quantities[product.id] || 1 }}</span>
              <button
                :disabled="(quantities[product.id] || 1) >= product.stock"
                @click="increaseQuantity(product)"
              >
                +
              </button>
            </div>
            <el-button
              type="primary"
              :icon="ShoppingCart"
              :disabled="product.stock <= 0"
              @click="handleAdd(product)"
            >
              加入
            </el-button>
          </div>
        </div>
      </article>
    </div>

    <div v-if="productPage.total > 0" class="pager-row home-pager">
      <el-pagination
        background
        layout="prev, pager, next"
        :page-sizes="[8, 12, 16, 20]"
        :current-page="query.page"
        :page-size="query.pageSize"
        :total="productPage.total"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>
  </section>
</template>

<script setup>
import { computed, inject, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, Box, Goods, ShoppingCart } from '@element-plus/icons-vue'
import { addToCart, fetchProducts } from '../api/shop'

const route = useRoute()
const router = useRouter()
const currentUser = inject('currentUser')
const refreshCartCount = inject('refreshCartCount')

const loading = ref(false)
const products = ref([])
const quantities = reactive({})
const skeletonCount = 8
const activeCategory = ref('全部')

const query = reactive({
  page: 1,
  pageSize: 8,
  keyword: ''
})

const productPage = reactive({
  total: 0,
  totalPages: 0
})

const gridRef = ref(null)
const carouselItems = computed(() => {
  if (products.value.length > 0) {
    return products.value.slice(0, 4)
  }
  return [{
    id: 'placeholder',
    name: '精选生活好物',
    price: '即将呈现',
    categoryName: 'Curated Goods',
    imageUrl: ''
  }]
})
const categoryTabs = computed(() => {
  const names = products.value
    .map(product => product.categoryName)
    .filter(Boolean)
  return ['全部', ...Array.from(new Set(names))]
})
const visibleProducts = computed(() => {
  if (activeCategory.value === '全部') return products.value
  return products.value.filter(product => product.categoryName === activeCategory.value)
})

function scrollToGrid() {
  gridRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

async function loadProducts() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.keyword) delete params.keyword
    const res = await fetchProducts(params)
    const page = res.data
    products.value = page.records || []
    productPage.total = page.total || 0
    productPage.totalPages = page.totalPages || 0
    products.value.forEach(p => {
      if (!quantities[p.id]) quantities[p.id] = 1
    })
  } catch {
    products.value = []
    productPage.total = 0
    productPage.totalPages = 0
  } finally {
    loading.value = false
  }
}

async function handleAdd(product) {
  if (!currentUser.value) {
    ElMessage.info('请先登录后再加入购物车')
    router.push('/login')
    return
  }
  try {
    await addToCart({ productId: product.id, quantity: quantities[product.id] || 1 })
    ElMessage.success('已加入购物车')
    refreshCartCount?.()
  } catch {
    // handled by interceptor
  }
}

function decreaseQuantity(product) {
  const current = quantities[product.id] || 1
  quantities[product.id] = Math.max(1, current - 1)
}

function increaseQuantity(product) {
  const current = quantities[product.id] || 1
  quantities[product.id] = Math.min(Math.max(product.stock, 1), current + 1)
}

function handleReset() {
  query.keyword = ''
  activeCategory.value = '全部'
  query.page = 1
  loadProducts()
}

function handlePageChange(page) {
  query.page = page
  loadProducts()
}

function handleSizeChange(pageSize) {
  query.pageSize = pageSize
  query.page = 1
  loadProducts()
}

// Sync keyword from URL query
watch(() => route.query.keyword, (kw) => {
  query.keyword = kw || ''
  query.page = 1
  loadProducts()
}, { immediate: false })

onMounted(() => {
  if (route.query.keyword) {
    query.keyword = route.query.keyword
  }
  loadProducts()
})
</script>

<style scoped>
.shop-home-v2 {
  animation: card-rise 320ms ease both;
}

.home-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(360px, 0.95fr);
  gap: 28px;
  align-items: stretch;
  min-height: 380px;
  margin-bottom: 24px;
  padding: 34px;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background:
    linear-gradient(110deg, rgba(255, 255, 255, 0.88), rgba(246, 241, 232, 0.74)),
    radial-gradient(circle at 88% 18%, rgba(119, 142, 124, 0.18), transparent 28%),
    #f8f4ed;
  overflow: hidden;
}

.hero-copy {
  display: flex;
  flex-direction: column;
  justify-content: center;
  max-width: 620px;
}

.eyebrow,
.section-kicker {
  display: inline-flex;
  margin-bottom: 12px;
  color: #778e7c;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.hero-copy h1 {
  max-width: 560px;
  color: #20231f;
  font-family: var(--font-display);
  font-size: 46px;
  font-weight: 900;
  line-height: 1.12;
}

.hero-copy p {
  max-width: 520px;
  margin-top: 16px;
  color: #716a62;
  font-size: 16px;
  line-height: 1.9;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.hero-actions .el-icon {
  margin-left: 4px;
}

.hero-showcase {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 316px;
}

.hero-carousel {
  width: min(100%, 430px);
  padding: 14px 14px 6px;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.82);
  box-shadow: 0 22px 54px rgba(37, 40, 35, 0.14);
  backdrop-filter: blur(16px);
  overflow: hidden;
}

.carousel-slide {
  position: relative;
  display: block;
  height: 100%;
  border-radius: 8px;
  background: linear-gradient(145deg, #ece4d8, #f9f7f3);
  overflow: hidden;
}

.carousel-slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 280ms ease;
}

.carousel-slide:hover img {
  transform: scale(1.035);
}

.carousel-slide::after {
  content: '';
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(32, 35, 31, 0) 40%, rgba(32, 35, 31, 0.54) 100%),
    linear-gradient(90deg, rgba(255, 255, 255, 0.22), transparent 44%);
  pointer-events: none;
}

.slide-tag {
  position: absolute;
  top: 14px;
  left: 14px;
  z-index: 1;
  max-width: calc(100% - 28px);
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.78);
  color: #20231f;
  font-size: 12px;
  font-weight: 800;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  backdrop-filter: blur(10px);
}

.slide-caption {
  position: absolute;
  right: 14px;
  bottom: 14px;
  left: 14px;
  z-index: 1;
  display: grid;
  gap: 4px;
  padding: 14px;
  border: 1px solid rgba(255, 255, 255, 0.36);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  backdrop-filter: blur(14px) saturate(150%);
}

.slide-caption span {
  color: rgba(255, 255, 255, 0.72);
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.slide-caption strong {
  color: #fff;
  font-size: 18px;
  line-height: 1.3;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.slide-caption em {
  color: #f1d2ad;
  font-size: 16px;
  font-style: normal;
  font-weight: 900;
  font-variant-numeric: tabular-nums;
}

.placeholder-slide {
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-slide .el-icon {
  color: #c49a6c;
  font-size: 72px;
}

.hero-carousel :deep(.el-carousel__container) {
  border-radius: 8px;
  overflow: hidden;
}

.hero-carousel :deep(.el-carousel__indicators--outside) {
  margin-top: 9px;
  transform: none;
}

.hero-carousel :deep(.el-carousel__indicator) {
  padding: 5px 4px;
}

.hero-carousel :deep(.el-carousel__button) {
  width: 18px;
  height: 4px;
  border-radius: 999px;
  background: rgba(32, 35, 31, 0.22);
  opacity: 1;
}

.hero-carousel :deep(.el-carousel__indicator.is-active .el-carousel__button) {
  width: 28px;
  background: #20231f;
}

.hero-carousel :deep(.el-carousel__arrow) {
  border: 1px solid rgba(255, 255, 255, 0.52);
  background: rgba(255, 255, 255, 0.24);
  color: #fff;
  backdrop-filter: blur(10px);
}

.category-strip {
  display: flex;
  gap: 10px;
  margin-bottom: 26px;
  overflow-x: auto;
  scrollbar-width: none;
}

.category-strip::-webkit-scrollbar {
  display: none;
}

.category-chip {
  flex: 0 0 auto;
  height: 38px;
  padding: 0 18px;
  border: 1px solid rgba(34, 38, 35, 0.1);
  border-radius: 999px;
  background: #fff;
  color: #504a43;
  font-size: 14px;
  font-weight: 700;
  transition: all 180ms ease;
}

.category-chip:hover,
.category-chip.active {
  border-color: #20231f;
  background: #20231f;
  color: #fff;
}

.catalog-toolbar {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 22px;
}

.catalog-toolbar h2 {
  color: #20231f;
  font-size: 24px;
  line-height: 1.2;
}

.catalog-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.catalog-card {
  display: flex;
  min-width: 0;
  flex-direction: column;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 10px 26px rgba(37, 40, 35, 0.06);
  overflow: hidden;
  transition: transform 180ms ease, box-shadow 180ms ease;
}

.catalog-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 18px 38px rgba(37, 40, 35, 0.12);
}

.catalog-image {
  position: relative;
  aspect-ratio: 1.12;
  background: #f0ebe2;
  overflow: hidden;
}

.catalog-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 240ms ease;
}

.catalog-card:hover .catalog-image img {
  transform: scale(1.035);
}

.image-label {
  position: absolute;
  top: 12px;
  left: 12px;
  max-width: calc(100% - 24px);
  padding: 5px 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.86);
  color: #20231f;
  font-size: 12px;
  font-weight: 800;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.catalog-card-body {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 10px;
  padding: 15px;
}

.product-title-link h3 {
  color: #20231f;
  font-size: 15px;
  line-height: 1.45;
  display: -webkit-box;
  min-height: 43px;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.catalog-card-body p {
  color: #7d766e;
  font-size: 13px;
  line-height: 1.55;
  display: -webkit-box;
  min-height: 40px;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.catalog-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
}

.catalog-meta strong {
  color: var(--price);
  font-size: 21px;
  font-variant-numeric: tabular-nums;
}

.catalog-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #778e7c;
  font-size: 12px;
  white-space: nowrap;
}

.catalog-meta span.muted {
  color: #9a928a;
}

.catalog-actions {
  display: grid;
  grid-template-columns: 104px 1fr;
  gap: 10px;
}

.card-qty {
  display: grid;
  grid-template-columns: 30px 1fr 30px;
  align-items: center;
  width: 104px;
  height: 34px;
  border: 1px solid rgba(34, 38, 35, 0.1);
  border-radius: 999px;
  background: #fbf8f3;
  overflow: hidden;
}

.card-qty button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 32px;
  border: none;
  background: transparent;
  color: #5c564f;
  font-size: 17px;
  font-weight: 800;
  line-height: 1;
  transition: background 160ms ease, color 160ms ease;
}

.card-qty button:hover:not(:disabled) {
  background: rgba(119, 142, 124, 0.14);
  color: #20231f;
}

.card-qty button:disabled {
  color: rgba(126, 119, 111, 0.34);
  cursor: not-allowed;
}

.card-qty span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 0;
  color: #20231f;
  font-size: 13px;
  font-weight: 900;
  font-variant-numeric: tabular-nums;
  user-select: none;
}

.home-pager {
  margin-top: 34px;
}

.home-pager :deep(.el-pagination) {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px;
  border: 1px solid rgba(34, 38, 35, 0.08);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.68);
  box-shadow: 0 12px 28px rgba(37, 40, 35, 0.08);
  backdrop-filter: blur(14px);
}

.home-pager :deep(.btn-prev),
.home-pager :deep(.btn-next),
.home-pager :deep(.el-pager li) {
  min-width: 34px;
  height: 34px;
  margin: 0;
  border-radius: 999px;
  background: transparent;
  color: #615a52;
  font-weight: 800;
}

.home-pager :deep(.btn-prev:hover),
.home-pager :deep(.btn-next:hover),
.home-pager :deep(.el-pager li:hover) {
  background: rgba(119, 142, 124, 0.12);
  color: #20231f;
}

.home-pager :deep(.el-pager li.is-active) {
  background: #20231f !important;
  color: #fff;
}

@media (max-width: 1100px) {
  .home-hero {
    grid-template-columns: 1fr;
  }

  .hero-showcase {
    min-height: 260px;
  }

  .catalog-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 820px) {
  .home-hero {
    padding: 24px;
  }

  .hero-copy h1 {
    font-size: 34px;
  }

  .catalog-toolbar {
    align-items: stretch;
    flex-direction: column;
  }

  .catalog-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 560px) {
  .home-hero {
    min-height: 0;
    padding: 20px;
  }

  .hero-copy h1 {
    font-size: 29px;
  }

  .hero-copy p {
    font-size: 14px;
  }

  .hero-showcase {
    display: none;
  }

  .catalog-grid {
    grid-template-columns: 1fr;
  }
}
</style>
