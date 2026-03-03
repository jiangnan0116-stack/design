<template>
  <div class="major-management">
    <h1 class="page-title">专业管理</h1>

    <!-- 查询条件 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="6" class="table-header">查询条件</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell filter-cell" style="width: 50%;">
            <select v-model="query.college" class="select-field">
              <option value="">请选择学院</option>
              <option v-for="college in colleges" :key="college" :value="college">
                {{ college }}
              </option>
            </select>
          </td>
          <td class="table-cell filter-spacer" style="width: 16.66%;">
            <!-- 空列，用于对齐 -->
          </td>
          <td class="table-cell filter-actions" style="width: 16.66%;">
            <button @click="search" class="btn btn-primary">查询</button>
          </td>
          <td class="table-cell filter-actions" style="width: 16.66%;">
            <button @click="reset" class="btn btn-warning">重置</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 新增专业 -->
    <table v-if="canEdit" class="table-container">
      <thead>
        <tr>
          <th colspan="6" class="table-header">新增专业</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="form.name" placeholder="请输入专业名称" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="form.code" placeholder="请输入专业代码" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="form.college" class="select-field">
              <option value="">请选择学院</option>
              <option v-for="college in colleges" :key="college" :value="college">
                {{ college }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="form.description" placeholder="请输入专业描述" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <!-- 空列，用于对齐 -->
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <button @click="addMajor" class="btn btn-success">新增专业</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 专业列表 -->
    <table class="table-container">
      <thead>
        <tr>
          <th class="table-cell" style="width: 10%;">ID</th>
          <th class="table-cell" style="width: 20%;">专业名称</th>
          <th class="table-cell" style="width: 15%;">专业代码</th>
          <th class="table-cell" style="width: 20%;">所属学院</th>
          <th class="table-cell" style="width: 20%;">描述</th>
          <th v-if="canEdit" class="table-cell" style="width: 15%;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in majors" :key="item.id" 
            :class="['table-row', editingMajor && editingMajor.id === item.id ? 'editing-row' : '']">
          <td class="table-cell">{{ item.id }}</td>
          <td class="table-cell">
            <template v-if="editingMajor && editingMajor.id === item.id">
              <input v-model="editingMajor.name" class="input-field" />
            </template>
            <template v-else>
              {{ item.name }}
            </template>
          </td>
          <td class="table-cell">
            <template v-if="editingMajor && editingMajor.id === item.id">
              <input v-model="editingMajor.code" class="input-field" />
            </template>
            <template v-else>
              {{ item.code }}
            </template>
          </td>
          <td class="table-cell">
            <template v-if="editingMajor && editingMajor.id === item.id">
              <select v-model="editingMajor.college" class="select-field">
                <option value="">请选择学院</option>
                <option v-for="college in colleges" :key="college" :value="college">
                  {{ college }}
                </option>
              </select>
            </template>
            <template v-else>
              {{ item.college }}
            </template>
          </td>
          <td class="table-cell">
            <template v-if="editingMajor && editingMajor.id === item.id">
              <input v-model="editingMajor.description" class="input-field" />
            </template>
            <template v-else>
              {{ item.description }}
            </template>
          </td>
          <td v-if="canEdit" class="table-cell">
            <div class="action-buttons">
              <template v-if="editingMajor && editingMajor.id === item.id">
                <button @click="saveEdit" class="btn btn-success">保存</button>
                <button @click="cancelEdit" class="btn btn-danger">取消</button>
              </template>
              <template v-else>
                <button @click="startEdit(item)" class="btn btn-primary">编辑</button>
                <button @click="removeMajor(item.id)" class="btn btn-danger">删除</button>
              </template>
            </div>
          </td>
        </tr>
        <tr v-if="majors.length === 0">
          <td :colspan="canEdit ? 6 : 5" class="table-cell empty-state">
            暂无专业数据
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 分页组件 -->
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
        <button @click="prevPage" :disabled="pagination.currentPage <= 1" class="btn btn-pagination">
          上一页
        </button>
        
        <span class="pagination-pages">
          <span v-for="page in getVisiblePages()" :key="page">
            <button 
              v-if="page === '...'" 
              class="btn btn-pagination-ellipsis" 
              disabled
            >
              ...
            </button>
            <button 
              v-else 
              @click="changePage(page)" 
              :class="['btn', page === pagination.currentPage ? 'btn-pagination-active' : 'btn-pagination']"
            >
              {{ page }}
            </button>
          </span>
        </span>
        
        <button @click="nextPage" :disabled="pagination.currentPage >= pagination.totalPages" class="btn btn-pagination">
          下一页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import {
  getMajors,
  addMajor as addMajorApi,
  deleteMajor,
  updateMajor as updateMajorApi,
  getMajorsByPage
} from '../api/major'

const majors = ref([])
const editingMajor = ref(null)

// 内定的学院列表
const colleges = ref([
  '计算机科学与技术学院',
  '电子信息工程学院',
  '机械工程学院',
  '土木建筑工程学院',
  '经济管理学院',
  '外国语学院',
  '法学院',
  '医学院',
  '艺术学院',
  '理学院'
])

// 分页相关变量
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0,
  totalPages: 0
})

const query = ref({
  college: ''
})

const form = ref({
  name: '',
  code: '',
  college: '',
  description: ''
})

// 修改加载专业函数，支持分页
async function loadMajors(params = {}) {
  const pageParams = {
    ...params,
    page: pagination.value.currentPage,
    size: pagination.value.pageSize
  }
  
  try {
    const res = await getMajorsByPage(pageParams)
    majors.value = res.data.content || res.data.list || res.data
    pagination.value.total = res.data.totalElements || res.data.total || 0
    pagination.value.totalPages = res.data.totalPages || Math.ceil(pagination.value.total / pagination.value.pageSize)
  } catch (error) {
    // API请求失败时，清空数据并重置分页信息
    majors.value = []
    pagination.value.total = 0
    pagination.value.totalPages = 0
  }
}

