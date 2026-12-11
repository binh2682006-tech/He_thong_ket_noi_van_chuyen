import axiosClient from './axiosClient';

export const thongBaoApi = {
  getNotifications: () => axiosClient.get('/thong-bao'),
  getUnreadCount: () => axiosClient.get('/thong-bao/unread-count'),
  markAsRead: (id) => axiosClient.patch(`/thong-bao/${id}/read`),
  markAllAsRead: () => axiosClient.patch('/thong-bao/read-all'),
};
