import axiosClient from './axiosClient';

export const baiDangApi = {
  createPost: (data) => axiosClient.post('/bai-dang', data),
  getMyPosts: () => axiosClient.get('/bai-dang/cua-toi'),
  getPostDetail: (id) => axiosClient.get(`/bai-dang/${id}`),
  updatePost: (id, data) => axiosClient.put(`/bai-dang/${id}`, data),
  cancelPost: (id) => axiosClient.patch(`/bai-dang/${id}/huy`),
  boostPrice: (maBD, giaMoi) => axiosClient.patch(`/bai-dang/${maBD}/tang-gia`, { giaMoi }),
  getLoaiHang: () => axiosClient.get('/danh-muc/loai-hang'),
  getLoaiXe: () => axiosClient.get('/danh-muc/loai-xe'),
};
