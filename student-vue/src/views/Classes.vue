<template>
  <div class="class-management">
    <h1 class="page-title">班级管理</h1>

    <!-- 查询条件 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="7" class="table-header">查询条件</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 14.28%;">
            <input v-model="query.name" placeholder="请输入班级名称" class="input-field" />
          </td>
          <td class="table-cell" style="width: 14.28%;">
            <input v-model="query.grade" placeholder="请输入年级" class="input-field" />
</td>
          <td class="table-cell" style="width: 14.28%;">
            <input v-model="query.majorName" placeholder="请输入专业名称" class="input-field" />
          </td>
          <td class="table-cell" style="width: 14.28%;">
            <select v-model="query.college" class="select-field">
              <option value="">请选择学院</option>
              <option v-for="college in colleges" :key="college" :value="college">
                {{ college }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 14.28%;">
            <!-- 空列，用于对齐 -->
          </td>
          <td class="table-cell" style="width: 14.28%;">
            <button @click="search" class="btn btn-primary">查询</button>
          </td>
          <td class="table-cell" style="width: 14.28%;">
            <button @click="reset" class="btn btn-warning">重置</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 新增班级 -->
    <table v-if="canEdit" class="table-container">
      <thead>
        <tr>
          <th colspan="6" class="table-header">新增班级</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="form.name" placeholder="请输入班级名称" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="form.grade" placeholder="请输入年级" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="form.majorName" class="select-field">
              <option value="">请选择专业</option>
              <option v-for="major in majors" :key="major.id" :value="major.name">
                {{ major.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="form.description" placeholder="请输入班级描述" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <!-- 空列，用于对齐 -->
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <button @click="addClass" class="btn btn-success">新增班级</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 班级列表 -->
    <table class="table-container">
      <thead>
        <tr>
          <th class="table-cell" style="width: 10%;">ID</th>
          <th class="table-cell" style="width: 20%;">班级名称</th>
          <th class="table-cell" style="width: 15%;">年级</th>
          <th class="table-cell" style="width: 20%;">专业名称</th>
          <th class="table-cell" style="width: 20%;">描述</th>
          <th v-if="canEdit" class="table-cell" style="width: 15%;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in classes" :key="item.id" 
            :class="['table-row', editingClass && editingClass.id === item.id ? 'editing-row' : '']">
          <td class="table-cell">{{ item.id }}</td>
          <td class="table-cell">
            <template v-if="editingClass && editingClass.id === item.id">
              <input v-model="editingClass.name" class="input-field" />
            </template>
            <template v-else>
              {{ item.name }}
            </template>
          </td>
          <td class="table-cell">
            <template v-if="editingClass && editingClass.id === item.id">
              <input v-model="editingClass.grade" class="input-field" />
            </template>
            <template v-else>
              {{ item.grade }}
            </template>
          </td>
          <td class="table-cell">
            <template v-if="editingClass && editingClass.id === item.id">
              <select v-model="editingClass.majorName" class="select-field">
                <option value="">请选择专业</option>
                <option v-for="major in majors" :key="major.id" :value="major.name">
                  {{ major.name }}
                </option>
              </select>
            </template>
            <template v-else>
              {{ item.majorName }}
            </template>
          </td>
          <td class="table-cell">
            <template v-if="editingClass && editingClass.id === item.id">
              <input v-model="editingClass.description" class="input-field" />
            </template>
            <template v-else>
              {{ item.description }}
            </template>
          </td>
          <td v-if="canEdit" class="table-cell">
            <div class="action-buttons">
              <template v-if="editingClass && editingClass.id === item.id">
                <button @click="saveEdit" class="btn btn-success">保存</button>
                <button @click="cancelEdit" class="btn btn-danger">取消</button>
              </template>
              <template v-else>
                <button @click="startEdit(item)" class="btn btn-primary">编辑</button>
                <button @click="removeClass(item.id)" class="btn btn-danger">删除</button>
              </template>
            </div>
          </td>
        </tr>
        <tr v-if="classes.length === 0">
          <td :colspan="canEdit ? 6 : 5" class="table-cell empty-state">
            暂无班级数据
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
  getClasses,
  addClass as addClassApi,
  deleteClass,
  updateClass as updateClassApi,
  getClassesByPage
} from '../api/class'
import { getMajors } from '../api/major'

const classes = ref([])
const editingClass = ref(null)

// 专业列表
const majors = ref([])

// 分页相关变量
const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0,
  totalPages: 0
})

const query = ref({
  name: '',
  grade: '',
  majorName: '',
  college: ''
})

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

const form = ref({
  name: '',
  grade: '',
  majorName: '',
  description: ''
})

// 加载专业列表
async function loadMajors() {
  try {
    const res = await getMajors()
    majors.value = res.data || []
  } catch (error) {
    console.error('加载专业列表失败:', error)
    majors.value = []
  }
}

// 修改加载班级函数，支持分页
async function loadClasses(params = {}) {
  const pageParams = {
    ...params,
    page: pagination.value.currentPage,
    size: pagination.value.pageSize
  }
  
  try {
    const res = await getClassesByPage(pageParams)
    classes.value = res.data.content || res.data.list || res.data
    pagination.value.total = res.data.totalElements || res.data.total || 0
    pagination.value.totalPages = res.data.totalPages || Math.ceil(pagination.value.total / pagination.value.pageSize)
  } catch (error) {
    // API请求失败时，清空数据并重置分页信息
    classes.value = []
    pagination.value.total = 0
    pagination.value.totalPages = 0
  }
}

function search() {
  pagination.value.currentPage = 1
  loadClasses(query.value)
}

function reset() {
  query.value = {
    name: '',
    grade: '',
    majorName: '',
    college: ''
  }
  pagination.value.currentPage = 1
  loadClasses()
}

function addClass() {
  if (!form.value.name) {
    alert('班级名称不能为空')
    return
  }
  if (!form.value.majorName) {
    alert('请选择专业')
    return
  }

  addClassApi(form.value).then(() => {
    form.value = {
      name: '',
      grade: '',
      majorName: '',
      description: ''
    }
    loadClasses(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '新增失败')
    alert(msg)
  })
}

function startEdit(classItem) {
  editingClass.value = JSON.parse(JSON.stringify(classItem))
}

function saveEdit() {
  if (!editingClass.value.name) {
    alert('班级名称不能为空')
    return
  }
  if (!editingClass.value.majorName) {
    alert('请选择专业')
    return
  }

  updateClassApi(editingClass.value.id, editingClass.value).then(() => {
    editingClass.value = null
    loadClasses(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '保存失败')
    alert(msg)
  })
}

function cancelEdit() {
  editingClass.value = null
}

function removeClass(id) {
  if (!confirm('确认删除该班级吗？')) return
  deleteClass(id).then(() => {
    loadClasses(query.value)
  })
}

// 分页相关方法
function changePage(page) {
  if (page < 1 || page > pagination.value.totalPages) return
  pagination.value.currentPage = page
  loadClasses(query.value)
}

function changePageSize(size) {
  pagination.value.pageSize = parseInt(size)
  pagination.value.currentPage = 1
  loadClasses(query.value)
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
  loadClasses()
  loadMajors()
})

const canEdit = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'ADMIN' || role === 'TEACHER'
})
</script>

<style scoped>
.class-management {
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

.input-field:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 2px rgba(0, 123, 255, 0.25);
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
  .class-management {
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
