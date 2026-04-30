import axios from 'axios';
import keycloak from '../keycloak';

const setupInterceptors = (axiosInstance) => {
  axiosInstance.interceptors.request.use(
    async (config) => {
      if (keycloak.token) {
        if (keycloak.isTokenExpired()) {
          try {
            await keycloak.updateToken(30);
          } catch (error) {
            console.error("Failed to refresh token before request", error);
          }
        }
        config.headers.Authorization = `Bearer ${keycloak.token}`;
      }
      return config;
    },
    (error) => {
      return Promise.reject(error);
    }
  );

  axiosInstance.interceptors.response.use(
    (response) => {
      if (response.data) {
        let str = JSON.stringify(response.data);
        if (str.includes('http://minio:9000')) {
          str = str.replace(/http:\/\/minio:9000/g, 'http://api.library.localhost');
          response.data = JSON.parse(str);
        }
      }
      return response;
    },
    (error) => {
      return Promise.reject(error);
    }
  );

  return axiosInstance;
};

const api = setupInterceptors(axios.create({
  baseURL: import.meta.env.VITE_API_URL || '',
}));

export const orderApi = setupInterceptors(axios.create({
  baseURL: import.meta.env.VITE_ORDER_API_URL || '',
}));

export default api;
