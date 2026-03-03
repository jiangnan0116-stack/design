<template>
  <div class="admin-management">
    <h1 class="page-title">管理员管理</h1>

    <!-- 查询条件 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="4" class="table-header">查询条件</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 25%;">
            <input v-model="query.username" placeholder="用户名" class="input-field" />
          </td>
          <td class="table-cell" style="width: 25%;">
            <select v-model="query.role" class="select-field">
              <option value="">角色</option>
              <option value="ADMIN">管理员</option>
              <option value="TEACHER">教师</option>
              <option value="STUDENT">学生</option>
            </select>
          </td>
          <td class="table-cell" style="width: 25%;">
            <button @click="search" class="btn btn-primary">查询</button>
            <button @click="reset" class="btn btn-warning">重置</button>
          </td>
          <td class="table-cell" style="width: 25%;">
            <!-- 占位 -->
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 修改我的密码 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="3" class="table-header">修改我的密码</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 33.33%;">
            <input v-model="selfPwd.username" class="input-field" disabled />
          </td>
          <td class="table-cell" style="width: 33.33%;">
            <input v-model="selfPwd.newPassword" placeholder="新密码" class="input-field" />
          </td>
          <td class="table-cell" style="width: 33.33%;">
            <button @click="changeSelfPwd" class="btn btn-success">保存</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 新增账号 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="5" class="table-header">新增账号</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 20%;">
            <input v-model="form.username" placeholder="用户名" class="input-field" />
          </td>
          <td class="table-cell" style="width: 20%;">
            <input v-model="form.passwordHash" placeholder="密码" class="input-field" />
          </td>
          <td class="table-cell" style="width: 20%;">
            <select v-model="form.role" class="select-field">
              <option value="">角色</option>
              <option value="ADMIN">管理员</option>
              <option value="TEACHER">教师</option>
              <option value="STUDENT">学生</option>
            </select>
          </td>
          <td class="table-cell" style="width: 20%;">
            <select v-model="form.status" class="select-field">
              <option value="">状态</option>
              <option value="启用">启用</option>
              <option value="停用">停用</option>
            </select>
          </td>
          <td class="table-cell" style="width: 20%;">
            <button @click="addAdmin" class="btn btn-success">新增</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 账号列表 -->
    <table class="table-container">
      <thead>
        <tr>
          <th class="table-cell" style="width: 10%;">ID</th>
          <th class="table-cell" style="width: 20%;">用户名</th>
          <th class="table-cell" style="width: 20%;">角色</th>
          <th class="table-cell" style="width: 20%;">状态</th>
          <th class="table-cell" style="width: 20%;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in admins" :key="item.id"
            :class="['table-row', editingAdmin && editingAdmin.id === item.id ? 'editing-row' : '']">
          <td class="table-cell">{{ item.id }}</td>
          <td class="table-cell">
            <template v-if="editingAdmin && editingAdmin.id === item.id">
              <input v-model="editingAdmin.username" class="input-field" />
            </template>
            <template v-else>{{ item.username }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingAdmin && editingAdmin.id === item.id">
              <select v-model="editingAdmin.role" class="select-field">
                <option value="ADMIN">管理员</option>
                <option value="TEACHER">教师</option>
                <option value="STUDENT">学生</option>
              </select>
            </template>
            <template v-else>{{ item.role }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingAdmin && editingAdmin.id === item.id">
              <select v-model="editingAdmin.status" class="select-field">
                <option value="启用">启用</option>
                <option value="停用">停用</option>
              </select>
            </template>
            <template v-else>{{ item.status }}</template>
          </td>
          <td class="table-cell">
            <div class="action-buttons">
              <template v-if="editingAdmin && editingAdmin.id === item.id">
                <button @click="saveEdit" class="btn btn-success">保存</button>
                <button @click="cancelEdit" class="btn btn-danger">取消</button>
              </template>
              <template v-else>
                <button @click="startEdit(item)" class="btn btn-primary">编辑</button>
                <button @click="removeAdmin(item.id)" class="btn btn-danger">删除</button>
                <button @click="openPwd(item)" class="btn btn-warning">改密</button>
              </template>
            </div>
          </td>
        </tr>
        <tr v-if="admins.length === 0">
          <td colspan="5" class="table-cell empty-state">暂无账号数据</td>
        </tr>
      </tbody>
    </table>

    <!-- 改密 -->
    <table v-if="pwdTarget" class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="4" class="table-header">修改密码</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 25%;">
            <input v-model="pwdTarget.username" class="input-field" disabled />
          </td>
          <td class="table-cell" style="width: 25%;">
            <input v-model="pwdForm.newPassword" placeholder="新密码" class="input-field" />
          </td>
          <td class="table-cell" style="width: 25%;">
            <button @click="changePwd" class="btn btn-success">保存</button>
            <button @click="cancelPwd" class="btn btn-danger">取消</button>
          </td>
          <td class="table-cell" style="width: 25%;">
            <!-- 占位 -->
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 分页 -->
    <div class="pagination-container">
      <div class="pagination-info">
        共 {{ pagination.total }} 条记录，每页显示
        <select v-model="pagination.pageSize" @change="changePageSize(pagination.pageSize)" class="page-size-select">
          <option value="5">5</option>
          <option value="10">10</option>
          <option value="20">20</option>
          <option value="50">50</option>
        </select>
        条
      </div>
      <div class="pagination-controls">
        <button @click="prevPage" :disabled="pagination.currentPage <= 1" class="btn btn-pagination">上一页</button>
        <span class="pagination-pages">
          <span v-for="page in getVisiblePages()" :key="page">
            <button v-if="page==='...'" class="btn btn-pagination-ellipsis" disabled>...</button>
            <button v-else @click="changePage(page)"
                    :class="['btn', page===pagination.currentPage?'btn-pagination-active':'btn-pagination']">{{ page }}</button>
          </span>
        </span>
        <button @click="nextPage" :disabled="pagination.currentPage >= pagination.totalPages" class="btn btn-pagination">下一页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminsByPage, addAdmin as addAdminApi, updateAdmin as updateAdminApi, deleteAdmin } from '../api/admin'
import { changePassword } from '../api/auth'

const admins = ref([])
const editingAdmin = ref(null)
const pagination = ref({ currentPage: 1, pageSize: 10, total: 0, totalPages: 0 })
const form = ref({ username: '', passwordHash: '', role: '', status: '' })
const query = ref({ username: '', role: '' })
const pwdTarget = ref(null)
const pwdForm = ref({ newPassword: '' })
const selfPwd = ref({ username: localStorage.getItem('username') || '', newPassword: '' })

async function loadAdmins(params = {}) {
  const pageParams = { ...params, page: pagination.value.currentPage, size: pagination.value.pageSize }
  try {
    const res = await getAdminsByPage(pageParams)
    admins.value = res.data.content || res.data.list || res.data
    pagination.value.total = res.data.totalElements || res.data.total || 0
    pagination.value.totalPages = res.data.totalPages || Math.ceil(pagination.value.total / pagination.value.pageSize)
  } catch {
    admins.value = []
    pagination.value.total = 0
    pagination.value.totalPages = 0
  }
}

function search() {
  pagination.value.currentPage = 1
  loadAdmins(query.value)
}

function reset() {
  query.value = { username: '', role: '' }
  pagination.value.currentPage = 1
  loadAdmins()
}

function addAdmin() {
  if (!form.value.username || !form.value.passwordHash) {
    alert('用户名和密码不能为空')
    return
  }
  const payload = {
    username: form.value.username,
    password: form.value.passwordHash,
    role: form.value.role,
    status: form.value.status
  }
  addAdminApi(payload).then(() => {
    form.value = { username: '', passwordHash: '', role: '', status: '' }
    loadAdmins()
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '新增失败')
    alert(msg)
  })
}

