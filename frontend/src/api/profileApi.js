import axiosClient from './axiosClient';

export const profileApi = {
  getProfile: () => axiosClient.get('/profile'),
  updateProfile: (data) => axiosClient.put('/profile', data),
  changePassword: (data) => axiosClient.put('/profile/password', data),
  uploadFile: (file, folder = 'misc') => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('folder', folder);
    return axiosClient.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};
