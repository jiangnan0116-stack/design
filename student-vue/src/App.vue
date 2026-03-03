<template>
  <div id="app">
    <!-- 导航栏 -->
    <nav v-if="isLoggedIn" class="navbar">
      <div class="nav-container">
        <div class="nav-brand">
          <div class="brand-icon">🎓</div>
          <h1 class="brand-name">学生管理系统</h1>
        </div>
        <div class="nav-content">
          <ul class="nav-menu">
            <li class="nav-item">
              <router-link 
                to="/students" 
                :class="['nav-link', $route.path === '/students' ? 'active' : '']"
              >
                <span class="nav-icon">👨‍🎓</span>
                <span class="nav-text">学生管理</span>
              </router-link>
            </li>
            <li class="nav-item">
              <router-link 
                to="/classes" 
                :class="['nav-link', $route.path === '/classes' ? 'active' : '']"
              >
                <span class="nav-icon">🏫</span>
                <span class="nav-text">班级管理</span>
              </router-link>
            </li>
            <li class="nav-item">
              <router-link 
                to="/majors" 
                :class="['nav-link', $route.path === '/majors' ? 'active' : '']"
              >
                <span class="nav-icon">📚</span>
                <span class="nav-text">专业管理</span>
              </router-link>
            </li>
            <li class="nav-item">
              <router-link 
                to="/courses" 
                :class="['nav-link', $route.path === '/courses' ? 'active' : '']"
              >
                <span class="nav-icon">🧭</span>
                <span class="nav-text">课程管理</span>
              </router-link>
            </li>
            <li class="nav-item">
              <router-link 
                to="/scores" 
                :class="['nav-link', $route.path === '/scores' ? 'active' : '']"
              >
                <span class="nav-icon">🧮</span>
                <span class="nav-text">成绩管理</span>
              </router-link>
            </li>
            <li v-if="role === 'ADMIN'" class="nav-item">
              <router-link 
                to="/admins" 
                :class="['nav-link', $route.path === '/admins' ? 'active' : '']"
              >
                <span class="nav-icon">🛡️</span>
                <span class="nav-text">账号管理</span>
              </router-link>
            </li>
            <li class="nav-item">
              <router-link 
                to="/statistics" 
                :class="['nav-link', $route.path === '/statistics' ? 'active' : '']"
              >
                <span class="nav-icon">📈</span>
                <span class="nav-text">数据统计</span>
              </router-link>
            </li>
            <li class="nav-item">
              <a href="#" class="nav-link" @click.prevent="logout">
                <span class="nav-icon">🚪</span>
                <span class="nav-text">退出</span>
              </a>
            </li>
          </ul>
        </div>
      </div>
    </nav>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-info">
          <p>&copy; 2024 学生管理系统. All rights reserved.</p>
          <p class="footer-version">版本 1.0.0</p>
        </div>
        <div class="footer-links">
          <a href="#" class="footer-link">帮助中心</a>
          <a href="#" class="footer-link">联系我们</a>
          <a href="#" class="footer-link">隐私政策</a>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { RouterView, useRouter, useRoute } from 'vue-router'
import { ref, computed, watch } from 'vue'

const router = useRouter()
const route = useRoute()
const role = ref(localStorage.getItem('role') || '')
const isLoggedIn = computed(() => !!role.value)

watch(
  () => route.fullPath,
  () => {
    role.value = (localStorage.getItem('role') || '').trim().toUpperCase()
  },
  { immediate: true }
)

function logout() {
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  role.value = ''
  router.push('/login')
}
</script>

<style>
/* 导航栏样式 */
.navbar {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: white;
  box-shadow: var(--shadow-lg);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.nav-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 70px;
}

.nav-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-icon {
  font-size: 24px;
}

.brand-name {
  font-size: 1.5rem;
  font-weight: 700;
  margin: 0;
}

.nav-content {
  flex: 1;
  display: flex;
  justify-content: flex-end;
}

.nav-menu {
  display: flex;
  list-style: none;
  gap: 8px;
  margin: 0;
  padding: 0;
}

.nav-item {
  position: relative;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.9);
  padding: 10px 16px;
  border-radius: var(--radius-md);
  font-weight: 500;
  transition: all var(--transition-base);
  position: relative;
  overflow: hidden;
}

.nav-link::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background-color: white;
  transition: width var(--transition-base);
}

.nav-link:hover {
  background-color: rgba(255, 255, 255, 0.15);
  color: white;
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}

.nav-link:hover::after {
  width: 100%;
}

.nav-link.active {
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
}

.nav-link.active::after {
  width: 100%;
}

.nav-icon {
  font-size: 16px;
}

.nav-text {
  font-size: 14px;
}

/* 主要内容区域 */
.main-content {
  flex: 1;
  padding: 30px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

/* 页脚样式 */
.footer {
  background-color: var(--bg-tertiary);
  border-top: 1px solid var(--border-color);
  margin-top: auto;
  padding: 30px 0;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.footer-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.footer-info p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 13px;
}

.footer-version {
  font-size: 12px !important;
  color: var(--text-tertiary) !important;
}

.footer-links {
  display: flex;
  gap: 24px;
}

.footer-link {
  color: var(--text-secondary);
  font-size: 13px;
  transition: color var(--transition-fast);
}

.footer-link:hover {
  color: var(--primary-color);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-container {
    padding: 0 15px;
    flex-direction: column;
    height: auto;
    padding: 15px;
  }
  
  .nav-brand {
    margin-bottom: 15px;
  }
  
  .nav-content {
    justify-content: center;
  }
  
  .nav-menu {
    flex-wrap: wrap;
    justify-content: center;
    gap: 5px;
  }
  
  .nav-link {
    padding: 8px 12px;
    font-size: 13px;
  }
  
  .nav-icon {
    font-size: 14px;
  }
  
  .nav-text {
    font-size: 13px;
  }
  
  .main-content {
    padding: 15px;
  }
  
  .footer-content {
    flex-direction: column;
    text-align: center;
    padding: 0 15px;
  }
  
  .footer-links {
    gap: 15px;
  }
}
</style>