function startEdit(item) { editingAdmin.value = { ...item } }
function saveEdit() {
  if (!editingAdmin.value.username) {
    alert('用户名不能为空')
    return
  }
  const payload = {
    username: editingAdmin.value.username,
    role: editingAdmin.value.role,
    status: editingAdmin.value.status
  }
  updateAdminApi(editingAdmin.value.id, payload).then(() => {
    editingAdmin.value = null
    loadAdmins()
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '保存失败')
    alert(msg)
  })
}
function cancelEdit() { editingAdmin.value = null }
function removeAdmin(id) { if (!confirm('确认删除该账号吗？')) return; deleteAdmin(id).then(() => loadAdmins()) }

function openPwd(item) {
  pwdTarget.value = { username: item.username }
  pwdForm.value = { newPassword: '' }
}

function cancelPwd() {
  pwdTarget.value = null
}

function changePwd() {
  if (!pwdTarget.value || !pwdForm.value.newPassword) {
    alert('新密码不能为空')
    return
  }
  changePassword({ username: pwdTarget.value.username, newPassword: pwdForm.value.newPassword }).then(() => {
    pwdTarget.value = null
    alert('密码已修改')
  })
}

function changeSelfPwd() {
  if (!selfPwd.value.username || !selfPwd.value.newPassword) {
    alert('新密码不能为空')
    return
  }
  changePassword({ username: selfPwd.value.username, newPassword: selfPwd.value.newPassword }).then(() => {
    selfPwd.value.newPassword = ''
    alert('密码已修改')
  })
}
function changePage(page) { if (page < 1 || page > pagination.value.totalPages) return; pagination.value.currentPage = page; loadAdmins() }
function changePageSize(size) { pagination.value.pageSize = parseInt(size); pagination.value.currentPage = 1; loadAdmins() }
function prevPage() { if (pagination.value.currentPage > 1) changePage(pagination.value.currentPage - 1) }
function nextPage() { if (pagination.value.currentPage < pagination.value.totalPages) changePage(pagination.value.currentPage + 1) }
function getVisiblePages() {
  const current = pagination.value.currentPage
  const total = pagination.value.totalPages
  const pages = []
  if (total <= 7) { for (let i = 1; i <= total; i++) pages.push(i) }
  else {
    if (current <= 4) { for (let i = 1; i <= 5; i++) pages.push(i); pages.push('...'); pages.push(total) }
    else if (current >= total - 3) { pages.push(1); pages.push('...'); for (let i = total - 4; i <= total; i++) pages.push(i) }
    else { pages.push(1); pages.push('...'); for (let i = current - 1; i <= current + 1; i++) pages.push(i); pages.push('...'); pages.push(total) }
  }
  return pages
}

