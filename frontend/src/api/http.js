import axios from 'axios';
import { Message } from 'element-ui';
import { clearStoredUser } from '@/utils/auth-storage';

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

function validationMessage(payload) {
  if (!payload || !payload.data || typeof payload.data !== 'object' || Array.isArray(payload.data)) {
    return '';
  }
  const first = Object.values(payload.data).find(
    (value) => typeof value === 'string' && value.trim()
  );
  return first || '';
}

const http = axios.create({
  baseURL,
  timeout: 15000,
  withCredentials: true
});

http.interceptors.response.use(
  (response) => {
    const body = response.data;
    if (body && typeof body === 'object' && typeof body.code === 'number') {
      if (body.code === 0) {
        return body.data;
      }
      const message = body.message || '请求失败';
      if (!response.config.skipErrorMessage) {
        Message.error(message);
      }
      return Promise.reject(Object.assign(new Error(message), { status: response.status }));
    }
    return body;
  },
  (error) => {
    const response = error.response;
    const payload = response ? response.data : null;
    const config = error.config || {};
    const status = response ? response.status : 0;
    let message = '请求失败，请稍后重试';

    if (!response) {
      message = error.code === 'ECONNABORTED'
        ? '请求超时，请稍后重试'
        : '无法连接后端服务，请确认后端已启动';
    } else {
      message = (payload && payload.message) || '请求失败';
      const fieldMessage = validationMessage(payload);
      if (fieldMessage) {
        message = fieldMessage;
      }
      if (status === 401 && !config.skipAuthRedirect) {
        clearStoredUser();
        if (!window.location.hash.startsWith('#/login')) {
          window.location.hash = '#/login';
          window.location.reload();
        }
      }
    }

    if (!config.skipErrorMessage) {
      Message.error(message);
    }
    const customError = new Error(message);
    customError.status = status;
    return Promise.reject(customError);
  }
);

export default http;
