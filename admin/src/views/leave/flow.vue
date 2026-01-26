<template>
  <div class="flow-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>审批流程配置</span>
          <el-button type="primary" @click="handleAdd">新增配置</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="leaveType" label="请假类型" width="120" align="center">
          <template #default="{ row }">
            {{ getLeaveTypeText(row.leaveType) }}
          </template>
        </el-table-column>
        <el-table-column prop="daysThreshold" label="天数阈值" width="120" align="center" />
        <el-table-column label="一级审批" width="150" align="center">
          <template #default="{ row }">
            {{ getApproverTypeText(row.level1ApproverType) }}
          </template>
        </el-table-column>
        <el-table-column label="二级审批" width="150" align="center">
          <template #default="{ row }">
            {{ row.level2ApproverType ? getApproverTypeText(row.level2ApproverType) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="三级审批" width="150" align="center">
          <template #default="{ row }">
            {{ row.level3ApproverType ? getApproverTypeText(row.level3ApproverType) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑对话框 -->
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
        label-width="150px"
      >
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="formData.leaveType" placeholder="请选择请假类型" style="width: 100%" :disabled="!!formData.flowId">
            <el-option label="年假" :value="1" />
            <el-option label="病假" :value="2" />
            <el-option label="事假" :value="3" />
            <el-option label="婚假" :value="4" />
            <el-option label="产假" :value="5" />
            <el-option label="陪产假" :value="6" />
            <el-option label="调休" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="天数阈值" prop="daysThreshold">
          <el-input-number
            v-model="formData.daysThreshold"
            :precision="2"
            :min="0"
            placeholder="超过此天数需要多级审批"
            style="width: 100%"
          />
        </el-form-item>

        <el-divider>一级审批</el-divider>
        <el-form-item label="审批人类型" prop="level1ApproverType">
          <el-select v-model="formData.level1ApproverType" placeholder="请选择审批人类型" style="width: 100%">
            <el-option label="直接上级" :value="1" />
            <el-option label="部门经理" :value="2" />
            <el-option label="指定人员" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="指定审批人" v-if="formData.level1ApproverType === 3">
          <el-select v-model="formData.level1ApproverId" placeholder="请选择审批人" filterable style="width: 100%">
            <el-option
              v-for="emp in employeeList"
              :key="emp.employeeId"
              :label="emp.name"
              :value="emp.employeeId"
            />
          </el-select>
        </el-form-item>

        <el-divider>二级审批（可选）</el-divider>
        <el-form-item label="审批人类型">
          <el-select v-model="formData.level2ApproverType" placeholder="请选择审批人类型" clearable style="width: 100%">
            <el-option label="直接上级" :value="1" />
            <el-option label="部门经理" :value="2" />
            <el-option label="指定人员" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="指定审批人" v-if="formData.level2ApproverType === 3">
          <el-select v-model="formData.level2ApproverId" placeholder="请选择审批人" filterable style="width: 100%">
            <el-option
              v-for="emp in employeeList"
              :key="emp.employeeId"
              :label="emp.name"
              :value="emp.employeeId"
            />
          </el-select>
        </el-form-item>

        <el-divider>三级审批（可选）</el-divider>
        <el-form-item label="审批人类型">
          <el-select v-model="formData.level3ApproverType" placeholder="请选择审批人类型" clearable style="width: 100%">
            <el-option label="直接上级" :value="1" />
            <el-option label="部门经理" :value="2" />
            <el-option label="指定人员" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="指定审批人" v-if="formData.level3ApproverType === 3">
          <el-select v-model="formData.level3ApproverId" placeholder="请选择审批人" filterable style="width: 100%">
            <el-option
              v-for="emp in employeeList"
              :key="emp.employeeId"
              :label="emp.name"
              :value="emp.employeeId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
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
const loading = ref(false)
const tableData = ref([])
const employeeList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增配置')
const submitLoading = ref(false)
const formRef = ref(null)
const formData = reactive({
  flowId: null,
  leaveType: null,
  daysThreshold: null,
  level1ApproverType: 1,
  level1ApproverId: null,
  level2ApproverType: null,
  level2ApproverId: null,
  level3ApproverType: null,
  level3ApproverId: null,
  status: 1
})

// 表单验证规则
const formRules = {
  leaveType: [
    { required: true, message: '请选择请假类型', trigger: 'change' }
  ],
  level1ApproverType: [
    { required: true, message: '请选择一级审批人类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 获取请假类型文本
const getLeaveTypeText = (type) => {
  const typeMap = {
    1: '年假',
    2: '病假',
    3: '事假',
    4: '婚假',
    5: '产假',
    6: '陪产假',
    7: '调休'
  }
  return typeMap[type] || '-'
}

// 获取审批人类型文本
const getApproverTypeText = (type) => {
  const typeMap = {
    1: '直接上级',
    2: '部门经理',
    3: '指定人员'
  }
  return typeMap[type] || '-'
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

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const response = await LeaveApi.getAllApprovalFlows()
    if (response.status === 0 && response.data) {
      tableData.value = response.data || []
    } else {
      ElMessage.error(response.msg || '获取列表失败')
    }
  } catch (error) {
    console.error('获取列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增配置'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑配置'
  Object.assign(formData, {
    flowId: row.flowId,
    leaveType: row.leaveType,
    daysThreshold: row.daysThreshold,
    level1ApproverType: row.level1ApproverType,
    level1ApproverId: row.level1ApproverId,
    level2ApproverType: row.level2ApproverType,
    level2ApproverId: row.level2ApproverId,
    level3ApproverType: row.level3ApproverType,
    level3ApproverId: row.level3ApproverId,
    status: row.status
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
      const response = await LeaveApi.saveApprovalFlow(formData)
      if (response.status === 0) {
        ElMessage.success(formData.flowId ? '更新成功' : '新增成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || (formData.flowId ? '更新失败' : '新增失败'))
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
    flowId: null,
    leaveType: null,
    daysThreshold: null,
    level1ApproverType: 1,
    level1ApproverId: null,
    level2ApproverType: null,
    level2ApproverId: null,
    level3ApproverType: null,
    level3ApproverId: null,
    status: 1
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
  getList()
})
</script>

<style lang="scss" scoped>
.flow-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
