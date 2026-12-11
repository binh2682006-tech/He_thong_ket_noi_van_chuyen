import axiosClient from './axiosClient';

export const tinNhanApi = {
  getMessages: (params) => axiosClient.get('/tin-nhan', { params }),
  getConversations: () => axiosClient.get('/tin-nhan/hoi-thoai'),
  send: (data) => axiosClient.post('/tin-nhan', data),
};
