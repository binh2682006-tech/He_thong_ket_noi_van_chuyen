import axiosClient from './axiosClient';

export const tinNhanApi = {
  getMessages: (params) => axiosClient.get('/tin-nhan', { params }),
  getConversations: () => axiosClient.get('/tin-nhan/hoi-thoai'),
  getUnreadCount: () => axiosClient.get('/tin-nhan/chua-doc'),
  send: (data) => axiosClient.post('/tin-nhan', data),
};
