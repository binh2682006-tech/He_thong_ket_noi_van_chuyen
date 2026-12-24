import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { thanhToanApi } from '../../api/thanhToanApi';
import { chuyenApi } from '../../api/chuyenApi';
import { formatDateTime, formatVND } from '../../utils/format';

export default function EscrowPaymentPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const maChuyen = params.get('maChuyen');
  const [summary, setSummary] = useState(null);
  const [history, setHistory] = useState([]);
  const [trips, setTrips] = useState([]);
  const [phuongThuc, setPhuongThuc] = useState('VNPay');
  const [escrowTab, setEscrowTab] = useState('need');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = async () => {
    const [h, ds] = await Promise.all([thanhToanApi.getHistory(), chuyenApi.getMyTrips()]);
    setHistory(h || []);
    // Bỏ chuyến đã hủy khỏi danh sách cần thanh toán.
    setTrips((ds || []).filter((t) => !t.daHuy));
    if (maChuyen) {
      try {
        setSummary(await thanhToanApi.getTripPayment(maChuyen));
      } catch {
        setSummary(null);
      }
    }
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

  const canPay = (t) =>
    !t.trangThaiEscrow || t.trangThaiEscrow === 'Chưa thanh toán' || t.trangThaiEscrow === 'Thất bại';
  const needPayTrips = trips.filter(canPay);
  const paidTrips = trips.filter((t) => !canPay(t));
  const visibleTrips = escrowTab === 'need' ? needPayTrips : paidTrips;
  const DA_THANH_TOAN = ['Đang giữ trung gian', 'Đã giải ngân', 'Đã hoàn tiền'];
  const summaryDaThanhToan = DA_THANH_TOAN.includes(summary?.giaoDichMoiNhat?.trangThai);

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Thanh toán giữ tiền trung gian Escrow</h1>
      {msg && <div className="p-3 bg-brand-soft text-brand-dark rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      {summary && (
        <div className="bg-white p-6 rounded-xl border border-slate-200 max-w-xl space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="font-bold text-lg">Chuyến #{summary.maChuyen} — {summary.tieuDe}</div>
            {summaryDaThanhToan && (
              <span className="px-2.5 py-1 rounded-full bg-emerald-100 text-emerald-800 text-xs font-semibold">
                Đã thanh toán • {summary.giaoDichMoiNhat.trangThai}
              </span>
            )}
          </div>
          <div className="space-y-1 text-sm">
            <div className="flex justify-between"><span>Giá cước báo giá:</span><b>{formatVND(summary.giaBao)}</b></div>
            <div className="flex justify-between"><span>Phí dịch vụ giao nhanh:</span><b>{formatVND(summary.phiDichVuThem)}</b></div>
            <div className="flex justify-between text-base border-t pt-2">
              <span>Tổng thanh toán Escrow:</span>
              <b className="text-brand-dark">{formatVND(summary.tongTien)}</b>
            </div>
          </div>
          <div className={`flex gap-2 ${summaryDaThanhToan ? 'opacity-50 pointer-events-none' : ''}`}>
            {['VNPay', 'MoMo', 'QR'].map((m) => (
              <button
                key={m}
                onClick={() => setPhuongThuc(m)}
                className={`px-4 py-2 rounded-lg text-sm font-semibold border ${
                  phuongThuc === m ? 'bg-brand text-white border-brand' : 'bg-white'
                }`}
              >
                {m}
              </button>
            ))}
          </div>
          {summaryDaThanhToan ? (
            <p className="text-sm text-emerald-700 bg-emerald-50 border border-emerald-200 rounded-lg p-3">
              Chuyến này đã được thanh toán. Hai nút thanh toán đã bị khóa.
            </p>
          ) : (
            <div className="flex gap-3">
              <button onClick={() => handlePay(false)} className="flex-1 py-2.5 bg-emerald-600 text-white rounded-xl font-semibold text-sm">
                Thanh toán giữ tiền trung gian
              </button>
              <button onClick={() => handlePay(true)} className="px-4 py-2.5 bg-slate-200 text-slate-700 rounded-xl text-sm">
                Giả lập lỗi
              </button>
            </div>
          )}
        </div>
      )}

      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
        <div className="flex flex-wrap gap-2 border-b border-slate-200">
          <button
            type="button"
            onClick={() => setEscrowTab('need')}
            className={`px-3 py-2 text-sm font-semibold -mb-px border-b-2 ${
              escrowTab === 'need'
                ? 'border-brand text-brand-dark'
                : 'border-transparent text-slate-500 hover:text-slate-700'
            }`}
          >
            Chuyến cần thanh toán ({needPayTrips.length})
          </button>
          <button
            type="button"
            onClick={() => setEscrowTab('paid')}
            className={`px-3 py-2 text-sm font-semibold -mb-px border-b-2 ${
              escrowTab === 'paid'
                ? 'border-brand text-brand-dark'
                : 'border-transparent text-slate-500 hover:text-slate-700'
            }`}
          >
            Chuyến đã thanh toán ({paidTrips.length})
          </button>
        </div>
        {visibleTrips.length === 0 && (
          <p className="text-sm text-slate-500">
            {escrowTab === 'need'
              ? 'Hiện chưa có chuyến nào cần thanh toán.'
              : 'Chưa có chuyến nào đã thanh toán.'}
          </p>
        )}
        <div className="divide-y">
          {visibleTrips.map((t) => (
            <div key={t.maChuyen} className="py-3 flex flex-wrap items-center justify-between gap-3">
              <div className="space-y-1">
                <div className="font-semibold text-sm text-slate-900">Chuyến #{t.maChuyen} — {t.tieuDe}</div>
                <div className="text-xs text-slate-600">
                  {t.diemLay} → {t.diemGiao}
                </div>
                <div className="text-xs text-slate-500">
                  {t.tenTaiXe ? `Tài xế: ${t.tenTaiXe} • ` : ''}{formatDateTime(t.thoiGianBatDau)}
                </div>
              </div>
              <div className="text-right space-y-1">
                <div className="font-semibold text-sm text-brand-dark">{formatVND(t.tongTien)}</div>
                <div className="text-xs">
                  <span className={`px-2 py-0.5 rounded-full font-semibold ${
                    canPay(t) ? 'bg-amber-100 text-amber-800' : 'bg-emerald-100 text-emerald-800'
                  }`}>
                    {t.trangThaiEscrow || 'Chưa thanh toán'}
                  </span>
                </div>
                {canPay(t) && (
                  <button
                    onClick={() => navigate(`/customer/escrow?maChuyen=${t.maChuyen}`)}
                    className="px-3 py-1.5 bg-brand text-white rounded-lg text-xs font-semibold"
                  >
                    Thanh toán
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>

      <div className="bg-white p-5 rounded-xl border border-slate-200">
        <h2 className="font-semibold text-lg mb-3">Lịch sử giao dịch Escrow</h2>
        <div className="overflow-x-auto">
        <table className="w-full min-w-[640px] text-sm">
          <thead>
            <tr className="bg-slate-100 text-left">
              <th className="p-2">Mã GD Cổng</th>
              <th className="p-2">Chuyến</th>
              <th className="p-2">Số tiền</th>
              <th className="p-2">Phương thức</th>
              <th className="p-2">Trạng thái</th>
              <th className="p-2">Thời gian</th>
            </tr>
          </thead>
          <tbody>
            {history.length === 0 && (
              <tr><td colSpan={6} className="p-2 text-slate-500">Chưa có giao dịch nào.</td></tr>
            )}
            {history.map((g) => (
              <tr key={g.maGD} className="border-t">
                <td className="p-2 font-mono text-xs">{g.maGDCong}</td>
                <td className="p-2">#{g.maChuyen}</td>
                <td className="p-2 font-semibold">{formatVND(g.soTien)}</td>
                <td className="p-2">{g.phuongThuc}</td>
                <td className="p-2">{g.trangThai}</td>
                <td className="p-2 text-xs text-slate-500">{formatDateTime(g.thoiGian)}</td>
              </tr>
            ))}
          </tbody>
        </table>
        </div>
      </div>
    </div>
  );
}