onMounted(() => {
  loadAdmins()
})
</script>

<style scoped>
.admin-management {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.page-title {
  text-align: center;
  margin-bottom: 30px;
  color: #2c3e50;
  font-size: 2rem;
  font-weight: 600;
}

.table-container {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  border-radius: 8px;
  overflow: hidden;
}

.table-header {
  background-color: #2c3e50;
  color: white;
  font-weight: bold;
  text-align: center;
  padding: 15px;
  font-size: 1.1rem;
}

.table-row {
  background-color: white;
  transition: background-color 0.2s ease;
}

.table-row:hover {
  background-color: #f8f9fa;
}

.table-cell {
  padding: 12px 8px;
  border: 1px solid #dee2e6;
  text-align: center;
  vertical-align: middle;
}

.filter-card {
  box-shadow: 0 8px 24px rgba(20, 28, 52, 0.12);
  border-radius: 12px;
  overflow: hidden;
}

.filter-card .table-header {
  background: linear-gradient(120deg, #0f172a 0%, #1e293b 100%);
  letter-spacing: 0.5px;
}

.filter-card .table-row {
  background: linear-gradient(120deg, #f8fafc 0%, #eef2ff 100%);
}

.filter-card .table-cell {
  border: none;
}

.input-field {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.2s ease;
}

.select-field {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ced4da;
  border-radius: 6px;
  font-size: 14px;
  background-color: white;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.select-field:focus {
  outline: none;
  border-color: #2f6fed;
  box-shadow: 0 0 0 3px rgba(47, 111, 237, 0.18);
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
  min-width: 80px;
}

.btn-primary { background-color: #007bff; color: white; }
.btn-success { background-color: #28a745; color: white; }
.btn-danger { background-color: #dc3545; color: white; }
.btn-warning { background-color: #ffc107; color: #212529; }

.editing-row {
  background-color: #fff3cd !important;
  border-left: 4px solid #ffc107;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #6c757d;
  font-style: italic;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 15px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.pagination-info { color: #6c757d; font-size: 14px; }
.page-size-select { padding: 4px 8px; border: 1px solid #ced4da; border-radius: 4px; margin: 0 5px; }
.pagination-controls { display: flex; align-items: center; gap: 5px; }
.btn-pagination { padding: 6px 12px; border: 1px solid #dee2e6; background-color: white; color: #007bff; border-radius: 4px; cursor: pointer; transition: all 0.2s ease; }
.btn-pagination:disabled { color: #6c757d; cursor: not-allowed; opacity: 0.6; }
.btn-pagination-active { padding: 6px 12px; border: 1px solid #007bff; background-color: #007bff; color: white; border-radius: 4px; cursor: pointer; }
.btn-pagination-ellipsis { padding: 6px 12px; border: none; background-color: transparent; color: #6c757d; cursor: default; }
.pagination-pages { display: flex; gap: 5px; }
</style>
