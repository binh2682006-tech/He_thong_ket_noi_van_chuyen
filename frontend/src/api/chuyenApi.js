import axiosClient from './axiosClient';

export const chuyenApi = {
  getMyTrips: () => axiosClient.get('/chuyen/cua-toi'),
  getActiveTrip: () => axiosClient.get('/chuyen/dang-chay'),
  getDetail: (id) => axiosClient.get(`/chuyen/${id}`),
  nextStep: (id, data = {}) => axiosClient.patch(`/chuyen/${id}/buoc-tiep-theo`, data),
  confirmReceived: (id) => axiosClient.post(`/chuyen/${id}/xac-nhan-nhan`),
  postLocation: (id, data) => axiosClient.post(`/chuyen/${id}/vi-tri`, data),
  getLocation: (id) => axiosClient.get(`/chuyen/${id}/vi-tri`),
  cancelTrip: (id, data) => axiosClient.post(`/chuyen/${id}/huy`, data),
};
