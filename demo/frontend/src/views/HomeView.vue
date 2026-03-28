<template>
  <div class="home-page">
    <header
      class="apple-global-nav"
      @mouseleave="scheduleNavClose"
    >
      <div class="nav-container">
        <router-link to="/home" class="nav-logo" @mouseenter="cancelNavClose">Aurora</router-link>

        <nav class="nav-menus" aria-label="主导航">
          <button
            v-for="item in menuKeys"
            :key="item.key"
            type="button"
            class="nav-trigger"
            :class="{ active: openDropdown === item.key }"
            @mouseenter="openNav(item.key)"
          >
            {{ item.label }}
          </button>
        </nav>

        <div class="nav-tools">
          <button
            type="button"
            class="nav-search-btn"
            aria-label="搜索"
            @mouseenter="cancelNavClose"
            @click="openSearch"
          >
            <svg width="15" height="15" viewBox="0 0 15 15" fill="none" aria-hidden="true">
              <path
                d="M10 10l3.5 3.5M6.5 11a4.5 4.5 0 1 1 0-9 4.5 4.5 0 0 1 0 9Z"
                stroke="currentColor"
                stroke-width="1.2"
                stroke-linecap="round"
              />
            </svg>
          </button>
          <div class="cart-pill" @click="toggleCart">
            <span>购物袋</span>
            <span v-if="cartCount" class="cart-count">{{ cartCount }}</span>
          </div>
          <button type="button" class="nav-ghost-btn" @click="goCheckout">订单</button>
          <button type="button" class="secondary-button nav-logout" @click="logout">退出</button>
        </div>
      </div>

      <transition name="nav-dd">
        <div
          v-if="openDropdown"
          class="dropdown-layer"
          @mouseenter="cancelNavClose"
        >
          <div class="dropdown-inner">
            <template v-if="openDropdown === 'store'">
              <div class="dropdown-col">
                <p class="dropdown-heading">选购</p>
                <a href="#" class="dropdown-link" @click.prevent="scrollToGridAndClose">全部商品</a>
                <router-link class="dropdown-link" to="/checkout" @click="openDropdown = null">
                  订单与调查
                </router-link>
                <a href="#" class="dropdown-link muted" @click.prevent>新品上架</a>
              </div>
              <div class="dropdown-col">
                <p class="dropdown-heading">快速链接</p>
                <a href="#" class="dropdown-link muted" @click.prevent>分期方案</a>
                <a href="#" class="dropdown-link muted" @click.prevent>企业采购</a>
              </div>
            </template>

            <template v-else-if="openDropdown === 'mac'">
              <div class="dropdown-col">
                <p class="dropdown-heading">探索 Mac</p>
                <a href="#" class="dropdown-link muted" @click.prevent>MacBook Pro</a>
                <a href="#" class="dropdown-link muted" @click.prevent>MacBook Air</a>
                <a href="#" class="dropdown-link muted" @click.prevent>台式机</a>
              </div>
              <div class="dropdown-col">
                <p class="dropdown-heading">更多</p>
                <a href="#" class="dropdown-link" @click.prevent="filterHint('Mac')">选购 Mac 配件</a>
              </div>
            </template>

            <template v-else-if="openDropdown === 'iphone'">
              <div class="dropdown-col">
                <p class="dropdown-heading">探索 iPhone</p>
                <a href="#" class="dropdown-link muted" @click.prevent>iPhone 16 Pro</a>
                <a href="#" class="dropdown-link muted" @click.prevent>iPhone 16</a>
                <a href="#" class="dropdown-link muted" @click.prevent>机型比较</a>
              </div>
              <div class="dropdown-col">
                <p class="dropdown-heading">选购</p>
                <a href="#" class="dropdown-link" @click.prevent="filterHint('iPhone')">搜索 iPhone</a>
              </div>
            </template>

            <template v-else-if="openDropdown === 'tv'">
              <div class="dropdown-col">
                <p class="dropdown-heading">探索 Vision TV</p>
                <a href="#" class="dropdown-link muted" @click.prevent>Vision TV Pro</a>
                <a href="#" class="dropdown-link muted" @click.prevent>Vision TV Air</a>
                <a href="#" class="dropdown-link muted" @click.prevent>Vision TV Lite</a>
              </div>
              <div class="dropdown-col">
                <p class="dropdown-heading">选购</p>
                <a href="#" class="dropdown-link" @click.prevent="filterHint('Vision')">搜索电视</a>
              </div>
            </template>

            <template v-else-if="openDropdown === 'support'">
              <div class="dropdown-col">
                <p class="dropdown-heading">支持</p>
                <a href="#" class="dropdown-link muted" @click.prevent>保修状态</a>
                <a href="#" class="dropdown-link muted" @click.prevent>维修与物流</a>
                <router-link class="dropdown-link" to="/checkout" @click="openDropdown = null">
                  订单与反馈
                </router-link>
              </div>
            </template>
          </div>
        </div>
      </transition>

      <transition name="search-sheet">
        <div v-if="searchOpen" class="search-overlay">
          <div class="search-overlay-backdrop" @click="closeSearch" />
          <div class="search-panel">
            <div class="search-bar-wrap">
              <svg class="search-icon" width="18" height="18" viewBox="0 0 15 15" fill="none">
                <path
                  d="M10 10l3.5 3.5M6.5 11a4.5 4.5 0 1 1 0-9 4.5 4.5 0 0 1 0 9Z"
                  stroke="currentColor"
                  stroke-width="1.2"
                  stroke-linecap="round"
                />
              </svg>
              <input
                ref="searchInputRef"
                v-model="searchQuery"
                type="search"
                class="search-input"
                placeholder="搜索 aurora.com"
                autocomplete="off"
                @keydown.esc="closeSearch"
              />
              <button type="button" class="search-close" @click="closeSearch">取消</button>
            </div>
            <p v-if="!searchQuery.trim()" class="search-hint">输入商品名称或描述中的关键字</p>
            <p v-else-if="displayedProducts.length === 0" class="search-empty">没有匹配的商品</p>
            <ul v-else class="search-results">
              <li
                v-for="p in displayedProducts.slice(0, 10)"
                :key="p.id"
                class="search-result-row"
                @click="pickSearchProduct(p)"
              >
                <span class="sr-name">{{ p.name }}</span>
                <span class="sr-price">¥{{ p.price }}</span>
              </li>
            </ul>
          </div>
        </div>
      </transition>
    </header>

    <main class="home-main">
      <section class="hero-section">
        <div class="hero-text">
          <div class="badge">
            <span class="badge-dot" />
            <span>为下一代而设计</span>
          </div>
          <h1>像逛苹果官网一样，挑选你的下一件心动单品。</h1>
          <p>
            极简留白、大幅产品卡片与柔和光影，搭配轻盈的购物车与结算体验，专注于「好看好用」。
          </p>
          <div class="hero-actions">
            <button type="button" class="primary-button" @click="scrollToGrid">立即选购</button>
            <button type="button" class="secondary-button" @click="toggleCart">查看购物袋</button>
          </div>
        </div>
        <div class="hero-visual glass-panel">
          <div class="hero-device">
            <div class="device-notch" />
            <div class="device-screen">
              <div class="device-copy">Aurora · Inspired by Apple</div>
              <div class="device-glow" />
            </div>
          </div>
          <p class="hero-note">顶部菜单支持悬停展开；点搜索图标可全屏检索商品。</p>
        </div>
      </section>

      <section ref="gridSection" class="product-section">
        <header class="product-header">
          <h2>精选单品</h2>
          <p v-if="searchQuery.trim()" class="product-filter-tip">
            当前搜索「{{ searchQuery.trim() }}」· 共 {{ displayedProducts.length }} 件
          </p>
          <p v-else class="product-filter-tip muted">在顶部搜索栏输入关键字即可筛选下方商品。</p>
        </header>

        <TransitionGroup name="pgrid" tag="div" class="product-grid" appear>
          <article
            v-for="(product, index) in displayedProducts"
            :key="product.id"
            class="product-card glass-panel"
            :style="{ '--card-i': index }"
          >
            <div v-if="product.available" class="product-tag">现货供应</div>
            <div class="product-image">
              <div class="image-placeholder">{{ productLabel(product) }}</div>
            </div>
            <div class="product-body">
              <h3>{{ product.name }}</h3>
              <p class="product-desc">
                {{ product.description }}
              </p>
              <div class="product-footer">
                <div class="product-price">
                  <span>¥{{ product.price }}</span>
                </div>
                <button
                  type="button"
                  class="primary-button add-btn"
                  :class="{
                    'is-adding': isAddingProduct(product),
                    'is-added-flash': justAddedId === Number(product.id)
                  }"
                  :disabled="!product.available || isAddingProduct(product)"
                  @click.stop.prevent="addToCart(product)"
                >
                  {{
                    isAddingProduct(product)
                      ? '加入中…'
                      : !product.available
                        ? '暂时缺货'
                        : '加入购物袋'
                  }}
                </button>
              </div>
            </div>
          </article>
        </TransitionGroup>
      </section>
    </main>

    <transition name="toast-pop">
      <div v-if="toastMessage" class="cart-toast" :class="toastType">
        {{ toastMessage }}
      </div>
    </transition>

    <transition name="fade-slide">
      <aside v-if="cartOpen" class="cart-panel glass-panel">
        <header class="cart-header">
          <h3>你的购物袋</h3>
          <button type="button" class="secondary-button" @click="toggleCart">关闭</button>
        </header>
        <div v-if="cartItems.length" class="cart-items">
          <div v-for="item in cartItems" :key="item.productId" class="cart-item">
            <div class="cart-item-info">
              <div class="cart-item-name">{{ item.productName }}</div>
              <div class="cart-item-price">
                ¥{{ item.price }} ×
                <input
                  type="number"
                  min="1"
                  :value="item.quantity"
                  @change="onQuantityChange(item.productId, $event)"
                />
              </div>
            </div>
            <button type="button" class="secondary-button cart-remove" @click="removeItem(item.productId)">
              移除
            </button>
          </div>
        </div>
        <div v-else class="cart-empty">购物袋空空如也，去逛逛吧。</div>
        <footer class="cart-footer">
          <div class="cart-total">
            <span>预估总价</span>
            <strong>¥{{ cartTotalDisplay }}</strong>
          </div>
          <button
            type="button"
            class="primary-button"
            :disabled="!cartItems.length || checkingOut"
            @click="checkout"
          >
            {{ checkingOut ? '结算中…' : '结算' }}
          </button>
        </footer>
        <div v-if="checkoutMessage" class="cart-message">
          {{ checkoutMessage }}
        </div>
      </aside>
    </transition>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const router = useRouter();

