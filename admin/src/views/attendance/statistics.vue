<template>
  <div class="attendance-statistics-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考勤统计</span>
        </div>
      </template>

      <!-- 查询表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="员工">
          <el-select
            v-model="searchForm.employeeId"
            placeholder="请选择员工"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="emp in employeeList"
              :key="emp.employeeId"
              :label="emp.name"
              :value="emp.employeeId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="请选择开始日期"
            value-format="YYYY-MM-DD"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="请选择结束日期"
            value-format="YYYY-MM-DD"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 统计卡片 -->
      <div class="statistics-cards" v-if="statistics">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value">{{ statistics.totalDays || 0 }}</div>
                <div class="stat-label">总天数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value success">{{ statistics.normalCount || 0 }}</div>
                <div class="stat-label">正常天数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value warning">{{ statistics.lateCount || 0 }}</div>
                <div class="stat-label">迟到次数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value warning">{{ statistics.earlyCount || 0 }}</div>
                <div class="stat-label">早退次数</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value danger">{{ statistics.absentCount || 0 }}</div>
                <div class="stat-label">缺勤天数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value info">{{ statistics.leaveCount || 0 }}</div>
                <div class="stat-label">请假天数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value primary">{{ statistics.totalWorkHours || 0 }}</div>
                <div class="stat-label">总工作时长（小时）</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value">
                  {{ statistics.totalDays > 0 ? ((statistics.normalCount / statistics.totalDays) * 100).toFixed(1) : 0 }}%
                </div>
                <div class="stat-label">出勤率</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AttendanceApi from '@/api/AttendanceApi'
import EmployeeApi from '@/api/EmployeeApi'

// 数据
const employeeList = ref([])
const statistics = ref(null)
const searchForm = reactive({
  employeeId: null,
  startDate: null,
  endDate: null
})

// 加载员工列表
const loadEmployees = async () => {
  try {
    const response = await EmployeeApi.getPage({ page: 1, size: 1000, status: 1 })
    if (response.status === 0 && response.data) {
      employeeList.value = response.data
    }
  } catch (error) {
    console.error('获取员工列表失败:', error)
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const params = {
      ...searchForm
    }
    const response = await AttendanceApi.getStatistics(params)
    if (response.status === 0 && response.data) {
      statistics.value = response.data
    } else {
      ElMessage.error(response.msg || '获取统计失败')
    }
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  loadStatistics()
}

// 重置
const handleReset = () => {
  searchForm.employeeId = null
  searchForm.startDate = null
  searchForm.endDate = null
  handleSearch()
}

// 初始化
onMounted(() => {
  loadEmployees()
  // 默认查询本月数据
  const now = new Date()
  const firstDay = new Date(now.getFullYear(), now.getMonth(), 1)
  searchForm.startDate = firstDay.toISOString().split('T')[0]
  searchForm.endDate = now.toISOString().split('T')[0]
  loadStatistics()
})
</script>

<style lang="scss" scoped>
.attendance-statistics-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }

  .statistics-cards {
    margin-top: 20px;

    .stat-card {
      text-align: center;
      padding: 20px;

      .stat-value {
        font-size: 36px;
        font-weight: bold;
        color: #409eff;
        margin-bottom: 10px;

        &.success {
          color: #67c23a;
        }

        &.warning {
          color: #e6a23c;
        }

        &.danger {
          color: #f56c6c;
        }

        &.info {
          color: #909399;
        }

        &.primary {
          color: #409eff;
        }
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
      }
    }
  }
}
</style>
