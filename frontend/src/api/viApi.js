import axiosClient from './axiosClient';

export const viApi = {
  getWallet: () => axiosClient.get('/vi'),
  getLedger: () => axiosClient.get('/vi/sao-ke'),
  getMyWithdrawals: () => axiosClient.get('/vi/rut-tien'),
  createWithdrawal: (data) => axiosClient.post('/vi/rut-tien', data),
  getBanks: () => axiosClient.get('/danh-muc/ngan-hang'),
};
