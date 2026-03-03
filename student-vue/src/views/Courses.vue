<template>
  <div class="course-management">
    <h1 class="page-title">课程管理</h1>

    <!-- 查询条件 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="6" class="table-header">查询条件</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 25%;">
            <input v-model="query.name" placeholder="课程名称" class="input-field" />
          </td>
          <td class="table-cell" style="width: 25%;">
            <input v-model="query.code" placeholder="课程代码" class="input-field" />
          </td>
          <td class="table-cell" style="width: 25%;">
            <select v-model="query.majorId" class="select-field">
              <option value="">所属专业</option>
              <option v-for="major in majors" :key="major.id" :value="major.id">
                {{ major.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 25%;">
            <button @click="search" class="btn btn-primary">查询</button>
            <button @click="reset" class="btn btn-warning">重置</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 新增课程 -->
    <table v-if="canEdit" class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="6" class="table-header">新增课程</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 20%;">
            <input v-model="form.name" placeholder="课程名称" class="input-field" />
          </td>
          <td class="table-cell" style="width: 20%;">
            <input v-model="form.code" placeholder="课程代码" class="input-field" />
          </td>
          <td class="table-cell" style="width: 20%;">
            <input v-model.number="form.credit" placeholder="学分" class="input-field" />
          </td>
          <td class="table-cell" style="width: 20%;">
            <input v-model.number="form.hours" placeholder="学时" class="input-field" />
          </td>
          <td class="table-cell" style="width: 20%;">
            <select v-model="form.majorId" class="select-field">
              <option value="">所属专业</option>
              <option v-for="major in majors" :key="major.id" :value="major.id">
                {{ major.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 20%;">
            <button @click="addCourse" class="btn btn-success">新增</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 课程列表 -->
    <table class="table-container">
      <thead>
        <tr>
          <th class="table-cell" style="width: 8%;">ID</th>
          <th class="table-cell" style="width: 20%;">课程名称</th>
          <th class="table-cell" style="width: 12%;">课程代码</th>
          <th class="table-cell" style="width: 10%;">学分</th>
          <th class="table-cell" style="width: 10%;">学时</th>
          <th class="table-cell" style="width: 24%;">专业</th>
          <th v-if="canEdit" class="table-cell" style="width: 12%;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in courses" :key="item.id"
            :class="['table-row', editingCourse && editingCourse.id === item.id ? 'editing-row' : '']">
          <td class="table-cell">{{ item.id }}</td>
          <td class="table-cell">
            <template v-if="editingCourse && editingCourse.id === item.id">
              <input v-model="editingCourse.name" class="input-field" />
            </template>
            <template v-else>
              {{ item.name }}
            </template>
          </td>
          <td class="table-cell">
            <template v-if="editingCourse && editingCourse.id === item.id">
              <input v-model="editingCourse.code" class="input-field" />
            </template>
            <template v-else>{{ item.code }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingCourse && editingCourse.id === item.id">
              <input v-model.number="editingCourse.credit" class="input-field" />
            </template>
            <template v-else>{{ item.credit }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingCourse && editingCourse.id === item.id">
              <input v-model.number="editingCourse.hours" class="input-field" />
            </template>
            <template v-else>{{ item.hours }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingCourse && editingCourse.id === item.id">
              <select v-model="editingCourse.majorId" class="select-field">
                <option value="">所属专业</option>
                <option v-for="major in majors" :key="major.id" :value="major.id">
                  {{ major.name }}
                </option>
              </select>
            </template>
            <template v-else>{{ item.majorName }}</template>
          </td>
          <td v-if="canEdit" class="table-cell">
            <div class="action-buttons">
              <template v-if="editingCourse && editingCourse.id === item.id">
                <button @click="saveEdit" class="btn btn-success">保存</button>
                <button @click="cancelEdit" class="btn btn-danger">取消</button>
              </template>
              <template v-else>
                <button @click="startEdit(item)" class="btn btn-primary">编辑</button>
                <button @click="removeCourse(item.id)" class="btn btn-danger">删除</button>
              </template>
            </div>
          </td>
        </tr>
        <tr v-if="courses.length === 0">
          <td :colspan="canEdit ? 8 : 7" class="table-cell empty-state">暂无课程数据</td>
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
import { ref, onMounted, computed } from 'vue'
import { getCoursesByPage, addCourse as addCourseApi, updateCourse as updateCourseApi, deleteCourse } from '../api/course'
import { getMajors } from '../api/major'

const courses = ref([])
const editingCourse = ref(null)
const majors = ref([])

const pagination = ref({ currentPage: 1, pageSize: 10, total: 0, totalPages: 0 })
const query = ref({ name: '', code: '', majorId: '' })
const form = ref({ name: '', code: '', credit: null, hours: null, majorId: '' })

async function loadMajors() {
  try {
    const res = await getMajors()
    majors.value = res.data || []
  } catch {
    majors.value = []
  }
}

async function loadCourses(params = {}) {
  const pageParams = { ...params, page: pagination.value.currentPage, size: pagination.value.pageSize }
  try {
    const res = await getCoursesByPage(pageParams)
    courses.value = res.data.content || res.data.list || res.data
    pagination.value.total = res.data.totalElements || res.data.total || 0
    pagination.value.totalPages = res.data.totalPages || Math.ceil(pagination.value.total / pagination.value.pageSize)
  } catch {
    courses.value = []
    pagination.value.total = 0
    pagination.value.totalPages = 0
  }
}

function search() {
  pagination.value.currentPage = 1
  loadCourses(query.value)
}

function reset() {
  query.value = { name: '', code: '', majorId: '' }
  pagination.value.currentPage = 1
  loadCourses()
}

function addCourse() {
  if (!form.value.name || !form.value.code) {
    alert('课程名称和代码不能为空')
    return
  }
  addCourseApi(form.value).then(() => {
    form.value = { name: '', code: '', credit: null, hours: null, majorId: '' }
    loadCourses(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '新增失败')
    alert(msg)
  })
}

function startEdit(course) {
  editingCourse.value = { ...course }
}

function saveEdit() {
  if (!editingCourse.value.name || !editingCourse.value.code) {
    alert('课程名称和代码不能为空')
    return
  }
  updateCourseApi(editingCourse.value.id, editingCourse.value).then(() => {
    editingCourse.value = null
    loadCourses(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '保存失败')
    alert(msg)
  })
}

function cancelEdit() {
  editingCourse.value = null
}

function removeCourse(id) {
  if (!confirm('确认删除该课程吗？')) return
  deleteCourse(id).then(() => loadCourses(query.value))
}

function changePage(page) { if (page < 1 || page > pagination.value.totalPages) return; pagination.value.currentPage = page; loadCourses(query.value) }
function changePageSize(size) { pagination.value.pageSize = parseInt(size); pagination.value.currentPage = 1; loadCourses(query.value) }
function prevPage() { if (pagination.value.currentPage > 1) changePage(pagination.value.currentPage - 1) }
function nextPage() { if (pagination.value.currentPage < pagination.value.totalPages) changePage(pagination.value.currentPage + 1) }
function getVisiblePages() {
  const current = pagination.value.currentPage
  const total = pagination.value.totalPages
  const pages = []
  if (total <= 7) {
    for (let i = 1; i <= total; i++) pages.push(i)
  } else {
    if (current <= 4) { for (let i = 1; i <= 5; i++) pages.push(i); pages.push('...'); pages.push(total) }
    else if (current >= total - 3) { pages.push(1); pages.push('...'); for (let i = total - 4; i <= total; i++) pages.push(i) }
    else { pages.push(1); pages.push('...'); for (let i = current - 1; i <= current + 1; i++) pages.push(i); pages.push('...'); pages.push(total) }
  }
  return pages
}

onMounted(() => {
  loadMajors()
  loadCourses()
})

const canEdit = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'TEACHER' || role === 'ADMIN'
})
</script>

<style scoped>
.course-management {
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

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-danger {
  background-color: #dc3545;
  color: white;
}

.btn-warning {
  background-color: #ffc107;
  color: #212529;
}

.editing-row {
  background-color: #fff3cd !important;
  border-left: 4px solid #ffc107;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #6c757d;
  font-style: italic;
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
</style>
