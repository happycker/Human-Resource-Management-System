import { Axios } from './index'

/**
 * 部门管理API接口
 */
export default {
  /**
   * 分页查询部门列表
   * @param {Object} params - {page, size, parentId, status, name}
   * @returns {Promise}
   */
  getPage(params) {
    return Axios.get('/api/department/page', { params })
  },

  /**
   * 获取所有启用的部门列表（用于下拉框）
   * @returns {Promise}
   */
  listAll() {
    return Axios.get('/api/department/list')
  },

  /**
   * 获取部门详情
   * @param {Number} id - 部门ID
   * @returns {Promise}
   */
  getDetail(id) {
    return Axios.get('/api/department/detail', { params: { id } })
  },

  /**
   * 新增部门
   * @param {Object} data - Department对象
   * @returns {Promise}
   */
  add(data) {
    return Axios.post('/api/department/add', data)
  },

  /**
   * 更新部门信息
   * @param {Object} data - Department对象
   * @returns {Promise}
   */
  update(data) {
    return Axios.post('/api/department/update', data)
  },

  /**
   * 删除部门
   * @param {Number} id - 部门ID
   * @returns {Promise}
   */
  delete(id) {
    return Axios.get('/api/department/delete', { params: { id } })
  },

  /**
   * 检查部门编码是否可用
   * @param {String} departmentCode - 部门编码
   * @param {Number} excludeId - 排除的部门ID（编辑时使用）
   * @returns {Promise}
   */
  checkDepartmentCode(departmentCode, excludeId) {
    return Axios.get('/api/department/check-department-code', { 
      params: { departmentCode, excludeId } 
    })
  },

  /**
   * 获取部门树形结构
   * @returns {Promise}
   */
  getTree() {
    return Axios.get('/api/department/tree')
  },

  /**
   * 获取部门员工列表
   * @param {Number} departmentId - 部门ID
   * @returns {Promise}
   */
  getEmployees(departmentId) {
    return Axios.get('/api/department/employees', { params: { departmentId } })
  },

  /**
   * 获取部门人员统计
   * @param {Number} departmentId - 部门ID
   * @returns {Promise}
   */
  getEmployeeCount(departmentId) {
    return Axios.get('/api/department/employee-count', { params: { departmentId } })
  }
}
