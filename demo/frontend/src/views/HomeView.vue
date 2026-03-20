<template>
  <div class="home-page">
    <header class="home-nav">
      <div class="home-logo">Aurora Store</div>
      <nav class="home-links">
        <span>商品</span>
        <span>探索</span>
        <span>支持</span>
      </nav>
      <div class="home-actions">
        <div class="cart-pill" @click="toggleCart">
          <span>购物袋</span>
          <span class="cart-count" v-if="cartCount">{{ cartCount }}</span>
        </div>
        <button class="secondary-button" @click="logout">退出</button>
      </div>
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
            <button class="primary-button" @click="scrollToGrid">立即选购</button>
            <button class="secondary-button" @click="toggleCart">查看购物袋</button>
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
          <p class="hero-note">登录使用内存 Token 鉴权，无需真实账号，即可体验完整购物流程。</p>
        </div>
      </section>

      <section ref="gridSection" class="product-section">
        <header class="product-header">
          <h2>精选单品</h2>
          <p>商品数据来源后端接口，前端采用卡片瀑布式布局，主打干净与层次感。</p>
        </header>

        <div class="product-grid">
          <article
            v-for="product in products"
            :key="product.id"
            class="product-card glass-panel"
          >
            <div class="product-tag" v-if="product.available">现货供应</div>
            <div class="product-image">
              <div class="image-placeholder">{{ product.name[0] }}</div>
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
                  class="primary-button add-btn"
                  @click="addToCart(product)"
                >
                  加入购物袋
                </button>
              </div>
            </div>
          </article>
        </div>
      </section>
    </main>

    <transition name="fade-slide">
      <aside v-if="cartOpen" class="cart-panel glass-panel">
        <header class="cart-header">
          <h3>你的购物袋</h3>
          <button class="secondary-button" @click="toggleCart">关闭</button>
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
            <button class="secondary-button cart-remove" @click="removeItem(item.productId)">
              移除
            </button>
          </div>
        </div>
        <div v-else class="cart-empty">购物袋空空如也，去逛逛吧。</div>
        <footer class="cart-footer">
          <div class="cart-total">
            <span>预估总价</span>
            <strong>¥{{ total }}</strong>
          </div>
          <button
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
import { onMounted, reactive, ref, computed } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const router = useRouter();

const products = ref([]);
const cartItems = ref([]);
const cartOpen = ref(false);
const total = ref(0);
const checkingOut = ref(false);
const checkoutMessage = ref('');
const gridSection = ref(null);

const cartCount = computed(() =>
  cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
);

const ensureAuthHeader = () => {
  const token = localStorage.getItem('token');
  if (token) {
    axios.defaults.headers.common.Authorization = `Bearer ${token}`;
  }
};

const loadProducts = async () => {
  const { data } = await axios.get('/api/products');
  products.value = data;
};

const loadCart = async () => {
  try {
    ensureAuthHeader();
    const { data } = await axios.get('/api/cart');
    cartItems.value = data;
    total.value = data.reduce(
      (sum, i) => sum + Number(i.price) * i.quantity,
      0
    );
  } catch {
    // 未登录或 token 失效会在路由守卫中被拦截
  }
};

const addToCart = async (product) => {
  ensureAuthHeader();
  try {
    const { data } = await axios.post('/api/cart/items', {
      productId: product.id,
      quantity: 1
    });
    cartItems.value = data;
    total.value = data.reduce(
      (sum, i) => sum + Number(i.price) * i.quantity,
      0
    );
    cartOpen.value = true;
  } catch (e) {
    if (e.response?.status === 401) {
      router.push('/login');
    }
  }
};

const onQuantityChange = async (productId, event) => {
  const quantity = Number(event.target.value);
  ensureAuthHeader();
  const { data } = await axios.put(`/api/cart/items/${productId}`, {
    quantity
  });
  cartItems.value = data;
  total.value = data.reduce(
    (sum, i) => sum + Number(i.price) * i.quantity,
    0
  );
};

const removeItem = async (productId) => {
  ensureAuthHeader();
  const { data } = await axios.delete(`/api/cart/items/${productId}`);
  cartItems.value = data;
  total.value = data.reduce(
    (sum, i) => sum + Number(i.price) * i.quantity,
    0
  );
};

const checkout = async () => {
  checkingOut.value = true;
  checkoutMessage.value = '';
  ensureAuthHeader();
  try {
    const { data } = await axios.post('/api/cart/checkout');
    total.value = Number(data.total);
    checkoutMessage.value = `${data.message} 共计 ¥${total.value}`;
    cartItems.value = [];
  } finally {
    checkingOut.value = false;
  }
};

const toggleCart = () => {
  cartOpen.value = !cartOpen.value;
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
  color: #f9fafb;
}

.home-nav {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.75rem 4vw;
  backdrop-filter: blur(18px);
  background: radial-gradient(circle at top, rgba(15, 23, 42, 0.9), rgba(15, 23, 42, 0.75));
  border-bottom: 1px solid rgba(15, 23, 42, 0.8);
}

