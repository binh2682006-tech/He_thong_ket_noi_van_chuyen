import axiosClient from './axiosClient';

export const baoGiaApi = {
  createQuote: (data) => axiosClient.post('/bao-gia', data),
  quickAccept: (data) => axiosClient.post('/bao-gia/nhan-nhanh', data),
  withdrawQuote: (id) => axiosClient.patch(`/bao-gia/${id}/rut-lai`),
  listByPost: (maBD) => axiosClient.get(`/bai-dang/${maBD}/bao-gia`),
  getMyQuotes: () => axiosClient.get('/bao-gia/cua-toi'),
  chooseDriver: (id) => axiosClient.post(`/bao-gia/${id}/chon`),
};
