<template>
  <div class="login-page">
    <div class="login-card">
      <h1>系统登录</h1>
      <p class="subtitle">学生 / 教师 / 管理员</p>
      <div class="form">
        <input v-model="form.username" class="input-field" placeholder="用户名" />
        <input v-model="form.password" class="input-field" placeholder="密码" type="password" />
        <button @click="doLogin" class="btn btn-primary">登录</button>
      </div>
      <div v-if="error" class="error">{{ error }}</div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '../api/auth'

const router = useRouter()
const form = ref({ username: '', password: '' })
const error = ref('')

function doLogin() {
  error.value = ''
  login(form.value).then(res => {
    const { username, role } = res.data
    localStorage.setItem('username', username)
    localStorage.setItem('role', role)
    router.push('/students')
  }).catch(() => {
    error.value = '用户名或密码错误'
  })
}
</script>

<style scoped>
.login-page {
  min-height: 70vh;
  display: flex;
  justify-content: center;
  align-items: center;
}
.login-card {
  width: 360px;
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 8px 24px rgba(20, 28, 52, 0.12);
  text-align: center;
}
.subtitle {
  color: #6c757d;
  margin-top: -6px;
}
.form {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.input-field {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ced4da;
  border-radius: 6px;
  font-size: 14px;
}
.btn {
  padding: 10px 12px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 600;
}
.btn-primary {
  background: #2563eb;
  color: white;
}
.error {
  margin-top: 10px;
  color: #dc3545;
}
</style>
