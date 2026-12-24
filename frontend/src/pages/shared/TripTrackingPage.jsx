import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { API_ORIGIN } from '../../api/axiosClient';
import { chuyenApi } from '../../api/chuyenApi';
import { profileApi } from '../../api/profileApi';
import LiveTrackingMap from '../../components/Map/LiveTrackingMap';
import ConfirmModal from '../../components/UI/ConfirmModal';
import { useAuth } from '../../context/AuthContext';

const STEPS = ['Đã chọn tài xế', 'Đang đến lấy hàng', 'Đang vận chuyển', 'Đã giao', 'Hoàn thành'];

function Stepper({ current }) {
  return (
    <div className="flex items-center gap-1 w-full">
      {STEPS.map((label, idx) => {
        const step = idx + 1;
        const done = step < current;
        const active = step === current;
        return (
          <div key={label} className="flex-1 flex items-center gap-1 min-w-0">
            <div className="flex flex-col items-center gap-1 min-w-0 flex-1">
              <span
                className={`w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold border-2 ${
                  done
                    ? 'bg-emerald-500 border-emerald-500 text-white'
                    : active
                    ? 'bg-brand border-brand text-white'
                    : 'bg-white border-slate-300 text-slate-400'
                }`}
              >
                {done ? '✓' : step}
              </span>
              <span className={`text-[10px] text-center leading-tight ${active ? 'text-brand-dark font-semibold' : 'text-slate-500'}`}>
                {label}
              </span>
            </div>
            {idx < STEPS.length - 1 && (
              <span className={`h-0.5 flex-1 ${done ? 'bg-emerald-400' : 'bg-slate-200'}`} />
            )}
          </div>
        );
      })}
    </div>
  );
}

const isCurrentTrip = (t) => !t.daHuy && t.thuTu < 5;

