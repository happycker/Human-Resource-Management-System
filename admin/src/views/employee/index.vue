<template>
  <div class="employee-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>员工档案管理</span>
          <el-button type="primary" @click="handleAdd">新增员工</el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="员工编号">
          <el-input v-model="searchForm.employeeNo" placeholder="请输入员工编号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="searchForm.departmentId" placeholder="请选择部门" clearable style="width: 200px">
            <el-option label="全部" :value="null" />
            <el-option
              v-for="dept in departmentList"
              :key="dept.departmentId"
              :label="dept.departmentName"
              :value="dept.departmentId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="全部" :value="null" />
            <el-option label="在职" :value="1" />
            <el-option label="离职" :value="2" />
            <el-option label="试用期" :value="3" />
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
        <el-table-column prop="employeeNo" label="员工编号" width="120" align="center" />
        <el-table-column prop="name" label="姓名" width="100" align="center" />
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="120" align="center" />
        <el-table-column prop="email" label="邮箱" width="180" align="center" />
        <el-table-column prop="departmentId" label="部门" width="120" align="center">
          <template #default="{ row }">
            {{ getDepartmentName(row.departmentId) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="position" label="职位" width="120" align="center" />
        <el-table-column prop="hireDate" label="入职日期" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            <el-button type="info" link @click="handleDetail(row)">详情</el-button>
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
            <el-form-item label="员工编号" prop="employeeNo">
              <el-input
                v-model="formData.employeeNo"
                placeholder="请输入员工编号"
                @blur="checkEmployeeNo"
              />
              <div v-if="employeeNoCheckMessage" :class="['check-message', employeeNoCheckStatus]">
                {{ employeeNoCheckMessage }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="formData.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="formData.gender" placeholder="请选择性别" style="width: 100%">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthday">
              <el-date-picker
                v-model="formData.birthday"
                type="date"
                placeholder="请选择出生日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="formData.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="formData.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地址" prop="address">
              <el-input v-model="formData.address" placeholder="请输入地址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门" prop="departmentId">
              <el-select v-model="formData.departmentId" placeholder="请选择部门" style="width: 100%">
                <el-option
                  v-for="dept in departmentList"
                  :key="dept.departmentId"
                  :label="dept.departmentName"
                  :value="dept.departmentId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位" prop="position">
              <el-input v-model="formData.position" placeholder="请输入职位" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="入职日期" prop="hireDate">
              <el-date-picker
                v-model="formData.hireDate"
                type="date"
                placeholder="请选择入职日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="在职" :value="1" />
                <el-option label="离职" :value="2" />
                <el-option label="试用期" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同类型" prop="contractType">
              <el-select v-model="formData.contractType" placeholder="请选择合同类型" style="width: 100%">
                <el-option label="正式" :value="1" />
                <el-option label="试用" :value="2" />
                <el-option label="实习" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="基本工资" prop="salary">
              <el-input-number
                v-model="formData.salary"
                :precision="2"
                :min="0"
                placeholder="请输入基本工资"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="合同开始日期" prop="contractStartDate">
              <el-date-picker
                v-model="formData.contractStartDate"
                type="date"
                placeholder="请选择合同开始日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同结束日期" prop="contractEndDate">
              <el-date-picker
                v-model="formData.contractEndDate"
                type="date"
                placeholder="请选择合同结束日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学历" prop="education">
              <el-input v-model="formData.education" placeholder="请输入学历" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业" prop="major">
              <el-input v-model="formData.major" placeholder="请输入专业" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="毕业院校" prop="graduationSchool">
          <el-input v-model="formData.graduationSchool" placeholder="请输入毕业院校" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="紧急联系人" prop="emergencyContact">
              <el-input v-model="formData.emergencyContact" placeholder="请输入紧急联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="紧急联系人电话" prop="emergencyPhone">
              <el-input v-model="formData.emergencyPhone" placeholder="请输入紧急联系人电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="头像" prop="avatar">
          <el-input v-model="formData.avatar" placeholder="请输入头像URL" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="员工详情"
      width="800px"
    >
      <el-descriptions :column="2" border v-if="detailData">
        <el-descriptions-item label="员工编号">{{ detailData.employeeNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ detailData.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ detailData.gender === 1 ? '男' : detailData.gender === 2 ? '女' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ detailData.birthday || '-' }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ detailData.idCard || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detailData.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detailData.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ detailData.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ getDepartmentName(detailData.departmentId) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="职位">{{ detailData.position || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ detailData.hireDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detailData.status)">
            {{ getStatusText(detailData.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="合同类型">
          {{ detailData.contractType === 1 ? '正式' : detailData.contractType === 2 ? '试用' : detailData.contractType === 3 ? '实习' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="基本工资">{{ detailData.salary || '-' }}</el-descriptions-item>
        <el-descriptions-item label="合同开始日期">{{ detailData.contractStartDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="合同结束日期">{{ detailData.contractEndDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学历">{{ detailData.education || '-' }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ detailData.major || '-' }}</el-descriptions-item>
        <el-descriptions-item label="毕业院校" :span="2">{{ detailData.graduationSchool || '-' }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人">{{ detailData.emergencyContact || '-' }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人电话">{{ detailData.emergencyPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detailData.updateTime || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import EmployeeApi from '@/api/EmployeeApi'
import DepartmentApi from '@/api/DepartmentApi'

// 数据
const loading = ref(false)
const tableData = ref([])
const departmentList = ref([]) // 部门列表
const searchForm = reactive({
  name: '',
  employeeNo: '',
  departmentId: null,
  status: null
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增员工')
const submitLoading = ref(false)
const formRef = ref(null)
const formData = reactive({
  employeeId: null,
  employeeNo: '',
  name: '',
  gender: null,
  birthday: null,
  idCard: '',
  phone: '',
  email: '',
  address: '',
  departmentId: null,
  position: '',
  hireDate: null,
  status: 1,
  contractType: 1,
  contractStartDate: null,
  contractEndDate: null,
  salary: null,
  avatar: '',
  emergencyContact: '',
  emergencyPhone: '',
  education: '',
  major: '',
  graduationSchool: ''
})

// 员工编号检查
const checkingEmployeeNo = ref(false)
const employeeNoCheckMessage = ref('')
const employeeNoCheckStatus = ref('')

// 详情对话框
const detailDialogVisible = ref(false)
const detailData = ref(null)

// 表单验证规则
const formRules = {
  employeeNo: [
    { required: true, message: '请输入员工编号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  hireDate: [
    { required: true, message: '请选择入职日期', trigger: 'change' }
  ]
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    1: '在职',
    2: '离职',
    3: '试用期'
  }
  return statusMap[status] || '-'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    2: 'danger',
    3: 'warning'
  }
  return typeMap[status] || ''
}

// 根据部门ID获取部门名称
const getDepartmentName = (departmentId) => {
  if (!departmentId) return ''
  const dept = departmentList.value.find(d => d.departmentId === departmentId)
  return dept ? dept.departmentName : ''
}

// 获取部门列表
const getDepartmentList = async () => {
  try {
    const response = await DepartmentApi.listAll()
    if (response.status === 0 && response.data) {
      departmentList.value = response.data
    } else {
      console.error('获取部门列表失败:', response.msg)
    }
  } catch (error) {
    console.error('获取部门列表失败:', error)
  }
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
    const response = await EmployeeApi.getPage(params)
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
  searchForm.name = ''
  searchForm.employeeNo = ''
  searchForm.departmentId = null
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
  dialogTitle.value = '新增员工'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑员工'
  try {
    const response = await EmployeeApi.getDetail(row.employeeId)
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
  ElMessageBox.confirm('确定要删除该员工吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await EmployeeApi.delete(row.employeeId)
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

// 详情
const handleDetail = async (row) => {
  try {
    const response = await EmployeeApi.getDetail(row.employeeId)
    if (response.status === 0 && response.data) {
      detailData.value = response.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

// 检查员工编号
const checkEmployeeNo = async () => {
  if (!formData.employeeNo || !formData.employeeNo.trim()) {
    employeeNoCheckMessage.value = ''
    employeeNoCheckStatus.value = ''
    return
  }

  if (checkingEmployeeNo.value) {
    return
  }

  checkingEmployeeNo.value = true
  try {
    const response = await EmployeeApi.checkEmployeeNo(
      formData.employeeNo.trim(),
      formData.employeeId
    )
    if (response.status === 0) {
      if (response.data === true) {
        employeeNoCheckMessage.value = '员工编号可用'
        employeeNoCheckStatus.value = 'success'
      } else {
        employeeNoCheckMessage.value = '员工编号已存在'
        employeeNoCheckStatus.value = 'error'
      }
    }
  } catch (error) {
    console.error('检查员工编号失败:', error)
    employeeNoCheckMessage.value = ''
    employeeNoCheckStatus.value = ''
  } finally {
    checkingEmployeeNo.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    // 如果员工编号检查显示不可用，阻止提交
    if (employeeNoCheckStatus.value === 'error') {
      ElMessage.warning('员工编号已存在，请更换')
      return
    }

    submitLoading.value = true
    try {
      const apiMethod = formData.employeeId ? EmployeeApi.update : EmployeeApi.add
      const response = await apiMethod(formData)
      if (response.status === 0) {
        ElMessage.success(formData.employeeId ? '更新成功' : '新增成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || (formData.employeeId ? '更新失败' : '新增失败'))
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
    employeeId: null,
    employeeNo: '',
    name: '',
    gender: null,
    birthday: null,
    idCard: '',
    phone: '',
    email: '',
    address: '',
    departmentId: null,
    position: '',
    hireDate: null,
    status: 1,
    contractType: 1,
    contractStartDate: null,
    contractEndDate: null,
    salary: null,
    avatar: '',
    emergencyContact: '',
    emergencyPhone: '',
    education: '',
    major: '',
    graduationSchool: ''
  })
  employeeNoCheckMessage.value = ''
  employeeNoCheckStatus.value = ''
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
  getDepartmentList() // 先获取部门列表
  getList()
})
</script>

<style lang="scss" scoped>
.employee-container {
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

  .check-message {
    font-size: 12px;
    margin-top: 5px;

    &.success {
      color: #67c23a;
    }

    &.error {
      color: #f56c6c;
    }
  }
}
</style>
