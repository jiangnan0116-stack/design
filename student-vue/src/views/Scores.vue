<template>
  <div class="score-management">
    <h1 class="page-title">成绩管理</h1>

    <!-- 查询条件 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="5" class="table-header">查询条件</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 25%;">
            <select v-model="query.studentId" class="select-field">
              <option value="">学生</option>
              <option v-for="student in students" :key="student.id" :value="student.id">
                {{ student.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 25%;">
            <select v-model="query.courseId" class="select-field">
              <option value="">课程</option>
              <option v-for="course in courses" :key="course.id" :value="course.id">
                {{ course.name }}
              </option>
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

    <!-- 新增成绩 -->
    <table v-if="canEdit" class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="6" class="table-header">新增成绩</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="form.studentId" class="select-field">
              <option value="">学生</option>
              <option v-for="student in students" :key="student.id" :value="student.id">
                {{ student.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="form.courseId" class="select-field">
              <option value="">课程</option>
              <option v-for="course in courses" :key="course.id" :value="course.id">
                {{ course.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input v-model.number="form.score" placeholder="成绩" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input v-model.number="form.gradePoint" placeholder="绩点" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <button @click="addScore" class="btn btn-success">新增</button>
          </td>
        </tr>
        <tr class="table-row">
          <td class="table-cell" colspan="6">
            <!-- 占位 -->
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 成绩列表 -->
    <table class="table-container">
      <thead>
        <tr>
          <th class="table-cell" style="width: 8%;">ID</th>
          <th class="table-cell" style="width: 24%;">学生</th>
          <th class="table-cell" style="width: 24%;">课程</th>
          <th class="table-cell" style="width: 16%;">成绩</th>
          <th class="table-cell" style="width: 16%;">绩点</th>
          <th v-if="canEdit" class="table-cell" style="width: 12%;">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in scores" :key="item.id"
            :class="['table-row', editingScore && editingScore.id === item.id ? 'editing-row' : '']">
          <td class="table-cell">{{ item.id }}</td>
          <td class="table-cell">
            <template v-if="editingScore && editingScore.id === item.id">
              <select v-model="editingScore.studentId" class="select-field">
                <option value="">学生</option>
                <option v-for="student in students" :key="student.id" :value="student.id">
                  {{ student.name }}
                </option>
              </select>
            </template>
            <template v-else>{{ item.studentName }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingScore && editingScore.id === item.id">
              <select v-model="editingScore.courseId" class="select-field">
                <option value="">课程</option>
                <option v-for="course in courses" :key="course.id" :value="course.id">
                  {{ course.name }}
                </option>
              </select>
            </template>
            <template v-else>{{ item.courseName }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingScore && editingScore.id === item.id">
              <input v-model.number="editingScore.score" class="input-field" />
            </template>
            <template v-else>{{ item.score }}</template>
          </td>
          <td class="table-cell">
            <template v-if="editingScore && editingScore.id === item.id">
              <input v-model.number="editingScore.gradePoint" class="input-field" />
            </template>
            <template v-else>{{ item.gradePoint }}</template>
          </td>
          <td v-if="canEdit" class="table-cell">
            <div class="action-buttons">
              <template v-if="editingScore && editingScore.id === item.id">
                <button @click="saveEdit" class="btn btn-success">保存</button>
                <button @click="cancelEdit" class="btn btn-danger">取消</button>
              </template>
              <template v-else>
                <button @click="startEdit(item)" class="btn btn-primary">编辑</button>
                <button @click="removeScore(item.id)" class="btn btn-danger">删除</button>
              </template>
            </div>
          </td>
        </tr>
        <tr v-if="scores.length === 0">
          <td :colspan="canEdit ? 8 : 7" class="table-cell empty-state">暂无成绩数据</td>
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
import { getScoresByPage, addScore as addScoreApi, updateScore as updateScoreApi, deleteScore } from '../api/score'
import { getStudents } from '../api/student'
import { getCourses } from '../api/course'

const scores = ref([])
const editingScore = ref(null)
const students = ref([])
const courses = ref([])

const pagination = ref({ currentPage: 1, pageSize: 10, total: 0, totalPages: 0 })
const query = ref({ studentId: '', courseId: '' })
const form = ref({ studentId: '', courseId: '', score: null, gradePoint: null })

async function loadStudents() {
  try {
    const res = await getStudents({ page: 0, size: 1000 })
    students.value = res.data.content || res.data.list || res.data || []
  } catch {
    students.value = []
  }
}

async function loadCourses() {
  try {
    const res = await getCourses({ page: 0, size: 1000 })
    courses.value = res.data.content || res.data.list || res.data || []
  } catch {
    courses.value = []
  }
}

async function loadScores(params = {}) {
  const pageParams = { ...params, page: pagination.value.currentPage, size: pagination.value.pageSize }
  try {
    const res = await getScoresByPage(pageParams)
    scores.value = res.data.content || res.data.list || res.data
    pagination.value.total = res.data.totalElements || res.data.total || 0
    pagination.value.totalPages = res.data.totalPages || Math.ceil(pagination.value.total / pagination.value.pageSize)
  } catch {
    scores.value = []
    pagination.value.total = 0
    pagination.value.totalPages = 0
  }
}

function search() { pagination.value.currentPage = 1; loadScores(query.value) }
function reset() { query.value = { studentId: '', courseId: '' }; pagination.value.currentPage = 1; loadScores() }

function addScore() {
  if (!form.value.studentId || !form.value.courseId) {
    alert('学生、课程不能为空')
    return
  }
  addScoreApi(form.value).then(() => {
    form.value = { studentId: '', courseId: '', score: null, gradePoint: null }
    loadScores(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string'
      ? data
      : (data?.message || data?.error || '新增失败，可能已存在相同学生/课程/学期的成绩')
    alert(msg)
  })
}

function startEdit(score) { editingScore.value = { ...score } }
function saveEdit() {
  if (!editingScore.value.studentId || !editingScore.value.courseId) {
    alert('学生、课程不能为空')
    return
  }
  updateScoreApi(editingScore.value.id, editingScore.value).then(() => {
    editingScore.value = null
    loadScores(query.value)
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string'
      ? data
      : (data?.message || data?.error || '保存失败，可能已存在相同学生/课程/学期的成绩')
    alert(msg)
  })
}
function cancelEdit() { editingScore.value = null }
function removeScore(id) { if (!confirm('确认删除该记录吗？')) return; deleteScore(id).then(() => loadScores(query.value)) }

function changePage(page) { if (page < 1 || page > pagination.value.totalPages) return; pagination.value.currentPage = page; loadScores(query.value) }
function changePageSize(size) { pagination.value.pageSize = parseInt(size); pagination.value.currentPage = 1; loadScores(query.value) }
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
  loadStudents()
  loadCourses()
  loadScores()
})

const canEdit = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'TEACHER' || role === 'ADMIN'
})
</script>

<style scoped>
.score-management {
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
