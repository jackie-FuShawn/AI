<template>
  <div class="checkout-page">
    <header class="checkout-nav">
      <router-link class="nav-back" to="/home">商店</router-link>
      <span class="nav-title">订单与调查</span>
      <router-link class="nav-link" to="/home">返回首页</router-link>
    </header>

    <main class="checkout-main">
      <section v-if="highlightOrder" class="success-banner glass-panel">
        <p class="success-label">结算完成</p>
        <h2>感谢您的购买</h2>
        <p class="success-meta">
          订单号 <strong>#{{ highlightOrder.id }}</strong> · 金额
          <strong>¥{{ highlightOrder.total }}</strong>
        </p>
      </section>

      <section class="survey-section glass-panel">
        <header class="survey-header">
          <h2>客户体验调查</h2>
          <p>请分享您对本次购物流程与商品的看法，帮助我们做得更好。</p>
        </header>

        <label class="field-label">选择订单</label>
        <select v-model.number="selectedOrderId" class="order-select" :disabled="!orders.length">
          <option v-if="!orders.length" :value="null">暂无历史订单</option>
          <option v-for="o in orders" v-else :key="o.id" :value="o.id">
            #{{ o.id }} · ¥{{ o.total }} · {{ formatTime(o.createdAt) }}
            {{ o.surveySubmitted ? '（已反馈）' : '' }}
          </option>
        </select>

        <template v-if="selectedOrder && !selectedOrder.surveySubmitted">
          <label class="field-label">整体购物体验</label>
          <textarea
            v-model="shoppingExperience"
            class="survey-textarea"
            rows="4"
            maxlength="2000"
            placeholder="例如：页面是否清晰、结算是否顺畅、客服与指引是否满意等"
          />

          <label class="field-label">商品与产品体验</label>
          <textarea
            v-model="productExperience"
            class="survey-textarea"
            rows="4"
            maxlength="2000"
            placeholder="例如：商品描述是否准确、品质是否符合预期、是否愿意再次购买等"
          />

          <p v-if="surveyError" class="survey-error">{{ surveyError }}</p>

          <button
            class="primary-button survey-submit"
            type="button"
            :disabled="surveySubmitting"
            @click="submitSurvey"
          >
            {{ surveySubmitting ? '提交中…' : '提交反馈' }}
          </button>
        </template>

        <p v-else-if="selectedOrder && selectedOrder.surveySubmitted" class="survey-done">
          该订单已提交过调查，感谢你的宝贵意见。
        </p>
      </section>

      <section class="history-section">
        <h2>历史结算记录</h2>
        <p class="history-intro">以下为当前账号下的全部结算订单。</p>

        <div v-if="loading" class="history-loading">加载中…</div>
        <div v-else-if="!orders.length" class="history-empty">暂无结算记录，去商店逛逛吧。</div>
        <ul v-else class="order-list">
          <li v-for="o in orders" :key="o.id" class="order-card glass-panel">
            <div class="order-card-head">
              <span class="order-id">订单 #{{ o.id }}</span>
              <span class="order-time">{{ formatTime(o.createdAt) }}</span>
              <span class="order-total">¥{{ o.total }}</span>
            </div>
            <ul class="order-lines">
              <li v-for="line in o.items" :key="line.productId + '-' + line.quantity">
                {{ line.productName }} × {{ line.quantity }} · ¥{{ line.price }}
              </li>
            </ul>
            <div v-if="o.surveySubmitted" class="survey-summary">
              <p><span>购物感受</span>{{ o.shoppingExperience }}</p>
              <p><span>产品感受</span>{{ o.productExperience }}</p>
            </div>
            <div v-else class="survey-pending">尚未填写体验调查</div>
          </li>
        </ul>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';

const route = useRoute();

const orders = ref([]);
const loading = ref(true);
const selectedOrderId = ref(null);
const shoppingExperience = ref('');
const productExperience = ref('');
const surveyError = ref('');
const surveySubmitting = ref(false);

const highlightOrder = computed(() => {
  const id = route.query.orderId ? Number(route.query.orderId) : null;
  if (!id || !orders.value.length) {
    return null;
  }
  return orders.value.find((o) => o.id === id) ?? null;
});

const selectedOrder = computed(() => {
  if (selectedOrderId.value == null) {
    return null;
  }
  return orders.value.find((o) => o.id === selectedOrderId.value) ?? null;
});

const ensureAuthHeader = () => {
  const token = localStorage.getItem('token');
  if (token) {
    axios.defaults.headers.common.Authorization = `Bearer ${token}`;
  }
};

