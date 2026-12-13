import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { fieldErrorsFrom, isPhone, isStrongPassword, isValidName, normalizeSpaces } from '../utils/validators';

export default function RegisterPage() {
  const navigate = useNavigate();
  const [step, setStep] = useState(1);
  const [form, setForm] = useState({
    maNhom: 1,
    hoTen: '',
    sdt: '',
    email: '',
    diaChi: '',
    matKhau: '',
    xacNhanMatKhau: '',
  });
  const [otp, setOtp] = useState('');
  const [countdown, setCountdown] = useState(300);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (step !== 2 || countdown <= 0) return;
    const t = setInterval(() => setCountdown((c) => Math.max(0, c - 1)), 1000);
    return () => clearInterval(t);
  }, [step, countdown]);

  const validate = () => {
    const errors = {};
    if (!form.hoTen.trim()) errors.hoTen = 'Họ tên không được để trống';
    else if (!isValidName(form.hoTen)) {
      errors.hoTen = 'Họ tên chỉ gồm chữ cái và khoảng trắng, dài 2–100 ký tự';
    }
    if (!isPhone(form.sdt)) errors.sdt = 'SĐT phải gồm đúng 10 chữ số và bắt đầu bằng 0';
    if (!form.email.trim()) errors.email = 'Email không được để trống';
    if (!form.diaChi.trim()) errors.diaChi = 'Vui lòng nhập địa chỉ liên hệ';
    if (!isStrongPassword(form.matKhau)) {
      errors.matKhau = 'Mật khẩu tối thiểu 8 ký tự, phải gồm cả chữ và số';
    }
    if (form.matKhau !== form.xacNhanMatKhau) errors.xacNhanMatKhau = 'Mật khẩu xác nhận không khớp';
    return errors;
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setError('');
    const errors = validate();
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) return;
    setLoading(true);
    try {
      await authApi.register({
        maNhom: form.maNhom,
        hoTen: normalizeSpaces(form.hoTen),
        sdt: form.sdt.trim(),
        email: form.email.trim(),
        diaChi: form.diaChi.trim(),
        matKhau: form.matKhau,
      });
      setStep(2);
      setCountdown(300);
      setMessage('Đăng ký thành công! Vui lòng nhập mã OTP 6 số (môi trường Dev: 123456).');
    } catch (err) {
      setFieldErrors(fieldErrorsFrom(err));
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

  const inputClass = (name) =>
    `w-full rounded-lg border px-3 py-2 text-sm ${
      fieldErrors[name] ? 'border-red-400 bg-red-50' : 'border-slate-300'
    }`;
  const errorText = (name) =>
    fieldErrors[name] ? <p className="text-xs text-red-600 mt-1">{fieldErrors[name]}</p> : null;

  const mm = String(Math.floor(countdown / 60)).padStart(2, '0');
  const ss = String(countdown % 60).padStart(2, '0');

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md bg-white rounded-2xl shadow-lg p-6 space-y-5">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-brand-dark">Đăng ký tài khoản</h1>
          <p className="text-sm text-slate-500 mt-1">Sàn giao dịch vận tải đa phương tiện TTNPB</p>
        </div>

        {error && <div className="p-3 text-sm bg-red-50 text-red-700 rounded-lg border border-red-200">{error}</div>}
        {message && <div className="p-3 text-sm bg-brand-soft text-brand-dark rounded-lg border border-brand-border">{message}</div>}

        {step === 1 ? (
          <form onSubmit={handleRegister} noValidate className="space-y-4">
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
                      ? 'bg-brand text-white border-brand'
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
                value={form.hoTen}
                onChange={(e) => setForm({ ...form, hoTen: e.target.value })}
                className={inputClass('hoTen')}
                placeholder="Nguyễn Văn A"
              />
              {errorText('hoTen')}
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Số điện thoại (10 số)</label>
              <input
                inputMode="numeric"
                maxLength={10}
                value={form.sdt}
                onChange={(e) => setForm({ ...form, sdt: e.target.value })}
                className={inputClass('sdt')}
                placeholder="0901234567"
              />
              {errorText('sdt')}
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Email</label>
              <input
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                className={inputClass('email')}
                placeholder="email@example.com"
              />
              {errorText('email')}
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Địa chỉ liên hệ</label>
              <input
                value={form.diaChi}
                onChange={(e) => setForm({ ...form, diaChi: e.target.value })}
                className={inputClass('diaChi')}
                placeholder="Ví dụ: 280 An Dương Vương, Quận 5, TP.HCM"
              />
              {errorText('diaChi')}
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Mật khẩu (≥ 8 ký tự, gồm chữ và số)</label>
              <input
                type="password"
                minLength={8}
                value={form.matKhau}
                onChange={(e) => setForm({ ...form, matKhau: e.target.value })}
                className={inputClass('matKhau')}
                placeholder="••••••••"
              />
              {errorText('matKhau')}
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Xác nhận mật khẩu</label>
              <input
                type="password"
                minLength={8}
                value={form.xacNhanMatKhau}
                onChange={(e) => setForm({ ...form, xacNhanMatKhau: e.target.value })}
                className={inputClass('xacNhanMatKhau')}
                placeholder="••••••••"
              />
              {errorText('xacNhanMatKhau')}
            </div>
            <button
              disabled={loading}
              className="w-full py-2.5 bg-brand hover:bg-brand-dark text-white font-semibold rounded-xl transition disabled:opacity-50"
            >
              {loading ? 'Đang xử lý...' : 'Tiếp tục xác thực OTP'}
            </button>
          </form>
        ) : (
          <form onSubmit={handleVerifyOtp} className="space-y-4">
            <div className="text-center text-sm text-slate-600">
              Mã OTP có hiệu lực còn lại: <span className="font-bold text-brand-dark">{mm}:{ss}</span>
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
              className="w-full py-2.5 bg-brand hover:bg-brand-dark text-white font-semibold rounded-xl transition disabled:opacity-50"
            >
              {loading ? 'Đang xác thực...' : 'Xác thực OTP'}
            </button>
            <button
              type="button"
              onClick={handleResend}
              className="w-full py-2 text-sm text-brand hover:underline"
            >
              Gửi lại mã OTP
            </button>
          </form>
        )}

        <p className="text-center text-sm text-slate-600">
          Đã có tài khoản?{' '}
          <Link to="/login" className="text-brand font-semibold hover:underline">
            Đăng nhập
          </Link>
        </p>
      </div>
    </div>
  );
}