const menuKeys = [
  { key: 'store', label: '商店' },
  { key: 'mac', label: 'Mac' },
  { key: 'iphone', label: 'iPhone' },
  { key: 'tv', label: 'Vision TV' },
  { key: 'support', label: '支持' }
];

const products = ref([]);
const cartItems = ref([]);
const cartOpen = ref(false);
const checkingOut = ref(false);
const checkoutMessage = ref('');
const gridSection = ref(null);

const openDropdown = ref(null);
let navCloseTimer = null;

const searchOpen = ref(false);
const searchQuery = ref('');
const searchInputRef = ref(null);

const addingProductId = ref(null);
const justAddedId = ref(null);
let justAddedTimer = null;

const toastMessage = ref('');
const toastType = ref('success');
let toastTimer = null;

const cartCount = computed(() => cartItems.value.reduce((sum, item) => sum + item.quantity, 0));

const cartTotalDisplay = computed(() =>
  cartItems.value.reduce((sum, i) => sum + Number(i.price) * i.quantity, 0).toFixed(2)
);

const displayedProducts = computed(() => {
  const q = searchQuery.value.trim().toLowerCase();
  if (!q) {
    return products.value;
  }
  return products.value.filter((p) => {
    const name = (p.name || '').toLowerCase();
    const desc = (p.description || '').toLowerCase();
    return name.includes(q) || desc.includes(q);
  });
});

