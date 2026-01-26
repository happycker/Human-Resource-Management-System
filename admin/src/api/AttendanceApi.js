import { Axios } from './index'

/**
 * 考勤管理API接口
 */
export default {
  /**
   * 分页查询考勤记录
   * @param {Object} params - {page, size, employeeId, startDate, endDate, status}
   * @returns {Promise}
   */
  getPage(params) {
    return Axios.get('/api/attendance/page', { params })
  },

  /**
   * 上班打卡
   * @param {Number} employeeId - 员工ID（可选，不传则使用当前登录用户）
   * @returns {Promise}
   */
  checkIn(employeeId) {
    return Axios.post('/api/attendance/check-in', null, { 
      params: employeeId ? { employeeId } : {} 
    })
  },

  /**
   * 下班打卡
   * @param {Number} employeeId - 员工ID（可选，不传则使用当前登录用户）
   * @returns {Promise}
   */
  checkOut(employeeId) {
    return Axios.post('/api/attendance/check-out', null, { 
      params: employeeId ? { employeeId } : {} 
    })
  },

  /**
   * 获取今日考勤记录
   * @param {Number} employeeId - 员工ID（可选，不传则使用当前登录用户）
   * @returns {Promise}
   */
  getTodayAttendance(employeeId) {
    return Axios.get('/api/attendance/today', { 
      params: employeeId ? { employeeId } : {} 
    })
  },

  /**
   * 获取考勤记录详情
   * @param {Number} id - 考勤记录ID
   * @returns {Promise}
   */
  getDetail(id) {
    return Axios.get('/api/attendance/detail', { params: { id } })
  },

  /**
   * 新增考勤记录（补录）
   * @param {Object} data - Attendance对象
   * @returns {Promise}
   */
  add(data) {
    return Axios.post('/api/attendance/add', data)
  },

  /**
   * 更新考勤记录
   * @param {Object} data - Attendance对象
   * @returns {Promise}
   */
  update(data) {
    return Axios.post('/api/attendance/update', data)
  },

  /**
   * 删除考勤记录
   * @param {Number} id - 考勤记录ID
   * @returns {Promise}
   */
  delete(id) {
    return Axios.get('/api/attendance/delete', { params: { id } })
  },

  /**
   * 获取考勤统计
   * @param {Object} params - {employeeId, startDate, endDate}
   * @returns {Promise}
   */
  getStatistics(params) {
    return Axios.get('/api/attendance/statistics', { params })
  },

  /**
   * 获取当前启用的考勤规则
   * @returns {Promise}
   */
  getActiveRule() {
    return Axios.get('/api/attendance/rule/active')
  },

  /**
   * 获取所有考勤规则
   * @returns {Promise}
   */
  getAllRules() {
    return Axios.get('/api/attendance/rule/list')
  },

  /**
   * 新增考勤规则
   * @param {Object} data - AttendanceRule对象
   * @returns {Promise}
   */
  addRule(data) {
    return Axios.post('/api/attendance/rule/add', data)
  },

  /**
   * 更新考勤规则
   * @param {Object} data - AttendanceRule对象
   * @returns {Promise}
   */
  updateRule(data) {
    return Axios.post('/api/attendance/rule/update', data)
  },

  /**
   * 删除考勤规则
   * @param {Number} id - 规则ID
   * @returns {Promise}
   */
  deleteRule(id) {
    return Axios.get('/api/attendance/rule/delete', { params: { id } })
  }
}
