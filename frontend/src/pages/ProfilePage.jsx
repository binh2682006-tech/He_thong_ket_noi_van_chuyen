import { useEffect, useState } from 'react';
import { API_ORIGIN } from '../api/axiosClient';
import { profileApi } from '../api/profileApi';
import { useAuth } from '../context/AuthContext';

export default function ProfilePage() {
  const { refreshUser } = useAuth();
  const [profile, setProfile] = useState({ hoTen: '', diaChi: '', avatar: '', email: '', sdt: '', vaiTro: '' });
  const [passForm, setPassForm] = useState({ matKhauCu: '', matKhauMoi: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    profileApi.getProfile().then(setProfile).catch(() => {});
  }, []);

  const handleUploadAvatar = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setErr('');
    try {
      const res = await profileApi.uploadFile(file, 'avatars');
      setProfile((p) => ({ ...p, avatar: res.url }));
      setMsg('Đã tải ảnh lên, bấm Lưu hồ sơ để áp dụng.');
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi tải ảnh');
    }
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      const updated = await profileApi.updateProfile({
        hoTen: profile.hoTen,
        diaChi: profile.diaChi,
        avatar: profile.avatar,
      });
      setProfile(updated);
      await refreshUser();
      setMsg('Cập nhật hồ sơ thành công!');
    } catch (error) {
      setErr(error.response?.data?.message || 'Cập nhật thất bại');
    }
  };

  const handleChangePass = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await profileApi.changePassword(passForm);
      setPassForm({ matKhauCu: '', matKhauMoi: '' });
      setMsg('Đổi mật khẩu thành công!');
    } catch (error) {
      setErr(error.response?.data?.message || 'Đổi mật khẩu thất bại');
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Hồ sơ cá nhân (MH03)</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg border border-green-200 text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg border border-red-200 text-sm">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <form onSubmit={handleSave} className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 space-y-4">
          <h2 className="font-semibold text-lg text-slate-800">Thông tin tài khoản</h2>
          <div className="flex items-center gap-4">
            <img
              src={profile.avatar ? `${API_ORIGIN}${profile.avatar}` : 'https://placehold.co/80x80?text=User'}
              alt="Avatar"
              className="w-16 h-16 rounded-full object-cover border"
            />
            <input type="file" accept=".jpg,.jpeg,.png" onChange={handleUploadAvatar} className="text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Họ tên</label>
            <input
              required
              value={profile.hoTen || ''}
              onChange={(e) => setProfile({ ...profile, hoTen: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div className="grid grid-cols-2 gap-3 text-sm text-slate-600">
            <div>Email: <b>{profile.email}</b></div>
            <div>SĐT: <b>{profile.sdt}</b></div>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Địa chỉ</label>
            <input
              value={profile.diaChi || ''}
              onChange={(e) => setProfile({ ...profile, diaChi: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <button className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-semibold hover:bg-blue-700">
            Lưu hồ sơ
          </button>
        </form>

        <form onSubmit={handleChangePass} className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 space-y-4">
          <h2 className="font-semibold text-lg text-slate-800">Đổi mật khẩu</h2>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Mật khẩu hiện tại</label>
            <input
              required
              type="password"
              value={passForm.matKhauCu}
              onChange={(e) => setPassForm({ ...passForm, matKhauCu: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Mật khẩu mới (≥ 8 ký tự, chữ & số)</label>
            <input
              required
              type="password"
              value={passForm.matKhauMoi}
              onChange={(e) => setPassForm({ ...passForm, matKhauMoi: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
            />
          </div>
          <button className="px-4 py-2 bg-slate-800 text-white rounded-lg text-sm font-semibold hover:bg-slate-900">
            Đổi mật khẩu
          </button>
        </form>
      </div>
    </div>
  );
}
