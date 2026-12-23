import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { baiDangApi } from '../../api/baiDangApi';
import { baoGiaApi } from '../../api/baoGiaApi';
import { taiXeApi } from '../../api/taiXeApi';
import { useAuth } from '../../context/AuthContext';
import ConfirmModal from '../../components/UI/ConfirmModal';
import { formatVND } from '../../utils/pricing';

export default function QuoteComparePage() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const maBD = params.get('maBD');
  const [post, setPost] = useState(null);
  const [quotes, setQuotes] = useState([]);
  const [myVehicles, setMyVehicles] = useState([]);
  const [form, setForm] = useState({ bienSo: '', giaBao: '', tgLayDuKien: '', tgGiaoDuKien: '', ghiChu: '' });
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [sortBy, setSortBy] = useState('price-asc');
  const [minStars, setMinStars] = useState(0);
  const [confirmQuote, setConfirmQuote] = useState(null);
  const [withdrawQuote, setWithdrawQuote] = useState(null);
  const [candidates, setCandidates] = useState([]);
  const [candidateView, setCandidateView] = useState('active');
  const [loadingList, setLoadingList] = useState(false);

  const isClosedCandidate = (item) =>
    item.trangThai === 'Hoàn thành' ||
    item.trangThai === 'Đã hủy' ||
    item.trangThai === 'Từ chối' ||
    item.daHuyChuyen === true ||
    item.thuTuChuyen === 5;

  // Danh sách đơn đã có báo giá để chọn xem.
  const loadCandidates = async () => {
    setLoadingList(true);
    try {
      if (user?.maNhom === 2) {
        const quotes = await baoGiaApi.getMyQuotes();
        const map = new Map();
        (quotes || []).forEach((q) => {
          if (!map.has(q.maBD)) {
            map.set(q.maBD, {
              maBD: q.maBD,
              tieuDe: q.tieuDe,
              diemLay: q.diemLay,
              diemGiao: q.diemGiao,
              trangThai: q.trangThaiBaiDang,
              soBaoGia: 1,
              maChuyen: q.maChuyen,
              thuTuChuyen: q.thuTuChuyen,
              daHuyChuyen: q.daHuyChuyen,
              gia: q.giaBao,
              giaMongMuon: q.giaMongMuon,
              trangThaiBaoGia: q.trangThai,
            });
          }
        });
        setCandidates([...map.values()]);
      } else if (user?.maNhom === 1) {
        // Khách hàng xem & chốt báo giá ngay tại Đơn đăng của tôi.
        navigate('/customer/my-posts', { replace: true });
        return;
      } else {
        setCandidates([]);
      }
    } catch {
      setCandidates([]);
    } finally {
      setLoadingList(false);
    }
  };

  const loadAll = async () => {
    if (!maBD) return;
    const [p, qs] = await Promise.all([baiDangApi.getPostDetail(maBD), baoGiaApi.listByPost(maBD)]);
    setPost(p);
    setQuotes(qs || []);
    if (user?.maNhom === 2) {
      const xes = await taiXeApi.getXeList();
      setMyVehicles(xes || []);
      if (xes?.length && !form.bienSo) setForm((f) => ({ ...f, bienSo: xes[0].bienSo }));
    }
  };

  useEffect(() => {
    if (!maBD) {
      loadCandidates();
      return;
    }
    loadAll().catch(() => {});
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [maBD, user?.maNhom]);

  const handleQuote = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await baoGiaApi.createQuote({
        maBD: Number(maBD),
        bienSo: form.bienSo,
        giaBao: Number(form.giaBao),
        tgLayDuKien: form.tgLayDuKien,
        tgGiaoDuKien: form.tgGiaoDuKien,
        ghiChu: form.ghiChu,
      });
      setMsg('Gửi báo giá thành công!');
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi gửi báo giá');
    }
  };

  const handleQuickAccept = async () => {
    setErr('');
    try {
      await baoGiaApi.quickAccept({ maBD: Number(maBD), bienSo: form.bienSo });
      setMsg('Nhận đơn nhanh thành công!');
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không nhận đơn nhanh được');
    }
  };

  const handleChoose = async (maBG) => {
    setErr('');
    try {
      const res = await baoGiaApi.chooseDriver(maBG);
      setConfirmQuote(null);
      navigate(`/customer/escrow?maChuyen=${res.maChuyen}`);
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi chọn tài xế');
    }
  };

  const activeQuotes = quotes.filter((q) => q.trangThai === 'Còn hiệu lực' || q.trangThai === 'Được chọn');
  const sortedQuotes = [...activeQuotes]
    .filter((q) => (minStars === 0 ? true : Number(q.diemDanhGia || 0) >= minStars))
    .sort((a, b) => {
      if (sortBy === 'rating-desc') {
        const diffStar = Number(b.diemDanhGia || 0) - Number(a.diemDanhGia || 0);
        if (diffStar !== 0) return diffStar;
        const diffCount = Number(b.soLuotDanhGia || 0) - Number(a.soLuotDanhGia || 0);
        if (diffCount !== 0) return diffCount;
        return Number(a.giaBao) - Number(b.giaBao);
      }
      if (sortBy === 'price-asc') return Number(a.giaBao) - Number(b.giaBao);
      if (sortBy === 'price-desc') return Number(b.giaBao) - Number(a.giaBao);
      if (sortBy === 'date-asc') return new Date(a.tgLayDuKien) - new Date(b.tgLayDuKien);
      return new Date(b.hieuLucDen) - new Date(a.hieuLucDen);
    });

  const activeCandidates = candidates.filter((c) => !isClosedCandidate(c));
  const historyCandidates = candidates.filter((c) => isClosedCandidate(c));
  const visibleCandidates = candidateView === 'history' ? historyCandidates : activeCandidates;

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">
        {user?.maNhom === 2 && !maBD ? 'Báo giá đã gửi của tôi' : 'Báo giá & Chọn tài xế'}
      </h1>
      {user?.maNhom === 1 && maBD && (
        <Link
          to="/customer/my-posts"
          className="inline-flex items-center gap-1.5 px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-xl text-sm font-semibold"
        >
          ← Quay lại Đơn đăng của tôi
        </Link>
      )}
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      {!maBD && (
        <div className="space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <p className="text-sm text-slate-600">
              {user?.maNhom === 2
                ? 'Các đơn bạn đã báo giá đang hoạt động (đã tự ẩn đơn Hoàn thành & Đã hủy).'
                : 'Các đơn đăng của bạn đã có tài xế báo giá. Chọn một đơn để so sánh giá, sao và chốt tài xế.'}
            </p>
            <div className="flex gap-1.5">
              <button
                type="button"
                onClick={() => setCandidateView('active')}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${
                  candidateView === 'active' ? 'bg-brand text-white' : 'bg-white border text-slate-600'
                }`}
              >
                Đang xử lý ({activeCandidates.length})
              </button>
              <button
                type="button"
                onClick={() => setCandidateView('history')}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${
                  candidateView === 'history' ? 'bg-slate-800 text-white' : 'bg-white border text-slate-600'
                }`}
              >
                Lịch sử đã xong / đã hủy ({historyCandidates.length})
              </button>
            </div>
          </div>
          {loadingList && <div className="p-6 text-sm text-slate-500">Đang tải danh sách...</div>}
          {!loadingList && visibleCandidates.length === 0 && (
            <div className="bg-white rounded-2xl border border-slate-200 p-8 text-center text-sm text-slate-500">
              {candidateView === 'history'
                ? 'Chưa có đơn báo giá nào đã hoàn thành hoặc đã hủy.'
                : user?.maNhom === 2
                ? 'Không có đơn báo giá nào đang chờ xử lý.'
                : 'Chưa có đơn nào đang nhận báo giá.'}
            </div>
          )}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {visibleCandidates.map((p) => (
              <div key={p.maBD} className="bg-white rounded-2xl border border-slate-200 p-4 space-y-2">
                <div className="flex items-start justify-between gap-2">
                  <div className="font-semibold text-slate-900">#{p.maBD} — {p.tieuDe}</div>
                  {user?.maNhom === 2 ? (
                    <span
                      className={`text-xs px-2 py-0.5 rounded-full font-semibold shrink-0 ${
                        p.trangThaiBaoGia === 'Được chọn'
                          ? 'bg-sky-100 text-sky-800'
                          : p.trangThaiBaoGia === 'Còn hiệu lực'
                          ? 'bg-emerald-100 text-emerald-800'
                          : 'bg-slate-100 text-slate-600'
                      }`}
                    >
                      {p.trangThaiBaoGia || 'Báo giá của tôi'}
                    </span>
                  ) : (
                    <span className="text-xs px-2 py-0.5 rounded-full bg-brand-soft text-brand-dark font-semibold shrink-0">
                      {Number(p.soBaoGia || 0) > 0
                        ? `${p.soBaoGia} báo giá đang chờ`
                        : `${Number(p.tongBaoGia || 0)} báo giá`}
                    </span>
                  )}
                </div>
                <div className="text-sm text-slate-600">{p.diemLay} → {p.diemGiao}</div>
                {user?.maNhom === 2 && (
                  <div className="text-xs flex flex-wrap items-center gap-x-3 gap-y-1">
                    <span className="text-slate-500">
                      Giá mong muốn: <b className="text-slate-700">{formatVND(p.giaMongMuon)}</b>
                    </span>
                    <span className="text-slate-500">
                      Bạn đã báo: <b className="text-brand-dark">{formatVND(p.gia)}</b>
                    </span>
                  </div>
                )}
                <div className="flex flex-wrap items-center gap-1.5 text-xs">
                  <span className="px-2 py-0.5 rounded-full bg-slate-100 text-slate-700 font-semibold">
                    Đơn: {p.trangThai}
                  </span>
                  {user?.maNhom === 2 && p.trangThaiBaoGia && (
                    <span className="px-2 py-0.5 rounded-full bg-brand-soft text-brand-dark font-semibold">
                      Báo giá: {p.trangThaiBaoGia}
                    </span>
                  )}
                  {p.maChuyen ? <span className="text-slate-500">Chuyến #{p.maChuyen}</span> : null}
                </div>
                <div className="flex gap-2 pt-1">
                  <Link to={`/quotes?maBD=${p.maBD}`} className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold">
                    {user?.maNhom === 2 ? 'Xem báo giá' : 'Xem & chốt'}
                  </Link>
                  {p.maChuyen && (
                    <Link to={`/trips?maChuyen=${p.maChuyen}`} className="px-3 py-1.5 bg-brand-soft text-brand-dark rounded-lg text-xs font-semibold">
                      Theo dõi chuyến
                    </Link>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {post && (
        <div className="bg-white p-4 rounded-xl border border-slate-200 text-sm space-y-1">
          <div className="font-bold text-base">#{post.maBD} — {post.tieuDe}</div>
          <div>{post.diemLay} → {post.diemGiao} • {post.khoiLuongKg} kg • Trạng thái: <b>{post.trangThai}</b></div>
        </div>
      )}

      {user?.maNhom === 2 && post?.trangThai === 'Đã duyệt' && (
        <form onSubmit={handleQuote} className="bg-white p-5 rounded-xl border border-slate-200 grid grid-cols-1 md:grid-cols-3 gap-3">
          <div>
            <label htmlFor="bg-bienSo" className="block text-sm font-medium text-slate-700 mb-1">
              Chọn xe <span className="text-red-600">*</span>
            </label>
            <select
              id="bg-bienSo"
              required
              value={form.bienSo}
              onChange={(e) => setForm({ ...form, bienSo: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            >
              {myVehicles.map((x) => (
                <option key={x.bienSo} value={x.bienSo}>{x.bienSo} ({x.tenLoaiXe} - {x.taiTrongKg}kg)</option>
              ))}
            </select>
          </div>
          <div>
            <label htmlFor="bg-giaBao" className="block text-sm font-medium text-slate-700 mb-1">
              Giá báo (đ) <span className="text-red-600">*</span>
            </label>
            <input
              id="bg-giaBao"
              required
              type="number"
              min={1000}
              placeholder="Ví dụ: 250000"
              value={form.giaBao}
              onChange={(e) => setForm({ ...form, giaBao: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label htmlFor="bg-ghiChu" className="block text-sm font-medium text-slate-700 mb-1">Ghi chú</label>
            <input
              id="bg-ghiChu"
              placeholder="Không bắt buộc"
              value={form.ghiChu}
              onChange={(e) => setForm({ ...form, ghiChu: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label htmlFor="bg-tgLay" className="block text-sm font-medium text-slate-700 mb-1">
              Thời gian lấy dự kiến <span className="text-red-600">*</span>
            </label>
            <input
              id="bg-tgLay"
              required
              type="datetime-local"
              value={form.tgLayDuKien}
              onChange={(e) => setForm({ ...form, tgLayDuKien: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label htmlFor="bg-tgGiao" className="block text-sm font-medium text-slate-700 mb-1">
              Thời gian giao dự kiến <span className="text-red-600">*</span>
            </label>
            <input
              id="bg-tgGiao"
              required
              type="datetime-local"
              value={form.tgGiaoDuKien}
              onChange={(e) => setForm({ ...form, tgGiaoDuKien: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            />
          </div>
          <div className="flex gap-2 items-end">
            <button className="flex-1 py-2 bg-brand text-white rounded-lg text-sm font-semibold">Gửi báo giá</button>
            {post.giaMongMuon && (
              <button type="button" onClick={handleQuickAccept} className="px-3 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">
                Nhận ngay
              </button>
            )}
          </div>
        </form>
      )}

      <div className={`${maBD ? 'flex' : 'hidden'} flex-wrap items-center justify-between gap-3 text-sm bg-white p-3 rounded-xl border border-slate-200`}>
        <div className="flex flex-wrap items-center gap-2">
          <span className="text-slate-500 text-xs font-semibold">Sắp xếp:</span>
          {[
            { id: 'price-asc', label: 'Giá thấp nhất' },
            { id: 'rating-desc', label: '★ Sao cao nhất' },
            { id: 'price-desc', label: 'Giá cao nhất' },
            { id: 'date-asc', label: 'Lấy hàng sớm nhất' },
            { id: 'newest', label: 'Mới nhất' },
          ].map((s) => (
            <button
              key={s.id}
              onClick={() => setSortBy(s.id)}
              className={`px-3 py-1.5 rounded-lg border text-xs font-semibold ${
                sortBy === s.id ? 'bg-brand text-white border-brand' : 'bg-white text-slate-700 hover:bg-slate-50'
              }`}
            >
              {s.label}
            </button>
          ))}
        </div>

        <div className="flex flex-wrap items-center gap-1.5">
          <span className="text-slate-500 text-xs font-semibold">Lọc sao:</span>
          {[
            { val: 0, label: 'Tất cả' },
            { val: 4.5, label: '≥ 4.5★' },
            { val: 4, label: '≥ 4★' },
            { val: 3, label: '≥ 3★' },
          ].map((f) => (
            <button
              key={f.val}
              onClick={() => setMinStars(f.val)}
              className={`px-2.5 py-1.5 rounded-lg border text-xs font-semibold ${
                minStars === f.val
                  ? 'bg-amber-500 text-white border-amber-500'
                  : 'bg-amber-50/60 text-amber-800 border-amber-200 hover:bg-amber-100'
              }`}
            >
              {f.label}
            </button>
          ))}
          <span className="ml-1 text-xs text-slate-500">
            ({sortedQuotes.length}/{activeQuotes.length})
          </span>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
        {maBD && sortedQuotes.length === 0 && (
          <div className="col-span-full bg-white rounded-2xl border border-slate-200 p-8 text-center text-sm text-slate-500">
            {activeQuotes.length > 0
              ? `Không có tài xế nào đạt mức ≥ ${minStars}★ trong đơn này.`
              : 'Chưa có báo giá nào.'}
          </div>
        )}
        {sortedQuotes.map((q) => (
          <div key={q.maBG} className="bg-white rounded-2xl border border-slate-200 p-4 space-y-2">
            <div className="flex items-start justify-between gap-2">
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-semibold text-slate-900">{q.tenTaiXe}</span>
                  <span
                    className={`inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-xs font-semibold ${
                      Number(q.soLuotDanhGia || 0) > 0
                        ? 'bg-amber-100 text-amber-800'
                        : 'bg-slate-100 text-slate-500'
                    }`}
                  >
                    ★ {Number(q.soLuotDanhGia || 0) > 0 ? `${Number(q.diemDanhGia).toFixed(1)} (${q.soLuotDanhGia} đánh giá)` : 'Chưa có đánh giá'}
                  </span>
                </div>
                <div className="text-xs text-slate-500">{q.sdtTaiXe} • {q.bienSo} ({q.tenLoaiXe})</div>
              </div>
              <div className="text-right">
                <div className="text-lg font-bold text-brand-dark">{Number(q.giaBao).toLocaleString()} đ</div>
                <div className="text-[11px] text-slate-500">{q.trangThai}</div>
              </div>
            </div>
            <div className="text-xs text-slate-600 grid grid-cols-2 gap-1">
              <div>Lấy dự kiến: <b>{q.tgLayDuKien ? new Date(q.tgLayDuKien).toLocaleString('vi-VN') : '-'}</b></div>
              <div>Giao dự kiến: <b>{q.tgGiaoDuKien ? new Date(q.tgGiaoDuKien).toLocaleString('vi-VN') : '-'}</b></div>
              <div className="col-span-2">Hiệu lực đến: <b>{q.hieuLucDen ? new Date(q.hieuLucDen).toLocaleString('vi-VN') : '-'}</b></div>
            </div>
            {q.ghiChu && <div className="text-xs text-slate-500 italic">“{q.ghiChu}”</div>}
            <div className="flex flex-wrap gap-2 pt-1">
              {user?.maNhom === 1 && q.trangThai === 'Còn hiệu lực' && (
                <>
                  <Link
                    to={`/chat?maBD=${post.maBD}&maBG=${q.maBG}&doiTacId=${q.maTX}`}
                    className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg text-xs font-medium"
                  >
                    Chat 1-1
                  </Link>
                  {q.taiXeDangBan ? (
                    <span className="px-3 py-1.5 bg-amber-100 text-amber-800 rounded-lg text-xs font-semibold">
                      Tài xế đang bận chuyến khác
                    </span>
                  ) : (
                    <button
                      onClick={() => setConfirmQuote(q)}
                      className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold"
                    >
                      Chọn tài xế
                    </button>
                  )}
                </>
              )}
              {user?.maNhom === 2 && q.maTX === user.maTK && q.trangThai === 'Còn hiệu lực' && (
                <button
                  onClick={() => setWithdrawQuote(q)}
                  className="px-3 py-1.5 bg-red-50 text-red-600 rounded-lg text-xs"
                >
                  Rút lại
                </button>
              )}
            </div>
          </div>
        ))}
      </div>

      <ConfirmModal
        open={!!confirmQuote}
        title="Chọn tài xế này?"
        description={
          confirmQuote
            ? `Bạn chọn ${confirmQuote.tenTaiXe} với giá ${Number(confirmQuote.giaBao).toLocaleString()} đ. Các báo giá khác sẽ không còn hiệu lực.`
            : ''
        }
        confirmLabel="Xác nhận chọn"
        onConfirm={() => handleChoose(confirmQuote.maBG)}
        onCancel={() => setConfirmQuote(null)}
      />

      <ConfirmModal
        open={!!withdrawQuote}
        title="Rút lại báo giá này?"
        description="Báo giá sẽ không còn hiệu lực với đơn hàng này."
        confirmLabel="Rút lại"
        danger
        onConfirm={() => {
          const maBG = withdrawQuote?.maBG;
          setWithdrawQuote(null);
          if (maBG) baoGiaApi.withdrawQuote(maBG).then(loadAll);
        }}
        onCancel={() => setWithdrawQuote(null)}
      />
    </div>
  );
}
