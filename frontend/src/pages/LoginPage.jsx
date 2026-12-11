import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Eye, EyeOff, Truck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const { login, defaultRouteForRole } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [sdtHoacEmail, setSdtHoacEmail] = useState('');
  const [matKhau, setMatKhau] = useState('');
  const [showPass, setShowPass] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await login({ sdtHoacEmail, matKhau });
      navigate(defaultRouteForRole(res.maNhom));
    } catch (err) {
      setError(err.response?.data?.message || 'Đăng nhập thất bại');
    } finally {
      setLoading(false);
    }
  };

  const quickFill = (email) => {
    setSdtHoacEmail(email);
    setMatKhau('Demo1234');
  };

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="w-full max-w-md bg-white rounded-2xl shadow-lg p-6 space-y-5">
        <div className="text-center">
          <div className="inline-flex items-center justify-center w-12 h-12 rounded-xl bg-blue-100 text-blue-700 mb-2">
            <Truck className="w-6 h-6" />
          </div>
          <h1 className="text-2xl font-bold text-slate-800">Đăng nhập (MH01)</h1>
          <p className="text-sm text-slate-500">Sàn giao dịch vận tải đa phương tiện TTNPB</p>
        </div>

        {location.state?.message && (
          <div className="p-3 text-sm bg-green-50 text-green-700 rounded-lg border border-green-200">
            {location.state.message}
          </div>
        )}
        {error && (
          <div className="p-3 text-sm bg-red-50 text-red-700 rounded-lg border border-red-200">{error}</div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">SĐT hoặc Email</label>
            <input
              required
              value={sdtHoacEmail}
              onChange={(e) => setSdtHoacEmail(e.target.value)}
              className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              placeholder="khach@demo.com"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Mật khẩu</label>
            <div className="relative">
              <input
                required
                type={showPass ? 'text' : 'password'}
                value={matKhau}
                onChange={(e) => setMatKhau(e.target.value)}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 pr-10 text-sm"
                placeholder="••••••••"
              />
              <button
                type="button"
                onClick={() => setShowPass(!showPass)}
                className="absolute right-2.5 top-2.5 text-slate-400 hover:text-slate-600"
              >
                {showPass ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
          </div>
          <button
            disabled={loading}
            className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-xl transition disabled:opacity-50"
          >
            {loading ? 'Đang đăng nhập...' : 'Đăng nhập'}
          </button>
        </form>

        <div className="flex justify-between text-sm">
          <Link to="/register" className="text-blue-600 font-medium hover:underline">
            Tạo tài khoản mới
          </Link>
          <Link to="/forgot-password" className="text-slate-600 hover:underline">
            Quên mật khẩu?
          </Link>
        </div>

        <div className="pt-3 border-t border-slate-200">
          <div className="text-xs text-slate-500 mb-2 text-center">Tài khoản Demo nhanh (mật khẩu: Demo1234):</div>
          <div className="grid grid-cols-3 gap-2">
            <button
              type="button"
              onClick={() => quickFill('khach@demo.com')}
              className="text-xs py-1.5 rounded-lg bg-slate-100 hover:bg-slate-200 font-medium"
            >
              Khách hàng
            </button>
            <button
              type="button"
              onClick={() => quickFill('taixe@demo.com')}
              className="text-xs py-1.5 rounded-lg bg-slate-100 hover:bg-slate-200 font-medium"
            >
              Tài xế
            </button>
            <button
              type="button"
              onClick={() => quickFill('admin@demo.com')}
              className="text-xs py-1.5 rounded-lg bg-slate-100 hover:bg-slate-200 font-medium"
            >
              Admin
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