const ensureAuthHeader = () => {
  const token = localStorage.getItem('token');
  if (token) {
    axios.defaults.headers.common.Authorization = `Bearer ${token}`;
  }
};

const showToast = (message, type = 'success') => {
  toastMessage.value = message;
  toastType.value = type;
  if (toastTimer) {
    clearTimeout(toastTimer);
  }
  toastTimer = setTimeout(() => {
    toastMessage.value = '';
    toastTimer = null;
  }, 2600);
};

const productLabel = (product) => {
  const name = product?.name;
  if (!name || typeof name !== 'string') {
    return '?';
  }
  return name.charAt(0);
};

const loadProducts = async () => {
  try {
    const { data } = await axios.get('/api/products');
    products.value = Array.isArray(data) ? data : [];
  } catch (e) {
    products.value = [];
    showToast('商品列表加载失败，请刷新重试。', 'error');
  }
};

const loadCart = async () => {
  try {
    ensureAuthHeader();
    const { data } = await axios.get('/api/cart');
    cartItems.value = data;
  } catch {
    // 未登录由路由守卫处理
  }
};

const openNav = (key) => {
  if (navCloseTimer) {
    clearTimeout(navCloseTimer);
    navCloseTimer = null;
  }
  openDropdown.value = key;
};

const scheduleNavClose = () => {
  if (navCloseTimer) {
    clearTimeout(navCloseTimer);
  }
  navCloseTimer = setTimeout(() => {
    openDropdown.value = null;
    navCloseTimer = null;
  }, 160);
};