.home-logo {
  font-weight: 600;
  letter-spacing: 0.08em;
}

.home-links {
  display: flex;
  gap: 1.75rem;
  font-size: 0.9rem;
  opacity: 0.85;
}

.home-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.cart-pill {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.35rem 0.9rem;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.9);
  border: 1px solid rgba(148, 163, 184, 0.5);
  font-size: 0.85rem;
  cursor: pointer;
}

.cart-count {
  min-width: 1.25rem;
  height: 1.25rem;
  border-radius: 999px;
  background: linear-gradient(135deg, #f97316, #facc15);
  color: #020617;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 600;
}

.home-main {
  padding: 5vh 6vw 10vh;
  display: flex;
  flex-direction: column;
  gap: 5rem;
}

.hero-section {
  display: grid;
  grid-template-columns: minmax(0, 3fr) minmax(0, 2.5fr);
  gap: 3.5rem;
  align-items: center;
}

.hero-text h1 {
  font-size: clamp(2.5rem, 3.1vw, 3.3rem);
  letter-spacing: -0.04em;
  margin: 1.6rem 0 1rem;
}

.hero-text p {
  max-width: 34rem;
  color: #e5e7eb;
  opacity: 0.85;
  font-size: 0.98rem;
}

.hero-actions {
  margin-top: 2rem;
  display: flex;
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
  background: radial-gradient(circle at top, #0f172a, #020617);
  border: 1px solid rgba(148, 163, 184, 0.3);
  display: flex;
  flex-direction: column;
  align-items: center;
}

.device-notch {
  width: 40%;
  height: 8px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.9);
  margin-bottom: 0.5rem;
}

.device-screen {
  width: 100%;
  aspect-ratio: 9 / 16;
  border-radius: 32px;
  background: radial-gradient(circle at 20% 0, #4f46e5, transparent 55%),
    radial-gradient(circle at 80% 100%, #f97316, transparent 60%),
    radial-gradient(circle at 0 70%, #22c55e, transparent 70%),
    #020617;
  position: relative;
  overflow: hidden;
}

.device-copy {
  position: absolute;
  left: 10%;
  bottom: 14%;
  color: #e5e7eb;
  font-size: 0.9rem;
  font-weight: 500;
}

.device-glow {
  position: absolute;
  inset: 22% 18%;
  border-radius: 999px;
  border: 1px solid rgba(248, 250, 252, 0.4);
  box-shadow:
    0 0 40px rgba(248, 250, 252, 0.5),
    0 0 0 1px rgba(15, 23, 42, 0.5);
}

.hero-note {
  margin: 0;
  font-size: 0.85rem;
  color: #9ca3af;
}

.product-section {
  display: flex;
  flex-direction: column;
  gap: 1.8rem;
}

.product-header h2 {
  font-size: 1.5rem;
  margin: 0 0 0.4rem;
}

.product-header p {
  margin: 0;
  color: #9ca3af;
  font-size: 0.9rem;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.8rem;
}

.product-card {
  padding: 1.5rem 1.6rem 1.4rem;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

.product-tag {
  position: absolute;
  top: 1.2rem;
  left: 1.4rem;
  padding: 0.2rem 0.7rem;
  border-radius: 999px;
  background: rgba(34, 197, 94, 0.12);
  border: 1px solid rgba(34, 197, 94, 0.45);
  color: #bbf7d0;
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
  background: radial-gradient(circle at 30% 20%, #f9fafb, #1f2937);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.4rem;
  font-weight: 600;
  color: #020617;
  box-shadow:
    0 26px 80px rgba(15, 23, 42, 0.9),
    0 0 0 1px rgba(148, 163, 184, 0.6);
}

.product-body {
  margin-top: 1.6rem;
}

.product-body h3 {
  margin: 0 0 0.6rem;
  font-size: 1.1rem;
}

.product-desc {
  margin: 0;
  font-size: 0.9rem;
  color: #9ca3af;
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
  z-index: 30;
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
  border-bottom: 1px solid rgba(30, 64, 175, 0.4);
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
  color: #9ca3af;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.cart-item-price input {
  width: 3.2rem;
  border-radius: 999px;
  border: 1px solid rgba(148, 163, 184, 0.5);
  background: rgba(15, 23, 42, 0.8);
  color: #e5e7eb;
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
  color: #9ca3af;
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
  color: #9ca3af;
}

.cart-total strong {
  font-size: 1.1rem;
  color: #e5e7eb;
}

.cart-message {
  margin-top: 0.8rem;
  font-size: 0.85rem;
  color: #bbf7d0;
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

@media (max-width: 1024px) {
  .hero-section {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 768px) {
  .home-nav {
    padding-inline: 1.5rem;
  }

  .home-links {
    display: none;
  }

  .home-main {
    padding-inline: 1.5rem;
  }
}
</style>

