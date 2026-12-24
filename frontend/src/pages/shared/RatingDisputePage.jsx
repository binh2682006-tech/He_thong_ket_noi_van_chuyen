import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { API_ORIGIN } from '../../api/axiosClient';
import { danhGiaKhieuNaiApi } from '../../api/danhGiaKhieuNaiApi';
import { chuyenApi } from '../../api/chuyenApi';
import { profileApi } from '../../api/profileApi';
import { useAuth } from '../../context/AuthContext';

const isImageUrl = (url = '') => /\.(jpg|jpeg|png|webp)$/i.test(url);

function disputeBadge(ketQua) {
  if (ketQua === 'Chấp nhận') return 'bg-emerald-100 text-emerald-800';
  if (ketQua === 'Từ chối') return 'bg-red-100 text-red-700';
  return 'bg-amber-100 text-amber-800';
}

function ChuyenTomTat({ t, canhBao24h }) {
  if (!t) return null;
  return (
    <div className="rounded-lg border border-slate-200 bg-slate-50 p-3 text-xs space-y-1">
      <div className="font-semibold text-slate-800">
        {t.tieuDe} — Chuyến #{t.maChuyen}
      </div>
      <div className="text-slate-600">
        Tuyến: {t.diemLay} → {t.diemGiao}
      </div>
      <div className="text-slate-600">
        Cước: <b className="text-brand-dark">{Number(t.tongTien || 0).toLocaleString()} đ</b> • Trạng thái:{' '}
        <b>Bước {t.thuTu}/5 ({t.trangThai})</b>
      </div>
      {t.giaoTreHan && (
        <div className="text-red-700 font-semibold">Cảnh báo: chuyến giao trễ cam kết Giao nhanh 1h.</div>
      )}
      {canhBao24h && (
        <div className="text-red-700 font-semibold">Đã quá 24 giờ kể từ lúc giao — đã hết hạn gửi khiếu nại (TS04).</div>
      )}
    </div>
  );
}

const QUA_HAN_KHIEU_NAI_MS = 24 * 60 * 60 * 1000;