const cancelNavClose = () => {
  if (navCloseTimer) {
    clearTimeout(navCloseTimer);
    navCloseTimer = null;
  }
};

const openSearch = () => {
  openDropdown.value = null;
  searchOpen.value = true;
  nextTick(() => searchInputRef.value?.focus());
};

const closeSearch = () => {
  searchOpen.value = false;
};

const filterHint = (keyword) => {
  searchQuery.value = keyword;
  openSearch();
  openDropdown.value = null;
  scrollToGrid();
};

const pickSearchProduct = (product) => {
  searchQuery.value = product.name;
  closeSearch();
  scrollToGrid();
  openDropdown.value = null;
};

const scrollToGridAndClose = () => {
  openDropdown.value = null;
  scrollToGrid();
};

const addToCart = async (product) => {
  if (!product?.available) {
    showToast('该商品暂不可购买。', 'error');
    return;
  }
  const productId = Number(product.id);
  if (!Number.isFinite(productId)) {
    showToast('商品数据异常，无法加入购物袋。', 'error');
    return;
  }

  ensureAuthHeader();
  if (!localStorage.getItem('token')) {
    router.push('/login');
    return;
  }

  addingProductId.value = productId;
  try {
    const { data } = await axios.post('/api/cart/items', {
      productId,
      quantity: 1
    });
    cartItems.value = Array.isArray(data) ? data : [];
    cartOpen.value = true;
    showToast(`已加入购物袋：${product.name || '商品'}`);

    if (justAddedTimer) {
      clearTimeout(justAddedTimer);
    }
    justAddedId.value = productId;
    justAddedTimer = setTimeout(() => {
      justAddedId.value = null;
      justAddedTimer = null;
    }, 900);
  } catch (e) {
    const status = e.response?.status;
    if (status === 401) {
      router.push('/login');
      return;
    }
    const body = e.response?.data;
    const msg =
      typeof body?.message === 'string'
        ? body.message
        : typeof body?.detail === 'string'
          ? body.detail
          : null;
    showToast(msg || '加入购物袋失败，请稍后重试。', 'error');
  } finally {
    addingProductId.value = null;
  }
};

const isAddingProduct = (product) => addingProductId.value === Number(product?.id);

