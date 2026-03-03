<template>
  <div class="statistics-management">
    <h1 class="page-title">数据统计</h1>

    <!-- 整体统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon">👨‍🎓</div>
        <div class="stat-content">
          <h3>{{ overallStats.totalStudents || 0 }}</h3>
          <p>学生总数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🏫</div>
        <div class="stat-content">
          <h3>{{ overallStats.totalClasses || 0 }}</h3>
          <p>班级总数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📚</div>
        <div class="stat-content">
          <h3>{{ overallStats.totalMajors || 0 }}</h3>
          <p>专业总数</p>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📊</div>
        <div class="stat-content">
          <h3>{{ overallStats.avgAge || 0 }}</h3>
          <p>平均年龄</p>
        </div>
      </div>
    </div>

    <!-- 性别统计图表 -->
    <div class="chart-container">
      <div class="chart-header">
        <h2>性别分布</h2>
        <button @click="exportData('gender')" class="btn btn-primary">导出数据</button>
      </div>
      <div class="chart-content">
        <div class="gender-chart">
          <div v-for="item in genderStats" :key="item.gender" class="gender-item">
            <div class="gender-bar" :style="{ height: getGenderPercentage(item.count) + '%' }">
              <span class="gender-count">{{ item.count }}</span>
            </div>
            <div class="gender-label">{{ item.gender === '男' ? '👨 男生' : '👩 女生' }}</div>
            <div class="gender-percentage">{{ getGenderPercentage(item.count) }}%</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 专业分布图表 -->
    <div class="chart-container">
      <div class="chart-header">
        <h2>专业分布</h2>
        <button @click="exportData('major')" class="btn btn-primary">导出数据</button>
      </div>
      <div class="chart-content">
        <div class="major-chart">
          <div v-for="item in majorStats" :key="item.major" class="major-item">
            <div class="major-info">
              <span class="major-name">{{ item.major }}</span>
              <span class="major-count">{{ item.count }}人</span>
            </div>
            <div class="major-bar">
              <div class="major-progress" :style="{ width: getMajorPercentage(item.count) + '%' }"></div>
            </div>
            <div class="major-percentage">{{ getMajorPercentage(item.count) }}%</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 班级分布图表 -->
    <div class="chart-container">
      <div class="chart-header">
        <h2>班级分布</h2>
        <button @click="exportData('class')" class="btn btn-primary">导出数据</button>
      </div>
      <div class="chart-content">
        <div class="class-chart">
          <div v-for="item in classStats" :key="item.className" class="class-item">
            <div class="class-name">{{ item.className }}</div>
            <div class="class-bar">
              <div class="class-progress" :style="{ width: getClassPercentage(item.count) + '%' }"></div>
            </div>
            <div class="class-info">
              <span class="class-count">{{ item.count }}人</span>
              <span class="class-percentage">{{ getClassPercentage(item.count) }}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import {
  getOverallStatistics,
  getGenderStatistics,
  getMajorDistribution,
  getClassDistribution
} from '../api/statistics'

const overallStats = ref({})
const genderStats = ref([])
const majorStats = ref([])
const classStats = ref([])

// 加载统计数据
async function loadStatistics() {
  try {
    // 加载整体统计
    const overallRes = await getOverallStatistics()
    overallStats.value = overallRes.data
    
    // 加载性别统计
    const genderRes = await getGenderStatistics()
    genderStats.value = genderRes.data
    
    // 加载专业分布
    const majorRes = await getMajorDistribution()
    majorStats.value = majorRes.data
    
    // 加载班级分布
    const classRes = await getClassDistribution()
    classStats.value = classRes.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
    // 使用模拟数据
    useMockData()
  }
}

// 模拟数据（当后端接口不可用时使用）
function useMockData() {
  overallStats.value = {
    totalStudents: 156,
    totalClasses: 8,
    totalMajors: 6,
    avgAge: 20.5
  }
  
  genderStats.value = [
    { gender: '男', count: 89 },
    { gender: '女', count: 67 }
  ]
  
  majorStats.value = [
    { major: '计算机科学与技术', count: 45 },
    { major: '软件工程', count: 38 },
    { major: '电子信息工程', count: 28 },
    { major: '机械工程', count: 22 },
    { major: '工商管理', count: 15 },
    { major: '英语', count: 8 }
  ]
  
  classStats.value = [
    { className: '计算机2101班', count: 32 },
    { className: '软件2101班', count: 28 },
    { className: '电子2101班', count: 25 },
    { className: '机械2101班', count: 22 },
    { className: '计算机2102班', count: 20 },
    { className: '软件2102班', count: 18 },
    { className: '工商2101班', count: 15 },
    { className: '英语2101班', count: 8 }
  ]
}

