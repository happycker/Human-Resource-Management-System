import { Axios } from './index'

/**
 * 员工管理API接口
 */
export default {
  /**
   * 分页查询员工列表
   * @param {Object} params - {page, size, departmentId, status, name, employeeNo}
   * @returns {Promise}
   */
  getPage(params) {
    return Axios.get('/api/employee/page', { params })
  },

  /**
   * 获取员工详情
   * @param {Number} id - 员工ID
   * @returns {Promise}
   */
  getDetail(id) {
    return Axios.get('/api/employee/detail', { params: { id } })
  },

  /**
   * 新增员工
   * @param {Object} data - Employee对象
   * @returns {Promise}
   */
  add(data) {
    return Axios.post('/api/employee/add', data)
  },

  /**
   * 更新员工信息
   * @param {Object} data - Employee对象
   * @returns {Promise}
   */
  update(data) {
    return Axios.post('/api/employee/update', data)
  },

  /**
   * 删除员工
   * @param {Number} id - 员工ID
   * @returns {Promise}
   */
  delete(id) {
    return Axios.get('/api/employee/delete', { params: { id } })
  },

  /**
   * 检查员工编号是否可用
   * @param {String} employeeNo - 员工编号
   * @param {Number} excludeId - 排除的员工ID（编辑时使用）
   * @returns {Promise}
   */
  checkEmployeeNo(employeeNo, excludeId) {
    return Axios.get('/api/employee/check-employee-no', { 
      params: { employeeNo, excludeId } 
    })
  }
}
