<template>
  <div class="salary-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>薪资发放记录</span>
          <div>
            <el-button type="success" @click="handleBatchGenerate">批量生成</el-button>
            <el-button type="primary" @click="handleAdd">新增薪资</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索表单 -->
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
        <el-form-item label="薪资月份">
          <el-date-picker
            v-model="searchForm.salaryMonth"
            type="month"
            placeholder="请选择月份"
            value-format="YYYY-MM"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="全部" :value="null" />
            <el-option label="待发放" :value="1" />
            <el-option label="已发放" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table
        :data="tableData"
        border
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="salaryMonth" label="薪资月份" width="120" align="center" />
        <el-table-column prop="employeeId" label="员工" width="120" align="center">
          <template #default="{ row }">
            {{ getEmployeeName(row.employeeId) }}
          </template>
        </el-table-column>
        <el-table-column prop="baseSalary" label="基本工资" width="120" align="right">
          <template #default="{ row }">
            {{ formatMoney(row.baseSalary) }}
          </template>
        </el-table-column>
        <el-table-column prop="performanceBonus" label="绩效奖金" width="120" align="right">
          <template #default="{ row }">
            {{ formatMoney(row.performanceBonus) }}
          </template>
        </el-table-column>
        <el-table-column prop="overtimePay" label="加班费" width="120" align="right">
          <template #default="{ row }">
            {{ formatMoney(row.overtimePay) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="应发总额" width="120" align="right">
          <template #default="{ row }">
            <span style="font-weight: bold; color: #409eff">{{ formatMoney(row.totalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deduction" label="扣款" width="100" align="right">
          <template #default="{ row }">
            {{ formatMoney(row.deduction) }}
          </template>
        </el-table-column>
        <el-table-column prop="tax" label="个税" width="100" align="right">
          <template #default="{ row }">
            {{ formatMoney(row.tax) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实发金额" width="120" align="right">
          <template #default="{ row }">
            <span style="font-weight: bold; color: #67c23a">{{ formatMoney(row.actualAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payDate" label="发放日期" width="120" align="center">
          <template #default="{ row }">
            {{ row.payDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleViewDetails(row)" v-if="row.status !== 1">明细</el-button>
            <el-button type="warning" link @click="handlePay(row)" v-if="row.status === 1">发放</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 批量操作 -->
      <div class="batch-actions" v-if="selectedRows.length > 0">
        <el-button type="success" @click="handleBatchPay">批量发放（{{ selectedRows.length }}条）</el-button>
      </div>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 30, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="员工" prop="employeeId">
              <el-select
                v-model="formData.employeeId"
                placeholder="请选择员工"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="emp in employeeList"
                  :key="emp.employeeId"
                  :label="emp.name"
                  :value="emp.employeeId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资月份" prop="salaryMonth">
              <el-date-picker
                v-model="formData.salaryMonth"
                type="month"
                placeholder="请选择月份"
                value-format="YYYY-MM"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider>收入项</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="基本工资" prop="baseSalary">
              <el-input-number
                v-model="formData.baseSalary"
                :precision="2"
                :min="0"
                placeholder="请输入基本工资"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="绩效奖金" prop="performanceBonus">
              <el-input-number
                v-model="formData.performanceBonus"
                :precision="2"
                :min="0"
                placeholder="请输入绩效奖金"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="加班费" prop="overtimePay">
              <el-input-number
                v-model="formData.overtimePay"
                :precision="2"
                :min="0"
                placeholder="请输入加班费"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="津贴补贴" prop="allowance">
              <el-input-number
                v-model="formData.allowance"
                :precision="2"
                :min="0"
                placeholder="请输入津贴补贴"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider>支出项</el-divider>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="扣款" prop="deduction">
              <el-input-number
                v-model="formData.deduction"
                :precision="2"
                :min="0"
                placeholder="请输入扣款"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="个人所得税" prop="tax">
              <el-input-number
                v-model="formData.tax"
                :precision="2"
                :min="0"
                placeholder="请输入个人所得税"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="社保扣款" prop="socialInsurance">
              <el-input-number
                v-model="formData.socialInsurance"
                :precision="2"
                :min="0"
                placeholder="请输入社保扣款"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="公积金扣款" prop="housingFund">
              <el-input-number
                v-model="formData.housingFund"
                :precision="2"
                :min="0"
                placeholder="请输入公积金扣款"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="应发总额" prop="totalAmount">
              <el-input-number
                v-model="formData.totalAmount"
                :precision="2"
                :min="0"
                placeholder="自动计算"
                style="width: 100%"
                :disabled="true"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实发金额" prop="actualAmount">
              <el-input-number
                v-model="formData.actualAmount"
                :precision="2"
                :min="0"
                placeholder="自动计算"
                style="width: 100%"
                :disabled="true"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待发放" :value="1" />
            <el-option label="已发放" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 批量生成对话框 -->
    <el-dialog
      v-model="batchGenerateDialogVisible"
      title="批量生成薪资"
      width="500px"
      @close="handleBatchGenerateDialogClose"
    >
      <el-form
        ref="batchGenerateFormRef"
        :model="batchGenerateForm"
        :rules="batchGenerateFormRules"
        label-width="120px"
      >
        <el-form-item label="薪资月份" prop="salaryMonth">
          <el-date-picker
            v-model="batchGenerateForm.salaryMonth"
            type="month"
            placeholder="请选择月份"
            value-format="YYYY-MM"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门" prop="departmentId">
          <el-select
            v-model="batchGenerateForm.departmentId"
            placeholder="请选择部门（不选则生成所有员工）"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="dept in departmentList"
              :key="dept.departmentId"
              :label="dept.departmentName"
              :value="dept.departmentId"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="batchGenerateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleBatchGenerateSubmit" :loading="batchGenerateLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 薪资明细对话框 -->
    <el-dialog
      v-model="detailsDialogVisible"
      title="薪资明细"
      width="700px"
    >
      <el-table :data="salaryDetails" border stripe v-loading="loadingDetails">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="itemType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.itemType === 1 ? 'success' : 'danger'">
              {{ row.itemType === 1 ? '收入' : '支出' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="itemName" label="项目名称" width="200" align="center" />
        <el-table-column prop="amount" label="金额" width="150" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.itemType === 1 ? '#67c23a' : '#f56c6c' }">
              {{ row.itemType === 1 ? '+' : '-' }}{{ formatMoney(row.amount) }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import SalaryApi from '@/api/SalaryApi'
import EmployeeApi from '@/api/EmployeeApi'
import DepartmentApi from '@/api/DepartmentApi'

// 数据
const loading = ref(false)
const loadingDetails = ref(false)
const tableData = ref([])
const selectedRows = ref([])
const employeeList = ref([])
const departmentList = ref([])
const searchForm = reactive({
  employeeId: null,
  salaryMonth: null,
  status: null
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增薪资')
const submitLoading = ref(false)
const formRef = ref(null)
const formData = reactive({
  salaryId: null,
  employeeId: null,
  salaryMonth: null,
  baseSalary: null,
  performanceBonus: null,
  overtimePay: null,
  allowance: null,
  deduction: null,
  tax: null,
  socialInsurance: null,
  housingFund: null,
  totalAmount: null,
  actualAmount: null,
  status: 1,
  remark: ''
})

// 批量生成对话框
const batchGenerateDialogVisible = ref(false)
const batchGenerateFormRef = ref(null)
const batchGenerateLoading = ref(false)
const batchGenerateForm = reactive({
  salaryMonth: null,
  departmentId: null
})

// 薪资明细对话框
const detailsDialogVisible = ref(false)
const salaryDetails = ref([])

// 表单验证规则
const formRules = {
  employeeId: [
    { required: true, message: '请选择员工', trigger: 'change' }
  ],
  salaryMonth: [
    { required: true, message: '请选择薪资月份', trigger: 'change' }
  ]
}

const batchGenerateFormRules = {
  salaryMonth: [
    { required: true, message: '请选择薪资月份', trigger: 'change' }
  ]
}

// 格式化金额
const formatMoney = (amount) => {
  if (amount == null) return '0.00'
  return Number(amount).toFixed(2)
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    1: '待发放',
    2: '已发放',
    3: '已取消'
  }
  return statusMap[status] || '-'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || ''
}

// 获取员工名称
const getEmployeeName = (employeeId) => {
  if (!employeeId) return '-'
  const emp = employeeList.value.find(e => e.employeeId === employeeId)
  return emp ? emp.name : employeeId
}

// 计算应发总额和实发金额
const calculateAmounts = () => {
  const base = formData.baseSalary || 0
  const performance = formData.performanceBonus || 0
  const overtime = formData.overtimePay || 0
  const allowance = formData.allowance || 0
  
  // 应发总额
  formData.totalAmount = base + performance + overtime + allowance
  
  // 实发金额 = 应发总额 - 扣款 - 个税 - 社保 - 公积金
  const deduction = formData.deduction || 0
  const tax = formData.tax || 0
  const socialInsurance = formData.socialInsurance || 0
  const housingFund = formData.housingFund || 0
  
  formData.actualAmount = Math.max(0, formData.totalAmount - deduction - tax - socialInsurance - housingFund)
}

// 监听表单数据变化，自动计算
watch(
  () => [
    formData.baseSalary,
    formData.performanceBonus,
    formData.overtimePay,
    formData.allowance,
    formData.deduction,
    formData.tax,
    formData.socialInsurance,
    formData.housingFund
  ],
  () => {
    calculateAmounts()
  },
  { deep: true }
)

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const response = await SalaryApi.getPage(params)
    if (response.status === 0) {
      tableData.value = response.data || []
      pagination.total = response.recordsTotal || 0
    } else {
      ElMessage.error(response.msg || '获取列表失败')
    }
  } catch (error) {
    console.error('获取列表失败:', error)
  } finally {
    loading.value = false
  }
}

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

// 搜索
const handleSearch = () => {
  pagination.page = 1
  getList()
}

// 重置
const handleReset = () => {
  searchForm.employeeId = null
  searchForm.salaryMonth = null
  searchForm.status = null
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size
  pagination.page = 1
  getList()
}

// 当前页改变
const handleCurrentChange = (page) => {
  pagination.page = page
  getList()
}

// 选择改变
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增薪资'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑薪资'
  try {
    const response = await SalaryApi.getDetail(row.salaryId)
    if (response.status === 0 && response.data) {
      Object.assign(formData, response.data)
      dialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该薪资记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await SalaryApi.delete(row.salaryId)
      if (response.status === 0) {
        ElMessage.success('删除成功')
        getList()
      } else {
        ElMessage.error(response.msg || '删除失败')
      }
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

// 发放
const handlePay = (row) => {
  ElMessageBox.confirm('确定要发放该薪资吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await SalaryApi.paySalary(row.salaryId)
      if (response.status === 0) {
        ElMessage.success('发放成功')
        getList()
      } else {
        ElMessage.error(response.msg || '发放失败')
      }
    } catch (error) {
      console.error('发放失败:', error)
    }
  }).catch(() => {})
}

// 批量发放
const handleBatchPay = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要发放的薪资记录')
    return
  }
  
  ElMessageBox.confirm(`确定要批量发放 ${selectedRows.value.length} 条薪资记录吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const ids = selectedRows.value.map(row => row.salaryId)
      const response = await SalaryApi.batchPaySalary(ids)
      if (response.status === 0) {
        ElMessage.success(response.msg || '批量发放成功')
        selectedRows.value = []
        getList()
      } else {
        ElMessage.error(response.msg || '批量发放失败')
      }
    } catch (error) {
      console.error('批量发放失败:', error)
    }
  }).catch(() => {})
}

// 查看明细
const handleViewDetails = async (row) => {
  loadingDetails.value = true
  try {
    const response = await SalaryApi.getDetails(row.salaryId)
    if (response.status === 0 && response.data) {
      salaryDetails.value = response.data
      detailsDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取明细失败')
    }
  } catch (error) {
    console.error('获取明细失败:', error)
  } finally {
    loadingDetails.value = false
  }
}

// 批量生成
const handleBatchGenerate = () => {
  batchGenerateDialogVisible.value = true
}

// 批量生成提交
const handleBatchGenerateSubmit = async () => {
  if (!batchGenerateFormRef.value) return

  await batchGenerateFormRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    batchGenerateLoading.value = true
    try {
      const response = await SalaryApi.batchGenerateSalary(
        batchGenerateForm.salaryMonth,
        batchGenerateForm.departmentId
      )
      if (response.status === 0) {
        ElMessage.success(response.msg || '批量生成成功')
        batchGenerateDialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || '批量生成失败')
      }
    } catch (error) {
      console.error('批量生成失败:', error)
    } finally {
      batchGenerateLoading.value = false
    }
  })
}

// 批量生成对话框关闭
const handleBatchGenerateDialogClose = () => {
  batchGenerateForm.salaryMonth = null
  batchGenerateForm.departmentId = null
  if (batchGenerateFormRef.value) {
    batchGenerateFormRef.value.clearValidate()
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    submitLoading.value = true
    try {
      const apiMethod = formData.salaryId ? SalaryApi.update : SalaryApi.add
      const response = await apiMethod(formData)
      if (response.status === 0) {
        ElMessage.success(formData.salaryId ? '更新成功' : '新增成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || (formData.salaryId ? '更新失败' : '新增失败'))
      }
    } catch (error) {
      console.error('提交失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    salaryId: null,
    employeeId: null,
    salaryMonth: null,
    baseSalary: null,
    performanceBonus: null,
    overtimePay: null,
    allowance: null,
    deduction: null,
    tax: null,
    socialInsurance: null,
    housingFund: null,
    totalAmount: null,
    actualAmount: null,
    status: 1,
    remark: ''
  })
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 初始化
onMounted(() => {
  loadEmployees()
  loadDepartments()
  getList()
})
</script>

<style lang="scss" scoped>
.salary-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }

  .batch-actions {
    margin: 20px 0;
  }

  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
