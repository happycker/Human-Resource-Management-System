<template>
  <div class="leave-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>请假申请</span>
          <el-button type="primary" @click="handleAdd">新增申请</el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="请假类型">
          <el-select v-model="searchForm.leaveType" placeholder="请选择类型" clearable style="width: 150px">
            <el-option label="全部" :value="null" />
            <el-option label="年假" :value="1" />
            <el-option label="病假" :value="2" />
            <el-option label="事假" :value="3" />
            <el-option label="婚假" :value="4" />
            <el-option label="产假" :value="5" />
            <el-option label="陪产假" :value="6" />
            <el-option label="调休" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="全部" :value="null" />
            <el-option label="待审批" :value="1" />
            <el-option label="审批中" :value="2" />
            <el-option label="已通过" :value="3" />
            <el-option label="已拒绝" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="handleDateRangeChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="leaveType" label="请假类型" width="100" align="center">
          <template #default="{ row }">
            {{ getLeaveTypeText(row.leaveType) }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" align="center" />
        <el-table-column prop="endDate" label="结束日期" width="120" align="center" />
        <el-table-column prop="days" label="请假天数" width="100" align="center" />
        <el-table-column prop="reason" label="请假原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="warning" link @click="handleViewRecords(row)" v-if="row.status !== 1">审批记录</el-button>
            <el-button type="danger" link @click="handleCancel(row)" v-if="row.status === 1 || row.status === 2">撤销</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="formData.leaveType" placeholder="请选择请假类型" style="width: 100%" @change="handleLeaveTypeChange">
            <el-option label="年假" :value="1" />
            <el-option label="病假" :value="2" />
            <el-option label="事假" :value="3" />
            <el-option label="婚假" :value="4" />
            <el-option label="产假" :value="5" />
            <el-option label="陪产假" :value="6" />
            <el-option label="调休" :value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="formData.startDate"
            type="date"
            placeholder="请选择开始日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="formData.endDate"
            type="date"
            placeholder="请选择结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="请假天数" prop="days">
          <el-input-number
            v-model="formData.days"
            :precision="2"
            :min="0"
            :disabled="true"
            placeholder="自动计算"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input
            v-model="formData.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入请假原因"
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

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="请假申请详情"
      width="700px"
    >
      <el-descriptions :column="2" border v-if="viewData">
        <el-descriptions-item label="请假类型">{{ getLeaveTypeText(viewData.leaveType) }}</el-descriptions-item>
        <el-descriptions-item label="请假天数">{{ viewData.days }}天</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ viewData.startDate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ viewData.endDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(viewData.status)">
            {{ getStatusText(viewData.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item label="请假原因" :span="2">{{ viewData.reason }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审批记录对话框 -->
    <el-dialog
      v-model="recordsDialogVisible"
      title="审批记录"
      width="700px"
    >
      <el-timeline v-if="approvalRecords.length > 0">
        <el-timeline-item
          v-for="record in approvalRecords"
          :key="record.recordId"
          :timestamp="record.approvalTime"
          placement="top"
        >
          <el-card>
            <h4>第{{ record.approvalLevel }}级审批</h4>
            <p>审批人ID: {{ record.approverId }}</p>
            <p>审批结果: 
              <el-tag :type="record.approvalStatus === 1 ? 'success' : 'danger'">
                {{ record.approvalStatus === 1 ? '通过' : '拒绝' }}
              </el-tag>
            </p>
            <p v-if="record.approvalComment">审批意见: {{ record.approvalComment }}</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无审批记录" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import LeaveApi from '@/api/LeaveApi'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 数据
const loading = ref(false)
const tableData = ref([])
const dateRange = ref(null)
const searchForm = reactive({
  leaveType: null,
  status: null,
  startDate: null,
  endDate: null
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增申请')
const submitLoading = ref(false)
const formRef = ref(null)
const formData = reactive({
  applicationId: null,
  employeeId: null,
  leaveType: null,
  startDate: null,
  endDate: null,
  days: null,
  reason: ''
})

// 查看对话框
const viewDialogVisible = ref(false)
const viewData = ref(null)

// 审批记录对话框
const recordsDialogVisible = ref(false)
const approvalRecords = ref([])

// 表单验证规则
const formRules = {
  leaveType: [
    { required: true, message: '请选择请假类型', trigger: 'change' }
  ],
  startDate: [
    { required: true, message: '请选择开始日期', trigger: 'change' }
  ],
  endDate: [
    { required: true, message: '请选择结束日期', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入请假原因', trigger: 'blur' }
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

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    1: '待审批',
    2: '审批中',
    3: '已通过',
    4: '已拒绝',
    5: '已取消'
  }
  return statusMap[status] || '-'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'info',
    3: 'success',
    4: 'danger',
    5: 'info'
  }
  return typeMap[status] || ''
}

// 日期范围改变
const handleDateRangeChange = (dates) => {
  if (dates && dates.length === 2) {
    searchForm.startDate = dates[0]
    searchForm.endDate = dates[1]
  } else {
    searchForm.startDate = null
    searchForm.endDate = null
  }
}

// 请假类型改变
const handleLeaveTypeChange = () => {
  // 可以在这里加载假期余额等信息
}

// 日期改变，自动计算天数
const handleDateChange = async () => {
  if (formData.startDate && formData.endDate) {
    try {
      const response = await LeaveApi.calculateDays(formData.startDate, formData.endDate)
      if (response.status === 0 && response.data != null) {
        formData.days = response.data
      }
    } catch (error) {
      console.error('计算天数失败:', error)
    }
  }
}

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    // TODO: 从userStore获取当前用户ID，这里暂时使用null查询所有
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const response = await LeaveApi.getPage(params)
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

// 搜索
const handleSearch = () => {
  pagination.page = 1
  getList()
}

// 重置
const handleReset = () => {
  searchForm.leaveType = null
  searchForm.status = null
  searchForm.startDate = null
  searchForm.endDate = null
  dateRange.value = null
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

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增申请'
  resetForm()
  // TODO: 从userStore获取当前用户ID
  // formData.employeeId = userStore.userId
  dialogVisible.value = true
}

// 查看
const handleView = async (row) => {
  try {
    const response = await LeaveApi.getDetail(row.applicationId)
    if (response.status === 0 && response.data) {
      viewData.value = response.data
      viewDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

// 查看审批记录
const handleViewRecords = async (row) => {
  try {
    const response = await LeaveApi.getApprovalRecords(row.applicationId)
    if (response.status === 0 && response.data) {
      approvalRecords.value = response.data
      recordsDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取审批记录失败')
    }
  } catch (error) {
    console.error('获取审批记录失败:', error)
  }
}

// 撤销
const handleCancel = (row) => {
  ElMessageBox.confirm('确定要撤销该请假申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // TODO: 从userStore获取当前用户ID
      const response = await LeaveApi.cancel(row.applicationId, row.employeeId)
      if (response.status === 0) {
        ElMessage.success('撤销成功')
        getList()
      } else {
        ElMessage.error(response.msg || '撤销失败')
      }
    } catch (error) {
      console.error('撤销失败:', error)
    }
  }).catch(() => {})
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该请假申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await LeaveApi.delete(row.applicationId)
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

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    submitLoading.value = true
    try {
      const apiMethod = formData.applicationId ? LeaveApi.update : LeaveApi.add
      const response = await apiMethod(formData)
      if (response.status === 0) {
        ElMessage.success(formData.applicationId ? '更新成功' : '提交成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || (formData.applicationId ? '更新失败' : '提交失败'))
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
    applicationId: null,
    employeeId: null,
    leaveType: null,
    startDate: null,
    endDate: null,
    days: null,
    reason: ''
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
  getList()
})
</script>

<style lang="scss" scoped>
.leave-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }

  .pagination-wrapper {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