function search() {
  pagination.value.currentPage = 1
  loadMajors(query.value)
}

function reset() {
  query.value = {
    college: ''
  }
  pagination.value.currentPage = 1
  loadMajors()
}

function addMajor() {
  if (!form.value.name) {
    alert('专业名称不能为空')
    return
  }
  if (!form.value.college) {
    alert('请选择学院')
    return
  }

  addMajorApi(form.value).then(() => {
    form.value = {
      name: '',
      code: '',
      college: '',
      description: ''
    }
    loadMajors(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '新增失败')
    alert(msg)
  })
}

function startEdit(majorItem) {
  editingMajor.value = JSON.parse(JSON.stringify(majorItem))
}

function saveEdit() {
  if (!editingMajor.value.name) {
    alert('专业名称不能为空')
    return
  }
  if (!editingMajor.value.college) {
    alert('请选择学院')
    return
  }

  updateMajorApi(editingMajor.value.id, editingMajor.value).then(() => {
    editingMajor.value = null
    loadMajors(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '保存失败')
    alert(msg)
  })
}

function cancelEdit() {
  editingMajor.value = null
}

function removeMajor(id) {
  if (!confirm('确认删除该专业吗？')) return
  deleteMajor(id).then(() => {
    loadMajors(query.value)
  })
}

// 分页相关方法
function changePage(page) {
  if (page < 1 || page > pagination.value.totalPages) return
  pagination.value.currentPage = page
  loadMajors(query.value)
}

function changePageSize(size) {
  pagination.value.pageSize = parseInt(size)
  pagination.value.currentPage = 1
  loadMajors(query.value)
}

function prevPage() {
  if (pagination.value.currentPage > 1) {
    changePage(pagination.value.currentPage - 1)
  }
}

function nextPage() {
  if (pagination.value.currentPage < pagination.value.totalPages) {
    changePage(pagination.value.currentPage + 1)
  }
}

// 分页显示逻辑
function getVisiblePages() {
  const current = pagination.value.currentPage
  const total = pagination.value.totalPages
  const pages = []
  
  if (total <= 7) {
    // 总页数小于等于7，显示所有页码
    for (let i = 1; i <= total; i++) {
      pages.push(i)
    }
  } else {
    // 总页数大于7，显示部分页码
    if (current <= 4) {
      // 当前页在前4页
      for (let i = 1; i <= 5; i++) {
        pages.push(i)
      }
      pages.push('...')
      pages.push(total)
    } else if (current >= total - 3) {
      // 当前页在后4页
      pages.push(1)
      pages.push('...')
      for (let i = total - 4; i <= total; i++) {
        pages.push(i)
      }
    } else {
      // 当前页在中间
      pages.push(1)
      pages.push('...')
      for (let i = current - 1; i <= current + 1; i++) {
        pages.push(i)
      }
      pages.push('...')
      pages.push(total)
    }
  }
  
  return pages
}

onMounted(() => {
  loadMajors()
})

const canEdit = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'ADMIN' || role === 'TEACHER'
})
</script>

<style scoped>
.major-management {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

/* 样式与班级管理相同，可以复用 */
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

.select-field {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ced4da;
  border-radius: 6px;
  font-size: 14px;
  background-color: #ffffff;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.select-field:focus {
  outline: none;
  border-color: #2f6fed;
  box-shadow: 0 0 0 3px rgba(47, 111, 237, 0.18);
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

.filter-card .filter-cell {
  padding: 16px;
}

.filter-card .filter-actions .btn {
  min-width: 96px;
}

.filter-card .filter-spacer {
  background: transparent;
}

.input-field {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.2s ease;
}

.input-field:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 2px rgba(0, 123, 255, 0.25);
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

.btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-primary:hover {
  background-color: #0056b3;
}

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-success:hover {
  background-color: #1e7e34;
}

.btn-danger {
  background-color: #dc3545;
  color: white;
}

.btn-danger:hover {
  background-color: #c82333;
}

.btn-warning {
  background-color: #ffc107;
  color: #212529;
}

.btn-warning:hover {
  background-color: #e0a800;
}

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

/* 分页样式 */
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

.pagination-info {
  color: #6c757d;
  font-size: 14px;
}

.page-size-select {
  padding: 4px 8px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  margin: 0 5px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 5px;
}

.btn-pagination {
  padding: 6px 12px;
  border: 1px solid #dee2e6;
  background-color: white;
  color: #007bff;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-pagination:hover:not(:disabled) {
  background-color: #e9ecef;
  border-color: #adb5bd;
}

.btn-pagination:disabled {
  color: #6c757d;
  cursor: not-allowed;
  opacity: 0.6;
}

.btn-pagination-active {
  padding: 6px 12px;
  border: 1px solid #007bff;
  background-color: #007bff;
  color: white;
  border-radius: 4px;
  cursor: pointer;
}

.btn-pagination-ellipsis {
  padding: 6px 12px;
  border: none;
  background-color: transparent;
  color: #6c757d;
  cursor: default;
}

.pagination-pages {
  display: flex;
  gap: 5px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .major-management {
    padding: 10px;
  }
  
  .table-container {
    font-size: 14px;
  }
  
  .action-buttons {
    flex-direction: column;
    gap: 4px;
  }
  
  .btn {
    min-width: 60px;
    padding: 6px 12px;
    font-size: 12px;
  }
  
  .pagination-container {
    flex-direction: column;
    gap: 15px;
  }
  
  .pagination-controls {
    flex-wrap: wrap;
    justify-content: center;
  }
}
</style>