const onQuantityChange = async (productId, event) => {
  const quantity = Number(event.target.value);
  ensureAuthHeader();
  const { data } = await axios.put(`/api/cart/items/${productId}`, {
    quantity
  });
  cartItems.value = data;
};

const removeItem = async (productId) => {
  ensureAuthHeader();
  const { data } = await axios.delete(`/api/cart/items/${productId}`);
  cartItems.value = data;
};

const checkout = async () => {
  checkingOut.value = true;
  checkoutMessage.value = '';
  ensureAuthHeader();
  try {
    const { data } = await axios.post('/api/cart/checkout');
    cartItems.value = [];
    if (data.orderId != null) {
      cartOpen.value = false;
      await router.push({
        path: '/checkout',
        query: { orderId: String(data.orderId) }
      });
    } else {
      checkoutMessage.value =
        Number(data.total) === 0 ? '购物袋为空，无法生成订单。' : '结算完成，但未生成订单。';
    }
  } catch (e) {
    checkoutMessage.value = e.response?.data?.message || '结算失败，请稍后重试。';
  } finally {
    checkingOut.value = false;
  }
};

const toggleCart = () => {
  cartOpen.value = !cartOpen.value;
};

const goCheckout = () => {
  openDropdown.value = null;
  router.push('/checkout');
};

const logout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('username');
  localStorage.removeItem('role');
  delete axios.defaults.headers.common.Authorization;
  router.push('/login');
};

const scrollToGrid = () => {
  if (gridSection.value) {
    gridSection.value.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
};

watch(searchOpen, (open) => {
  if (!open) {
    return;
  }
  nextTick(() => searchInputRef.value?.focus());
});

onMounted(async () => {
  ensureAuthHeader();
  await loadProducts();
  await loadCart();
});
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  position: relative;
  color: #f5f5f7;
  background: #000;
}

.apple-global-nav {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(22, 22, 23, 0.8);
  backdrop-filter: saturate(180%) blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.nav-container {
  max-width: 980px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 44px;
  padding: 0 max(16px, 4vw);
  gap: 1rem;
}

.nav-logo {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: -0.02em;
  color: #d6d6d6;
  text-decoration: none;
  transition: color 0.2s ease;
  flex-shrink: 0;
}

.nav-logo:hover {
  color: #fff;
}

.nav-menus {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.15rem;
  flex: 1;
  min-width: 0;
}

.nav-trigger {
  border: none;
  background: transparent;
  color: #d6d6d6;
  font-size: 12px;
  letter-spacing: -0.01em;
  padding: 0 10px;
  height: 44px;
  cursor: pointer;
  transition: color 0.2s ease;
  font-family: inherit;
}

.nav-trigger:hover,
.nav-trigger.active {
  color: #fff;
}

.nav-tools {
  display: flex;
  align-items: center;
  gap: 0.35rem;
  flex-shrink: 0;
}

.nav-search-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 999px;
  background: transparent;
  color: #d6d6d6;
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease;
}

.nav-search-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.08);
}

.nav-ghost-btn {
  border: none;
  background: transparent;
  color: #d6d6d6;
  font-size: 12px;
  padding: 0 8px;
  height: 36px;
  cursor: pointer;
  font-family: inherit;
  transition: color 0.2s ease;
}

.nav-ghost-btn:hover {
  color: #fff;
}

.nav-logout {
  padding: 0.35rem 0.85rem;
  font-size: 12px;
}

.dropdown-layer {
  position: absolute;
  left: 0;
  right: 0;
  top: 44px;
  padding: 28px max(16px, 6vw) 36px;
  background: rgba(22, 22, 23, 0.98);
  backdrop-filter: saturate(180%) blur(24px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.45);
  pointer-events: none;
}

.dropdown-inner {
  max-width: 980px;
  margin: 0 auto;
  display: flex;
  flex-wrap: wrap;
  gap: 2.5rem 4rem;
  pointer-events: auto;
}

.dropdown-col {
  min-width: 140px;
}

.dropdown-heading {
  margin: 0 0 12px;
  font-size: 12px;
  color: #86868b;
  font-weight: 400;
}

