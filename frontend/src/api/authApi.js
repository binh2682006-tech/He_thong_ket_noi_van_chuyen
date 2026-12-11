import axiosClient from './axiosClient';

export const authApi = {
  register: (data) => axiosClient.post('/auth/register', data),
  login: (data) => axiosClient.post('/auth/login', data),
  logout: () => axiosClient.post('/auth/logout'),
  getMe: () => axiosClient.get('/auth/me'),
  sendOtp: (data) => axiosClient.post('/auth/otp/send', data),
  verifyOtp: (data) => axiosClient.post('/auth/otp/verify', data),
  forgotPassword: (data) => axiosClient.post('/auth/forgot-password', data),
  getMyMenu: () => axiosClient.get('/menu/me'),
};
