import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/authApi';

export default function RegisterPage() {
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  const [form, setForm] = useState({
    maNhom: 1,
    hoTen: '',
    sdt: '',
    email: '',
    matKhau: '',
  });
  const [otp, setOtp] = useState('');
  const [countdown, setCountdown] = useState(300);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (step !== 2 || countdown <= 0) return;
    const t = setInterval(() => setCountdown((c) => Math.max(0, c - 1)), 1000);
    return () => clearInterval(t);
  }, [step, countdown]);

  const handleRegister = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await authApi.register(form);
      setStep(2);
      setCountdown(300);
      setMessage('Đăng ký thành công! Vui lòng nhập mã OTP 6 số (môi trường Dev: 123456).');
    } catch (err) {
      setError(err.response?.data?.message || 'Đăng ký thất bại');
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await authApi.verifyOtp({
        sdtHoacEmail: form.email,
        maXacThuc: otp,
        mucDich: 'DANG_KY',
      });
      navigate('/login', { state: { message: 'Xác thực OTP thành công! Vui lòng đăng nhập.' } });
    } catch (err) {
      setError(err.response?.data?.message || 'Mã OTP không hợp lệ');
    } finally {
      setLoading(false);
    }
  };

  const handleResend = async () => {
    setError('');
    try {
      const res = await authApi.sendOtp({ sdtHoacEmail: form.email, mucDich: 'DANG_KY' });
      setCountdown(300);
      setMessage(res.message || 'Đã gửi lại mã OTP');
    } catch (err) {
      setError(err.response?.data?.message || 'Không gửi lại được OTP');
    }
  };

  const mm = String(Math.floor(countdown / 60)).padStart(2, '0');
  const ss = String(countdown % 60).padStart(2, '0');

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md bg-white rounded-2xl shadow-lg p-6 space-y-5">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-blue-700">Đăng ký tài khoản (MH02)</h1>
          <p className="text-sm text-slate-500 mt-1">Sàn giao dịch vận tải đa phương tiện TTNPB</p>
        </div>

        {error && <div className="p-3 text-sm bg-red-50 text-red-700 rounded-lg border border-red-200">{error}</div>}
        {message && <div className="p-3 text-sm bg-blue-50 text-blue-700 rounded-lg border border-blue-200">{message}</div>}

        {step === 1 ? (
          <form onSubmit={handleRegister} className="space-y-4">
            <div className="grid grid-cols-2 gap-3">
              {[
                { id: 1, label: 'Khách hàng' },
                { id: 2, label: 'Tài xế' },
              ].map((role) => (
                <button
                  key={role.id}
                  type="button"
                  onClick={() => setForm({ ...form, maNhom: role.id })}
                  className={`py-2.5 rounded-xl border text-sm font-semibold transition ${
                    form.maNhom === role.id
                      ? 'bg-blue-600 text-white border-blue-600'
                      : 'bg-white text-slate-700 border-slate-300 hover:bg-slate-50'
                  }`}
                >
                  {role.label}
                </button>
              ))}
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Họ và tên</label>
              <input
                required
                value={form.hoTen}
                onChange={(e) => setForm({ ...form, hoTen: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="Nguyễn Văn A"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Số điện thoại (10 số)</label>
              <input
                required
                pattern="^[0-9]{10}$"
                value={form.sdt}
                onChange={(e) => setForm({ ...form, sdt: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="0901234567"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Email</label>
              <input
                required
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="email@example.com"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Mật khẩu (≥ 8 ký tự, gồm chữ và số)</label>
              <input
                required
                type="password"
                minLength={8}
                value={form.matKhau}
                onChange={(e) => setForm({ ...form, matKhau: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                placeholder="••••••••"
              />
            </div>
            <button
              disabled={loading}
              className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-xl transition disabled:opacity-50"
            >
              {loading ? 'Đang xử lý...' : 'Tiếp tục xác thực OTP'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleVerifyOtp} className="space-y-4">
            <div className="text-center text-sm text-slate-600">
              Mã OTP có hiệu lực còn lại: <span className="font-bold text-blue-700">{mm}:{ss}</span>
            </div>
            <input
              required
              maxLength={6}
              pattern="^[0-9]{6}$"
              value={otp}
              onChange={(e) => setOtp(e.target.value)}
              className="w-full text-center tracking-[0.5em] text-2xl font-bold rounded-xl border border-slate-300 py-3"
              placeholder="123456"
            />
            <button
              disabled={loading}
              className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-xl transition disabled:opacity-50"
            >
              {loading ? 'Đang xác thực...' : 'Xác thực OTP'}
            </button>
            <button
              type="button"
              onClick={handleResend}
              className="w-full py-2 text-sm text-blue-600 hover:underline"
            >
              Gửi lại mã OTP
            </button>
          </form>
        )}

        <p className="text-center text-sm text-slate-600">
          Đã có tài khoản?{' '}
          <Link to="/login" className="text-blue-600 font-semibold hover:underline">
            Đăng nhập
          </Link>
        </p>
      </div>
    </div>
  );
}