export default function TripTrackingPage() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const [trips, setTrips] = useState([]);
  const [activeTab, setActiveTab] = useState('current');
  const [selectedId, setSelectedId] = useState(params.get('maChuyen') ? Number(params.get('maChuyen')) : null);
  const [detail, setDetail] = useState(null);
  const [tinhTrangHang, setTinhTrangHang] = useState('Nguyên vẹn');
  const [moTaSuCo, setMoTaSuCo] = useState('');
  const [anhGiao, setAnhGiao] = useState([]);
  const [lyDoHuy, setLyDoHuy] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [uploadingProof, setUploadingProof] = useState(false);
  const [submittingStep, setSubmittingStep] = useState(false);
  const [openCancel, setOpenCancel] = useState(false);

  const loadTrips = async () => {
    const list = await chuyenApi.getMyTrips();
    const all = list || [];
    setTrips(all);
    const urlId = params.get('maChuyen') ? Number(params.get('maChuyen')) : null;
    const found = urlId ? all.find((t) => t.maChuyen === urlId) : null;
    if (found) {
      setActiveTab(isCurrentTrip(found) ? 'current' : 'past');
      setSelectedId(urlId);
      return;
    }
    // Giữ chuyến đang chọn nếu vẫn còn trong danh sách (vd vừa cập nhật bước).
    if (selectedId && all.some((t) => t.maChuyen === selectedId)) return;
    const currentList = all.filter(isCurrentTrip);
    setActiveTab('current');
    if (currentList.length > 0) {
      setSelectedId(currentList[0].maChuyen);
    } else {
      setSelectedId(null);
      setDetail(null);
    }
  };

  const switchTab = (tabId) => {
    setActiveTab(tabId);
    const list = trips.filter((t) => (tabId === 'current' ? isCurrentTrip(t) : !isCurrentTrip(t)));
    setSelectedId(list.length > 0 ? list[0].maChuyen : null);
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
    setAnhGiao([]);
    setTinhTrangHang('Nguyên vẹn');
    setMoTaSuCo('');
    setErr('');
    setMsg('');
    if (selectedId) {
      loadDetail(selectedId).catch(() => {});
    } else {
      setDetail(null);
    }
  }, [selectedId]);

  const handleUploadProof = async (e) => {
    const files = Array.from(e.target.files || []);
    if (files.length === 0) return;
    setErr('');
    setMsg('');
    setUploadingProof(true);
    try {
      const uploadedUrls = [];
      for (const file of files) {
        const res = await profileApi.uploadFile(file, 'deliveries');
        if (res?.url) uploadedUrls.push(res.url);
      }
      if (uploadedUrls.length > 0) {
        setAnhGiao((prev) => [...prev, ...uploadedUrls]);
        setMsg(`Đã tải lên ${uploadedUrls.length} ảnh bàn giao hàng.`);
      }
    } catch (error) {
      setErr(error.response?.data?.message || 'Tải ảnh bàn giao thất bại (chỉ hỗ trợ JPG/PNG dưới 5MB)');
    } finally {
      setUploadingProof(false);
      e.target.value = '';
    }
  };

  const handleNextStep = async () => {
    setErr('');
    setMsg('');
    if (detail.thuTu === 3) {
      if (anhGiao.length === 0) {
        setErr('Bắt buộc phải tải lên ít nhất 1 ảnh bàn giao hàng (JPG/PNG) trước khi chuyển sang bước 4!');
        return;
      }
      if ((tinhTrangHang === 'Hư hỏng' || tinhTrangHang === 'Thiếu hàng') && !moTaSuCo.trim()) {
        setErr(`Vui lòng nhập mô tả sự cố khi tình trạng hàng là "${tinhTrangHang}"!`);
        return;
      }
    }
    setSubmittingStep(true);
    try {
      const payload = detail.thuTu === 3 ? { tinhTrangHang, moTaSuCo: moTaSuCo.trim(), danhSachAnh: anhGiao } : {};
      await chuyenApi.nextStep(detail.maChuyen, payload);
      if (detail.thuTu === 3) {
        setAnhGiao([]);
        setMoTaSuCo('');
        setTinhTrangHang('Nguyên vẹn');
        setMsg('Đã xác nhận giao hàng (Bước 4)! Hãy đăng nhập tài khoản Khách hàng để bấm "Xác nhận đã nhận hàng" (Bước 5) nhằm giải ngân cộng tiền vào ví tài xế.');
      } else {
        setMsg('Cập nhật bước tiếp theo thành công!');
      }
      await loadDetail(detail.maChuyen);
      await loadTrips();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không thể chuyển bước');
    } finally {
      setSubmittingStep(false);
    }
  };

  const handleConfirm = async () => {
    setErr('');
    try {
      await chuyenApi.confirmReceived(detail.maChuyen);
      setMsg('Đã xác nhận nhận hàng hoàn thành!');
      await loadDetail(detail.maChuyen);
      await loadTrips();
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
      await loadTrips();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không thể hủy chuyến');
    }
  };

  const currentTrips = trips.filter(isCurrentTrip);
  const pastTrips = trips.filter((t) => !isCurrentTrip(t));
  const visibleTrips = activeTab === 'current' ? currentTrips : pastTrips;

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Theo dõi & Thực hiện Chuyến hàng</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-5">
        <div className="bg-white rounded-xl border border-slate-200 flex flex-col max-h-[600px]">
          <div className="flex border-b border-slate-200 shrink-0">
            <button
              type="button"
              onClick={() => switchTab('current')}
              className={`flex-1 px-3 py-2.5 text-xs font-semibold border-b-2 ${
                activeTab === 'current'
                  ? 'border-brand text-brand-dark bg-brand-soft/40'
                  : 'border-transparent text-slate-500 hover:text-slate-700'
              }`}
            >
              Đơn hiện tại ({currentTrips.length})
            </button>
            <button
              type="button"
              onClick={() => switchTab('past')}
              className={`flex-1 px-3 py-2.5 text-xs font-semibold border-b-2 ${
                activeTab === 'past'
                  ? 'border-brand text-brand-dark bg-brand-soft/40'
                  : 'border-transparent text-slate-500 hover:text-slate-700'
              }`}
            >
              Các đơn đã qua ({pastTrips.length})
            </button>
          </div>
          <div className="divide-y overflow-y-auto flex-1">
            {visibleTrips.map((t) => (
              <button
                key={t.maChuyen}
                onClick={() => setSelectedId(t.maChuyen)}
                className={`w-full text-left p-4 hover:bg-slate-50 ${selectedId === t.maChuyen ? 'bg-brand-soft' : ''}`}
              >
                <div className="font-semibold text-sm">Chuyến #{t.maChuyen} — {t.tieuDe}</div>
                {t.daHuy ? (
                  <span className="inline-block mt-1 px-2 py-0.5 bg-red-100 text-red-700 rounded-full text-[10px] font-bold">Đã hủy</span>
                ) : (
                  <div className="text-xs text-slate-500 mt-1">Bước {t.thuTu}/5: <b>{t.trangThai}</b></div>
                )}
              </button>
            ))}
            {visibleTrips.length === 0 && (
              <div className="p-5 text-center text-sm font-semibold text-slate-500">
                {activeTab === 'current' ? 'Hiện chưa có đơn' : 'Chưa có đơn nào đã qua'}
              </div>
            )}
          </div>
        </div>

        <div className="lg:col-span-2 space-y-4">
          {!detail && (
            <div className="bg-white p-8 rounded-xl border border-slate-200 text-center space-y-3">
              <div className="text-base font-semibold text-slate-700">Hiện chưa có đơn hàng nào đang thực hiện</div>
              <div className="flex flex-wrap justify-center gap-2 text-sm">
                {user?.maNhom === 2 ? (
                  <Link to="/driver/feed" className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg font-semibold">
                    Bản tin đơn hàng
                  </Link>
                ) : (
                  <>
                    <Link to="/customer/my-posts" className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg font-semibold">
                      Đơn đăng của tôi
                    </Link>
                    <Link to="/customer/posts" className="px-4 py-2 bg-slate-100 text-slate-700 rounded-lg font-semibold">
                      Đặt giao hàng mới
                    </Link>
                  </>
                )}
              </div>
            </div>
          )}
          {detail && (
            <>
              <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
                <div className="flex justify-between items-center gap-2">
                  <div className="font-bold text-lg">Chuyến #{detail.maChuyen} — {detail.tieuDe}</div>
                  {detail.daHuy ? (
                    <span className="px-3 py-1 bg-red-100 text-red-700 rounded-full text-xs font-bold shrink-0">Đã hủy</span>
                  ) : (
                    <span className="px-3 py-1 bg-brand-soft text-brand-dark rounded-full text-xs font-semibold shrink-0">
                      Bước {detail.thuTu}/5
                    </span>
                  )}
                </div>
                <Stepper current={detail.thuTu} />
                <div className="text-sm text-slate-600 flex flex-wrap items-center gap-2">
                  <span>
                    {detail.diemLay} → {detail.diemGiao} • Xe: <b>{detail.bienSo}</b> • Escrow: <b>{detail.trangThaiEscrow}</b>
                  </span>
                  {detail.giaoNhanh && (
                    <span className="px-2 py-0.5 rounded-full bg-amber-100 text-amber-900 text-xs font-semibold">
                      Giao nhanh 1h{detail.phiDichVuThem > 0 ? ` (+${Number(detail.phiDichVuThem).toLocaleString()} đ)` : ''}
                      {detail.hanGiaoNhanh ? ` • Hạn: ${new Date(detail.hanGiaoNhanh).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })}` : ''}
                    </span>
                  )}
                </div>
                {detail.giaoTreHan && (
                  <div className="p-2.5 bg-red-50 border border-red-200 rounded-lg text-xs text-red-800 font-medium">
                    Cảnh báo: Chuyến hàng này đã vượt quá cam kết <b>Giao nhanh 1 giờ</b> (hạn chót: {new Date(detail.hanGiaoNhanh).toLocaleString('vi-VN')}). Khách hàng có quyền gửi khiếu nại giao trễ ở mục Đánh giá / Khiếu nại.
                  </div>
                )}
                <div className="flex flex-wrap gap-2 text-xs">
                  <Link
                    to={`/chat?maBD=${detail.maBD}&doiTacId=${user?.maNhom === 1 ? detail.maTX : detail.maKH}`}
                    className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg font-semibold"
                  >
                    Mở chat
                  </Link>
                  <Link to={`/disputes?maChuyen=${detail.maChuyen}`} className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg font-semibold">
                    Đánh giá / Khiếu nại
                  </Link>
                </div>

                {detail.daHuy && (
                  <div className="p-3 bg-red-50 border border-red-200 rounded-lg text-sm text-red-800 space-y-1">
                    <div className="font-bold">Chuyến hàng đã bị hủy</div>
                    <div>Người hủy: <b>{detail.tenNguoiHuy || '—'}</b></div>
                    <div>Lý do: <b>{detail.lyDoHuy || '—'}</b></div>
                    <div>Phí hủy: <b>{Number(detail.phiHuy || 0).toLocaleString()} đ</b></div>
                    <div>Thời gian hủy: <b>{detail.thoiGianHuy ? new Date(detail.thoiGianHuy).toLocaleString('vi-VN') : '—'}</b></div>
                  </div>
                )}

                {!detail.daHuy && user?.maNhom === 2 && detail.thuTu < 4 && (
                  <div className="space-y-2.5 pt-2 border-t">
                    {detail.thuTu === 3 && (
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-2.5">
                        <div>
                          <label htmlFor="tt-tinhTrang" className="block text-xs font-medium text-slate-700 mb-1">
                            Tình trạng hàng <span className="text-red-600">*</span>
                          </label>
                          <select
                            id="tt-tinhTrang"
                            value={tinhTrangHang}
                            onChange={(e) => setTinhTrangHang(e.target.value)}
                            className="w-full border rounded-lg px-3 py-1.5 text-sm"
                          >
                            <option>Nguyên vẹn</option>
                            <option>Hư hỏng</option>
                            <option>Thiếu hàng</option>
                          </select>
                        </div>
                        <div>
                          <label htmlFor="tt-moTaSuCo" className="block text-xs font-medium text-slate-700 mb-1">
                            Mô tả sự cố{' '}
                            {tinhTrangHang !== 'Nguyên vẹn' && <span className="text-red-600">* (bắt buộc)</span>}
                          </label>
                          <input
                            id="tt-moTaSuCo"
                            placeholder={
                              tinhTrangHang !== 'Nguyên vẹn'
                                ? 'Bắt buộc mô tả chi tiết hư hỏng / thiếu hàng...'
                                : 'Không bắt buộc khi hàng nguyên vẹn'
                            }
                            value={moTaSuCo}
                            onChange={(e) => setMoTaSuCo(e.target.value)}
                            className="w-full border rounded-lg px-3 py-1.5 text-sm"
                          />
                        </div>
                        <div className="md:col-span-2 text-xs space-y-1.5">
                          <label htmlFor="tt-anhGiao" className="block font-medium text-slate-700">
                            Ảnh bàn giao hàng <span className="text-red-600">* (bắt buộc tối thiểu 1 ảnh JPG/PNG)</span> — Đã tải: <b>{anhGiao.length}</b>
                          </label>
                          <input
                            id="tt-anhGiao"
                            type="file"
                            multiple
                            accept=".jpg,.jpeg,.png"
                            disabled={uploadingProof}
                            onChange={handleUploadProof}
                            className="block w-full text-xs text-slate-600 file:mr-3 file:py-1.5 file:px-3 file:rounded-lg file:border-0 file:bg-brand-soft file:text-brand-dark file:font-semibold hover:file:bg-emerald-100"
                          />
                          {uploadingProof && <div className="text-brand-dark font-medium">Đang tải ảnh bàn giao lên...</div>}
                          {anhGiao.length > 0 && (
                            <div className="flex flex-wrap gap-2 pt-1">
                              {anhGiao.map((u, idx) => (
                                <div key={`${u}-${idx}`} className="relative">
                                  <img src={`${API_ORIGIN}${u}`} alt="Ảnh bàn giao mới" className="w-16 h-16 object-cover rounded-lg border" />
                                  <button
                                    type="button"
                                    onClick={() => setAnhGiao((prev) => prev.filter((_, i) => i !== idx))}
                                    aria-label="Xóa ảnh"
                                    className="absolute -top-1.5 -right-1.5 w-5 h-5 rounded-full bg-red-600 text-white text-xs font-bold flex items-center justify-center"
                                  >
                                    ×
                                  </button>
                                </div>
                              ))}
                            </div>
                          )}
                        </div>
                      </div>
                    )}
                    {err && <div className="p-2.5 bg-red-50 border border-red-200 text-red-700 rounded-lg text-xs font-medium">{err}</div>}
                    <div className="flex flex-wrap gap-2">
                      <button
                        type="button"
                        disabled={uploadingProof || submittingStep}
                        onClick={handleNextStep}
                        className="px-4 py-2 bg-brand hover:bg-brand-dark disabled:opacity-50 text-white rounded-lg text-sm font-semibold"
                      >
                        {submittingStep
                          ? 'Đang cập nhật...'
                          : detail.thuTu === 3
                          ? 'Xác nhận Đã giao hàng (Bước 4)'
                          : `Chuyển sang bước ${detail.thuTu + 1}`}
                      </button>
                      {(detail.thuTu === 2 || detail.thuTu === 3) && (
                        <button type="button" onClick={handleSimulateGps} className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">
                          Mô phỏng di chuyển GPS
                        </button>
                      )}
                    </div>
                  </div>
                )}

                {!detail.daHuy && user?.maNhom === 2 && detail.thuTu === 4 && (
                  <div className="p-3 bg-emerald-50 border border-emerald-200 rounded-lg text-xs text-emerald-800">
                    <b>Đã giao hàng (Bước 4/5):</b> Chuyến hàng đang chờ Khách hàng bấm <b>&quot;Xác nhận đã nhận hàng&quot;</b> (hoặc tự động hoàn thành sau 24 giờ) để hệ thống trừ hoa hồng và cộng tiền vào ví tài xế.
                  </div>
                )}

                {!detail.daHuy && user?.maNhom === 1 && detail.thuTu === 4 && (
                  <button onClick={handleConfirm} className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">
                    Xác nhận đã nhận hàng (Hoàn thành)
                  </button>
                )}

                {!detail.daHuy && detail.thuTu <= 3 && (
                  <div className="pt-2 border-t space-y-1">
                    <label htmlFor="tt-lyDoHuy" className="block text-xs font-medium text-slate-700">
                      Lý do hủy chuyến
                    </label>
                    <div className="flex gap-2">
                      <input
                        id="tt-lyDoHuy"
                        placeholder="Nhập lý do nếu muốn hủy chuyến..."
                        value={lyDoHuy}
                        onChange={(e) => setLyDoHuy(e.target.value)}
                        className="flex-1 border rounded-lg px-3 py-1.5 text-sm"
                      />
                      <button
                        onClick={() => setOpenCancel(true)}
                        className="px-3 py-1.5 bg-red-600 text-white rounded-lg text-xs font-semibold"
                      >
                        Hủy chuyến
                      </button>
                    </div>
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

              <LiveTrackingMap maChuyen={detail.maChuyen} active={!detail.daHuy && (detail.thuTu === 2 || detail.thuTu === 3)} />
            </>
          )}
        </div>
      </div>

      <ConfirmModal
        open={openCancel}
        title="Hủy chuyến này?"
        description="Có thể phát sinh phí hủy theo quy định."
        confirmLabel="Hủy chuyến"
        danger
        onConfirm={() => {
          setOpenCancel(false);
          handleCancelTrip();
        }}
        onCancel={() => setOpenCancel(false)}
      />
    </div>
  );
}
