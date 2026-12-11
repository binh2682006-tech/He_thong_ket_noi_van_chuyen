import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/authApi';

export default function ForgotPasswordPage() {
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  const [sdtHoacEmail, setSdtHoacEmail] = useState('');
  const [maXacThuc, setMaXacThuc] = useState('');
  const [matKhauMoi, setMatKhauMoi] = useState('');
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSendOtp = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await authApi.sendOtp({ sdtHoacEmail, mucDich: 'QUEN_MAT_KHAU' });
      setMessage(res.message || 'Đã gửi mã OTP');
      setStep(2);
    } catch (err) {
      setError(err.response?.data?.message || 'Không gửi được OTP');
    } finally {
      setLoading(false);
    }
  };

  const handleReset = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await authApi.forgotPassword({ sdtHoacEmail, maXacThuc, matKhauMoi });
      navigate('/login', { state: { message: 'Đặt lại mật khẩu thành công! Vui lòng đăng nhập.' } });
    } catch (err) {
      setError(err.response?.data?.message || 'Đặt lại mật khẩu thất bại');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md bg-white rounded-2xl shadow-lg p-6 space-y-5">
        <h1 className="text-2xl font-bold text-center text-blue-700">Quên mật khẩu</h1>
        {error && <div className="p-3 text-sm bg-red-50 text-red-700 rounded-lg border border-red-200">{error}</div>}
        {message && <div className="p-3 text-sm bg-blue-50 text-blue-700 rounded-lg border border-blue-200">{message}</div>}

        {step === 1 ? (
          <form onSubmit={handleSendOtp} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">SĐT hoặc Email đã đăng ký</label>
              <input
                required
                value={sdtHoacEmail}
                onChange={(e) => setSdtHoacEmail(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="khach@demo.com"
              />
            </div>
            <button
              disabled={loading}
              className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-xl"
            >
              {loading ? 'Đang gửi...' : 'Gửi mã OTP'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleReset} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Mã OTP (6 số)</label>
              <input
                required
                maxLength={6}
                value={maXacThuc}
                onChange={(e) => setMaXacThuc(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="123456"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Mật khẩu mới (≥ 8 ký tự, chữ & số)</label>
              <input
                required
                type="password"
                value={matKhauMoi}
                onChange={(e) => setMatKhauMoi(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="••••••••"
              />
            </div>
            <button
              disabled={loading}
              className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-xl"
            >
              {loading ? 'Đang lưu...' : 'Đặt lại mật khẩu'}
            </button>
          </form>
        )}

        <p className="text-center text-sm">
          <Link to="/login" className="text-blue-600 hover:underline">
            Quay lại đăng nhập
          </Link>
        </p>
      </div>
    </div>
  );
}
