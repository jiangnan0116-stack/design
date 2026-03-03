import axios from 'axios'

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 5000
})

// 请求拦截器（现在可以先不加逻辑）
request.interceptors.request.use(
  config => {
    const role = localStorage.getItem('role')
    if (role) {
      config.headers['X-Role'] = role
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
  response => response,
  error => Promise.reject(error)
)

export default request
