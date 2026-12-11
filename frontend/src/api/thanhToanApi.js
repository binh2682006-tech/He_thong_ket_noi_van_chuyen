import axiosClient from './axiosClient';

export const thanhToanApi = {
  getTripPayment: (maChuyen) => axiosClient.get(`/thanh-toan/chuyen/${maChuyen}`),
  payEscrow: (data) => axiosClient.post('/thanh-toan/escrow', data),
  getHistory: () => axiosClient.get('/thanh-toan/lich-su'),
};
