import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { thanhToanApi } from '../../api/thanhToanApi';

export default function EscrowPaymentPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const maChuyen = params.get('maChuyen');
  const [summary, setSummary] = useState(null);
  const [history, setHistory] = useState([]);
  const [phuongThuc, setPhuongThuc] = useState('VNPay');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = async () => {
    if (maChuyen) {
      const s = await thanhToanApi.getTripPayment(maChuyen);
      setSummary(s);
    }
    const h = await thanhToanApi.getHistory();
    setHistory(h || []);
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, [maChuyen]);

  const handlePay = async (moPhongThatBai) => {
    setErr('');
    setMsg('');
    try {
      const res = await thanhToanApi.payEscrow({
        maChuyen: Number(maChuyen),
        phuongThuc,
        moPhongThatBai,
      });
      setMsg(`Kết quả giao dịch ${res.maGDCong}: ${res.trangThai}`);
      await loadAll();
      if (!moPhongThatBai) {
        setTimeout(() => navigate(`/trips?maChuyen=${maChuyen}`), 800);
      }
    } catch (error) {
      setErr(error.response?.data?.message || 'Thanh toán thất bại');
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Thanh toán giữ tiền trung gian Escrow (MH11)</h1>
      {msg && <div className="p-3 bg-blue-50 text-blue-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      {summary && (
        <div className="bg-white p-6 rounded-xl border border-slate-200 max-w-xl space-y-4">
          <div className="font-bold text-lg">Chuyến #{summary.maChuyen} — {summary.tieuDe}</div>
          <div className="space-y-1 text-sm">
            <div className="flex justify-between"><span>Giá cước báo giá:</span><b>{Number(summary.giaBao).toLocaleString()} đ</b></div>
            <div className="flex justify-between"><span>Phí dịch vụ giao nhanh:</span><b>{Number(summary.phiDichVuThem).toLocaleString()} đ</b></div>
            <div className="flex justify-between text-base border-t pt-2">
              <span>Tổng thanh toán Escrow:</span>
              <b className="text-blue-700">{Number(summary.tongTien).toLocaleString()} đ</b>
            </div>
          </div>
          <div className="flex gap-2">
            {['VNPay', 'MoMo', 'QR'].map((m) => (
              <button
                key={m}
                onClick={() => setPhuongThuc(m)}
                className={`px-4 py-2 rounded-lg text-sm font-semibold border ${
                  phuongThuc === m ? 'bg-blue-600 text-white border-blue-600' : 'bg-white'
                }`}
              >
                {m}
              </button>
            ))}
          </div>
          <div className="flex gap-3">
            <button onClick={() => handlePay(false)} className="flex-1 py-2.5 bg-emerald-600 text-white rounded-xl font-semibold text-sm">
              Thanh toán giữ tiền trung gian
            </button>
            <button onClick={() => handlePay(true)} className="px-4 py-2.5 bg-slate-200 text-slate-700 rounded-xl text-sm">
              Giả lập lỗi
            </button>
          </div>
        </div>
      )}

      <div className="bg-white p-5 rounded-xl border border-slate-200">
        <h2 className="font-semibold text-lg mb-3">Lịch sử giao dịch Escrow</h2>
        <table className="w-full text-sm">
          <thead>
            <tr className="bg-slate-100 text-left">
              <th className="p-2">Mã GD Cổng</th>
              <th className="p-2">Chuyến</th>
              <th className="p-2">Số tiền</th>
              <th className="p-2">Phương thức</th>
              <th className="p-2">Trạng thái</th>
            </tr>
          </thead>
          <tbody>
            {history.map((g) => (
              <tr key={g.maGD} className="border-t">
                <td className="p-2 font-mono text-xs">{g.maGDCong}</td>
                <td className="p-2">#{g.maChuyen}</td>
                <td className="p-2 font-semibold">{Number(g.soTien).toLocaleString()} đ</td>
                <td className="p-2">{g.phuongThuc}</td>
                <td className="p-2">{g.trangThai}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
