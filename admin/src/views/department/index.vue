<template>
  <div class="department-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>部门架构管理</span>
          <el-button type="primary" @click="handleAdd">新增部门</el-button>
        </div>
      </template>

      <!-- 搜索表单 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="部门名称">
          <el-input v-model="searchForm.name" placeholder="请输入部门名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 200px">
            <el-option label="全部" :value="null" />
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="loadTree">刷新</el-button>
        </el-form-item>
      </el-form>

      <!-- 部门树形结构 -->
      <div class="tree-container">
        <el-tree
          ref="treeRef"
          :data="treeData"
          :props="treeProps"
          node-key="departmentId"
          default-expand-all
          :expand-on-click-node="false"
          highlight-current
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <span class="node-label">{{ data.departmentName }}</span>
              <span class="node-code">[{{ data.departmentCode }}]</span>
              <el-tag :type="data.status === 1 ? 'success' : 'danger'" size="small" style="margin-left: 10px">
                {{ data.status === 1 ? '启用' : '禁用' }}
              </el-tag>
              <span class="node-count" style="margin-left: 10px; color: #909399;">
                人员: {{ data.employeeCount || 0 }}
              </span>
              <div class="node-actions">
                <el-button type="primary" link size="small" @click="handleAddChild(data)">添加子部门</el-button>
                <el-button type="primary" link size="small" @click="handleEdit(data)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(data)">删除</el-button>
                <el-button type="info" link size="small" @click="handleDetail(data)">详情</el-button>
              </div>
            </div>
          </template>
        </el-tree>
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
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
        <el-form-item label="部门名称" prop="departmentName">
          <el-input v-model="formData.departmentName" placeholder="请输入部门名称" />
        </el-form-item>

        <el-form-item label="部门编码" prop="departmentCode">
          <el-input
            v-model="formData.departmentCode"
            placeholder="请输入部门编码"
            @blur="checkDepartmentCode"
          />
          <div v-if="departmentCodeCheckMessage" :class="['check-message', departmentCodeCheckStatus]">
            {{ departmentCodeCheckMessage }}
          </div>
        </el-form-item>

        <el-form-item label="父部门" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="departmentTreeOptions"
            :props="{ value: 'departmentId', label: 'departmentName', children: 'children' }"
            placeholder="请选择父部门（不选则为顶级部门）"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="部门经理" prop="managerId">
          <el-select v-model="formData.managerId" placeholder="请选择部门经理（可选）" clearable style="width: 100%">
            <el-option
              v-for="emp in employeeList"
              :key="emp.employeeId"
              :label="emp.name"
              :value="emp.employeeId"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" placeholder="请输入排序号" style="width: 100%" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>

        <el-form-item label="部门描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入部门描述"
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

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="部门详情"
      width="800px"
    >
      <el-descriptions :column="2" border v-if="detailData">
        <el-descriptions-item label="部门名称">{{ detailData.departmentName }}</el-descriptions-item>
        <el-descriptions-item label="部门编码">{{ detailData.departmentCode }}</el-descriptions-item>
        <el-descriptions-item label="父部门">
          {{ getParentDepartmentName(detailData.parentId) || '顶级部门' }}
        </el-descriptions-item>
        <el-descriptions-item label="部门经理">
          {{ getManagerName(detailData.managerId) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="排序号">{{ detailData.sortOrder || 0 }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="detailData.status === 1 ? 'success' : 'danger'">
            {{ detailData.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="人员数量" :span="2">
          {{ detailData.employeeCount || 0 }} 人
        </el-descriptions-item>
        <el-descriptions-item label="部门描述" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detailData.updateTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 部门员工列表 -->
      <el-divider>部门员工</el-divider>
      <el-table :data="detailEmployees" border stripe style="margin-top: 20px" v-loading="loadingEmployees">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="employeeNo" label="员工编号" width="120" align="center" />
        <el-table-column prop="name" label="姓名" width="100" align="center" />
        <el-table-column prop="position" label="职位" width="120" align="center" />
        <el-table-column prop="phone" label="手机号" width="120" align="center" />
        <el-table-column prop="email" label="邮箱" width="180" align="center" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import DepartmentApi from '@/api/DepartmentApi'
import EmployeeApi from '@/api/EmployeeApi'

// 数据
const loading = ref(false)
const loadingEmployees = ref(false)
const treeData = ref([])
const treeRef = ref(null)
const searchForm = reactive({
  name: '',
  status: null
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增部门')
const submitLoading = ref(false)
const formRef = ref(null)
const formData = reactive({
  departmentId: null,
  departmentName: '',
  departmentCode: '',
  parentId: null,
  managerId: null,
  description: '',
  sortOrder: 0,
  status: 1
})

// 部门编码检查
const checkingDepartmentCode = ref(false)
const departmentCodeCheckMessage = ref('')
const departmentCodeCheckStatus = ref('')

// 部门树选项（用于父部门选择）
const departmentTreeOptions = ref([])

// 员工列表（用于部门经理选择）
const employeeList = ref([])

// 详情对话框
const detailDialogVisible = ref(false)
const detailData = ref(null)
const detailEmployees = ref([])

// 所有部门列表（用于查找部门名称）
const allDepartments = ref([])

// 所有员工列表（用于查找员工名称）
const allEmployees = ref([])

// 树形结构配置
const treeProps = {
  children: 'children',
  label: 'departmentName'
}

// 表单验证规则
const formRules = {
  departmentName: [
    { required: true, message: '请输入部门名称', trigger: 'blur' }
  ],
  departmentCode: [
    { required: true, message: '请输入部门编码', trigger: 'blur' }
  ]
}

// 加载部门树
const loadTree = async () => {
  loading.value = true
  try {
    const response = await DepartmentApi.getTree()
    if (response.status === 0 && response.data) {
      treeData.value = response.data
      // 同时加载所有部门列表（用于查找）
      await loadAllDepartments()
    } else {
      ElMessage.error(response.msg || '获取部门树失败')
    }
  } catch (error) {
    console.error('获取部门树失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载所有部门列表
const loadAllDepartments = async () => {
  try {
    const response = await DepartmentApi.listAll()
    if (response.status === 0 && response.data) {
      allDepartments.value = response.data
      // 构建树形选项（用于父部门选择）
      departmentTreeOptions.value = buildTreeOptions(response.data)
    }
  } catch (error) {
    console.error('获取部门列表失败:', error)
  }
}

// 构建树形选项
const buildTreeOptions = (departments) => {
  const map = new Map()
  const roots = []

  // 创建映射
  departments.forEach(dept => {
    map.set(dept.departmentId, { ...dept, children: [] })
  })

  // 构建树
  departments.forEach(dept => {
    const node = map.get(dept.departmentId)
    if (dept.parentId === null || dept.parentId === 0) {
      roots.push(node)
    } else {
      const parent = map.get(dept.parentId)
      if (parent) {
        parent.children.push(node)
      }
    }
  })

  return roots
}

// 加载员工列表
const loadEmployees = async () => {
  try {
    // 这里可以加载所有员工，或者根据部门筛选
    // 为了简化，先加载所有在职员工
    const response = await EmployeeApi.getPage({ page: 1, size: 1000, status: 1 })
    if (response.status === 0 && response.data) {
      employeeList.value = response.data
      allEmployees.value = response.data
    }
  } catch (error) {
    console.error('获取员工列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  loadTree()
}

// 重置
const handleReset = () => {
  searchForm.name = ''
  searchForm.status = null
  loadTree()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增部门'
  resetForm()
  dialogVisible.value = true
}

// 添加子部门
const handleAddChild = (parent) => {
  dialogTitle.value = '新增子部门'
  resetForm()
  formData.parentId = parent.departmentId
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  dialogTitle.value = '编辑部门'
  try {
    const response = await DepartmentApi.getDetail(row.departmentId)
    if (response.status === 0 && response.data) {
      Object.assign(formData, response.data)
      // 如果parentId为0，设置为null
      if (formData.parentId === 0) {
        formData.parentId = null
      }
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
  ElMessageBox.confirm('确定要删除该部门吗？删除前会检查是否有子部门和员工。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await DepartmentApi.delete(row.departmentId)
      if (response.status === 0) {
        ElMessage.success('删除成功')
        loadTree()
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
  loadingEmployees.value = true
  try {
    const response = await DepartmentApi.getDetail(row.departmentId)
    if (response.status === 0 && response.data) {
      detailData.value = response.data
      // 获取部门员工列表
      const empResponse = await DepartmentApi.getEmployees(row.departmentId)
      if (empResponse.status === 0 && empResponse.data) {
        detailEmployees.value = empResponse.data
      }
      // 获取人员统计
      const countResponse = await DepartmentApi.getEmployeeCount(row.departmentId)
      if (countResponse.status === 0 && countResponse.data !== undefined) {
        detailData.value.employeeCount = countResponse.data
      }
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  } finally {
    loadingEmployees.value = false
  }
}

// 检查部门编码
const checkDepartmentCode = async () => {
  if (!formData.departmentCode || !formData.departmentCode.trim()) {
    departmentCodeCheckMessage.value = ''
    departmentCodeCheckStatus.value = ''
    return
  }

  if (checkingDepartmentCode.value) {
    return
  }

  checkingDepartmentCode.value = true
  try {
    const response = await DepartmentApi.checkDepartmentCode(
      formData.departmentCode.trim(),
      formData.departmentId
    )
    if (response.status === 0) {
      if (response.data === true) {
        departmentCodeCheckMessage.value = '部门编码可用'
        departmentCodeCheckStatus.value = 'success'
      } else {
        departmentCodeCheckMessage.value = '部门编码已存在'
        departmentCodeCheckStatus.value = 'error'
      }
    }
  } catch (error) {
    console.error('检查部门编码失败:', error)
    departmentCodeCheckMessage.value = ''
    departmentCodeCheckStatus.value = ''
  } finally {
    checkingDepartmentCode.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    // 如果部门编码检查显示不可用，阻止提交
    if (departmentCodeCheckStatus.value === 'error') {
      ElMessage.warning('部门编码已存在，请更换')
      return
    }

    submitLoading.value = true
    try {
      const data = { ...formData }
      // 如果parentId为null，设置为0
      if (data.parentId === null) {
        data.parentId = 0
      }
      
      const apiMethod = formData.departmentId ? DepartmentApi.update : DepartmentApi.add
      const response = await apiMethod(data)
      if (response.status === 0) {
        ElMessage.success(formData.departmentId ? '更新成功' : '新增成功')
        dialogVisible.value = false
        loadTree()
      } else {
        ElMessage.error(response.msg || (formData.departmentId ? '更新失败' : '新增失败'))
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
    departmentId: null,
    departmentName: '',
    departmentCode: '',
    parentId: null,
    managerId: null,
    description: '',
    sortOrder: 0,
    status: 1
  })
  departmentCodeCheckMessage.value = ''
  departmentCodeCheckStatus.value = ''
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 获取父部门名称
const getParentDepartmentName = (parentId) => {
  if (!parentId || parentId === 0) return null
  const dept = allDepartments.value.find(d => d.departmentId === parentId)
  return dept ? dept.departmentName : null
}

// 获取部门经理名称
const getManagerName = (managerId) => {
  if (!managerId) return null
  const emp = allEmployees.value.find(e => e.employeeId === managerId)
  return emp ? emp.name : null
}

// 初始化
onMounted(() => {
  loadTree()
  loadEmployees()
})
</script>

<style lang="scss" scoped>
.department-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .search-form {
    margin-bottom: 20px;
  }

  .tree-container {
    min-height: 400px;
    padding: 20px;
    background-color: #f5f7fa;
    border-radius: 4px;

    .tree-node {
      display: flex;
      align-items: center;
      flex: 1;
      font-size: 14px;
      padding-right: 8px;

      .node-label {
        font-weight: 600;
        color: #303133;
      }

      .node-code {
        margin-left: 8px;
        color: #909399;
        font-size: 12px;
      }

      .node-count {
        margin-left: 10px;
        color: #909399;
        font-size: 12px;
      }

      .node-actions {
        margin-left: auto;
        display: flex;
        gap: 8px;
      }
    }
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