export default function RatingDisputePage() {
  const { user } = useAuth();
  const isAdmin = user?.maNhom === 3;
  const [params] = useSearchParams();
  const [trips, setTrips] = useState([]);
  const [ratings, setRatings] = useState({ danhSach: [], daGui: [] });
  const [allRatings, setAllRatings] = useState([]);
  const [disputes, setDisputes] = useState([]);
  const [types, setTypes] = useState([]);
  const [rateForm, setRateForm] = useState({ maChuyen: '', soSao: 5, nhanXet: '' });
  const [knForm, setKnForm] = useState({ maChuyen: '', maLoaiKN: '', noiDung: '', deNghi: '', danhSachBangChung: [] });
  const [uploadingEvidence, setUploadingEvidence] = useState(false);

  // Bộ lọc & modal xem chi tiết khiếu nại / đánh giá
  const [disputeFilter, setDisputeFilter] = useState('ALL');
  const [search, setSearch] = useState('');
  const [detailModal, setDetailModal] = useState(null);
  const [resolveNote, setResolveNote] = useState('');
  const [refundAmount, setRefundAmount] = useState('');
  const [resolving, setResolving] = useState(false);
  const [previewImg, setPreviewImg] = useState(null);

  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [loadError, setLoadError] = useState('');

  const loadAll = async () => {
    setLoadError('');
    const [tsRes, dsRes, chuyenRes, ratingRes] = await Promise.allSettled([
      danhGiaKhieuNaiApi.getDisputeTypes(),
      danhGiaKhieuNaiApi.listDisputes(),
      chuyenApi.getMyTrips(),
      isAdmin
        ? danhGiaKhieuNaiApi.getAllRatings()
        : user?.maTK
        ? danhGiaKhieuNaiApi.getUserRatings(user.maTK)
        : Promise.resolve(null),
    ]);
    const ts = tsRes.status === 'fulfilled' ? tsRes.value : [];
    const ds = dsRes.status === 'fulfilled' ? dsRes.value : [];
    const tripList = chuyenRes.status === 'fulfilled' ? chuyenRes.value || [] : [];
    const ratingData = ratingRes.status === 'fulfilled' ? ratingRes.value : null;
    const maTuUrl = params.get('maChuyen') ? Number(params.get('maChuyen')) : null;

    const loiTai = [];
    if (dsRes.status === 'rejected') loiTai.push('danh sách khiếu nại');
    if (ratingRes.status === 'rejected') {
      loiTai.push(isAdmin ? 'toàn bộ đánh giá hệ thống' : 'lịch sử đánh giá');
    }
    if (loiTai.length > 0) {
      const chiTiet = [dsRes, ratingRes]
        .filter((r) => r.status === 'rejected')
        .map((r) => r.reason?.response?.data?.message || r.reason?.message)
        .filter(Boolean)[0];
      setLoadError(
        `Không tải được ${loiTai.join(' và ')} từ máy chủ.` + (chiTiet ? ` Chi tiết: ${chiTiet}` : '')
      );
    }

    setTypes(ts || []);
    setDisputes(ds || []);
    setTrips(tripList);
    if (isAdmin) {
      setAllRatings(ratingData || []);
    } else if (ratingData) {
      setRatings({ danhSach: ratingData.danhSach || [], daGui: ratingData.daGui || [] });
    }

    const danhGiaDuoc = tripList.filter((t) => t.thuTu === 5 && !t.daHuy);
    const khieuNaiDuoc = tripList.filter((t) => (t.thuTu === 4 || t.thuTu === 5) && !t.daHuy);

    setRateForm((f) => {
      if (f.maChuyen) return f;
      const chon = danhGiaDuoc.find((t) => t.maChuyen === maTuUrl) || danhGiaDuoc.find((t) => !t.daDanhGia) || danhGiaDuoc[0];
      return { ...f, maChuyen: chon ? String(chon.maChuyen) : '' };
    });
    setKnForm((f) => {
      const chon = khieuNaiDuoc.find((t) => t.maChuyen === maTuUrl) || khieuNaiDuoc[0];
      return {
        ...f,
        maChuyen: f.maChuyen || (chon ? String(chon.maChuyen) : ''),
        maLoaiKN: f.maLoaiKN || (ts?.length ? ts[0].maLoaiKN : ''),
      };
    });
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, [user?.maTK, isAdmin]);

  const nhanVat = (t) => (user?.maNhom === 1 ? t.tenTaiXe : t.tenKH);
  const nhanChuyen = (t, coDanhGia) =>
    `${t.tieuDe} — Chuyến #${t.maChuyen} (${nhanVat(t) || 'chưa rõ'})` +
    (coDanhGia ? ` [${t.daDanhGia ? 'Đã đánh giá' : 'Chưa đánh giá'}]` : '');

  const chuyenDaDanhGia = trips.filter((t) => t.thuTu === 5 && !t.daHuy);
  const chuyenKhieuNai = trips.filter((t) => (t.thuTu === 4 || t.thuTu === 5) && !t.daHuy);
  const chuyenDanhGiaChon = chuyenDaDanhGia.find((t) => String(t.maChuyen) === String(rateForm.maChuyen));
  const chuyenKhieuNaiChon = chuyenKhieuNai.find((t) => String(t.maChuyen) === String(knForm.maChuyen));
  const daDanhGiaChon = chuyenDanhGiaChon?.daDanhGia;
  const quaHan24hChon =
    chuyenKhieuNaiChon?.tgGiaoThucTe &&
    Date.now() > new Date(chuyenKhieuNaiChon.tgGiaoThucTe).getTime() + QUA_HAN_KHIEU_NAI_MS;

  const handleRate = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    if (!rateForm.maChuyen) {
      setErr('Vui lòng chọn chuyến đã hoàn thành cần đánh giá.');
      return;
    }
    if (daDanhGiaChon) {
      setErr('Bạn đã đánh giá chuyến hàng này rồi (QĐ11).');
      return;
    }
    try {
      await danhGiaKhieuNaiApi.createRating({
        maChuyen: Number(rateForm.maChuyen),
        soSao: Number(rateForm.soSao),
        nhanXet: rateForm.nhanXet,
      });
      setMsg('Gửi đánh giá thành công!');
      setRateForm((f) => ({ ...f, nhanXet: '' }));
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi gửi đánh giá');
    }
  };

  const handleUploadEvidence = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setErr('');
    setUploadingEvidence(true);
    try {
      const res = await profileApi.uploadFile(file, 'disputes');
      if (res?.url) {
        setKnForm((f) => ({ ...f, danhSachBangChung: [...f.danhSachBangChung, res.url] }));
      }
    } catch (error) {
      setErr(error.response?.data?.message || 'Tải tệp bằng chứng thất bại (chỉ hỗ trợ JPG/PNG/PDF tối đa 5MB)');
    } finally {
      setUploadingEvidence(false);
      e.target.value = '';
    }
  };

  const handleCreateDispute = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    if (!knForm.maChuyen) {
      setErr('Vui lòng chọn chuyến cần khiếu nại.');
      return;
    }
    try {
      await danhGiaKhieuNaiApi.createDispute({
        ...knForm,
        maChuyen: Number(knForm.maChuyen),
        maLoaiKN: Number(knForm.maLoaiKN),
      });
      setKnForm((f) => ({ ...f, noiDung: '', deNghi: '', danhSachBangChung: [] }));
      setMsg('Đã gửi khiếu nại tới Admin (tạm đóng băng giải ngân nếu chưa hoàn thành).');
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi gửi khiếu nại');
    }
  };

  const openDetailModal = (d) => {
    setDetailModal(d);
    setRefundAmount(d.giaoTreHan && Number(d.phiDichVuThem) > 0 ? String(d.phiDichVuThem) : '0');
    setResolveNote('');
    setErr('');
  };

  const handleResolve = async (maKN, ketQua) => {
    setErr('');
    setMsg('');
    if (ketQua === 'Từ chối' && !resolveNote.trim()) {
      setErr('Bắt buộc nhập ghi chú lý do khi từ chối khiếu nại!');
      return;
    }
    setResolving(true);
    try {
      const hoan = ketQua === 'Chấp nhận' ? Number(refundAmount || 0) : 0;
      await danhGiaKhieuNaiApi.resolveDispute(maKN, {
        ketQua,
        soTienHoan: hoan,
        ghiChuXL: resolveNote.trim(),
      });
      setDetailModal(null);
      setMsg(
        `Đã xử lý khiếu nại #${maKN}: ${ketQua}` +
          (ketQua === 'Chấp nhận' && hoan > 0 ? ` — Hoàn ${hoan.toLocaleString()} đ cho khách & khấu trừ tương ứng từ tài xế.` : '')
      );
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi xử lý khiếu nại');
    } finally {
      setResolving(false);
    }
  };

  const kw = search.trim().toLowerCase();
  const pendingCount = disputes.filter((d) => !d.ketQua).length;
  const doneCount = disputes.length - pendingCount;
  const filteredDisputes = disputes.filter((d) => {
    if (disputeFilter === 'PENDING' && d.ketQua) return false;
    if (disputeFilter === 'DONE' && !d.ketQua) return false;
    if (!kw) return true;
    return (
      String(d.maKN).includes(kw) ||
      String(d.maChuyen).includes(kw) ||
      (d.loaiKN || '').toLowerCase().includes(kw) ||
      (d.noiDung || '').toLowerCase().includes(kw) ||
      (d.tenKH || '').toLowerCase().includes(kw) ||
      (d.tenTaiXe || '').toLowerCase().includes(kw)
    );
  });

  const filteredAllRatings = allRatings.filter((r) => {
    if (!kw) return true;
    return (
      String(r.maChuyen).includes(kw) ||
      (r.tieuDe || '').toLowerCase().includes(kw) ||
      (r.nguoiDanhGia || '').toLowerCase().includes(kw) ||
      (r.nguoiDuocDG || '').toLowerCase().includes(kw) ||
      (r.nhanXet || '').toLowerCase().includes(kw)
    );
  });

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-800">
          {isAdmin ? 'Quản trị Đánh giá & Phân xử Khiếu nại' : 'Đánh giá 2 chiều & Khiếu nại'}
        </h1>
        <p className="text-sm text-slate-500">
          {isAdmin
            ? 'Xem chi tiết bằng chứng, tình trạng giao trễ 1h, trạng thái Escrow và quyết định hoàn tiền / truy thu ví tài xế.'
            : 'Chọn chuyến từ danh sách lịch sử bên dưới, không cần nhớ mã chuyến.'}
        </p>
      </div>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg border border-green-200 text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg border border-red-200 text-sm">{err}</div>}
      {loadError && (
        <div className="p-3 bg-red-50 text-red-700 rounded-lg border border-red-200 text-sm">
          {loadError}{' '}
          <button onClick={() => loadAll()} className="underline font-semibold">Tải lại</button>
        </div>
      )}

      {!isAdmin && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <form onSubmit={handleRate} className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
            <h2 className="font-semibold text-lg">Đánh giá chuyến đã hoàn thành (QĐ11)</h2>
            <label className="block text-xs font-semibold text-slate-600" htmlFor="rate-chuyen">
              Chuyến đã hoàn thành <span className="text-red-500">*</span>
            </label>
            <select
              id="rate-chuyen"
              required
              value={rateForm.maChuyen}
              onChange={(e) => setRateForm({ ...rateForm, maChuyen: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            >
              <option value="">— Chọn chuyến —</option>
              {chuyenDaDanhGia.map((t) => (
                <option key={t.maChuyen} value={t.maChuyen} disabled={t.daDanhGia}>
                  {nhanChuyen(t, true)}
                </option>
              ))}
            </select>
            {chuyenDaDanhGia.length === 0 && (
              <p className="text-xs text-slate-500">Bạn chưa có chuyến nào hoàn thành để đánh giá.</p>
            )}
            <ChuyenTomTat t={chuyenDanhGiaChon} />
            <select value={rateForm.soSao} onChange={(e) => setRateForm({ ...rateForm, soSao: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm">
              {[5, 4, 3, 2, 1].map((s) => <option key={s} value={s}>{s} sao</option>)}
            </select>
            <textarea placeholder="Nhận xét..." value={rateForm.nhanXet} onChange={(e) => setRateForm({ ...rateForm, nhanXet: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <button className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold">Gửi đánh giá</button>
          </form>

          <form onSubmit={handleCreateDispute} className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
            <h2 className="font-semibold text-lg">Gửi khiếu nại trong 24h (QĐ10)</h2>
            <label className="block text-xs font-semibold text-slate-600" htmlFor="kn-chuyen">
              Chuyến đã giao hoặc hoàn thành <span className="text-red-500">*</span>
            </label>
            <select
              id="kn-chuyen"
              required
              value={knForm.maChuyen}
              onChange={(e) => setKnForm({ ...knForm, maChuyen: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            >
              <option value="">— Chọn chuyến —</option>
              {chuyenKhieuNai.map((t) => (
                <option key={t.maChuyen} value={t.maChuyen}>{nhanChuyen(t, false)}</option>
              ))}
            </select>
            <p className="text-xs text-slate-500">Có thể khiếu nại trong 24 giờ kể từ lúc tài xế báo đã giao (TS04).</p>
            <ChuyenTomTat t={chuyenKhieuNaiChon} canhBao24h={Boolean(quaHan24hChon)} />
            <select value={knForm.maLoaiKN} onChange={(e) => setKnForm({ ...knForm, maLoaiKN: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm">
              {types.map((t) => <option key={t.maLoaiKN} value={t.maLoaiKN}>{t.tenLoaiKN}</option>)}
            </select>
            <textarea required minLength={20} placeholder="Nội dung khiếu nại (tối thiểu 20 ký tự)..." value={knForm.noiDung} onChange={(e) => setKnForm({ ...knForm, noiDung: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <input placeholder="Đề nghị giải quyết (vd: Hoàn phí giao nhanh 25.000đ)" value={knForm.deNghi} onChange={(e) => setKnForm({ ...knForm, deNghi: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <div className="text-xs space-y-1.5">
              <div>
                Ảnh / tệp bằng chứng ({knForm.danhSachBangChung.length}):{' '}
                <input type="file" accept=".jpg,.jpeg,.png,.pdf" disabled={uploadingEvidence} onChange={handleUploadEvidence} />
              </div>
              {uploadingEvidence && <div className="text-brand-dark font-medium">Đang tải bằng chứng...</div>}
              {knForm.danhSachBangChung.length > 0 && (
                <div className="flex flex-wrap gap-2 pt-1">
                  {knForm.danhSachBangChung.map((u, idx) => (
                    <div key={`${u}-${idx}`} className="relative">
                      {isImageUrl(u) ? (
                        <img src={`${API_ORIGIN}${u}`} alt="Bằng chứng" className="w-14 h-14 object-cover rounded border" />
                      ) : (
                        <div className="w-14 h-14 rounded border bg-slate-100 flex items-center justify-center text-[10px] font-semibold">PDF</div>
                      )}
                      <button
                        type="button"
                        onClick={() => setKnForm((f) => ({ ...f, danhSachBangChung: f.danhSachBangChung.filter((_, i) => i !== idx) }))}
                        className="absolute -top-1.5 -right-1.5 w-4 h-4 rounded-full bg-red-600 text-white text-[10px] font-bold"
                      >
                        ×
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>
            <button disabled={uploadingEvidence} className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-semibold disabled:opacity-50">
              Gửi khiếu nại
            </button>
          </form>
        </div>
      )}

      {/* Danh sách khiếu nại (đặt nổi bật trên đầu với Admin) */}
      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="font-semibold text-lg">Danh sách khiếu nại ({filteredDisputes.length}/{disputes.length})</h2>
          <div className="flex flex-wrap items-center gap-2">
            <input
              placeholder="Tìm theo mã KN, chuyến, khách, tài xế..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="border rounded-lg px-3 py-1.5 text-xs w-60"
            />
            {[
              { id: 'ALL', label: `Tất cả (${disputes.length})` },
              { id: 'PENDING', label: `Chờ xử lý (${pendingCount})` },
              { id: 'DONE', label: `Đã xử lý (${doneCount})` },
            ].map((f) => (
              <button
                key={f.id}
                onClick={() => setDisputeFilter(f.id)}
                className={`px-2.5 py-1 rounded-lg text-xs font-semibold ${
                  disputeFilter === f.id ? 'bg-slate-800 text-white' : 'bg-slate-100 text-slate-600'
                }`}
              >
                {f.label}
              </button>
            ))}
          </div>
        </div>

        {isAdmin && pendingCount > 0 && (
          <div className="px-3 py-2 rounded-lg bg-amber-50 border border-amber-200 text-xs font-semibold text-amber-800">
            Có {pendingCount} khiếu nại đang chờ Admin xử lý.{' '}
            {disputeFilter !== 'PENDING' && (
              <button onClick={() => setDisputeFilter('PENDING')} className="underline">
                Xem ngay
              </button>
            )}
          </div>
        )}

        <div className="overflow-x-auto">
          <table className="w-full min-w-[760px] text-sm">
            <thead>
              <tr className="bg-slate-100 text-left">
                <th className="p-2.5">Mã KN</th>
                <th className="p-2.5">Chuyến & Tuyến</th>
                <th className="p-2.5">Người gửi / Đối tác</th>
                <th className="p-2.5">Loại & Nội dung</th>
                <th className="p-2.5">Hoàn tiền / Kết quả</th>
                <th className="p-2.5">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filteredDisputes.map((d) => (
                <tr key={d.maKN} className="border-t hover:bg-slate-50">
                  <td className="p-2.5 font-semibold">#{d.maKN}</td>
                  <td className="p-2.5 text-xs">
                    <div className="font-semibold">Chuyến #{d.maChuyen}</div>
                    <div className="text-slate-500">{d.tieuDe}</div>
                    {d.giaoTreHan && (
                      <span className="inline-block mt-1 px-2 py-0.5 rounded-full bg-red-100 text-red-700 text-[10px] font-bold">
                        Trễ Giao nhanh 1h
                      </span>
                    )}
                  </td>
                  <td className="p-2.5 text-xs">
                    <div><b>{d.nguoiGui}</b> ({d.vaiTroNguoiGui || '—'})</div>
                    <div className="text-slate-500">TX: {d.tenTaiXe} • KH: {d.tenKH}</div>
                  </td>
                  <td className="p-2.5 text-xs max-w-xs">
                    <div className="font-semibold text-slate-800">{d.loaiKN}</div>
                    <div className="text-slate-600 line-clamp-2">{d.noiDung}</div>
                    {d.danhSachBangChung?.length > 0 && (
                      <span className="inline-block mt-1 px-1.5 py-0.5 rounded bg-brand-soft text-brand-dark text-[10px] font-semibold">
                        {d.danhSachBangChung.length} bằng chứng
                      </span>
                    )}
                  </td>
                  <td className="p-2.5 text-xs space-y-1">
                    <span className={`inline-block px-2 py-0.5 rounded-full font-semibold ${disputeBadge(d.ketQua)}`}>
                      {d.ketQua || 'Đang chờ xử lý'}
                    </span>
                    {Number(d.soTienHoan || 0) > 0 && (
                      <div className="text-emerald-700 font-bold">Hoàn: {Number(d.soTienHoan).toLocaleString()} đ</div>
                    )}
                  </td>
                  <td className="p-2.5">
                    <button
                      onClick={() => openDetailModal(d)}
                      className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold"
                    >
                      {isAdmin && !d.ketQua ? 'Xem & Xử lý' : 'Xem chi tiết'}
                    </button>
                  </td>
                </tr>
              ))}
              {filteredDisputes.length === 0 && (
                <tr>
                  <td colSpan={6} className="p-5 text-center text-slate-400">Không có khiếu nại nào.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Lịch sử đánh giá: Admin thấy toàn bộ hệ thống, Khách/Tài xế thấy đã nhận & đã gửi */}
      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
        <h2 className="font-semibold text-lg">
          {isAdmin ? `Toàn bộ đánh giá hệ thống (${filteredAllRatings.length})` : 'Lịch sử đánh giá'}
        </h2>
        {isAdmin ? (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-slate-100 text-left">
                  <th className="p-2.5">Chuyến</th>
                  <th className="p-2.5">Người đánh giá</th>
                  <th className="p-2.5">Người được đánh giá</th>
                  <th className="p-2.5">Số sao</th>
                  <th className="p-2.5">Nhận xét</th>
                  <th className="p-2.5">Thời gian</th>
                </tr>
              </thead>
              <tbody>
                {filteredAllRatings.map((r) => (
                  <tr key={r.maDG} className="border-t">
                    <td className="p-2.5 text-xs">
                      <div className="font-semibold">#{r.maChuyen} — {r.tieuDe}</div>
                      <div className="text-slate-500">{r.diemLay} → {r.diemGiao}</div>
                    </td>
                    <td className="p-2.5 text-xs"><b>{r.nguoiDanhGia}</b> ({r.vaiTroNguoiDG})</td>
                    <td className="p-2.5 text-xs"><b>{r.nguoiDuocDG}</b> ({r.vaiTroNguoiDuocDG})</td>
                    <td className="p-2.5 font-bold text-amber-600">{r.soSao} ★</td>
                    <td className="p-2.5 text-xs text-slate-700">{r.nhanXet || '(không có nhận xét)'}</td>
                    <td className="p-2.5 text-xs text-slate-500">
                      {r.thoiGian ? new Date(r.thoiGian).toLocaleString('vi-VN') : '—'}
                    </td>
                  </tr>
                ))}
                {filteredAllRatings.length === 0 && (
                  <tr><td colSpan={6} className="p-4 text-center text-slate-400">Chưa có đánh giá nào trên hệ thống.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        ) : (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
            <div>
              <div className="text-sm font-semibold text-slate-700 mb-2">Đánh giá đã nhận ({ratings.danhSach.length})</div>
              <div className="space-y-2">
                {ratings.danhSach.length === 0 && <p className="text-xs text-slate-500">Chưa có đánh giá nào.</p>}
                {ratings.danhSach.map((d) => (
                  <div key={d.maDG} className="rounded-lg border border-slate-200 p-2.5 text-sm">
                    <div className="font-semibold text-slate-800">{d.soSao} ★ • Chuyến #{d.maChuyen} ({d.tieuDe})</div>
                    <div className="text-xs text-slate-600">{d.nguoiDanhGia}: {d.nhanXet || '(không có nhận xét)'}</div>
                  </div>
                ))}
              </div>
            </div>
            <div>
              <div className="text-sm font-semibold text-slate-700 mb-2">Đánh giá đã gửi ({ratings.daGui.length})</div>
              <div className="space-y-2">
                {ratings.daGui.length === 0 && <p className="text-xs text-slate-500">Bạn chưa gửi đánh giá nào.</p>}
                {ratings.daGui.map((d) => (
                  <div key={d.maDG} className="rounded-lg border border-slate-200 p-2.5 text-sm">
                    <div className="font-semibold text-slate-800">{d.soSao} ★ • Chuyến #{d.maChuyen} ({d.tieuDe})</div>
                    <div className="text-xs text-slate-600">Gửi cho {d.nguoiDuocDG}: {d.nhanXet || '(không có nhận xét)'}</div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Modal Xem chi tiết & Xử lý Khiếu nại */}
      {detailModal && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4" onClick={() => setDetailModal(null)}>
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-4xl max-h-[90vh] overflow-y-auto bg-white rounded-2xl p-6 space-y-5">
            <div className="flex items-start justify-between gap-3 border-b pb-3">
              <div>
                <h2 className="text-xl font-bold text-slate-900">
                  Chi tiết khiếu nại #{detailModal.maKN} — Chuyến #{detailModal.maChuyen}
                </h2>
                <div className="text-xs text-slate-500 mt-1">
                  Loại: <b>{detailModal.loaiKN}</b> • Người gửi: <b>{detailModal.nguoiGui}</b> ({detailModal.vaiTroNguoiGui}) • Gửi lúc:{' '}
                  {detailModal.thoiGianGui ? new Date(detailModal.thoiGianGui).toLocaleString('vi-VN') : '—'}
                </div>
              </div>
              <div className="flex items-center gap-2">
                <span className={`px-3 py-1 rounded-full text-xs font-semibold ${disputeBadge(detailModal.ketQua)}`}>
                  {detailModal.ketQua || 'Đang chờ xử lý'}
                </span>
                <button onClick={() => setDetailModal(null)} className="px-3 py-1 bg-slate-100 rounded-lg text-xs font-semibold">Đóng</button>
              </div>
            </div>

            {detailModal.giaoTreHan && (
              <div className="p-3 bg-red-50 border border-red-200 rounded-xl text-xs text-red-800">
                <b>Phát hiện giao trễ cam kết Giao nhanh 1h:</b> Bắt đầu lúc{' '}
                <b>{detailModal.thoiGianBatDau ? new Date(detailModal.thoiGianBatDau).toLocaleString('vi-VN') : '—'}</b> → Giao thực tế lúc{' '}
                <b>{detailModal.tgGiaoThucTe ? new Date(detailModal.tgGiaoThucTe).toLocaleString('vi-VN') : '—'}</b> (hạn 1h:{' '}
                <b>{detailModal.hanGiaoNhanh ? new Date(detailModal.hanGiaoNhanh).toLocaleTimeString('vi-VN') : '—'}</b>). Phí giao nhanh:{' '}
                <b>{Number(detailModal.phiDichVuThem || 0).toLocaleString()} đ</b>.
              </div>
            )}

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-xs bg-slate-50 p-4 rounded-xl border">
              <div><span className="text-slate-500">Đơn hàng:</span> <b>{detailModal.tieuDe}</b></div>
              <div><span className="text-slate-500">Tuyến đường:</span> <b>{detailModal.diemLay} → {detailModal.diemGiao}</b></div>
              <div><span className="text-slate-500">Khách hàng:</span> <b>{detailModal.tenKH} ({detailModal.sdtKH})</b></div>
              <div><span className="text-slate-500">Tài xế:</span> <b>{detailModal.tenTaiXe} ({detailModal.sdtTaiXe}) — Xe {detailModal.bienSo}</b></div>
              <div><span className="text-slate-500">Trạng thái chuyến:</span> <b>Bước {detailModal.thuTuChuyen}/5 ({detailModal.trangThaiChuyen})</b></div>
              <div>
                <span className="text-slate-500">Tình trạng hàng khi giao:</span>{' '}
                <b>{detailModal.tinhTrangHang || '—'}</b>{detailModal.moTaSuCo ? ` — ${detailModal.moTaSuCo}` : ''}
              </div>
              <div>
                <span className="text-slate-500">Tổng cước Escrow:</span>{' '}
                <b className="text-brand-dark text-sm">{Number(detailModal.tongTienEscrow || 0).toLocaleString()} đ</b>
                {detailModal.giaoNhanh && (
                  <span className="ml-1 text-amber-700 font-semibold">(gồm phí giao nhanh {Number(detailModal.phiDichVuThem || 0).toLocaleString()} đ)</span>
                )}
              </div>
              <div>
                <span className="text-slate-500">Trạng thái tiền Escrow:</span>{' '}
                <b className={detailModal.trangThaiEscrow === 'Đã giải ngân' ? 'text-amber-700' : 'text-emerald-700'}>
                  {detailModal.trangThaiEscrow}
                </b>
              </div>
            </div>

            <div className="p-4 rounded-xl border space-y-2 text-sm">
              <div><span className="text-xs font-semibold text-slate-500 uppercase">Nội dung khiếu nại</span><p className="mt-0.5 text-slate-800">{detailModal.noiDung}</p></div>
              {detailModal.deNghi && (
                <div><span className="text-xs font-semibold text-slate-500 uppercase">Đề nghị của người gửi</span><p className="mt-0.5 text-slate-800 font-medium">{detailModal.deNghi}</p></div>
              )}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <h3 className="font-semibold text-xs uppercase text-slate-600">Ảnh bằng chứng khiếu nại ({detailModal.danhSachBangChung?.length || 0})</h3>
                {detailModal.danhSachBangChung?.length > 0 ? (
                  <div className="grid grid-cols-2 gap-2">
                    {detailModal.danhSachBangChung.map((u, idx) =>
                      isImageUrl(u) ? (
                        <img
                          key={`${u}-${idx}`}
                          src={`${API_ORIGIN}${u}`}
                          alt="Bằng chứng khiếu nại"
                          onClick={() => setPreviewImg({ url: `${API_ORIGIN}${u}`, title: `Bằng chứng khiếu nại #${detailModal.maKN}` })}
                          className="w-full h-32 object-cover rounded-lg border cursor-pointer hover:opacity-90"
                        />
                      ) : (
                        <a key={`${u}-${idx}`} href={`${API_ORIGIN}${u}`} target="_blank" rel="noreferrer" className="h-32 rounded-lg border bg-slate-50 flex items-center justify-center text-xs text-brand font-semibold">
                          Mở tệp PDF ↗
                        </a>
                      )
                    )}
                  </div>
                ) : (
                  <div className="text-xs text-slate-400">Không đính kèm bằng chứng.</div>
                )}
              </div>

              <div className="space-y-2">
                <h3 className="font-semibold text-xs uppercase text-slate-600">Ảnh bàn giao hàng Bước 4 ({detailModal.anhGiao?.length || 0})</h3>
                {detailModal.anhGiao?.length > 0 ? (
                  <div className="grid grid-cols-2 gap-2">
                    {detailModal.anhGiao.map((u, idx) => (
                      <img
                        key={`${u}-${idx}`}
                        src={`${API_ORIGIN}${u}`}
                        alt="Ảnh bàn giao"
                        onClick={() => setPreviewImg({ url: `${API_ORIGIN}${u}`, title: `Ảnh bàn giao Chuyến #${detailModal.maChuyen}` })}
                        className="w-full h-32 object-cover rounded-lg border cursor-pointer hover:opacity-90"
                      />
                    ))}
                  </div>
                ) : (
                  <div className="text-xs text-slate-400">Không có ảnh bàn giao.</div>
                )}
              </div>
            </div>

            {detailModal.ketQua ? (
              <div className="p-4 rounded-xl bg-emerald-50 border border-emerald-200 text-xs space-y-1 text-emerald-900">
                <div className="font-bold text-sm">Kết quả xử lý: {detailModal.ketQua}</div>
                <div>Số tiền hoàn cho khách / trừ tài xế: <b>{Number(detailModal.soTienHoan || 0).toLocaleString()} đ</b></div>
                <div>Ghi chú Admin: <b>{detailModal.ghiChuXL || '—'}</b></div>
                <div>Người xử lý: <b>{detailModal.nguoiXL || 'Admin'}</b> • Lúc: {detailModal.thoiGianXL ? new Date(detailModal.thoiGianXL).toLocaleString('vi-VN') : '—'}</div>
              </div>
            ) : isAdmin ? (
              <div className="p-4 rounded-xl bg-slate-50 border border-slate-200 space-y-3">
                <div className="font-bold text-sm text-slate-800">Phân xử & Hoàn tiền / Khấu trừ ví tài xế</div>
                <div className="text-xs text-slate-600">
                  {detailModal.trangThaiEscrow === 'Đã giải ngân'
                    ? 'Lưu ý: Chuyến này đã giải ngân vào ví tài xế. Nếu bấm Chấp nhận với số tiền hoàn > 0, hệ thống sẽ TRUY THU TRỪ TRỰC TIẾP vào ví tài xế và ghi sao kê "Phạt / Truy thu khiếu nại".'
                    : 'Chuyến đang giữ tiền trung gian Escrow: số tiền hoàn sẽ được trừ trước, tài xế chỉ nhận 90% của phần còn lại.'}
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  <input
                    type="number"
                    min="0"
                    max={Number(detailModal.tongTienEscrow || 0)}
                    step="1000"
                    placeholder="Số tiền hoàn cho khách (đ)"
                    value={refundAmount}
                    onChange={(e) => setRefundAmount(e.target.value)}
                    className="border rounded-lg px-3 py-2 text-sm bg-white w-52"
                  />
                  {Number(detailModal.phiDichVuThem || 0) > 0 && (
                    <button
                      type="button"
                      onClick={() => setRefundAmount(String(detailModal.phiDichVuThem))}
                      className="px-2.5 py-1.5 rounded-lg bg-amber-100 text-amber-900 text-xs font-semibold"
                    >
                      Hoàn phí giao nhanh ({Number(detailModal.phiDichVuThem).toLocaleString()}đ)
                    </button>
                  )}
                  {Number(detailModal.tongTienEscrow || 0) > 0 && (
                    <>
                      <button
                        type="button"
                        onClick={() => setRefundAmount(String(Math.round(Number(detailModal.tongTienEscrow) / 2)))}
                        className="px-2.5 py-1.5 rounded-lg bg-slate-200 text-slate-800 text-xs font-semibold"
                      >
                        Hoàn 50%
                      </button>
                      <button
                        type="button"
                        onClick={() => setRefundAmount(String(detailModal.tongTienEscrow))}
                        className="px-2.5 py-1.5 rounded-lg bg-slate-200 text-slate-800 text-xs font-semibold"
                      >
                        Hoàn 100%
                      </button>
                    </>
                  )}
                </div>
                <textarea
                  rows={2}
                  placeholder="Ghi chú kết luận xử lý (bắt buộc nếu Từ chối)..."
                  value={resolveNote}
                  onChange={(e) => setResolveNote(e.target.value)}
                  className="w-full border rounded-lg px-3 py-2 text-sm bg-white"
                />
                {err && <div className="text-xs text-red-600 font-medium">{err}</div>}
                <div className="flex flex-wrap justify-end gap-2">
                  <button
                    disabled={resolving}
                    onClick={() => handleResolve(detailModal.maKN, 'Từ chối')}
                    className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-semibold disabled:opacity-50"
                  >
                    Từ chối khiếu nại
                  </button>
                  <button
                    disabled={resolving}
                    onClick={() => handleResolve(detailModal.maKN, 'Chấp nhận')}
                    className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold disabled:opacity-50"
                  >
                    {resolving ? 'Đang xử lý...' : 'Chấp nhận & Hoàn/Khấu trừ tiền'}
                  </button>
                </div>
              </div>
            ) : null}
          </div>
        </div>
      )}

      {/* Lightbox phóng to ảnh */}
      {previewImg && (
        <div className="fixed inset-0 z-[60] bg-black/80 flex items-center justify-center p-4" onClick={() => setPreviewImg(null)}>
          <div onClick={(e) => e.stopPropagation()} className="max-w-3xl w-full bg-white rounded-2xl p-4 space-y-3">
            <div className="flex items-center justify-between">
              <div className="font-bold text-slate-900">{previewImg.title}</div>
              <button onClick={() => setPreviewImg(null)} className="px-3 py-1 rounded-lg bg-slate-100 text-sm font-semibold">Đóng</button>
            </div>
            <img src={previewImg.url} alt={previewImg.title} className="max-h-[78vh] mx-auto rounded-lg object-contain" />
          </div>
        </div>
      )}
    </div>
  );
}
