import { Axios } from './index'

/**
 * 薪资管理API接口
 */
export default {
  /**
   * 分页查询薪资记录
   * @param {Object} params - {page, size, employeeId, salaryMonth, status}
   * @returns {Promise}
   */
  getPage(params) {
    return Axios.get('/api/salary/page', { params })
  },

  /**
   * 获取薪资记录详情
   * @param {Number} id - 薪资记录ID
   * @returns {Promise}
   */
  getDetail(id) {
    return Axios.get('/api/salary/detail', { params: { id } })
  },

  /**
   * 新增薪资记录
   * @param {Object} data - Salary对象
   * @returns {Promise}
   */
  add(data) {
    return Axios.post('/api/salary/add', data)
  },

  /**
   * 更新薪资记录
   * @param {Object} data - Salary对象
   * @returns {Promise}
   */
  update(data) {
    return Axios.post('/api/salary/update', data)
  },

  /**
   * 删除薪资记录
   * @param {Number} id - 薪资记录ID
   * @returns {Promise}
   */
  delete(id) {
    return Axios.get('/api/salary/delete', { params: { id } })
  },

  /**
   * 生成薪资记录（自动计算）
   * @param {Number} employeeId - 员工ID
   * @param {String} salaryMonth - 薪资月份（格式：YYYY-MM）
   * @returns {Promise}
   */
  generateSalary(employeeId, salaryMonth) {
    return Axios.post('/api/salary/generate', null, { 
      params: { employeeId, salaryMonth } 
    })
  },

  /**
   * 批量生成薪资记录
   * @param {String} salaryMonth - 薪资月份（格式：YYYY-MM）
   * @param {Number} departmentId - 部门ID（可选）
   * @returns {Promise}
   */
  batchGenerateSalary(salaryMonth, departmentId) {
    return Axios.post('/api/salary/batch-generate', null, { 
      params: { salaryMonth, departmentId } 
    })
  },

  /**
   * 发放薪资
   * @param {Number} id - 薪资记录ID
   * @param {String} payDate - 发放日期（可选，格式：YYYY-MM-DD）
   * @returns {Promise}
   */
  paySalary(id, payDate) {
    return Axios.post('/api/salary/pay', null, { 
      params: { id, payDate } 
    })
  },

  /**
   * 批量发放薪资
   * @param {Array} ids - 薪资记录ID列表
   * @param {String} payDate - 发放日期（可选，格式：YYYY-MM-DD）
   * @returns {Promise}
   */
  batchPaySalary(ids, payDate) {
    return Axios.post('/api/salary/batch-pay', ids, { 
      params: { payDate } 
    })
  },

  /**
   * 获取薪资明细列表
   * @param {Number} salaryId - 薪资记录ID
   * @returns {Promise}
   */
  getDetails(salaryId) {
    return Axios.get('/api/salary/details', { params: { salaryId } })
  },

  /**
   * 保存薪资明细
   * @param {Number} salaryId - 薪资记录ID
   * @param {Array} details - 明细列表
   * @returns {Promise}
   */
  saveDetails(salaryId, details) {
    return Axios.post('/api/salary/details/save', details, { 
      params: { salaryId } 
    })
  },

  /**
   * 获取薪资统计
   * @param {Object} params - {salaryMonth, departmentId}
   * @returns {Promise}
   */
  getStatistics(params) {
    return Axios.get('/api/salary/statistics', { params })
  }
}
