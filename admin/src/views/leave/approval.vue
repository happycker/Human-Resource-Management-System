<template>
  <div class="approval-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>待审批列表</span>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="employeeId" label="申请人" width="120" align="center">
          <template #default="{ row }">
            {{ getEmployeeName(row.employeeId) }}
          </template>
        </el-table-column>
        <el-table-column prop="leaveType" label="请假类型" width="100" align="center">
          <template #default="{ row }">
            {{ getLeaveTypeText(row.leaveType) }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" align="center" />
        <el-table-column prop="endDate" label="结束日期" width="120" align="center" />
        <el-table-column prop="days" label="请假天数" width="100" align="center" />
        <el-table-column prop="reason" label="请假原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="180" align="center" />
        <el-table-column label="操作" width="250" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="success" link @click="handleApprove(row, 1)">通过</el-button>
            <el-button type="danger" link @click="handleApprove(row, 2)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>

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

    <!-- 审批对话框 -->
    <el-dialog
      v-model="approvalDialogVisible"
      :title="approvalTitle"
      width="600px"
      @close="handleApprovalDialogClose"
    >
      <el-form
        ref="approvalFormRef"
        :model="approvalForm"
        :rules="approvalFormRules"
        label-width="100px"
      >
        <el-form-item label="请假类型">
          {{ getLeaveTypeText(currentApplication?.leaveType) }}
        </el-form-item>
        <el-form-item label="请假天数">
          {{ currentApplication?.days }}天
        </el-form-item>
        <el-form-item label="请假原因">
          {{ currentApplication?.reason }}
        </el-form-item>
        <el-form-item label="审批意见" prop="approvalComment">
          <el-input
            v-model="approvalForm.approvalComment"
            type="textarea"
            :rows="4"
            placeholder="请输入审批意见"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="approvalDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleApprovalSubmit" :loading="approvalLoading">确定</el-button>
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
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 数据
const loading = ref(false)
const tableData = ref([])
const employeeList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 审批对话框
const approvalDialogVisible = ref(false)
const approvalTitle = ref('审批')
const approvalLoading = ref(false)
const approvalFormRef = ref(null)
const approvalForm = reactive({
  approvalComment: ''
})
const currentApplication = ref(null)
const currentApprovalStatus = ref(null)

// 表单验证规则
const approvalFormRules = {
  approvalComment: [
    { required: true, message: '请输入审批意见', trigger: 'blur' }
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

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    // TODO: 从userStore获取当前用户ID作为审批人ID
    const approverId = 1 // 临时值，需要从userStore获取
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    const response = await LeaveApi.getPendingApprovals(approverId, params)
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

// 查看
const handleView = async (row) => {
  try {
    const response = await LeaveApi.getDetail(row.applicationId)
    if (response.status === 0 && response.data) {
      // 可以打开详情对话框
      ElMessage.info('查看详情功能待实现')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

// 审批
const handleApprove = (row, status) => {
  currentApplication.value = row
  currentApprovalStatus.value = status
  approvalTitle.value = status === 1 ? '审批通过' : '审批拒绝'
  approvalForm.approvalComment = ''
  approvalDialogVisible.value = true
}

// 审批提交
const handleApprovalSubmit = async () => {
  if (!approvalFormRef.value) return

  await approvalFormRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    approvalLoading.value = true
    try {
      // TODO: 从userStore获取当前用户ID作为审批人ID
      const approverId = 1 // 临时值
      const response = await LeaveApi.approve(
        currentApplication.value.applicationId,
        approverId,
        currentApprovalStatus.value,
        approvalForm.approvalComment
      )
      if (response.status === 0) {
        ElMessage.success('审批成功')
        approvalDialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || '审批失败')
      }
    } catch (error) {
      console.error('审批失败:', error)
    } finally {
      approvalLoading.value = false
    }
  })
}

// 审批对话框关闭
const handleApprovalDialogClose = () => {
  approvalForm.approvalComment = ''
  currentApplication.value = null
  currentApprovalStatus.value = null
  if (approvalFormRef.value) {
    approvalFormRef.value.clearValidate()
  }
}

// 初始化
onMounted(() => {
  loadEmployees()
  getList()
})
</script>

<style lang="scss" scoped>
.approval-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
