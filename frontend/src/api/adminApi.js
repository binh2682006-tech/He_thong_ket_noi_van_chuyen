import axiosClient from './axiosClient';

export const adminApi = {
  getDriversByStatus: (trangThai) =>
    axiosClient.get('/admin/tai-xe', { params: trangThai ? { trangThai } : {} }),
  getDriverDetail: (maTX) => axiosClient.get(`/admin/tai-xe/${maTX}`),
  reviewDriver: (maTX, data) => axiosClient.patch(`/admin/tai-xe/${maTX}/duyet`, data),
  getPostsByStatus: (trangThai) =>
    axiosClient.get('/admin/bai-dang', { params: trangThai ? { trangThai } : {} }),
  reviewPost: (maBD, data) => axiosClient.patch(`/admin/bai-dang/${maBD}/duyet`, data),
  getAccounts: () => axiosClient.get('/admin/tai-khoan'),
  toggleAccount: (maTK, data) => axiosClient.patch(`/admin/tai-khoan/${maTK}/trang-thai`, data),
  getAuditLogs: (hanhDong) => axiosClient.get('/admin/nhat-ky', { params: hanhDong ? { hanhDong } : {} }),
  getParams: () => axiosClient.get('/admin/tham-so'),
  updateParam: (data) => axiosClient.put('/admin/tham-so', data),
  getReport: (params) => axiosClient.get('/admin/bao-cao', { params }),
  exportReport: (type, range = {}) =>
    axiosClient.get('/admin/bao-cao/export', { params: { type, ...range }, responseType: 'blob' }),
  getReconciliation: () => axiosClient.get('/admin/doi-soat'),
};