.dropdown-link {
  display: block;
  margin: 0 0 10px;
  font-size: 22px;
  font-weight: 600;
  letter-spacing: -0.02em;
  color: #e8e8ed;
  text-decoration: none;
  transition: color 0.15s ease;
}

.dropdown-link:hover {
  color: #fff;
}

.dropdown-link.muted {
  font-size: 13px;
  font-weight: 500;
  color: #a1a1a6;
}

.dropdown-link.muted:hover {
  color: #f5f5f7;
}

.nav-dd-enter-active,
.nav-dd-leave-active {
  transition:
    opacity 0.18s ease,
    transform 0.18s ease;
}

.nav-dd-enter-from,
.nav-dd-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}

.search-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}

.search-overlay-backdrop {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.52);
  backdrop-filter: blur(6px);
}

.search-panel {
  position: relative;
  z-index: 1;
  margin-top: 52px;
  padding: 0 max(16px, 5vw) 2rem;
}

.search-bar-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
  max-width: 680px;
  margin: 0 auto;
  padding: 12px 16px;
  border-radius: 12px;
  background: rgba(30, 30, 32, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.55);
}

.search-icon {
  flex-shrink: 0;
  color: #86868b;
}

.search-input {
  flex: 1;
  border: none;
  background: transparent;
  color: #f5f5f7;
  font-size: 17px;
  letter-spacing: -0.02em;
  outline: none;
  font-family: inherit;
}

.search-input::placeholder {
  color: #6e6e73;
}

.search-close {
  flex-shrink: 0;
  border: none;
  background: transparent;
  color: #2997ff;
  font-size: 16px;
  cursor: pointer;
  font-family: inherit;
}

.search-hint,
.search-empty {
  max-width: 680px;
  margin: 16px auto 0;
  font-size: 14px;
  color: #86868b;
  text-align: center;
}

.search-results {
  list-style: none;
  max-width: 680px;
  margin: 12px auto 0;
  padding: 0;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(20, 20, 22, 0.92);
}

.search-result-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 16px;
  font-size: 14px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  transition: background 0.12s ease;
}

.search-result-row:last-child {
  border-bottom: none;
}

.search-result-row:hover {
  background: rgba(255, 255, 255, 0.06);
}

.sr-name {
  color: #f5f5f7;
}

.sr-price {
  color: #a1a1a6;
  font-size: 13px;
}

.search-sheet-enter-active,
.search-sheet-leave-active {
  transition: opacity 0.2s ease;
}

.search-sheet-enter-from,
.search-sheet-leave-to {
  opacity: 0;
}

.cart-pill {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  padding: 0.3rem 0.75rem;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  font-size: 12px;
  color: #e8e8ed;
  cursor: pointer;
  transition: background 0.2s ease;
}

.cart-pill:hover {
  background: rgba(255, 255, 255, 0.12);
}

