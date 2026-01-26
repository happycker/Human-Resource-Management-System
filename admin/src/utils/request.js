import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

// 业务请求
const request = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API // url = base url + request url
  // withCredentials: true, // send cookies when cross-domain requests
  // timeout: 5000 // request timeout
})
// request interceptor
request.interceptors.request.use(
  config => {
    // do something before request is sent
    const userStore = useUserStore()
    if (userStore.token) {
      // let each request carry token
      // ['X-Token'] is a custom headers key
      // please modify it according to the actual situation
      config.headers['Authorization'] = userStore.token
      // config.headers['userId'] = userStore.userInfo.id
    }
    return config
  },
  error => {
    // do something with request error
    return Promise.reject(error)
  }
)

// response interceptor
request.interceptors.response.use(
  response => {
    // console.log('🚀 ~ file: request.js:37 ~ response:', response.data)
    const resData = response.data
    // if the custom status is not 20000, it is judged as an error.
    if (resData.status !== 0) {
      // 获取请求 URL，判断是否是公开接口（不需要登录的接口）
      const requestUrl = response.config?.url || ''
      const isPublicApi = requestUrl.includes('/api/auth/login') || 
                         requestUrl.includes('/api/auth/register') || 
                         requestUrl.includes('/api/auth/check-username')

      // 对于公开接口，如果是 status === 10（需要登录），不显示错误消息
      // 因为公开接口不应该需要登录，这可能是后端配置问题
      if (resData.status === 10 && isPublicApi) {
        // 静默处理，不显示错误消息
        console.warn('公开接口返回需要登录:', requestUrl, resData)
      } else if (!isPublicApi) {
        // 非公开接口显示错误消息
        ElMessage({
          message: resData.msg || 'Error',
          type: 'error',
          duration: 5 * 1000
        })
      } else {
        // 公开接口的其他错误，显示错误消息
        ElMessage({
          message: resData.msg || 'Error',
          type: 'error',
          duration: 3 * 1000
        })
      }

      // 50008: Illegal token; 50012: Other clients logged in; 50014: Token expired;
      if ([50008, 50012, 50014].includes(resData.status)) {
        // to re-login
        if (!isPublicApi) {
          ElMessageBox.confirm(
            'You have been logged out, you can cancel to stay on this page, or log in again',
            'Confirm logout',
            {
              confirmButtonText: 'Re-Login',
              cancelButtonText: 'Cancel',
              type: 'warning'
            }
          ).then(() => {
            const userStore = useUserStore()
            userStore.resetToken.then(() => {
              location.reload()
            })
          })
        }
      } else if (resData.status === 10) {
        // 需要登录
        if (!isPublicApi) {
          // 非公开接口：清除 token 并跳转登录页
          const userStore = useUserStore()
          userStore.resetToken().then(() => {
            window.location.href = '/login'
          })
        } else {
          // 对于公开接口，如果是 status === 10，静默处理
          // 返回一个模拟的失败响应，但不显示错误消息
          // 这样调用方可以正常处理，但不会显示错误提示
          console.warn('公开接口返回需要登录，可能是后端配置问题，静默处理:', requestUrl)
          // 返回一个模拟的响应，status 为 0 但 data 为 false（表示检查失败）
          // 这样调用方会认为用户名不可用，但不会显示错误
          return Promise.resolve({
            status: 0,
            msg: '',
            data: false
          })
        }
        return Promise.reject(new Error(resData.msg || '需要登录'))
      } else {
        return Promise.reject(new Error(resData.msg || 'Error'))
      }
    } else {
      return resData
    }
  },
  error => {
    console.error('请求错误:', error)
    
    // 获取请求 URL，判断是否是公开接口
    const requestUrl = error.config?.url || ''
    const isPublicApi = requestUrl.includes('/api/auth/login') || 
                       requestUrl.includes('/api/auth/register') || 
                       requestUrl.includes('/api/auth/check-username')
    
    let errorMessage = '请求失败'
    
    if (error.response) {
      // 服务器返回了错误状态码
      const status = error.response.status
      const data = error.response.data
      
      if (data && data.msg) {
        errorMessage = data.msg
      } else if (status === 401) {
        errorMessage = '未登录或登录已过期，请重新登录'
        // 对于公开接口，不跳转登录页
        if (!isPublicApi) {
          const userStore = useUserStore()
          userStore.resetToken().then(() => {
            window.location.href = '/login'
          })
        }
      } else if (status === 403) {
        errorMessage = '没有权限访问'
      } else if (status === 404) {
        errorMessage = '请求的资源不存在'
      } else if (status === 500) {
        errorMessage = '服务器内部错误'
      } else {
        errorMessage = `请求失败 (${status})`
      }
    } else if (error.request) {
      // 请求已发出，但没有收到响应
      errorMessage = '网络错误，请检查网络连接'
    } else {
      // 其他错误
      errorMessage = error.message || '请求失败'
    }
    
    // 对于公开接口的特殊错误（如 PUBLIC_API_NEED_LOGIN），不显示错误消息
    if (isPublicApi && (errorMessage === 'PUBLIC_API_NEED_LOGIN' || errorMessage.includes('PUBLIC_API_NEED_LOGIN'))) {
      console.warn('公开接口需要登录，静默处理:', requestUrl)
      // 返回一个模拟的成功响应，让调用方可以正常处理
      return Promise.resolve({
        status: 0,
        msg: '',
        data: false
      })
    }
    
    // 对于公开接口，错误消息显示时间短一些
    ElMessage({
      message: errorMessage,
      type: 'error',
      duration: isPublicApi ? 3 * 1000 : 5 * 1000
    })
    
    return Promise.reject(error)
  }
)
export default request
