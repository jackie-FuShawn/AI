<template>
  <div class="login-page">
    <header class="nav">
      <div class="nav-logo">Aurora Store</div>
      <div class="nav-links">
        <span>商店</span>
        <span>Mac</span>
        <span>iPhone</span>
        <span>Watch</span>
      </div>
    </header>

    <main class="login-main">
      <section class="hero-copy">
        <div class="badge">
          <span class="badge-dot" />
          <span>极简·沉浸·专注</span>
        </div>
        <h1>登录，开启你的下一件心动好物。</h1>
        <p>使用体验账号即可进入商城首页，浏览类似苹果官网风格的商品卡片与结算动效。</p>
        <div class="demo-accounts">
          <span>体验账号：</span>
          <code>admin / password</code>
          <code>user / password</code>
        </div>
      </section>

      <section class="login-panel glass-panel">
        <h2>登录 Aurora 账户</h2>
        <form @submit.prevent="onSubmit">
          <label class="field">
            <span>用户名</span>
            <input
              v-model="form.username"
              type="text"
              placeholder="admin 或 user"
              required
            />
          </label>
          <label class="field">
            <span>密码</span>
            <input
              v-model="form.password"
              type="password"
              placeholder="password"
              required
            />
          </label>

          <div class="error" v-if="error">
            {{ error }}
          </div>

          <button class="primary-button submit-btn" type="submit" :disabled="loading">
            {{ loading ? '登录中…' : '登录' }}
          </button>
        </form>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();

const form = reactive({
  username: '',
  password: ''
});

const loading = ref(false);
const error = ref('');

const onSubmit = async () => {
  loading.value = true;
  error.value = '';
  try {
    const { data } = await axios.post('/api/auth/login', {
      username: form.username,
      password: form.password
    });
    localStorage.setItem('token', data.token);
    localStorage.setItem('username', data.username);
    localStorage.setItem('role', data.role);
    axios.defaults.headers.common.Authorization = `Bearer ${data.token}`;
    router.push('/home');
  } catch (e) {
    error.value = e.response?.data?.message || '登录失败，请检查用户名或密码。';
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  color: #e5e7eb;
}

.nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.75rem 4vw;
  color: #e5e7eb;
  font-size: 0.9rem;
  backdrop-filter: blur(20px);
}

.nav-logo {
  font-weight: 600;
  letter-spacing: 0.08em;
}

.nav-links {
  display: flex;
  gap: 1.5rem;
  opacity: 0.8;
}

.nav-links span {
  cursor: default;
}

.login-main {
  flex: 1;
  display: grid;
  grid-template-columns: minmax(0, 3fr) minmax(0, 2.4fr);
  align-items: center;
  gap: 4rem;
  padding: 6vh 6vw 10vh;
}

.hero-copy h1 {
  font-size: clamp(2.4rem, 3vw, 3.2rem);
  font-weight: 650;
  letter-spacing: -0.04em;
  margin: 1.5rem 0 1rem;
}

.hero-copy p {
  max-width: 32rem;
  color: #e5e7eb;
  opacity: 0.85;
  font-size: 0.98rem;
}

.demo-accounts {
  margin-top: 1.5rem;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.75rem;
  font-size: 0.9rem;
  color: #9ca3af;
}

.demo-accounts code {
  padding: 0.25rem 0.7rem;
  border-radius: 999px;
  border: 1px solid rgba(148, 163, 184, 0.5);
  background: rgba(15, 23, 42, 0.8);
}

.login-panel {
  padding: 2.4rem 2.4rem 2.6rem;
}

.login-panel h2 {
  margin-top: 0;
  margin-bottom: 1.8rem;
  font-size: 1.4rem;
  font-weight: 600;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  margin-bottom: 1.25rem;
  font-size: 0.9rem;
}

.field span {
  color: #9ca3af;
}

input {
  border-radius: 999px;
  border: 1px solid rgba(148, 163, 184, 0.5);
  background: rgba(15, 23, 42, 0.8);
  padding: 0.6rem 0.95rem;
  color: #e5e7eb;
  outline: none;
  font-size: 0.9rem;
  transition:
    border-color 0.15s ease,
    background 0.15s ease,
    box-shadow 0.15s ease;
}

input:focus {
  border-color: rgba(248, 250, 252, 0.8);
  box-shadow: 0 0 0 1px rgba(248, 250, 252, 0.6);
  background: rgba(15, 23, 42, 0.95);
}

.error {
  margin: 0.4rem 0 0.6rem;
  font-size: 0.85rem;
  color: #fecaca;
}

.submit-btn {
  width: 100%;
  margin-top: 0.5rem;
}

@media (max-width: 960px) {
  .login-main {
    grid-template-columns: minmax(0, 1fr);
    gap: 2.5rem;
    padding-top: 4vh;
  }

  .login-panel {
    order: -1;
  }
}
</style>

