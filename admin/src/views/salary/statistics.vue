<template>
  <div class="salary-statistics-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>薪资统计</span>
        </div>
      </template>

      <!-- 查询表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="薪资月份">
          <el-date-picker
            v-model="searchForm.salaryMonth"
            type="month"
            placeholder="请选择月份"
            value-format="YYYY-MM"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="部门">
          <el-select
            v-model="searchForm.departmentId"
            placeholder="请选择部门"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="dept in departmentList"
              :key="dept.departmentId"
              :label="dept.departmentName"
              :value="dept.departmentId"
            />
          </el-select>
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
                <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
                <div class="stat-label">薪资记录数</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value success">{{ formatMoney(statistics.totalBaseSalary) }}</div>
                <div class="stat-label">基本工资总额</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value success">{{ formatMoney(statistics.totalPerformanceBonus) }}</div>
                <div class="stat-label">绩效奖金总额</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value success">{{ formatMoney(statistics.totalOvertimePay) }}</div>
                <div class="stat-label">加班费总额</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        <el-row :gutter="20" style="margin-top: 20px">
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value danger">{{ formatMoney(statistics.totalDeduction) }}</div>
                <div class="stat-label">扣款总额</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value danger">{{ formatMoney(statistics.totalTax) }}</div>
                <div class="stat-label">个税总额</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value primary">{{ formatMoney(statistics.totalAmount) }}</div>
                <div class="stat-label">应发总额</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover">
              <div class="stat-card">
                <div class="stat-value success">{{ formatMoney(statistics.totalActualAmount) }}</div>
                <div class="stat-label">实发总额</div>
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
import SalaryApi from '@/api/SalaryApi'
import DepartmentApi from '@/api/DepartmentApi'

// 数据
const departmentList = ref([])
const statistics = ref(null)
const searchForm = reactive({
  salaryMonth: null,
  departmentId: null
})

// 格式化金额
const formatMoney = (amount) => {
  if (amount == null) return '0.00'
  return Number(amount).toFixed(2)
}

// 加载部门列表
const loadDepartments = async () => {
  try {
    const response = await DepartmentApi.listAll()
    if (response.status === 0 && response.data) {
      departmentList.value = response.data
    }
  } catch (error) {
    console.error('获取部门列表失败:', error)
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const params = {
      ...searchForm
    }
    const response = await SalaryApi.getStatistics(params)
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
  searchForm.salaryMonth = null
  searchForm.departmentId = null
  handleSearch()
}

// 初始化
onMounted(() => {
  loadDepartments()
  // 默认查询本月数据
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  searchForm.salaryMonth = `${year}-${month}`
  loadStatistics()
})
</script>

<style lang="scss" scoped>
.salary-statistics-container {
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
        font-size: 28px;
        font-weight: bold;
        color: #409eff;
        margin-bottom: 10px;

        &.success {
          color: #67c23a;
        }

        &.danger {
          color: #f56c6c;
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
