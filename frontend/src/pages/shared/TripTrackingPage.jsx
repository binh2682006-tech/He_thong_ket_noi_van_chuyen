import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { API_ORIGIN } from '../../api/axiosClient';
import { chuyenApi } from '../../api/chuyenApi';
import { profileApi } from '../../api/profileApi';
import LiveTrackingMap from '../../components/Map/LiveTrackingMap';
import { useAuth } from '../../context/AuthContext';

export default function TripTrackingPage() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const [trips, setTrips] = useState([]);
  const [selectedId, setSelectedId] = useState(params.get('maChuyen') ? Number(params.get('maChuyen')) : null);
  const [detail, setDetail] = useState(null);
  const [tinhTrangHang, setTinhTrangHang] = useState('Nguyên vẹn');
  const [moTaSuCo, setMoTaSuCo] = useState('');
  const [anhGiao, setAnhGiao] = useState([]);
  const [lyDoHuy, setLyDoHuy] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadTrips = async () => {
    const list = await chuyenApi.getMyTrips();
    setTrips(list || []);
    if (!selectedId && list?.length) setSelectedId(list[0].maChuyen);
  };

  const loadDetail = async (id) => {
    if (!id) return;
    const d = await chuyenApi.getDetail(id);
    setDetail(d);
  };

  useEffect(() => {
    loadTrips().catch(() => {});
  }, []);

  useEffect(() => {
    if (selectedId) loadDetail(selectedId).catch(() => {});
  }, [selectedId]);

  const handleUploadProof = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const res = await profileApi.uploadFile(file, 'deliveries');
    setAnhGiao((prev) => [...prev, res.url]);
  };

  const handleNextStep = async () => {
    setErr('');
    setMsg('');
    try {
      const payload = detail.thuTu === 3 ? { tinhTrangHang, moTaSuCo, danhSachAnh: anhGiao } : {};
      await chuyenApi.nextStep(detail.maChuyen, payload);
      setMsg('Cập nhật bước tiếp theo thành công!');
      await loadDetail(detail.maChuyen);
      await loadTrips();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không thể chuyển bước');
    }
  };

  const handleConfirm = async () => {
    setErr('');
    try {
      await chuyenApi.confirmReceived(detail.maChuyen);
      setMsg('Đã xác nhận nhận hàng hoàn thành!');
      await loadDetail(detail.maChuyen);
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi xác nhận');
    }
  };

  const handleSimulateGps = async () => {
    if (!detail) return;
    const lat = 10.75 + Math.random() * 0.03;
    const lng = 106.70 + Math.random() * 0.03;
    try {
      await chuyenApi.postLocation(detail.maChuyen, { viDo: lat, kinhDo: lng });
      setMsg(`Đã phát tọa độ GPS mô phỏng (${lat.toFixed(4)}, ${lng.toFixed(4)})`);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không phát được GPS');
    }
  };

  const handleCancelTrip = async () => {
    if (!lyDoHuy.trim()) return setErr('Vui lòng nhập lý do hủy chuyến');
    setErr('');
    try {
      const res = await chuyenApi.cancelTrip(detail.maChuyen, { lyDo: lyDoHuy.trim() });
      setMsg(`Đã hủy chuyến. Phí hủy: ${Number(res.phiHuy || 0).toLocaleString()} đ`);
      setLyDoHuy('');
      await loadDetail(detail.maChuyen);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không thể hủy chuyến');
    }
  };

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Theo dõi & Thực hiện Chuyến hàng (MH10)</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        <div className="bg-white rounded-xl border border-slate-200 divide-y max-h-[600px] overflow-y-auto">
          {trips.map((t) => (
            <button
              key={t.maChuyen}
              onClick={() => setSelectedId(t.maChuyen)}
              className={`w-full text-left p-4 hover:bg-slate-50 ${selectedId === t.maChuyen ? 'bg-blue-50' : ''}`}
            >
              <div className="font-semibold text-sm">Chuyến #{t.maChuyen} — {t.tieuDe}</div>
              <div className="text-xs text-slate-500 mt-1">Bước {t.thuTu}/5: <b>{t.trangThai}</b></div>
            </button>
          ))}
          {trips.length === 0 && <div className="p-4 text-sm text-slate-400">Chưa có chuyến hàng nào</div>}
        </div>

        <div className="lg:col-span-2 space-y-4">
          {detail && (
            <>
              <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
                <div className="flex justify-between items-center">
                  <div className="font-bold text-lg">Chuyến #{detail.maChuyen} — {detail.tieuDe}</div>
                  <span className="px-3 py-1 bg-blue-100 text-blue-800 rounded-full text-xs font-semibold">
                    Bước {detail.thuTu}/5: {detail.trangThai}
                  </span>
                </div>
                <div className="text-sm text-slate-600">
                  {detail.diemLay} → {detail.diemGiao} • Xe: <b>{detail.bienSo}</b> • Escrow: <b>{detail.trangThaiEscrow}</b>
                </div>

                {user?.maNhom === 2 && detail.thuTu < 4 && (
                  <div className="space-y-2 pt-2 border-t">
                    {detail.thuTu === 3 && (
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-2">
                        <select value={tinhTrangHang} onChange={(e) => setTinhTrangHang(e.target.value)} className="border rounded-lg px-3 py-1.5 text-sm">
                          <option>Nguyên vẹn</option>
                          <option>Hư hỏng</option>
                          <option>Thiếu hàng</option>
                        </select>
                        <input placeholder="Mô tả sự cố (nếu có)" value={moTaSuCo} onChange={(e) => setMoTaSuCo(e.target.value)} className="border rounded-lg px-3 py-1.5 text-sm" />
                        <div className="md:col-span-2 text-xs">
                          Ảnh giao hàng ({anhGiao.length}): <input type="file" accept=".jpg,.jpeg,.png" onChange={handleUploadProof} />
                        </div>
                      </div>
                    )}
                    <div className="flex flex-wrap gap-2">
                      <button onClick={handleNextStep} className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-semibold">
                        Chuyển sang bước {detail.thuTu + 1}
                      </button>
                      {(detail.thuTu === 2 || detail.thuTu === 3) && (
                        <button onClick={handleSimulateGps} className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">
                          Mô phỏng di chuyển GPS
                        </button>
                      )}
                    </div>
                  </div>
                )}

                {user?.maNhom === 1 && detail.thuTu === 4 && (
                  <button onClick={handleConfirm} className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">
                    Xác nhận đã nhận hàng (Hoàn thành)
                  </button>
                )}

                {detail.thuTu <= 3 && (
                  <div className="pt-2 border-t flex gap-2">
                    <input
                      placeholder="Nhập lý do nếu muốn hủy chuyến..."
                      value={lyDoHuy}
                      onChange={(e) => setLyDoHuy(e.target.value)}
                      className="flex-1 border rounded-lg px-3 py-1.5 text-sm"
                    />
                    <button onClick={handleCancelTrip} className="px-3 py-1.5 bg-red-600 text-white rounded-lg text-xs font-semibold">
                      Hủy chuyến
                    </button>
                  </div>
                )}

                {detail.anhGiao?.length > 0 && (
                  <div className="flex gap-2 pt-2">
                    {detail.anhGiao.map((u, idx) => (
                      <img key={idx} src={`${API_ORIGIN}${u}`} alt="Proof" className="w-20 h-20 object-cover rounded-lg border" />
                    ))}
                  </div>
                )}
              </div>

              <LiveTrackingMap maChuyen={detail.maChuyen} active={detail.thuTu === 2 || detail.thuTu === 3} />
            </>
          )}
        </div>
      </div>
    </div>
  );
}
