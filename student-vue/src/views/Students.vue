<template>
  <div class="student-management">

    <!-- 页面标题 -->
    <h1 class="page-title">学生管理系统</h1>

    <!-- 查询条件 -->
    <table class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="6" class="table-header">查询条件</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="query.name" placeholder="姓名" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="query.gender" class="select-field">
              <option value="">性别</option>
              <option value="男">男</option>
              <option value="女">女</option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="query.major" placeholder="专业" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="query.className" class="select-field">
              <option value="">班级</option>
              <option v-for="classItem in classes" :key="classItem.id" :value="classItem.name">
                {{ classItem.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <button @click="search" class="btn btn-primary">查询</button>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <button @click="reset" class="btn btn-warning">重置</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 新增学生 -->
    <table v-if="canEdit" class="table-container filter-card">
      <thead>
        <tr>
          <th colspan="6" class="table-header">新增学生</th>
        </tr>
      </thead>
      <tbody>
        <tr class="table-row">
          <td class="table-cell" style="width: 16.66%;">
            <input v-model="form.name" placeholder="姓名" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="form.gender" class="select-field">
              <option value="">性别</option>
              <option value="男">男</option>
              <option value="女">女</option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <input type="number" v-model.number="form.age" placeholder="年龄" class="input-field" />
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="form.major" class="select-field">
              <option value="">请选择专业</option>
              <option v-for="major in majors" :key="major.id" :value="major.name">
                {{ major.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <select v-model="form.classId" class="select-field">
              <option value="">请选择班级</option>
              <option v-for="classItem in classes" :key="classItem.id" :value="classItem.id">
                {{ classItem.name }}
              </option>
            </select>
          </td>
          <td class="table-cell" style="width: 16.66%;">
            <button @click="addStudent" class="btn btn-success">新增</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 学生列表卡片 -->
    <div class="card">
      <div class="card-header">
        <span class="card-title">学生列表</span>
      </div>
      <div class="card-body table-container-wrapper">
        <table class="table-container">
          <thead>
            <tr>
              <th style="width: 8%;">ID</th>
              <th style="width: 14%;">姓名</th>
              <th style="width: 10%;">性别</th>
              <th style="width: 10%;">年龄</th>
              <th style="width: 18%;">专业</th>
              <th style="width: 20%;">班级</th>
              <th v-if="canEdit" style="width: 20%;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in students" :key="item.id"
                :class="['table-row', editingStudent && editingStudent.id === item.id ? 'editing-row' : '']">
              <td>{{ item.id }}</td>
              <td>
              <template v-if="editingStudent && editingStudent.id === item.id">
                <input v-model="editingStudent.name" class="input-field" />
              </template>
              <template v-else>{{ item.name }}</template>
              </td>
              <td>
              <template v-if="editingStudent && editingStudent.id === item.id">
                <select v-model="editingStudent.gender" class="select-field">
                  <option value="男">男</option>
                  <option value="女">女</option>
                </select>
              </template>
              <template v-else>{{ item.gender }}</template>
              </td>
              <td>
              <template v-if="editingStudent && editingStudent.id === item.id">
                <input type="number" v-model.number="editingStudent.age" class="input-field" />
              </template>
              <template v-else>{{ item.age }}</template>
              </td>
              <td>
              <template v-if="editingStudent && editingStudent.id === item.id">
                <select v-model="editingStudent.major" class="select-field">
                  <option value="">请选择专业</option>
                  <option v-for="major in majors" :key="major.id" :value="major.name">
                    {{ major.name }}
                  </option>
                </select>
              </template>
              <template v-else>{{ item.major }}</template>
              </td>
              <td>
              <template v-if="editingStudent && editingStudent.id === item.id">
                <select v-model="editingStudent.classId" class="select-field">
                  <option value="">请选择班级</option>
                  <option v-for="classItem in classes" :key="classItem.id" :value="classItem.id">
                    {{ classItem.name }}
                  </option>
                </select>
              </template>
              <template v-else>{{ item.className }}</template>
            </td>
              <td v-if="canEdit">
                <div class="action-buttons">
                <template v-if="editingStudent && editingStudent.id === item.id">
                  <button @click="saveEdit" class="btn btn-success">保存</button>
                  <button @click="cancelEdit" class="btn btn-danger">取消</button>
                </template>
                <template v-else>
                  <button v-if="canEdit" @click="startEdit(item)" class="btn btn-primary">编辑</button>
                  <button v-if="canEdit" @click="removeStudent(item.id)" class="btn btn-danger">删除</button>
                </template>
              </div>
            </td>
            </tr>
            <tr v-if="students.length === 0">
              <td :colspan="canEdit ? 7 : 6" class="table-cell empty-state">暂无学生数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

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
import { getStudents, addStudent as addStudentApi, deleteStudent, updateStudent as updateStudentApi, getStudentsByPage } from '../api/student'
import { getMajors } from '../api/major'
import { getClasses } from '../api/class'

const students = ref([])
const editingStudent = ref(null)

// 专业列表和班级列表
const majors = ref([])
const classes = ref([])

// 分页
const pagination = ref({ currentPage:1, pageSize:10, total:0, totalPages:0 })

// 查询条件
const query = ref({ name:'', gender:'', major:'', className:'' })

// 新增表单 - 添加classId字段
const form = ref({ name:'', gender:'', age:null, major:'', classId:'' })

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

// 加载班级列表
async function loadClasses() {
  try {
    const res = await getClasses()
    classes.value = res.data || []
  } catch (error) {
    console.error('加载班级列表失败:', error)
    classes.value = []
  }
}

async function loadStudents(params={}) {
  try{
    const res = await getStudentsByPage({ ...params, page: pagination.value.currentPage, size: pagination.value.pageSize })
    students.value = res.data.content || res.data.list || res.data
    pagination.value.total = res.data.totalElements || res.data.total || students.value.length
    pagination.value.totalPages = res.data.totalPages || Math.ceil(pagination.value.total / pagination.value.pageSize)
  }catch{
    // API请求失败时，清空数据并重置分页信息
    students.value = []
    pagination.value.total = 0
    pagination.value.totalPages = 0
  }
}

function search(){ pagination.value.currentPage=1; loadStudents(query.value) }
function reset(){ query.value={name:'',gender:'',major:'',className:''}; pagination.value.currentPage=1; loadStudents() }
function addStudent(){ 
  if(!form.value.name){alert('姓名不能为空'); return} 
  if(!form.value.major){alert('请选择专业'); return}
  if(!form.value.classId){alert('请选择班级'); return}
  
  addStudentApi(form.value).then(()=>{ 
    form.value={name:'',gender:'',age:null,major:'',classId:''}; 
    loadStudents(query.value) 
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '新增失败')
    alert(msg)
  }) 
}
function startEdit(student){ editingStudent.value={...student} }
function saveEdit(){ 
  if(!editingStudent.value.name){alert('姓名不能为空'); return} 
  if(!editingStudent.value.major){alert('请选择专业'); return}
  if(!editingStudent.value.classId){alert('请选择班级'); return}
  
  updateStudentApi(editingStudent.value.id, editingStudent.value).then(()=>{ 
    editingStudent.value=null; 
    loadStudents(query.value) 
  }).catch(err => {
    const data = err?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '保存失败')
    alert(msg)
  }) 
}
function cancelEdit(){ editingStudent.value=null }
function removeStudent(id){ if(!confirm('确认删除该学生吗？')) return; deleteStudent(id).then(()=>{ loadStudents(query.value) }) }

// 分页
function changePage(page){ if(page<1||page>pagination.value.totalPages) return; pagination.value.currentPage=page; loadStudents(query.value) }
function changePageSize(size){ pagination.value.pageSize=parseInt(size); pagination.value.currentPage=1; loadStudents(query.value) }
function prevPage(){ if(pagination.value.currentPage>1) changePage(pagination.value.currentPage-1) }
function nextPage(){ if(pagination.value.currentPage<pagination.value.totalPages) changePage(pagination.value.currentPage+1) }

function getVisiblePages(){ const current=pagination.value.currentPage, total=pagination.value.totalPages, pages=[]; if(total<=7){for(let i=1;i<=total;i++) pages.push(i)}else{if(current<=4){for(let i=1;i<=5;i++) pages.push(i); pages.push('...'); pages.push(total)} else if(current>=total-3){pages.push(1); pages.push('...'); for(let i=total-4;i<=total;i++) pages.push(i)} else{pages.push(1); pages.push('...'); for(let i=current-1;i<=current+1;i++) pages.push(i); pages.push('...'); pages.push(total)}} return pages }

onMounted(()=>{ 
  loadStudents()
  loadMajors()
  loadClasses()
})

const canEdit = computed(() => {
  const role = localStorage.getItem('role')
  return role === 'TEACHER' || role === 'ADMIN'
})
</script>

<style scoped>
.student-management{max-width:1200px;margin:0 auto;padding:20px;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif}
.page-title{text-align:center;margin-bottom:20px;color:#2c3e50;font-size:2rem;font-weight:600}

/* 卡片 */
.card{background:white;border-radius:8px;box-shadow:0 2px 6px rgba(0,0,0,0.1);margin-bottom:20px;overflow:hidden}
.card-header{background:#f5f5f5;padding:10px 15px;border-bottom:1px solid #ddd}
.card-title{font-weight:600;color:#333;font-size:1.1rem}
.filter-card{box-shadow:0 8px 24px rgba(20,28,52,0.12);border-radius:12px;overflow:hidden;margin-bottom:20px}
.filter-card .table-header{background:linear-gradient(120deg,#0f172a 0%,#1e293b 100%);color:white;letter-spacing:0.5px}
.filter-card .table-row{background:linear-gradient(120deg,#f8fafc 0%,#eef2ff 100%)}
.filter-card .table-cell{border:none}
.card-body{padding:15px}

/* 表单行 */
.form-row{display:flex;flex-wrap:wrap;gap:10px;align-items:center}
.input-field,.select-field{padding:8px 12px;border:1px solid #ced4da;border-radius:4px;font-size:14px;width:100%}
.select-field{background:white;transition:border-color 0.2s ease, box-shadow 0.2s ease}
.select-field:focus{outline:none;border-color:#2f6fed;box-shadow:0 0 0 3px rgba(47,111,237,0.18)}
.btn{padding:6px 12px;border:none;border-radius:4px;cursor:pointer;font-size:14px}
.btn-primary{background-color:#007bff;color:white}
.btn-warning{background-color:#ffc107;color:#212529}
.btn-success{background-color:#28a745;color:white}
.btn-danger{background-color:#dc3545;color:white}

/* 列表 */
.table-container-wrapper{overflow-x:auto}
.table-container{width:100%;border-collapse:collapse;margin-bottom:20px;box-shadow:0 1px 3px rgba(0,0,0,0.1);border-radius:8px;overflow:hidden}
.table-header{background:#2c3e50;color:white;font-weight:600;text-align:center;padding:15px;font-size:1.1rem}
.table-row{background:white;transition:background-color 0.2s ease}
.table-row:hover{background:#f8f9fa}
.table-cell{border:1px solid #dee2e6;padding:12px 8px;text-align:center;vertical-align:middle}
.table-container th,.table-container td{border:1px solid #dee2e6;padding:12px 8px;text-align:center}
.table-container th{background:#2c3e50;color:white;font-weight:600}
.editing-row{background-color:#fff3cd}
.empty-state{padding:20px;text-align:center;color:#6c757d}
.action-buttons{display:flex;gap:5px;justify-content:center}

/* 分页 */
.pagination-container{display:flex;justify-content:space-between;align-items:center;margin-top:10px;padding:10px;background:white;border-radius:8px;box-shadow:0 1px 3px rgba(0,0,0,0.1)}
.pagination-controls{display:flex;gap:5px;align-items:center}
.btn-pagination{padding:5px 10px;border:1px solid #dee2e6;background:white;color:#007bff;border-radius:4px;cursor:pointer}
.btn-pagination-active{background:#007bff;color:white;border:1px solid #007bff}
.btn-pagination-ellipsis{background:transparent;border:none;color:#6c757d;cursor:default}

@media(max-width:768px){.form-row{flex-direction:column}.input-field,.select-field{width:100%}}
</style>
