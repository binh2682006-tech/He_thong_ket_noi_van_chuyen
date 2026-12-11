import axiosClient from './axiosClient';

export const banTinApi = {
  getFeed: (params) => axiosClient.get('/ban-tin', { params }),
};
