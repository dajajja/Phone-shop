// utils/request.js
import axios from 'axios';
import { showFailToast, showConfirmDialog } from 'vant';
import router from '@/router';

// 1. 创建axios实例，统一设置基地址
const service = axios.create({
    baseURL: 'http://localhost:8081/api', // 让学生统一修改这里即可
    timeout: 10000,
});

// 2. 请求拦截器：自动添加Token
service.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// 3. 响应拦截器：统一处理401/403等错误
service.interceptors.response.use(
    (response) => {
        const res = response.data;
        if (response.status === 200) {
            return res;
        } else {
            showFailToast(res.msg || 'Error');
            return Promise.reject(new Error(res.msg || 'Error'));
        }
    },
    (error) => {
        console.log('err' + error);
        let message = error.response?.data?.msg || error.message;

        if (error.response) {
            switch (error.response.status) {
                case 401:
                    message = '未授权，请重新登录';
                    showConfirmDialog({
                        title: '确认登出',
                        message: 'Token已过期，请重新登录',
                    }).then(() => {
                        localStorage.removeItem('token');
                        router.push('/login');
                    });
                    break;
                case 403:
                    message = '拒绝访问';
                    break;
                case 404:
                    message = `请求地址出错: ${error.response.config.url}`;
                    break;
                case 500:
                    message = '服务器内部错误';
                    break;
                default:
                    message = '网络连接错误';
            }
        }
        showFailToast(message);
        return Promise.reject(error);
    }
);

export default service;
