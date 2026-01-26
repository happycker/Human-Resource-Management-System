<template>
  <div class="attendance-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考勤记录管理</span>
          <el-button type="primary" @click="handleAdd">补录考勤</el-button>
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
        <el-form-item label="考勤状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="全部" :value="null" />
            <el-option label="正常" :value="1" />
            <el-option label="迟到" :value="2" />
            <el-option label="早退" :value="3" />
            <el-option label="缺勤" :value="4" />
            <el-option label="请假" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="attendanceDate" label="考勤日期" width="120" align="center" />
        <el-table-column prop="employeeId" label="员工" width="120" align="center">
          <template #default="{ row }">
            {{ getEmployeeName(row.employeeId) }}
          </template>
        </el-table-column>
        <el-table-column prop="checkInTime" label="上班打卡" width="160" align="center">
          <template #default="{ row }">
            {{ row.checkInTime ? formatDateTime(row.checkInTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="checkOutTime" label="下班打卡" width="160" align="center">
          <template #default="{ row }">
            {{ row.checkOutTime ? formatDateTime(row.checkOutTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="workHours" label="工作时长" width="100" align="center">
          <template #default="{ row }">
            {{ row.workHours ? row.workHours + ' 小时' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="考勤状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lateMinutes" label="迟到分钟" width="100" align="center">
          <template #default="{ row }">
            {{ row.lateMinutes > 0 ? row.lateMinutes : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="earlyMinutes" label="早退分钟" width="100" align="center">
          <template #default="{ row }">
            {{ row.earlyMinutes > 0 ? row.earlyMinutes : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" align="center" show-overflow-tooltip />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

        <el-form-item label="考勤日期" prop="attendanceDate">
          <el-date-picker
            v-model="formData.attendanceDate"
            type="date"
            placeholder="请选择考勤日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="上班打卡时间" prop="checkInTime">
          <el-date-picker
            v-model="formData.checkInTime"
            type="datetime"
            placeholder="请选择上班打卡时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="下班打卡时间" prop="checkOutTime">
          <el-date-picker
            v-model="formData.checkOutTime"
            type="datetime"
            placeholder="请选择下班打卡时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="考勤状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择考勤状态" style="width: 100%">
            <el-option label="正常" :value="1" />
            <el-option label="迟到" :value="2" />
            <el-option label="早退" :value="3" />
            <el-option label="缺勤" :value="4" />
            <el-option label="请假" :value="5" />
          </el-select>
        </el-form-item>

        <el-form-item label="迟到分钟" prop="lateMinutes">
          <el-input-number v-model="formData.lateMinutes" :min="0" placeholder="请输入迟到分钟数" style="width: 100%" />
        </el-form-item>

        <el-form-item label="早退分钟" prop="earlyMinutes">
          <el-input-number v-model="formData.earlyMinutes" :min="0" placeholder="请输入早退分钟数" style="width: 100%" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import AttendanceApi from '@/api/AttendanceApi'
import EmployeeApi from '@/api/EmployeeApi'

// 数据
const loading = ref(false)
const tableData = ref([])
const employeeList = ref([])
const searchForm = reactive({
  employeeId: null,
  startDate: null,
  endDate: null,
  status: null
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('补录考勤')
const submitLoading = ref(false)
const formRef = ref(null)
const formData = reactive({
  attendanceId: null,
  employeeId: null,
  attendanceDate: null,
  checkInTime: null,
  checkOutTime: null,
  status: 1,
  lateMinutes: 0,
  earlyMinutes: 0,
  remark: ''
})

// 表单验证规则
const formRules = {
  employeeId: [
    { required: true, message: '请选择员工', trigger: 'change' }
  ],
  attendanceDate: [
    { required: true, message: '请选择考勤日期', trigger: 'change' }
  ]
}

// 格式化日期时间
const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    1: '正常',
    2: '迟到',
    3: '早退',
    4: '缺勤',
    5: '请假'
  }
  return statusMap[status] || '-'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    2: 'warning',
    3: 'warning',
    4: 'danger',
    5: 'info'
  }
  return typeMap[status] || ''
}

// 获取员工名称
const getEmployeeName = (employeeId) => {
  if (!employeeId) return '-'
  const emp = employeeList.value.find(e => e.employeeId === employeeId)
  return emp ? emp.name : employeeId
}

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const response = await AttendanceApi.getPage(params)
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

// 搜索
const handleSearch = () => {
  pagination.page = 1
  getList()
}

// 重置
const handleReset = () => {
  searchForm.employeeId = null
  searchForm.startDate = null
  searchForm.endDate = null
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

// 新增
const handleAdd = () => {
  dialogTitle.value = '补录考勤'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑考勤记录'
  try {
    const response = await AttendanceApi.getDetail(row.attendanceId)
    if (response.status === 0 && response.data) {
      const data = response.data
      Object.assign(formData, {
        attendanceId: data.attendanceId,
        employeeId: data.employeeId,
        attendanceDate: data.attendanceDate,
        checkInTime: data.checkInTime ? formatDateTimeForInput(data.checkInTime) : null,
        checkOutTime: data.checkOutTime ? formatDateTimeForInput(data.checkOutTime) : null,
        status: data.status,
        lateMinutes: data.lateMinutes || 0,
        earlyMinutes: data.earlyMinutes || 0,
        remark: data.remark || ''
      })
      dialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

// 格式化日期时间用于输入框
const formatDateTimeForInput = (dateTime) => {
  if (!dateTime) return null
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该考勤记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await AttendanceApi.delete(row.attendanceId)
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
      const data = { ...formData }
      // 转换日期时间格式
      if (data.checkInTime) {
        data.checkInTime = data.checkInTime.replace(' ', 'T')
      }
      if (data.checkOutTime) {
        data.checkOutTime = data.checkOutTime.replace(' ', 'T')
      }
      
      const apiMethod = formData.attendanceId ? AttendanceApi.update : AttendanceApi.add
      const response = await apiMethod(data)
      if (response.status === 0) {
        ElMessage.success(formData.attendanceId ? '更新成功' : '新增成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || (formData.attendanceId ? '更新失败' : '新增失败'))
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
    attendanceId: null,
    employeeId: null,
    attendanceDate: null,
    checkInTime: null,
    checkOutTime: null,
    status: 1,
    lateMinutes: 0,
    earlyMinutes: 0,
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
  getList()
})
</script>

<style lang="scss" scoped>
.attendance-container {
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