const formatTime = (iso) => {
  if (!iso) {
    return '';
  }
  const d = new Date(iso);
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

const loadHistory = async () => {
  loading.value = true;
  ensureAuthHeader();
  try {
    const { data } = await axios.get('/api/checkout/history');
    orders.value = data;
    syncSelectionFromRoute();
  } finally {
    loading.value = false;
  }
};

const syncSelectionFromRoute = () => {
  const qid = route.query.orderId ? Number(route.query.orderId) : null;
  if (qid && orders.value.some((o) => o.id === qid)) {
    selectedOrderId.value = qid;
    return;
  }
  const firstPending = orders.value.find((o) => !o.surveySubmitted);
  selectedOrderId.value = firstPending ? firstPending.id : orders.value[0]?.id ?? null;
};

watch(
  () => route.query.orderId,
  () => syncSelectionFromRoute()
);

watch(selectedOrder, () => {
  shoppingExperience.value = '';
  productExperience.value = '';
  surveyError.value = '';
});

const submitSurvey = async () => {
  surveyError.value = '';
  if (!selectedOrderId.value) {
    surveyError.value = '请先选择一笔订单。';
    return;
  }
  surveySubmitting.value = true;
  ensureAuthHeader();
  try {
    await axios.post(`/api/checkout/orders/${selectedOrderId.value}/survey`, {
      shoppingExperience: shoppingExperience.value.trim(),
      productExperience: productExperience.value.trim()
    });
    shoppingExperience.value = '';
    productExperience.value = '';
    await loadHistory();
  } catch (e) {
    const body = e.response?.data;
    const msg = typeof body?.message === 'string' ? body.message : body?.detail;
    surveyError.value = typeof msg === 'string' ? msg : '提交失败，请稍后再试。';
  } finally {
    surveySubmitting.value = false;
  }
};

onMounted(() => {
  loadHistory();
});
</script>

<style scoped>
.checkout-page {
  min-height: 100vh;
  color: #f5f5f7;
  background: #000;
}

.checkout-nav {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 2rem;
  height: 48px;
  padding: 0 4vw;
  font-size: 12px;
  letter-spacing: -0.01em;
  background: rgba(22, 22, 23, 0.72);
  backdrop-filter: saturate(180%) blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.nav-back,
.nav-link {
  position: absolute;
  color: #d6d6d6;
  text-decoration: none;
  transition: color 0.2s;
}

.nav-back:hover,
.nav-link:hover {
  color: #fff;
}

.nav-back {
  left: max(16px, 4vw);
}

.nav-link {
  right: max(16px, 4vw);
}

.nav-title {
  font-weight: 600;
  color: #f5f5f7;
}

.checkout-main {
  max-width: 900px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 4rem;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.success-banner {
  padding: 1.75rem 1.5rem;
  text-align: center;
}

.success-label {
  margin: 0 0 0.35rem;
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.12em;
  color: #86868b;
}

.success-banner h2 {
  margin: 0 0 0.5rem;
  font-size: 1.75rem;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.success-meta {
  margin: 0;
  font-size: 0.95rem;
  color: #a1a1a6;
}

.survey-section {
  padding: 1.75rem 1.5rem 2rem;
}

.survey-header h2 {
  margin: 0 0 0.35rem;
  font-size: 1.35rem;
  font-weight: 600;
}

.survey-header p {
  margin: 0 0 1.25rem;
  font-size: 0.9rem;
  color: #a1a1a6;
}

.field-label {
  display: block;
  margin-bottom: 0.35rem;
  font-size: 0.8rem;
  color: #86868b;
}

.order-select {
  width: 100%;
  margin-bottom: 1.25rem;
  padding: 0.65rem 0.85rem;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  background: rgba(30, 30, 32, 0.9);
  color: #f5f5f7;
  font-size: 0.9rem;
}

.survey-textarea {
  width: 100%;
  margin-bottom: 1rem;
  padding: 0.75rem 0.9rem;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  background: rgba(20, 20, 22, 0.95);
  color: #f5f5f7;
  font-size: 0.9rem;
  line-height: 1.5;
  resize: vertical;
  font-family: inherit;
}

.survey-textarea:focus {
  outline: none;
  border-color: rgba(99, 102, 241, 0.6);
  box-shadow: 0 0 0 1px rgba(99, 102, 241, 0.35);
}

.survey-error {
  margin: 0 0 0.75rem;
  font-size: 0.85rem;
  color: #fecaca;
}

.survey-submit {
  margin-top: 0.25rem;
}

.survey-done {
  margin: 0;
  font-size: 0.9rem;
  color: #86efac;
}

.history-section h2 {
  margin: 0 0 0.35rem;
  font-size: 1.25rem;
  font-weight: 600;
}

.history-intro {
  margin: 0 0 1.25rem;
  font-size: 0.88rem;
  color: #a1a1a6;
}

.history-loading,
.history-empty {
  font-size: 0.9rem;
  color: #86868b;
}

.order-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.order-card {
  padding: 1.25rem 1.35rem;
}

.order-card-head {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 0.75rem 1.25rem;
  margin-bottom: 0.75rem;
  font-size: 0.9rem;
}

.order-id {
  font-weight: 600;
}

.order-time {
  color: #86868b;
  font-size: 0.85rem;
}

.order-total {
  margin-left: auto;
  font-weight: 600;
  font-size: 1rem;
}

.order-lines {
  margin: 0;
  padding-left: 1.1rem;
  font-size: 0.85rem;
  color: #c7c7cc;
  line-height: 1.6;
}

.survey-summary {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  font-size: 0.85rem;
  color: #d1d1d6;
}

.survey-summary p {
  margin: 0.35rem 0 0;
}

.survey-summary span {
  display: block;
  font-size: 0.72rem;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: #86868b;
  margin-bottom: 0.2rem;
}

.survey-pending {
  margin-top: 0.75rem;
  font-size: 0.8rem;
  color: #fbbf24;
}
</style>
