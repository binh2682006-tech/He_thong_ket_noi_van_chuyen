import axiosClient from './axiosClient';

export const danhGiaKhieuNaiApi = {
  createRating: (data) => axiosClient.post('/danh-gia', data),
  getUserRatings: (maTK) => axiosClient.get(`/danh-gia/user/${maTK}`),
  createDispute: (data) => axiosClient.post('/khieu-nai', data),
  listDisputes: () => axiosClient.get('/khieu-nai'),
  resolveDispute: (maKN, data) => axiosClient.patch(`/admin/khieu-nai/${maKN}/xu-ly`, data),
  getDisputeTypes: () => axiosClient.get('/danh-muc/loai-khieu-nai'),
};
