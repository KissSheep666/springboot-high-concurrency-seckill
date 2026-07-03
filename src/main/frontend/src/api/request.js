import axios from 'axios'

const request = axios.create({
  baseURL: '/',
  timeout: 10000,
  withCredentials: true  // 携带 Cookie（分布式 Session 需要）
})

// 响应拦截：统一处理错误
request.interceptors.response.use(
  res => {
    if (res.data.code === 0) return res.data
    return Promise.reject(new Error(res.data.msg || '请求失败'))
  },
  err => Promise.reject(err)
)

export default request