.cart-count {
  min-width: 1.15rem;
  height: 1.15rem;
  border-radius: 999px;
  background: linear-gradient(135deg, #2997ff, #30d158);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 700;
}

.home-main {
  padding: 5vh max(16px, 6vw) 10vh;
  display: flex;
  flex-direction: column;
  gap: 5rem;
  background: radial-gradient(ellipse 120% 80% at 50% -20%, #1d1d1f 0%, #000 55%);
}

.hero-section {
  display: grid;
  grid-template-columns: minmax(0, 3fr) minmax(0, 2.5fr);
  gap: 3.5rem;
  align-items: center;
}

.hero-text h1 {
  font-size: clamp(2.4rem, 3.1vw, 3.2rem);
  letter-spacing: -0.04em;
  margin: 1.6rem 0 1rem;
  font-weight: 600;
}

.hero-text p {
  max-width: 34rem;
  color: #a1a1a6;
  font-size: 1rem;
  line-height: 1.5;
}

.hero-actions {
  margin-top: 2rem;
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.hero-visual {
  padding: 1.8rem;
  display: flex;
  flex-direction: column;
  gap: 1.4rem;
}

.hero-device {
  border-radius: 40px;
  padding: 0.9rem;
  background: radial-gradient(circle at top, #2d2d2f, #0d0d0d);
  border: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.device-notch {
  width: 40%;
  height: 8px;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.6);
  margin-bottom: 0.5rem;
}

.device-screen {
  width: 100%;
  aspect-ratio: 9 / 16;
  border-radius: 32px;
  background:
    radial-gradient(circle at 20% 0, #2997ff, transparent 55%),
    radial-gradient(circle at 80% 100%, #ff375f, transparent 60%),
    radial-gradient(circle at 0 70%, #30d158, transparent 70%),
    #0d0d0d;
  position: relative;
  overflow: hidden;
}

.device-copy {
  position: absolute;
  left: 10%;
  bottom: 14%;
  color: #e8e8ed;
  font-size: 0.9rem;
  font-weight: 500;
}

.device-glow {
  position: absolute;
  inset: 22% 18%;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 0 40px rgba(41, 151, 255, 0.35);
}

.hero-note {
  margin: 0;
  font-size: 0.85rem;
  color: #6e6e73;
}

.product-section {
  display: flex;
  flex-direction: column;
  gap: 1.8rem;
}

.product-header h2 {
  font-size: 1.5rem;
  margin: 0 0 0.35rem;
  font-weight: 600;
}

.product-filter-tip {
  margin: 0;
  font-size: 0.9rem;
  color: #2997ff;
}

.product-filter-tip.muted {
  color: #6e6e73;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.8rem;
  position: relative;
}

/* TransitionGroup：列表进入 / 重排 */
.pgrid-enter-active {
  transition:
    opacity 0.48s cubic-bezier(0.22, 1, 0.36, 1),
    transform 0.48s cubic-bezier(0.22, 1, 0.36, 1);
  transition-delay: calc(min(var(--card-i, 0), 20) * 0.042s);
}

.pgrid-enter-from {
  opacity: 0;
  transform: translateY(28px) scale(0.96);
}

.pgrid-move {
  transition: transform 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

.product-card {
  padding: 1.5rem 1.6rem 1.4rem;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.08);
  transition:
    transform 0.4s cubic-bezier(0.22, 1, 0.36, 1),
    box-shadow 0.4s ease,
    border-color 0.35s ease;
  will-change: transform;
}

.product-card::before {
  content: '';
  position: absolute;
  inset: -40% -60%;
  background: linear-gradient(
    105deg,
    transparent 40%,
    rgba(255, 255, 255, 0.07) 48%,
    rgba(255, 255, 255, 0.12) 50%,
    rgba(255, 255, 255, 0.07) 52%,
    transparent 60%
  );
  transform: translateX(-100%) rotate(8deg);
  transition: transform 0.85s ease;
  pointer-events: none;
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow:
    0 28px 60px rgba(0, 0, 0, 0.55),
    0 0 0 1px rgba(41, 151, 255, 0.22);
  border-color: rgba(41, 151, 255, 0.28);
}

.product-card:hover::before {
  transform: translateX(120%) rotate(8deg);
}

.product-card:hover .image-placeholder {
  transform: scale(1.06);
}

.add-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  filter: grayscale(0.35);
}

.add-btn.is-adding {
  opacity: 0.85;
  cursor: wait;
}

.add-btn.is-added-flash {
  animation: add-pulse 0.85s ease;
}

@keyframes add-pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(48, 209, 88, 0.55);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(48, 209, 88, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(48, 209, 88, 0);
  }
}

.cart-toast {
  position: fixed;
  bottom: calc(1.5rem + env(safe-area-inset-bottom, 0px));
  left: 50%;
  transform: translateX(-50%);
  z-index: 120;
  max-width: min(420px, 92vw);
  padding: 0.65rem 1.25rem;
  border-radius: 999px;
  font-size: 0.88rem;
  font-weight: 500;
  text-align: center;
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.45);
  pointer-events: none;
}

.cart-toast.success {
  background: rgba(30, 30, 32, 0.95);
  color: #e8e8ed;
  border: 1px solid rgba(48, 209, 88, 0.45);
}

.cart-toast.error {
  background: rgba(45, 20, 22, 0.95);
  color: #fecaca;
  border: 1px solid rgba(248, 113, 113, 0.45);
}

.toast-pop-enter-active,
.toast-pop-leave-active {
  transition:
    opacity 0.25s ease,
    transform 0.25s ease;
}

.toast-pop-enter-from,
.toast-pop-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(12px);
}

.product-tag {
  position: absolute;
  top: 1.2rem;
  left: 1.4rem;
  padding: 0.2rem 0.7rem;
  border-radius: 999px;
  background: rgba(48, 209, 88, 0.15);
  border: 1px solid rgba(48, 209, 88, 0.45);
  color: #b4f5c8;
  font-size: 0.7rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.product-image {
  margin-top: 1.8rem;
  display: flex;
  justify-content: center;
}

.image-placeholder {
  width: 140px;
  height: 140px;
  border-radius: 36px;
  background: radial-gradient(circle at 30% 20%, #f5f5f7, #3a3a3c);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.4rem;
  font-weight: 600;
  color: #1d1d1f;
  box-shadow: 0 26px 80px rgba(0, 0, 0, 0.65);
  transition: transform 0.45s cubic-bezier(0.22, 1, 0.36, 1);
}

.product-body {
  margin-top: 1.6rem;
}

.product-body h3 {
  margin: 0 0 0.6rem;
  font-size: 1.1rem;
  font-weight: 600;
}

.product-desc {
  margin: 0;
  font-size: 0.9rem;
  color: #86868b;
  line-height: 1.45;
}

.product-footer {
  margin-top: 1.4rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}

.product-price span {
  font-size: 1.05rem;
  font-weight: 600;
}

.add-btn {
  padding-inline: 1.4rem;
}

.cart-panel {
  position: fixed;
  right: 1.5rem;
  bottom: 1.5rem;
  width: min(360px, 90vw);
  padding: 1.6rem 1.5rem 1.3rem;
  z-index: 80;
}

.cart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 1rem;
}

.cart-items {
  max-height: 260px;
  overflow-y: auto;
  margin-bottom: 1rem;
  padding-right: 0.3rem;
}

.cart-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  padding: 0.5rem 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.cart-item:last-child {
  border-bottom: none;
}

.cart-item-info {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
  font-size: 0.9rem;
}

.cart-item-name {
  font-weight: 500;
}

.cart-item-price {
  color: #86868b;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.cart-item-price input {
  width: 3.2rem;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.15);
  background: rgba(30, 30, 32, 0.9);
  color: #f5f5f7;
  padding: 0.15rem 0.45rem;
  font-size: 0.82rem;
}

.cart-remove {
  font-size: 0.75rem;
  padding-inline: 0.9rem;
}

.cart-empty {
  margin: 1.2rem 0;
  font-size: 0.9rem;
  color: #86868b;
}

.cart-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.cart-total {
  display: flex;
  flex-direction: column;
  gap: 0.1rem;
  font-size: 0.85rem;
  color: #86868b;
}

.cart-total strong {
  font-size: 1.1rem;
  color: #f5f5f7;
}

.cart-message {
  margin-top: 0.8rem;
  font-size: 0.85rem;
  color: #86efac;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.18s ease-out;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(8px);
}

.badge {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.25rem 0.75rem;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: #d6d6d6;
  font-size: 0.75rem;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.badge-dot {
  width: 0.5rem;
  height: 0.5rem;
  border-radius: 999px;
  background: radial-gradient(circle at 30% 30%, #2997ff, #30d158);
  box-shadow: 0 0 0 4px rgba(41, 151, 255, 0.25);
}

@media (max-width: 1024px) {
  .hero-section {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 900px) {
  .nav-menus {
    display: none;
  }
}

@media (max-width: 768px) {
  .home-main {
    padding-inline: 1.25rem;
  }
}
</style>
