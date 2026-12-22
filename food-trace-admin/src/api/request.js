import axios from 'axios'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const user = sessionStorage.getItem('user')
    if (user) {
      // 暂用简单 token 模拟（实际可用 JWT）
      config.headers['Authorization'] = 'Bearer ' + JSON.parse(user).id
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 401) {
      sessionStorage.removeItem('user')
      window.location.href = '/login'
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    return res
  },
  error => {
    // Spring Boot 默认错误在 data.message，自定义错误在 data.msg
    const body = error.response?.data
    const msg = body?.msg || body?.message || error.message
    return Promise.reject(new Error(msg))
  }
)

export default request
