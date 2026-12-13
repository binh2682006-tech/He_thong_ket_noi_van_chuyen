import { useEffect, useState } from 'react';
import { API_ORIGIN } from '../api/axiosClient';
import { profileApi } from '../api/profileApi';
import { useAuth } from '../context/AuthContext';
import { fieldErrorsFrom, isStrongPassword, isValidName, normalizeSpaces } from '../utils/validators';

export default function ProfilePage() {
  const { refreshUser } = useAuth();
  const [profile, setProfile] = useState({ hoTen: '', diaChi: '', avatar: '', email: '', sdt: '', vaiTro: '' });
  const [passForm, setPassForm] = useState({ matKhauCu: '', matKhauMoi: '', xacNhanMatKhauMoi: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});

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
    if (!isValidName(profile.hoTen)) {
      setFieldErrors({ hoTen: 'Họ tên chỉ gồm chữ cái và khoảng trắng, dài 2–100 ký tự' });
      setErr('Họ tên chưa hợp lệ');
      return;
    }
    try {
      const updated = await profileApi.updateProfile({
        hoTen: normalizeSpaces(profile.hoTen),
        diaChi: (profile.diaChi || '').trim(),
        avatar: profile.avatar,
      });
      setProfile(updated);
      await refreshUser();
      setFieldErrors({});
      setMsg('Cập nhật hồ sơ thành công!');
    } catch (error) {
      setFieldErrors(fieldErrorsFrom(error));
      setErr(error.response?.data?.message || 'Cập nhật thất bại');
    }
  };

  const handleChangePass = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    if (!isStrongPassword(passForm.matKhauMoi)) {
      setFieldErrors({ matKhauMoi: 'Mật khẩu mới tối thiểu 8 ký tự, phải gồm cả chữ và số' });
      setErr('Mật khẩu mới chưa hợp lệ');
      return;
    }
    if (passForm.matKhauMoi !== passForm.xacNhanMatKhauMoi) {
      setFieldErrors({ xacNhanMatKhauMoi: 'Mật khẩu xác nhận không khớp' });
      setErr('Mật khẩu xác nhận không khớp');
      return;
    }
    try {
      await profileApi.changePassword({ matKhauCu: passForm.matKhauCu, matKhauMoi: passForm.matKhauMoi });
      setPassForm({ matKhauCu: '', matKhauMoi: '', xacNhanMatKhauMoi: '' });
      setFieldErrors({});
      setMsg('Đổi mật khẩu thành công!');
    } catch (error) {
      setFieldErrors(fieldErrorsFrom(error));
      setErr(error.response?.data?.message || 'Đổi mật khẩu thất bại');
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Hồ sơ cá nhân</h1>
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
              className={`w-full rounded-lg border px-3 py-2 text-sm ${
                fieldErrors.hoTen ? 'border-red-400 bg-red-50' : 'border-slate-300'
              }`}
            />
            {fieldErrors.hoTen && <p className="text-xs text-red-600 mt-1">{fieldErrors.hoTen}</p>}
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
              placeholder="Số nhà, đường, phường/quận, tỉnh/thành"
              className={`w-full rounded-lg border px-3 py-2 text-sm ${
                fieldErrors.diaChi ? 'border-red-400 bg-red-50' : 'border-slate-300'
              }`}
            />
            {fieldErrors.diaChi && <p className="text-xs text-red-600 mt-1">{fieldErrors.diaChi}</p>}
          </div>
          <button className="px-4 py-2 bg-brand text-white rounded-lg text-sm font-semibold hover:bg-brand-dark">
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
              className={`w-full rounded-lg border px-3 py-2 text-sm ${
                fieldErrors.matKhauMoi ? 'border-red-400 bg-red-50' : 'border-slate-300'
              }`}
            />
            {fieldErrors.matKhauMoi && <p className="text-xs text-red-600 mt-1">{fieldErrors.matKhauMoi}</p>}
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Xác nhận mật khẩu mới</label>
            <input
              required
              type="password"
              value={passForm.xacNhanMatKhauMoi}
              onChange={(e) => setPassForm({ ...passForm, xacNhanMatKhauMoi: e.target.value })}
              className={`w-full rounded-lg border px-3 py-2 text-sm ${
                fieldErrors.xacNhanMatKhauMoi ? 'border-red-400 bg-red-50' : 'border-slate-300'
              }`}
            />
            {fieldErrors.xacNhanMatKhauMoi && (
              <p className="text-xs text-red-600 mt-1">{fieldErrors.xacNhanMatKhauMoi}</p>
            )}
          </div>
          <button className="px-4 py-2 bg-slate-800 text-white rounded-lg text-sm font-semibold hover:bg-slate-900">
            Đổi mật khẩu
          </button>
        </form>
      </div>
    </div>
  );
}
