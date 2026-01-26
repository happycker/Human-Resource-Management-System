<template>
  <div class="attendance-check-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>考勤打卡</span>
        </div>
      </template>

      <div class="check-content">
        <!-- 当前时间显示 -->
        <div class="current-time">
          <div class="time-display">{{ currentTime }}</div>
          <div class="date-display">{{ currentDate }}</div>
        </div>

        <!-- 考勤规则信息 -->
        <div class="rule-info" v-if="ruleInfo">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="规则名称">{{ ruleInfo.ruleName }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="ruleInfo.status === 1 ? 'success' : 'danger'">
                {{ ruleInfo.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="上班时间">{{ formatTime(ruleInfo.workStartTime) }}</el-descriptions-item>
            <el-descriptions-item label="下班时间">{{ formatTime(ruleInfo.workEndTime) }}</el-descriptions-item>
            <el-descriptions-item label="迟到阈值">{{ ruleInfo.lateThreshold }} 分钟</el-descriptions-item>
            <el-descriptions-item label="早退阈值">{{ ruleInfo.earlyThreshold }} 分钟</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 今日考勤状态 -->
        <div class="today-status" v-if="todayAttendance">
          <el-card shadow="hover">
            <template #header>
              <span>今日考勤状态</span>
            </template>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="上班打卡">
                {{ todayAttendance.checkInTime ? formatDateTime(todayAttendance.checkInTime) : '未打卡' }}
              </el-descriptions-item>
              <el-descriptions-item label="下班打卡">
                {{ todayAttendance.checkOutTime ? formatDateTime(todayAttendance.checkOutTime) : '未打卡' }}
              </el-descriptions-item>
              <el-descriptions-item label="工作时长">
                {{ todayAttendance.workHours ? todayAttendance.workHours + ' 小时' : '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="考勤状态">
                <el-tag :type="getStatusType(todayAttendance.status)">
                  {{ getStatusText(todayAttendance.status) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="迟到分钟" v-if="todayAttendance.lateMinutes > 0">
                {{ todayAttendance.lateMinutes }} 分钟
              </el-descriptions-item>
              <el-descriptions-item label="早退分钟" v-if="todayAttendance.earlyMinutes > 0">
                {{ todayAttendance.earlyMinutes }} 分钟
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </div>

        <!-- 打卡按钮 -->
        <div class="check-buttons">
          <el-button
            type="primary"
            size="large"
            :disabled="todayAttendance && todayAttendance.checkInTime"
            :loading="checkingIn"
            @click="handleCheckIn"
            style="width: 200px; height: 80px; font-size: 18px; margin-right: 20px"
          >
            <div>上班打卡</div>
            <div style="font-size: 14px; margin-top: 5px">
              {{ ruleInfo ? formatTime(ruleInfo.workStartTime) : '' }}
            </div>
          </el-button>

          <el-button
            type="success"
            size="large"
            :disabled="!todayAttendance || !todayAttendance.checkInTime || (todayAttendance && todayAttendance.checkOutTime)"
            :loading="checkingOut"
            @click="handleCheckOut"
            style="width: 200px; height: 80px; font-size: 18px"
          >
            <div>下班打卡</div>
            <div style="font-size: 14px; margin-top: 5px">
              {{ ruleInfo ? formatTime(ruleInfo.workEndTime) : '' }}
            </div>
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import AttendanceApi from '@/api/AttendanceApi'

// 数据
const currentTime = ref('')
const currentDate = ref('')
const ruleInfo = ref(null)
const todayAttendance = ref(null)
const checkingIn = ref(false)
const checkingOut = ref(false)
let timeInterval = null

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  if (typeof time === 'string') {
    return time.substring(0, 5) // HH:mm
  }
  return time.toString().substring(0, 5)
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

// 更新当前时间
const updateCurrentTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
  currentDate.value = now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
}

// 加载考勤规则
const loadRule = async () => {
  try {
    const response = await AttendanceApi.getActiveRule()
    if (response.status === 0 && response.data) {
      ruleInfo.value = response.data
    }
  } catch (error) {
    console.error('获取考勤规则失败:', error)
  }
}

// 加载今日考勤
const loadTodayAttendance = async () => {
  try {
    const response = await AttendanceApi.getTodayAttendance()
    if (response.status === 0) {
      todayAttendance.value = response.data
    }
  } catch (error) {
    console.error('获取今日考勤失败:', error)
  }
}

// 上班打卡
const handleCheckIn = async () => {
  checkingIn.value = true
  try {
    const response = await AttendanceApi.checkIn()
    if (response.status === 0) {
      ElMessage.success(response.msg || '上班打卡成功')
      await loadTodayAttendance()
    } else {
      ElMessage.error(response.msg || '打卡失败')
    }
  } catch (error) {
    console.error('打卡失败:', error)
  } finally {
    checkingIn.value = false
  }
}

// 下班打卡
const handleCheckOut = async () => {
  checkingOut.value = true
  try {
    const response = await AttendanceApi.checkOut()
    if (response.status === 0) {
      ElMessage.success(response.msg || '下班打卡成功')
      await loadTodayAttendance()
    } else {
      ElMessage.error(response.msg || '打卡失败')
    }
  } catch (error) {
    console.error('打卡失败:', error)
  } finally {
    checkingOut.value = false
  }
}

// 初始化
onMounted(() => {
  updateCurrentTime()
  timeInterval = setInterval(updateCurrentTime, 1000)
  loadRule()
  loadTodayAttendance()
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style lang="scss" scoped>
.attendance-check-container {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .check-content {
    text-align: center;
    padding: 40px 20px;

    .current-time {
      margin-bottom: 40px;

      .time-display {
        font-size: 48px;
        font-weight: bold;
        color: #409eff;
        margin-bottom: 10px;
      }

      .date-display {
        font-size: 18px;
        color: #909399;
      }
    }

    .rule-info {
      margin-bottom: 30px;
      max-width: 800px;
      margin-left: auto;
      margin-right: auto;
    }

    .today-status {
      margin-bottom: 40px;
      max-width: 800px;
      margin-left: auto;
      margin-right: auto;
    }

    .check-buttons {
      display: flex;
      justify-content: center;
      align-items: center;
      margin-top: 40px;
    }
  }
}
</style>
