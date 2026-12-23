import { useEffect, useState } from 'react';
import { API_ORIGIN } from '../../api/axiosClient';
import { adminApi } from '../../api/adminApi';
import ConfirmModal from '../../components/UI/ConfirmModal';

const STATUS_FILTERS = [
  { id: 'Chờ duyệt', label: 'Chờ duyệt' },
  { id: 'Đã duyệt', label: 'Đã duyệt' },
  { id: 'Từ chối', label: 'Từ chối' },
  { id: '', label: 'Tất cả' },
];

const isImageUrl = (url = '') => /\.(jpg|jpeg|png|webp)$/i.test(url);

function statusBadge(status) {
  if (status === 'Đã duyệt' || status === 'Hoàn thành') return 'bg-emerald-100 text-emerald-800';
  if (status === 'Từ chối' || status === 'Đã hủy') return 'bg-red-100 text-red-700';
  if (status === 'Chờ duyệt') return 'bg-amber-100 text-amber-800';
  return 'bg-slate-100 text-slate-700';
}

export default function AdminModerationPage() {
  const [tab, setTab] = useState('drivers');
  const [statusFilter, setStatusFilter] = useState('Chờ duyệt');
  const [postFilter, setPostFilter] = useState('Đã duyệt');
  const [drivers, setDrivers] = useState([]);
  const [posts, setPosts] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [rejecting, setRejecting] = useState(null);
  const [lyDo, setLyDo] = useState('');
  const [lyDoErr, setLyDoErr] = useState('');
  const [search, setSearch] = useState('');
  const [pendingApprove, setPendingApprove] = useState(null);

  // Modal xem chi tiết hồ sơ tài xế / bài đăng + lightbox phóng to ảnh
  const [driverDetail, setDriverDetail] = useState(null);
  const [loadingDetail, setLoadingDetail] = useState(false);
  const [postDetail, setPostDetail] = useState(null);
  const [previewImg, setPreviewImg] = useState(null);

  const loadDrivers = async (status = statusFilter) => {
    try {
      const d = await adminApi.getDriversByStatus(status);
      setDrivers(d || []);
    } catch {
      // ignore
    }
  };

  const loadPosts = async (status = postFilter) => {
    try {
      const p = await adminApi.getPostsByStatus(status);
      setPosts(p || []);
    } catch {
      // ignore
    }
  };

  useEffect(() => {
    loadDrivers(statusFilter);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [statusFilter]);

  useEffect(() => {
    loadPosts(postFilter);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [postFilter]);

  const openDriverDetail = async (maTX) => {
    setErr('');
    setLoadingDetail(true);
    try {
      const d = await adminApi.getDriverDetail(maTX);
      setDriverDetail(d);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không tải được chi tiết hồ sơ tài xế');
    } finally {
      setLoadingDetail(false);
    }
  };

  const reviewDriver = async (maTX, ketQua) => {
    setErr('');
    setMsg('');
    try {
      await adminApi.reviewDriver(maTX, { ketQua, lyDoTuChoi: lyDo });
      setLyDo('');
      setDriverDetail(null);
      setMsg(`Đã ${ketQua.toLowerCase()} hồ sơ tài xế #${maTX}`);
      loadDrivers(statusFilter);
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi duyệt tài xế');
    }
  };

  const reviewPost = async (maBD, ketQua) => {
    setErr('');
    setMsg('');
    try {
      await adminApi.reviewPost(maBD, { ketQua, lyDoTuChoi: lyDo });
      setLyDo('');
      setPostDetail(null);
      const dangGoBai = posts.find((p) => p.maBD === maBD)?.trangThai === 'Đã duyệt';
      setMsg(
        ketQua === 'Từ chối' && dangGoBai
          ? `Đã gỡ bài đăng #${maBD} khỏi bản tin`
          : `Đã ${ketQua.toLowerCase()} bài đăng #${maBD}`
      );
      loadPosts(postFilter);
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi duyệt bài đăng');
    }
  };

  const reviewDoc = async (maGT, ketQua, reason = '') => {
    setErr('');
    setMsg('');
    try {
      await adminApi.reviewDriverDoc(maGT, { ketQua, lyDoTuChoi: reason });
      setLyDo('');
      setMsg(`Đã ${ketQua.toLowerCase()} giấy tờ #${maGT}`);
      if (driverDetail?.maTX) {
        const refreshed = await adminApi.getDriverDetail(driverDetail.maTX);
        setDriverDetail(refreshed);
      }
      loadDrivers(statusFilter);
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi duyệt giấy tờ');
    }
  };

  const approve = (type, id) => {
    if (type === 'driver') reviewDriver(id, 'Đã duyệt');
    else reviewPost(id, 'Đã duyệt');
  };

  const openReject = (type, id) => {
    setRejecting({ type, id });
    setLyDo('');
    setLyDoErr('');
  };

  const rejectingPost = rejecting?.type === 'post' ? posts.find((p) => p.maBD === rejecting.id) : null;
  const isGoBai = rejecting?.type === 'post' && rejectingPost?.trangThai === 'Đã duyệt';

  const confirmReject = () => {
    if (lyDo.trim().length < 5) {
      setLyDoErr(isGoBai ? 'Lý do gỡ bài phải có ít nhất 5 ký tự' : 'Lý do từ chối phải có ít nhất 5 ký tự');
      return;
    }
    if (rejecting.type === 'driver') reviewDriver(rejecting.id, 'Từ chối');
    else if (rejecting.type === 'doc') reviewDoc(rejecting.id, 'Từ chối', lyDo);
    else reviewPost(rejecting.id, 'Từ chối');
    setRejecting(null);
  };

  const kw = search.trim().toLowerCase();
  const filteredDrivers = drivers.filter(
    (d) =>
      !kw ||
      (d.hoTen || '').toLowerCase().includes(kw) ||
      (d.sdt || '').includes(kw) ||
      (d.cccd || '').includes(kw)
  );
  const filteredPosts = posts.filter(
    (p) =>
      !kw ||
      (p.tieuDe || '').toLowerCase().includes(kw) ||
      (p.diemLay || '').toLowerCase().includes(kw) ||
      (p.diemGiao || '').toLowerCase().includes(kw)
  );

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Kiểm duyệt Tài xế & Bài đăng</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm border border-green-200">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm border border-red-200">{err}</div>}

      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex gap-2">
          <button
            onClick={() => setTab('drivers')}
            className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === 'drivers' ? 'bg-brand text-white' : 'bg-white border'}`}
          >
            Hồ sơ tài xế ({drivers.length})
          </button>
          <button
            onClick={() => setTab('posts')}
            className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === 'posts' ? 'bg-brand text-white' : 'bg-white border'}`}
          >
            Bài đăng ({posts.length})
          </button>
        </div>

        <div className="flex flex-wrap gap-1.5">
          {STATUS_FILTERS.map((f) => {
            const activeFilter = tab === 'posts' ? postFilter : statusFilter;
            const setActiveFilter = tab === 'posts' ? setPostFilter : setStatusFilter;
            return (
              <button
                key={f.id || 'all'}
                onClick={() => setActiveFilter(f.id)}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${
                  activeFilter === f.id ? 'bg-slate-800 text-white' : 'bg-white border text-slate-600 hover:bg-slate-50'
                }`}
              >
                {f.label}
              </button>
            );
          })}
        </div>
      </div>

      <div className="flex flex-wrap gap-2 items-center">
        <input
          aria-label="Tìm theo tên tài xế, số điện thoại hoặc tiêu đề bài đăng"
          placeholder="Tìm theo tên tài xế / SĐT / CCCD / tiêu đề bài đăng"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="border rounded-lg px-3 py-2 text-sm bg-white w-full max-w-lg"
        />
        {loadingDetail && <span className="text-xs text-brand-dark font-medium">Đang tải chi tiết hồ sơ...</span>}
      </div>

      {tab === 'drivers' ? (
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-slate-100 text-left">
                <th className="p-3">Mã TX</th>
                <th className="p-3">Họ tên & SĐT</th>
                <th className="p-3">CCCD / GPLX</th>
                <th className="p-3">Hạng</th>
                <th className="p-3">Xe / Giấy tờ đang chờ</th>
                <th className="p-3">Trạng thái</th>
                <th className="p-3">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filteredDrivers.map((d) => (
                <tr key={d.maTX} className="border-t hover:bg-slate-50">
                  <td className="p-3">#{d.maTX}</td>
                  <td className="p-3 font-medium">
                    <div>{d.hoTen}</div>
                    <div className="text-xs text-slate-500">{d.sdt}</div>
                  </td>
                  <td className="p-3 text-xs">
                    <div>CCCD: <b>{d.cccd}</b></div>
                    <div>GPLX: <b>{d.soGPLX}</b></div>
                  </td>
                  <td className="p-3 font-semibold">{d.maHang}</td>
                  <td className="p-3 text-xs space-y-1">
                    <div>
                      <span className="inline-block px-2 py-0.5 rounded bg-slate-100 text-slate-700 font-medium mr-1">
                        {d.soXe ?? '—'} xe
                      </span>
                      <span className={`inline-block px-2 py-0.5 rounded font-medium ${d.soGiayTo > 0 ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-800'}`}>
                        {d.soGiayTo ?? '—'} giấy tờ
                      </span>
                    </div>
                    {d.giayToChoDuyet?.length > 0 && (
                      <div className="flex flex-wrap gap-1 pt-0.5">
                        {d.giayToChoDuyet.map((lbl, idx) => (
                          <span
                            key={`${lbl}-${idx}`}
                            className="inline-block px-2 py-0.5 rounded-full bg-amber-100 border border-amber-300 text-amber-900 text-[10px] font-semibold"
                          >
                            Chờ: {lbl}
                          </span>
                        ))}
                      </div>
                    )}
                  </td>
                  <td className="p-3">
                    <span className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${statusBadge(d.trangThaiDuyet)}`}>
                      {d.trangThaiDuyet}
                    </span>
                  </td>
                  <td className="p-3">
                    <div className="flex flex-wrap gap-1.5">
                      <button
                        onClick={() => openDriverDetail(d.maTX)}
                        className="px-2.5 py-1 bg-slate-100 hover:bg-slate-200 text-slate-800 rounded text-xs font-semibold"
                      >
                        Xem chi tiết
                      </button>
                      {d.trangThaiDuyet !== 'Đã duyệt' && (
                        <button
                          onClick={() => setPendingApprove({ type: 'driver', id: d.maTX, name: d.hoTen })}
                          className="px-2.5 py-1 bg-brand hover:bg-brand-dark text-white rounded text-xs font-semibold"
                        >
                          Duyệt
                        </button>
                      )}
                      {d.trangThaiDuyet !== 'Từ chối' && (
                        <button
                          onClick={() => openReject('driver', d.maTX)}
                          className="px-2.5 py-1 bg-red-600 hover:bg-red-700 text-white rounded text-xs font-semibold"
                        >
                          Từ chối
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
              {filteredDrivers.length === 0 && (
                <tr>
                  <td colSpan={7} className="p-6 text-center text-slate-400">
                    Không có hồ sơ tài xế nào khớp bộ lọc
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="space-y-2">
        <div className="p-2.5 bg-sky-50 border border-sky-200 rounded-lg text-xs text-sky-800">
          Bài đăng hợp lệ tự động lên bản tin ngay; Admin hậu kiểm và gỡ bài vi phạm khi chưa có tài xế chốt.
        </div>
        <div className="bg-white rounded-xl border border-slate-200 overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-slate-100 text-left">
                <th className="p-3">Mã BD</th>
                <th className="p-3">Tiêu đề & Loại hàng</th>
                <th className="p-3">Tuyến đường</th>
                <th className="p-3">Khối lượng / Giá</th>
                <th className="p-3">Trạng thái</th>
                <th className="p-3">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filteredPosts.map((p) => (
                <tr key={p.maBD} className="border-t hover:bg-slate-50">
                  <td className="p-3">#{p.maBD}</td>
                  <td className="p-3">
                    <div className="font-medium">{p.tieuDe}</div>
                    <div className="text-xs text-slate-500">{p.tenLoaiHang} • {p.tenLoaiXe}</div>
                  </td>
                  <td className="p-3 text-xs">{p.diemLay} → {p.diemGiao}</td>
                  <td className="p-3 text-xs">
                    <div><b>{p.khoiLuongKg} kg</b></div>
                    <div className="text-brand-dark font-semibold">{Number(p.giaMongMuon || 0).toLocaleString()} đ</div>
                  </td>
                  <td className="p-3">
                    <span className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${statusBadge(p.trangThai)}`}>
                      {p.trangThai}
                    </span>
                  </td>
                  <td className="p-3">
                    <div className="flex flex-wrap gap-1.5">
                      <button
                        onClick={() => setPostDetail(p)}
                        className="px-2.5 py-1 bg-slate-100 hover:bg-slate-200 text-slate-800 rounded text-xs font-semibold"
                      >
                        Xem chi tiết
                      </button>
                      {p.trangThai === 'Chờ duyệt' && (
                        <>
                          <button
                            onClick={() => setPendingApprove({ type: 'post', id: p.maBD, name: p.tieuDe })}
                            className="px-2.5 py-1 bg-brand hover:bg-brand-dark text-white rounded text-xs font-semibold"
                          >
                            Duyệt
                          </button>
                          <button
                            onClick={() => openReject('post', p.maBD)}
                            className="px-2.5 py-1 bg-red-600 hover:bg-red-700 text-white rounded text-xs font-semibold"
                          >
                            Từ chối
                          </button>
                        </>
                      )}
                      {p.trangThai === 'Đã duyệt' && (
                        <button
                          onClick={() => openReject('post', p.maBD)}
                          className="px-2.5 py-1 bg-red-600 hover:bg-red-700 text-white rounded text-xs font-semibold"
                        >
                          Gỡ bài vi phạm
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
              {filteredPosts.length === 0 && (
                <tr>
                  <td colSpan={6} className="p-6 text-center text-slate-400">
                    Không có bài đăng nào khớp bộ lọc
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        </div>
      )}

      {/* Modal Chi tiết Hồ sơ Tài xế (thông tin + danh sách xe + ảnh giấy tờ) */}
      {driverDetail && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4" onClick={() => setDriverDetail(null)}>
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-4xl max-h-[90vh] overflow-y-auto bg-white rounded-2xl p-6 space-y-5">
            <div className="flex items-start justify-between gap-3 border-b pb-3">
              <div>
                <h2 className="text-xl font-bold text-slate-900">Chi tiết hồ sơ tài xế #{driverDetail.maTX} — {driverDetail.hoTen}</h2>
                <div className="text-xs text-slate-500 mt-1">
                  SĐT: <b>{driverDetail.sdt}</b> • Email: <b>{driverDetail.email}</b>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <span className={`px-3 py-1 rounded-full text-xs font-semibold ${statusBadge(driverDetail.trangThaiDuyet)}`}>
                  {driverDetail.trangThaiDuyet}
                </span>
                <button onClick={() => setDriverDetail(null)} className="px-3 py-1 bg-slate-100 rounded-lg text-xs font-semibold">Đóng</button>
              </div>
            </div>

            {driverDetail.lyDoTuChoi && (
              <div className="p-3 bg-red-50 border border-red-200 rounded-lg text-xs text-red-700">
                Lý do từ chối gần nhất: <b>{driverDetail.lyDoTuChoi}</b>
              </div>
            )}

            <div className="grid grid-cols-2 md:grid-cols-4 gap-3 text-xs bg-slate-50 p-4 rounded-xl border">
              <div><div className="text-slate-500">Ngày sinh</div><div className="font-semibold text-sm">{driverDetail.ngaySinh || '—'}</div></div>
              <div><div className="text-slate-500">Số CCCD</div><div className="font-semibold text-sm">{driverDetail.cccd || '—'}</div></div>
              <div><div className="text-slate-500">Số GPLX</div><div className="font-semibold text-sm">{driverDetail.soGPLX || '—'}</div></div>
              <div>
                <div className="text-slate-500">Hạng & Hạn GPLX</div>
                <div className="font-semibold text-sm">{driverDetail.maHang} (Hạn: {driverDetail.ngayHetHanGPLX || '—'})</div>
              </div>
            </div>

            <div className="space-y-2">
              <h3 className="font-semibold text-sm text-slate-800">Danh sách phương tiện ({driverDetail.danhSachXe?.length || 0})</h3>
              {driverDetail.danhSachXe?.length > 0 ? (
                <div className="overflow-x-auto border rounded-xl">
                  <table className="w-full text-xs">
                    <thead>
                      <tr className="bg-slate-100 text-left">
                        <th className="p-2.5">Biển số</th>
                        <th className="p-2.5">Loại xe</th>
                        <th className="p-2.5">Tải trọng</th>
                        <th className="p-2.5">Kích thước</th>
                        <th className="p-2.5">Hạn đăng kiểm</th>
                        <th className="p-2.5">Hạn bảo hiểm</th>
                      </tr>
                    </thead>
                    <tbody>
                      {driverDetail.danhSachXe.map((x) => (
                        <tr key={x.bienSo} className="border-t">
                          <td className="p-2.5 font-semibold">{x.bienSo}</td>
                          <td className="p-2.5">{x.tenLoaiXe}</td>
                          <td className="p-2.5">{x.taiTrongKg} kg</td>
                          <td className="p-2.5">{x.kichThuoc || '—'}</td>
                          <td className="p-2.5">{x.hanDangKiem || 'Không áp dụng'}</td>
                          <td className="p-2.5">{x.hanBaoHiem || '—'}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              ) : (
                <div className="p-3 bg-amber-50 border border-amber-200 rounded-lg text-xs text-amber-800">
                  Tài xế chưa đăng ký phương tiện nào.
                </div>
              )}
            </div>

            <div className="space-y-2.5">
              <h3 className="font-semibold text-sm text-slate-800">
                Ảnh giấy tờ minh chứng ({driverDetail.danhSachGiayTo?.length || 0})
                {driverDetail.soGiayToChoDuyet > 0 && (
                  <span className="ml-2 px-2 py-0.5 rounded-full bg-amber-100 text-amber-900 text-xs font-semibold">
                    {driverDetail.soGiayToChoDuyet} loại đang chờ duyệt
                  </span>
                )}
              </h3>
              {driverDetail.giayToThieu?.length > 0 && (
                <div className="p-3 bg-red-50 border border-red-200 rounded-xl text-xs text-red-800 space-y-1">
                  <div className="font-bold">Cảnh báo — Tài xế còn thiếu {driverDetail.giayToThieu.length} giấy tờ bắt buộc:</div>
                  <div className="flex flex-wrap gap-1.5">
                    {driverDetail.giayToThieu.map((lbl, idx) => (
                      <span key={`miss-${idx}`} className="px-2 py-0.5 rounded-full bg-red-100 border border-red-200 font-semibold">
                        {lbl}
                      </span>
                    ))}
                  </div>
                </div>
              )}
              {driverDetail.giayToChoDuyet?.length > 0 && (
                <div className="p-3 bg-amber-50 border border-amber-300 rounded-xl text-xs text-amber-900 space-y-1.5">
                  <div className="font-bold">Các loại giấy tờ mới / đang chờ duyệt cần kiểm tra:</div>
                  <div className="flex flex-wrap gap-1.5">
                    {driverDetail.giayToChoDuyet.map((lbl, idx) => (
                      <span key={`${lbl}-${idx}`} className="px-2.5 py-0.5 rounded-full bg-amber-100 border border-amber-300 font-semibold">
                        {lbl}
                      </span>
                    ))}
                  </div>
                </div>
              )}
              {driverDetail.danhSachGiayTo?.length > 0 ? (
                <div className="grid grid-cols-2 md:grid-cols-3 gap-3">
                  {[...driverDetail.danhSachGiayTo]
                    .sort((a, b) => {
                      const rank = (s) => (s === 'Chờ duyệt' ? 0 : s === 'Từ chối' ? 1 : 2);
                      return rank(a.trangThai) - rank(b.trangThai);
                    })
                    .map((gt) => (
                      <div
                        key={gt.maGT}
                        className={`border rounded-xl p-2.5 space-y-2 text-xs ${
                          gt.trangThai === 'Chờ duyệt'
                            ? 'border-amber-300 bg-amber-50/50'
                            : gt.trangThai === 'Đã duyệt'
                            ? 'border-emerald-200 bg-emerald-50/30'
                            : 'border-slate-200 bg-slate-50'
                        }`}
                      >
                        <div className="flex items-start justify-between gap-1">
                          <div>
                            <div className="font-semibold text-slate-800">{gt.loaiGT}</div>
                            {gt.bienSo && (
                              <span className="inline-block mt-0.5 px-1.5 py-0.5 rounded bg-brand-soft text-brand-dark font-semibold text-[10px]">
                                Xe {gt.bienSo}
                              </span>
                            )}
                          </div>
                          <span className={`px-2 py-0.5 rounded-full text-[10px] font-semibold shrink-0 ${statusBadge(gt.trangThai)}`}>
                            {gt.trangThai || 'Chờ duyệt'}
                          </span>
                        </div>
                        {isImageUrl(gt.duongDan) ? (
                          <img
                            src={`${API_ORIGIN}${gt.duongDan}`}
                            alt={gt.loaiGT}
                            onClick={() => setPreviewImg({ url: `${API_ORIGIN}${gt.duongDan}`, title: `${gt.loaiGT}${gt.bienSo ? ` — Xe ${gt.bienSo}` : ''} (${gt.trangThai})` })}
                            className="w-full h-36 object-cover rounded-lg border bg-white cursor-pointer hover:opacity-90"
                          />
                        ) : (
                          <div className="w-full h-36 rounded-lg border bg-white flex items-center justify-center text-slate-500 font-semibold">
                            Tệp PDF
                          </div>
                        )}
                        <div className="flex items-center justify-between gap-1 text-[11px]">
                          <a href={`${API_ORIGIN}${gt.duongDan}`} target="_blank" rel="noreferrer" className="text-brand hover:underline font-medium">
                            Mở tệp gốc ↗
                          </a>
                          {gt.ngayTaiLen && (
                            <span className="text-slate-400">{new Date(gt.ngayTaiLen).toLocaleDateString('vi-VN')}</span>
                          )}
                        </div>
                        {gt.trangThai === 'Chờ duyệt' && (
                          <div className="flex gap-1.5 pt-1 border-t border-amber-200">
                            <button
                              type="button"
                              onClick={() => reviewDoc(gt.maGT, 'Đã duyệt')}
                              className="flex-1 py-1 bg-emerald-600 hover:bg-emerald-700 text-white rounded-md text-[11px] font-semibold"
                            >
                              Duyệt tờ này
                            </button>
                            <button
                              type="button"
                              onClick={() => openReject('doc', gt.maGT)}
                              className="flex-1 py-1 bg-red-100 hover:bg-red-200 text-red-700 rounded-md text-[11px] font-semibold"
                            >
                              Từ chối
                            </button>
                          </div>
                        )}
                      </div>
                    ))}
                </div>
              ) : (
                <div className="p-3 bg-amber-50 border border-amber-200 rounded-lg text-xs text-amber-800">
                  Cảnh báo: Tài xế chưa tải ảnh giấy tờ minh chứng nào!
                </div>
              )}
            </div>

            <div className="flex flex-wrap justify-end gap-2 pt-3 border-t">
              <button onClick={() => setDriverDetail(null)} className="px-4 py-2 border rounded-lg text-sm font-semibold">
                Đóng
              </button>
              {driverDetail.trangThaiDuyet !== 'Từ chối' && (
                <button
                  onClick={() => openReject('driver', driverDetail.maTX)}
                  className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-semibold"
                >
                  Từ chối hồ sơ
                </button>
              )}
              {driverDetail.trangThaiDuyet !== 'Đã duyệt' && (
                <button
                  onClick={() => setPendingApprove({ type: 'driver', id: driverDetail.maTX, name: driverDetail.hoTen })}
                  className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold"
                >
                  Phê duyệt hồ sơ
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Modal Chi tiết Bài đăng */}
      {postDetail && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4" onClick={() => setPostDetail(null)}>
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-3xl max-h-[90vh] overflow-y-auto bg-white rounded-2xl p-6 space-y-4">
            <div className="flex items-start justify-between gap-3 border-b pb-3">
              <div>
                <h2 className="text-xl font-bold text-slate-900">Chi tiết bài đăng #{postDetail.maBD}</h2>
                <div className="text-sm font-medium text-slate-700 mt-0.5">{postDetail.tieuDe}</div>
              </div>
              <div className="flex items-center gap-2">
                <span className={`px-3 py-1 rounded-full text-xs font-semibold ${statusBadge(postDetail.trangThai)}`}>
                  {postDetail.trangThai}
                </span>
                <button onClick={() => setPostDetail(null)} className="px-3 py-1 bg-slate-100 rounded-lg text-xs font-semibold">Đóng</button>
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-xs bg-slate-50 p-4 rounded-xl border">
              <div><span className="text-slate-500">Khách hàng:</span> <b>{postDetail.tenKH}</b></div>
              <div><span className="text-slate-500">Loại hàng / Xe:</span> <b>{postDetail.tenLoaiHang} • {postDetail.tenLoaiXe}</b></div>
              <div><span className="text-slate-500">Điểm lấy:</span> <b>{postDetail.diemLay}</b></div>
              <div><span className="text-slate-500">Điểm giao:</span> <b>{postDetail.diemGiao}</b></div>
              <div><span className="text-slate-500">Khối lượng / Kích thước:</span> <b>{postDetail.khoiLuongKg} kg{postDetail.kichThuoc ? ` • ${postDetail.kichThuoc}` : ''}</b></div>
              <div>
                <span className="text-slate-500">Giá mong muốn:</span>{' '}
                <b className="text-brand-dark">{Number(postDetail.giaMongMuon || 0).toLocaleString()} đ</b>
                {postDetail.giaoNhanh && <span className="ml-1 text-amber-700 font-semibold">(Giao nhanh +{Number(postDetail.phiDichVuThem || 0).toLocaleString()} đ)</span>}
              </div>
              <div><span className="text-slate-500">Người nhận:</span> <b>{postDetail.nguoiNhan} ({postDetail.sdtNguoiNhan})</b></div>
              <div><span className="text-slate-500">Thời gian lấy:</span> <b>{postDetail.thoiGianLay ? new Date(postDetail.thoiGianLay).toLocaleString('vi-VN') : '—'}</b></div>
              {postDetail.ghiChu && (
                <div className="md:col-span-2"><span className="text-slate-500">Ghi chú:</span> <b>{postDetail.ghiChu}</b></div>
              )}
              {postDetail.lyDoTuChoi && (
                <div className="md:col-span-2 text-red-700">Lý do từ chối: <b>{postDetail.lyDoTuChoi}</b></div>
              )}
            </div>

            <div className="space-y-2">
              <h3 className="font-semibold text-sm text-slate-800">Ảnh hàng hóa ({postDetail.danhSachAnh?.length || 0})</h3>
              {postDetail.danhSachAnh?.length > 0 ? (
                <div className="grid grid-cols-2 md:grid-cols-3 gap-3">
                  {postDetail.danhSachAnh.map((u, idx) => (
                    <img
                      key={`${u}-${idx}`}
                      src={`${API_ORIGIN}${u}`}
                      alt={`Ảnh hàng #${idx + 1}`}
                      onClick={() => setPreviewImg({ url: `${API_ORIGIN}${u}`, title: `Ảnh hàng hóa — Bài #${postDetail.maBD}` })}
                      className="w-full h-36 object-cover rounded-xl border cursor-pointer hover:opacity-90"
                    />
                  ))}
                </div>
              ) : (
                <div className="text-xs text-slate-400">Bài đăng không đính kèm ảnh hàng hóa.</div>
              )}
            </div>

            <div className="flex flex-wrap justify-end gap-2 pt-3 border-t">
              <button onClick={() => setPostDetail(null)} className="px-4 py-2 border rounded-lg text-sm font-semibold">Đóng</button>
              {postDetail.trangThai === 'Chờ duyệt' && (
                <>
                  <button
                    onClick={() => openReject('post', postDetail.maBD)}
                    className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-semibold"
                  >
                    Từ chối bài đăng
                  </button>
                  <button
                    onClick={() => setPendingApprove({ type: 'post', id: postDetail.maBD, name: postDetail.tieuDe })}
                    className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold"
                  >
                    Duyệt bài đăng
                  </button>
                </>
              )}
              {postDetail.trangThai === 'Đã duyệt' && (
                <button
                  onClick={() => openReject('post', postDetail.maBD)}
                  className="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm font-semibold"
                >
                  Gỡ bài vi phạm
                </button>
              )}
            </div>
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

      {rejecting && (
        <div className="fixed inset-0 z-[55] bg-black/40 flex items-center justify-center p-4" onClick={() => setRejecting(null)}>
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-sm bg-white rounded-2xl p-5 space-y-3">
            <div className="font-bold text-slate-900">
              {isGoBai
                ? `Gỡ bài vi phạm #${rejecting.id}`
                : `Từ chối ${
                    rejecting.type === 'driver'
                      ? 'hồ sơ tài xế'
                      : rejecting.type === 'doc'
                      ? 'giấy tờ'
                      : 'bài đăng'
                  } #${rejecting.id}`}
            </div>
            <textarea
              rows={3}
              value={lyDo}
              onChange={(e) => setLyDo(e.target.value)}
              placeholder={isGoBai ? 'Nhập lý do gỡ bài (tối thiểu 5 ký tự)' : 'Nhập lý do từ chối (tối thiểu 5 ký tự)'}
              className={`w-full border rounded-lg px-3 py-2 text-sm ${lyDoErr ? 'border-red-400 bg-red-50' : ''}`}
            />
            {lyDoErr && <p className="text-xs text-red-600">{lyDoErr}</p>}
            <div className="flex gap-2 pt-1">
              <button onClick={() => setRejecting(null)} className="flex-1 py-2 border rounded-lg text-sm font-semibold">
                Hủy
              </button>
              <button onClick={confirmReject} className="flex-1 py-2 bg-red-600 text-white rounded-lg text-sm font-semibold">
                {isGoBai ? 'Xác nhận gỡ bài' : 'Xác nhận từ chối'}
              </button>
            </div>
          </div>
        </div>
      )}

      <ConfirmModal
        open={!!pendingApprove}
        title="Duyệt mục này?"
        description={
          pendingApprove
            ? `${pendingApprove.type === 'driver' ? 'Hồ sơ tài xế' : 'Bài đăng'}: ${pendingApprove.name || `#${pendingApprove.id}`}`
            : ''
        }
        confirmLabel="Duyệt"
        onConfirm={() => {
          const item = pendingApprove;
          setPendingApprove(null);
          if (item) approve(item.type, item.id);
        }}
        onCancel={() => setPendingApprove(null)}
      />
    </div>
  );
}
