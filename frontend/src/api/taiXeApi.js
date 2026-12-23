import axiosClient from './axiosClient';

export const taiXeApi = {
  getHoSo: () => axiosClient.get('/tai-xe/ho-so'),
  saveHoSo: (data) => axiosClient.post('/tai-xe/ho-so', data),
  getXeList: () => axiosClient.get('/tai-xe/xe'),
  addXe: (data) => axiosClient.post('/tai-xe/xe', data),
  updateXe: (bienSo, data) => axiosClient.put(`/tai-xe/xe/${encodeURIComponent(bienSo)}`, data),
  deleteXe: (bienSo) => axiosClient.delete(`/tai-xe/xe/${encodeURIComponent(bienSo)}`),
  getGiayToList: () => axiosClient.get('/tai-xe/giay-to'),
  addGiayTo: (data) => axiosClient.post('/tai-xe/giay-to', data),
  deleteGiayTo: (id) => axiosClient.delete(`/tai-xe/giay-to/${id}`),
  getHangGplx: () => axiosClient.get('/danh-muc/hang-gplx'),
  getLoaiXe: () => axiosClient.get('/danh-muc/loai-xe'),
};
