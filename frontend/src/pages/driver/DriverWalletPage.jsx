import { useEffect, useState } from 'react';
import { viApi } from '../../api/viApi';
import { fieldErrorsFrom, isBankAccount, isValidName, normalizeSpaces } from '../../utils/validators';

export default function DriverWalletPage() {
  const [wallet, setWallet] = useState({ soDu: 0, hoTen: '' });
  const [ledger, setLedger] = useState([]);
  const [withdrawals, setWithdrawals] = useState([]);
  const [banks, setBanks] = useState([]);
  const [form, setForm] = useState({ maNH: '', soTaiKhoan: '', tenChuTK: '', soTien: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});

  const loadAll = async () => {
    const [w, l, r, b] = await Promise.all([
      viApi.getWallet(),
      viApi.getLedger(),
      viApi.getMyWithdrawals(),
      viApi.getBanks(),
    ]);
    setWallet(w || { soDu: 0 });
    setLedger(l || []);
    setWithdrawals(r || []);
    setBanks(b || []);
    setForm((f) => ({
      ...f,
      maNH: f.maNH || b?.[0]?.maNH || '',
      tenChuTK: f.tenChuTK || w?.hoTen || '',
    }));
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const handleWithdraw = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    const errors = {};
    if (!isBankAccount(form.soTaiKhoan)) errors.soTaiKhoan = 'Số tài khoản phải gồm 8-20 chữ số';
    if (!(form.tenChuTK || '').trim()) errors.tenChuTK = 'Vui lòng nhập tên chủ tài khoản';
    else if (!isValidName(form.tenChuTK)) {
      errors.tenChuTK = 'Tên chủ tài khoản chỉ gồm chữ cái và khoảng trắng, dài 2–100 ký tự';
    }
    const soTien = Number(form.soTien);
    if (!Number.isFinite(soTien) || soTien < 100000) {
      errors.soTien = 'Số tiền rút tối thiểu 100.000 đ';
    } else if (soTien > Number(wallet.soDu || 0)) {
      errors.soTien = 'Số tiền rút không được vượt quá số dư khả dụng';
    }
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setErr('Thông tin rút tiền chưa hợp lệ, vui lòng kiểm tra các ô được tô đỏ.');
      return;
    }
    try {
      await viApi.createWithdrawal({
        maNH: Number(form.maNH),
        soTaiKhoan: form.soTaiKhoan,
        tenChuTK: normalizeSpaces(form.tenChuTK),
        soTien: Number(form.soTien),
      });
      setForm((f) => ({ ...f, soTien: '' }));
      setFieldErrors({});
      setMsg('Tạo yêu cầu rút tiền thành công!');
      await loadAll();
    } catch (error) {
      setFieldErrors(fieldErrorsFrom(error));
      setErr(error.response?.data?.message || 'Lỗi tạo yêu cầu rút tiền');
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Ví Tài xế & Rút tiền</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-gradient-to-br from-brand to-brand-dark text-white p-6 rounded-2xl shadow">
          <div className="text-sm opacity-80">Số dư khả dụng</div>
          <div className="text-3xl font-bold mt-2">{Number(wallet.soDu || 0).toLocaleString()} đ</div>
          <div className="text-xs opacity-80 mt-3">Chủ ví: {wallet.hoTen}</div>
        </div>

        <form onSubmit={handleWithdraw} className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
          <h2 className="font-semibold text-lg">Tạo lệnh rút tiền (tối thiểu 100.000đ)</h2>
          <div>
            <label htmlFor="rut-maNH" className="block text-sm font-medium text-slate-700 mb-1">
              Ngân hàng <span className="text-red-600">*</span>
            </label>
            <select
              id="rut-maNH"
              required
              value={form.maNH}
              onChange={(e) => setForm({ ...form, maNH: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            >
              {banks.map((b) => (
                <option key={b.maNH} value={b.maNH}>{b.tenNH}</option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="rut-soTaiKhoan" className="block text-sm font-medium text-slate-700 mb-1">
              Số tài khoản <span className="text-red-600">*</span>
            </label>
            <input
              id="rut-soTaiKhoan"
              required
              inputMode="numeric"
              maxLength={20}
              placeholder="8-20 chữ số"
              value={form.soTaiKhoan}
              onChange={(e) => setForm({ ...form, soTaiKhoan: e.target.value })}
              className={`w-full border rounded-lg px-3 py-2 text-sm ${fieldErrors.soTaiKhoan ? 'border-red-400 bg-red-50' : ''}`}
            />
            {fieldErrors.soTaiKhoan && <p className="text-xs text-red-600 mt-1">{fieldErrors.soTaiKhoan}</p>}
          </div>
          <div>
            <label htmlFor="rut-tenChuTK" className="block text-sm font-medium text-slate-700 mb-1">
              Tên chủ tài khoản <span className="text-red-600">*</span>
            </label>
            <input
              id="rut-tenChuTK"
              required
              placeholder="Khớp tên tài xế"
              value={form.tenChuTK}
              onChange={(e) => setForm({ ...form, tenChuTK: e.target.value })}
              className={`w-full border rounded-lg px-3 py-2 text-sm ${fieldErrors.tenChuTK ? 'border-red-400 bg-red-50' : ''}`}
            />
            {fieldErrors.tenChuTK && <p className="text-xs text-red-600 mt-1">{fieldErrors.tenChuTK}</p>}
          </div>
          <div>
            <label htmlFor="rut-soTien" className="block text-sm font-medium text-slate-700 mb-1">
              Số tiền rút (đ) <span className="text-red-600">*</span>
            </label>
            <input
              id="rut-soTien"
              required
              type="number"
              min={100000}
              max={Number(wallet.soDu || 0)}
              step="1000"
              placeholder="Tối thiểu 100.000"
              value={form.soTien}
              onChange={(e) => setForm({ ...form, soTien: e.target.value })}
              className={`w-full border rounded-lg px-3 py-2 text-sm ${fieldErrors.soTien ? 'border-red-400 bg-red-50' : ''}`}
            />
            {fieldErrors.soTien && <p className="text-xs text-red-600 mt-1">{fieldErrors.soTien}</p>}
          </div>
          <button className="w-full py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">
            Gửi yêu cầu rút tiền
          </button>
        </form>
      </div>

      <div className="bg-white p-5 rounded-xl border border-slate-200">
        <h2 className="font-semibold text-lg mb-3">Sao kê biến động ví</h2>
        <div className="overflow-x-auto">
        <table className="w-full min-w-[640px] text-sm">
          <thead>
            <tr className="bg-slate-100 text-left">
              <th className="p-2">Loại GD</th>
              <th className="p-2">Số tiền</th>
              <th className="p-2">Số dư sau</th>
              <th className="p-2">Nội dung</th>
            </tr>
          </thead>
          <tbody>
            {ledger.map((g) => (
              <tr key={g.maGDV} className="border-t">
                <td className="p-2 font-medium">{g.loaiGD}</td>
                <td className={`p-2 font-bold ${g.dau > 0 ? 'text-emerald-600' : 'text-red-600'}`}>
                  {g.dau > 0 ? '+' : '-'}{Number(g.soTien).toLocaleString()} đ
                </td>
                <td className="p-2">{Number(g.soDuSau).toLocaleString()} đ</td>
                <td className="p-2 text-slate-600">{g.noiDung}</td>
              </tr>
            ))}
          </tbody>
        </table>
        </div>
      </div>

      <div className="bg-white p-5 rounded-xl border border-slate-200">
        <h2 className="font-semibold text-lg mb-3">Lịch sử lệnh rút tiền</h2>
        <div className="overflow-x-auto">
        <table className="w-full min-w-[640px] text-sm">
          <thead>
            <tr className="bg-slate-100 text-left">
              <th className="p-2">Mã</th>
              <th className="p-2">Ngân hàng / STK</th>
              <th className="p-2">Số tiền</th>
              <th className="p-2">Trạng thái</th>
            </tr>
          </thead>
          <tbody>
            {withdrawals.map((r) => (
              <tr key={r.maRT} className="border-t">
                <td className="p-2">#{r.maRT}</td>
                <td className="p-2">{r.tenNH} — {r.soTaiKhoan}</td>
                <td className="p-2 font-semibold">{Number(r.soTien).toLocaleString()} đ</td>
                <td className="p-2">{r.trangThai}</td>
              </tr>
            ))}
          </tbody>
        </table>
        </div>
      </div>
    </div>
  );
}
