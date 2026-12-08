import { createApp } from 'vue'
import App from './App.vue'
import Vant from 'vant';
import router from './router/index'
import pinia from "./store/index";
import 'vant/lib/index.css';

let app = createApp(App);
app.use(Vant);
app.use(router);
app.use(pinia);

//导入模块
import axios from 'axios'
//全局注册，之后可在其他组件中通过 this.$axios 发送数据
//baseURL 留空：请求走相对路径，由 vue.config.js 的 devServer.proxy 转发到后端 8081/api
axios.defaults.baseURL = ''
//axios挂载到vue实例
app.config.globalProperties.$axios = axios

// 请求拦截器：添加Token到请求头
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}, error => {
  return Promise.reject(error)
})

// 响应拦截器：处理401错误
axios.interceptors.response.use(response => {
  return response
}, error => {
  if (error.response && error.response.status === 401) {
    // 清除用户状态
    localStorage.removeItem('token')
    // 重定向到登录页面
    router.push('/login')
  }
  return Promise.reject(error)
})

app.mount('#app')
