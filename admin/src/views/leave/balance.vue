<template>
  <div class="balance-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>假期余额管理</span>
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
            @change="handleEmployeeChange"
          >
            <el-option
              v-for="emp in employeeList"
              :key="emp.employeeId"
              :label="emp.name"
              :value="emp.employeeId"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>

      <!-- 余额信息 -->
      <el-card v-if="balanceData" shadow="never" style="margin-top: 20px">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="员工姓名">
            {{ getEmployeeName(balanceData.employeeId) }}
          </el-descriptions-item>
          <el-descriptions-item label="年假余额">
            <span style="font-size: 18px; font-weight: bold; color: #409eff">
              {{ balanceData.annualLeave || 0 }} 天
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="病假余额">
            <span style="font-size: 18px; font-weight: bold; color: #67c23a">
              {{ balanceData.sickLeave || 0 }} 天
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="调休余额">
            <span style="font-size: 18px; font-weight: bold; color: #e6a23c">
              {{ balanceData.compensatoryLeave || 0 }} 天
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ balanceData.remark || '-' }}
          </el-descriptions-item>
        </el-descriptions>

        <div style="margin-top: 20px">
          <el-button type="primary" @click="handleEdit">编辑余额</el-button>
        </div>
      </el-card>

      <el-empty v-else description="请选择员工查询余额" />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="编辑假期余额"
      width="600px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="年假余额" prop="annualLeave">
          <el-input-number
            v-model="formData.annualLeave"
            :precision="2"
            :min="0"
            placeholder="请输入年假余额"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="病假余额" prop="sickLeave">
          <el-input-number
            v-model="formData.sickLeave"
            :precision="2"
            :min="0"
            placeholder="请输入病假余额"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="调休余额" prop="compensatoryLeave">
          <el-input-number
            v-model="formData.compensatoryLeave"
            :precision="2"
            :min="0"
            placeholder="请输入调休余额"
            style="width: 100%"
          />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import LeaveApi from '@/api/LeaveApi'
import EmployeeApi from '@/api/EmployeeApi'

// 数据
const employeeList = ref([])
const balanceData = ref(null)
const searchForm = reactive({
  employeeId: null
})

// 对话框
const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const formData = reactive({
  balanceId: null,
  employeeId: null,
  annualLeave: null,
  sickLeave: null,
  compensatoryLeave: null,
  remark: ''
})

// 表单验证规则
const formRules = {
  annualLeave: [
    { required: true, message: '请输入年假余额', trigger: 'blur' }
  ],
  sickLeave: [
    { required: true, message: '请输入病假余额', trigger: 'blur' }
  ],
  compensatoryLeave: [
    { required: true, message: '请输入调休余额', trigger: 'blur' }
  ]
}

// 获取员工名称
const getEmployeeName = (employeeId) => {
  if (!employeeId) return '-'
  const emp = employeeList.value.find(e => e.employeeId === employeeId)
  return emp ? emp.name : employeeId
}

// 加载员工列表
const loadEmployees = async () => {
  try {
    const response = await EmployeeApi.getPage({ page: 1, size: 1000 })
    if (response.status === 0 && response.data) {
      employeeList.value = response.data
    }
  } catch (error) {
    console.error('获取员工列表失败:', error)
  }
}

// 员工改变
const handleEmployeeChange = async (employeeId) => {
  if (employeeId) {
    await handleSearch()
  } else {
    balanceData.value = null
  }
}

// 查询
const handleSearch = async () => {
  if (!searchForm.employeeId) {
    ElMessage.warning('请选择员工')
    return
  }

  try {
    const response = await LeaveApi.getLeaveBalance(searchForm.employeeId)
    if (response.status === 0 && response.data) {
      balanceData.value = response.data
    } else {
      ElMessage.error(response.msg || '获取余额失败')
    }
  } catch (error) {
    console.error('获取余额失败:', error)
  }
}

// 编辑
const handleEdit = () => {
  if (!balanceData.value) {
    ElMessage.warning('请先查询员工余额')
    return
  }

  Object.assign(formData, {
    balanceId: balanceData.value.balanceId,
    employeeId: balanceData.value.employeeId,
    annualLeave: balanceData.value.annualLeave,
    sickLeave: balanceData.value.sickLeave,
    compensatoryLeave: balanceData.value.compensatoryLeave,
    remark: balanceData.value.remark || ''
  })
  dialogVisible.value = true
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
      const response = await LeaveApi.updateLeaveBalance(formData)
      if (response.status === 0) {
        ElMessage.success('更新成功')
        dialogVisible.value = false
        await handleSearch()
      } else {
        ElMessage.error(response.msg || '更新失败')
      }
    } catch (error) {
      console.error('更新失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    balanceId: null,
    employeeId: null,
    annualLeave: null,
    sickLeave: null,
    compensatoryLeave: null,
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
})
</script>

<style lang="scss" scoped>
.balance-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }
}
</style>