// 计算性别百分比
function getGenderPercentage(count) {
  const total = genderStats.value.reduce((sum, item) => sum + item.count, 0)
  return total > 0 ? Math.round((count / total) * 100) : 0
}

// 计算专业百分比
function getMajorPercentage(count) {
  const total = majorStats.value.reduce((sum, item) => sum + item.count, 0)
  return total > 0 ? Math.round((count / total) * 100) : 0
}

// 计算班级百分比
function getClassPercentage(count) {
  const total = classStats.value.reduce((sum, item) => sum + item.count, 0)
  return total > 0 ? Math.round((count / total) * 100) : 0
}

// 导出数据功能
function exportData(type) {
  let data, filename, content
  
  switch (type) {
    case 'gender':
      data = genderStats.value
      filename = '性别统计.csv'
      content = '性别,人数,百分比\n' + data.map(item => 
        `${item.gender},${item.count},${getGenderPercentage(item.count)}%`
      ).join('\n')
      break
    case 'major':
      data = majorStats.value
      filename = '专业分布.csv'
      content = '专业名称,人数,百分比\n' + data.map(item => 
        `${item.major},${item.count},${getMajorPercentage(item.count)}%`
      ).join('\n')
      break
    case 'class':
      data = classStats.value
      filename = '班级分布.csv'
      content = '班级名称,人数,百分比\n' + data.map(item => 
        `${item.className},${item.count},${getClassPercentage(item.count)}%`
      ).join('\n')
      break
  }
  
  // 创建下载链接
  const blob = new Blob(['\uFEFF' + content], { type: 'text/csv;charset=utf-8;' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename
  link.click()
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.statistics-management {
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

/* 统计卡片样式 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 25px;
  border-radius: 12px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  font-size: 3rem;
}

.stat-content h3 {
  font-size: 2.5rem;
  margin-bottom: 5px;
  font-weight: 600;
}

.stat-content p {
  opacity: 0.9;
  font-size: 1rem;
}

/* 图表容器样式 */
.chart-container {
  background: white;
  border-radius: 12px;
  padding: 25px;
  margin-bottom: 25px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-header h2 {
  color: #2c3e50;
  font-size: 1.5rem;
  font-weight: 600;
}

/* 性别图表样式 */
.gender-chart {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  height: 200px;
  gap: 40px;
  padding: 20px 0;
}

.gender-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.gender-bar {
  width: 60px;
  background: linear-gradient(to top, #007bff, #0056b3);
  border-radius: 4px 4px 0 0;
  position: relative;
  transition: height 0.5s ease;
}

.gender-count {
  position: absolute;
  top: -25px;
  left: 50%;
  transform: translateX(-50%);
  background: #2c3e50;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.gender-label {
  font-weight: 600;
  color: #2c3e50;
}

.gender-percentage {
  font-size: 14px;
  color: #6c757d;
  font-weight: 500;
}

/* 专业图表样式 */
.major-chart {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.major-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px 0;
}

.major-info {
  display: flex;
  justify-content: space-between;
  width: 200px;
  font-weight: 500;
}

.major-name {
  color: #2c3e50;
}

.major-count {
  color: #6c757d;
  font-size: 14px;
}

.major-bar {
  flex: 1;
  height: 20px;
  background: #e9ecef;
  border-radius: 10px;
  overflow: hidden;
}

.major-progress {
  height: 100%;
  background: linear-gradient(90deg, #28a745, #20c997);
  border-radius: 10px;
  transition: width 0.5s ease;
}

.major-percentage {
  width: 50px;
  text-align: right;
  font-weight: 600;
  color: #28a745;
}

/* 班级图表样式 */
.class-chart {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 15px;
}

.class-item {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  border-left: 4px solid #007bff;
}

.class-name {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.class-bar {
  height: 12px;
  background: #e9ecef;
  border-radius: 6px;
  overflow: hidden;
  margin-bottom: 5px;
}

.class-progress {
  height: 100%;
  background: linear-gradient(90deg, #ffc107, #fd7e14);
  border-radius: 6px;
  transition: width 0.5s ease;
}

.class-info {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
}

.class-count {
  color: #6c757d;
}

.class-percentage {
  font-weight: 600;
  color: #fd7e14;
}

/* 按钮样式 */
.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-primary:hover {
  background-color: #0056b3;
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .statistics-management {
    padding: 10px;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .chart-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
  
  .gender-chart {
    gap: 20px;
    height: 150px;
  }
  
  .gender-bar {
    width: 40px;
  }
  
  .class-chart {
    grid-template-columns: 1fr;
  }
  
  .major-info {
    width: 150px;
  }
}
</style>