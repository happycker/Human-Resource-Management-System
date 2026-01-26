import { Axios } from './index'

/**
 * 请假管理API接口
 */
export default {
  /**
   * 分页查询请假申请
   * @param {Object} params - {page, size, employeeId, leaveType, status, startDate, endDate}
   * @returns {Promise}
   */
  getPage(params) {
    return Axios.get('/api/leave/page', { params })
  },

  /**
   * 获取请假申请详情
   * @param {Number} id - 申请ID
   * @returns {Promise}
   */
  getDetail(id) {
    return Axios.get('/api/leave/detail', { params: { id } })
  },

  /**
   * 新增请假申请
   * @param {Object} data - LeaveApplication对象
   * @returns {Promise}
   */
  add(data) {
    return Axios.post('/api/leave/add', data)
  },

  /**
   * 更新请假申请
   * @param {Object} data - LeaveApplication对象
   * @returns {Promise}
   */
  update(data) {
    return Axios.post('/api/leave/update', data)
  },

  /**
   * 删除请假申请
   * @param {Number} id - 申请ID
   * @returns {Promise}
   */
  delete(id) {
    return Axios.get('/api/leave/delete', { params: { id } })
  },

  /**
   * 撤销请假申请
   * @param {Number} id - 申请ID
   * @param {Number} employeeId - 员工ID
   * @returns {Promise}
   */
  cancel(id, employeeId) {
    return Axios.post('/api/leave/cancel', null, { params: { id, employeeId } })
  },

  /**
   * 计算请假天数
   * @param {String} startDate - 开始日期（格式：YYYY-MM-DD）
   * @param {String} endDate - 结束日期（格式：YYYY-MM-DD）
   * @returns {Promise}
   */
  calculateDays(startDate, endDate) {
    return Axios.get('/api/leave/calculate-days', { params: { startDate, endDate } })
  },

  /**
   * 审批请假申请
   * @param {Number} applicationId - 申请ID
   * @param {Number} approverId - 审批人ID
   * @param {Number} approvalStatus - 审批结果（1-通过，2-拒绝）
   * @param {String} approvalComment - 审批意见
   * @returns {Promise}
   */
  approve(applicationId, approverId, approvalStatus, approvalComment) {
    return Axios.post('/api/leave/approve', null, { 
      params: { applicationId, approverId, approvalStatus, approvalComment } 
    })
  },

  /**
   * 获取待审批列表
   * @param {Number} approverId - 审批人ID
   * @param {Object} params - {page, size}
   * @returns {Promise}
   */
  getPendingApprovals(approverId, params) {
    return Axios.get('/api/leave/pending-approvals', { 
      params: { approverId, ...params } 
    })
  },

  /**
   * 获取审批记录列表
   * @param {Number} applicationId - 申请ID
   * @returns {Promise}
   */
  getApprovalRecords(applicationId) {
    return Axios.get('/api/leave/approval-records', { params: { applicationId } })
  },

  /**
   * 获取审批流程配置
   * @param {Number} leaveType - 请假类型
   * @returns {Promise}
   */
  getApprovalFlow(leaveType) {
    return Axios.get('/api/leave/approval-flow', { params: { leaveType } })
  },

  /**
   * 保存审批流程配置
   * @param {Object} data - ApprovalFlow对象
   * @returns {Promise}
   */
  saveApprovalFlow(data) {
    return Axios.post('/api/leave/approval-flow/save', data)
  },

  /**
   * 获取所有审批流程配置
   * @returns {Promise}
   */
  getAllApprovalFlows() {
    return Axios.get('/api/leave/approval-flow/list')
  },

  /**
   * 获取假期余额
   * @param {Number} employeeId - 员工ID
   * @returns {Promise}
   */
  getLeaveBalance(employeeId) {
    return Axios.get('/api/leave/balance', { params: { employeeId } })
  },

  /**
   * 更新假期余额
   * @param {Object} data - LeaveBalance对象
   * @returns {Promise}
   */
  updateLeaveBalance(data) {
    return Axios.post('/api/leave/balance/update', data)
  },

  /**
   * 获取请假统计
   * @param {Object} params - {employeeId, departmentId, startDate, endDate}
   * @returns {Promise}
   */
  getStatistics(params) {
    return Axios.get('/api/leave/statistics', { params })
  }
}
