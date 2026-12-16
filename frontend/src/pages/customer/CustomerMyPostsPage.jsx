import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { baiDangApi } from '../../api/baiDangApi';
import { baoGiaApi } from '../../api/baoGiaApi';
import { formatVND } from '../../utils/pricing';
import { formatDateTime } from '../../utils/format';
import ConfirmModal from '../../components/UI/ConfirmModal';

const STATUS_FILTERS = ['Tất cả', 'Chờ duyệt', 'Đã duyệt', 'Đã chọn tài xế', 'Hoàn thành', 'Đã hủy'];

const POST_STATUS_STYLE = {
  'Chờ duyệt': 'bg-amber-100 text-amber-800',
  'Đã duyệt': 'bg-emerald-100 text-emerald-800',
  'Đã chọn tài xế': 'bg-sky-100 text-sky-800',
  'Hoàn thành': 'bg-slate-200 text-slate-700',
  'Đã hủy': 'bg-red-100 text-red-700',
};

const QUOTE_STATUS_STYLE = {
  'Còn hiệu lực': 'bg-emerald-100 text-emerald-800',
  'Được chọn': 'bg-sky-100 text-sky-800',
  'Hết hạn': 'bg-slate-200 text-slate-600',
  'Rút lại': 'bg-red-100 text-red-700',
};

export default function CustomerMyPostsPage() {
  const navigate = useNavigate();
  const [posts, setPosts] = useState([]);
  const [quotesByPost, setQuotesByPost] = useState({});
  const [statusFilter, setStatusFilter] = useState('Tất cả');
  const [keyword, setKeyword] = useState('');
  const [openId, setOpenId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [loadingQuotes, setLoadingQuotes] = useState(false);
  const [confirmQuote, setConfirmQuote] = useState(null);
  const [cancelId, setCancelId] = useState(null);
  const [cancelling, setCancelling] = useState(false);
  const [err, setErr] = useState('');
  const [msg, setMsg] = useState('');

  const loadAll = async () => {
    setErr('');
    const list = await baiDangApi.getMyPosts();
    setPosts(list || []);
  };

  useEffect(() => {
    loadAll()
      .catch((error) => setErr(error.response?.data?.message || 'Không tải được đơn đăng'))
      .finally(() => setLoading(false));
  }, []);

  const loadQuotes = async (maBD) => {
    setLoadingQuotes(true);
    try {
      const qs = await baoGiaApi.listByPost(maBD);
      setQuotesByPost((prev) => ({ ...prev, [maBD]: qs || [] }));
    } catch {
      setQuotesByPost((prev) => ({ ...prev, [maBD]: [] }));
    } finally {
      setLoadingQuotes(false);
    }
  };

  const toggleOpen = (maBD) => {
    if (openId === maBD) {
      setOpenId(null);
      return;
    }
    setOpenId(maBD);
    if (!quotesByPost[maBD]) loadQuotes(maBD);
  };

  const handleCancel = async (maBD) => {
    setErr('');
    setMsg('');
    setCancelling(true);
    try {
      await baiDangApi.cancelPost(maBD);
      setMsg(`Đã hủy bài đăng #${maBD}.`);
      setCancelId(null);
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không hủy được bài đăng');
    } finally {
      setCancelling(false);
    }
  };

  const handleChoose = async () => {
    if (!confirmQuote) return;
    const { maBD, quote } = confirmQuote;
    setErr('');
    setMsg('');
    try {
      const res = await baoGiaApi.chooseDriver(quote.maBG);
      setConfirmQuote(null);
      setMsg(`Đã chốt tài xế cho đơn #${maBD}. Chuyến #${res.maChuyen} đã tạo, hãy thanh toán Escrow.`);
      navigate(`/customer/escrow?maChuyen=${res.maChuyen}`);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không chốt được tài xế');
    }
  };

  const kw = keyword.trim().toLowerCase();
  const filteredPosts = posts.filter((p) => {
    if (statusFilter !== 'Tất cả' && p.trangThai !== statusFilter) return false;
    if (!kw) return true;
    return `${p.tieuDe} ${p.diemLay} ${p.diemGiao}`.toLowerCase().includes(kw);
  });

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Đơn đăng của tôi</h1>
          <p className="text-sm text-slate-500">Theo dõi trạng thái, xem báo giá và chốt tài xế ngay tại đây.</p>
        </div>
        <Link to="/customer/posts" className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-xl text-sm font-semibold">
          + Đặt giao hàng mới
        </Link>
      </div>

      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-xl text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-xl text-sm">{err}</div>}

      <div className="flex flex-wrap gap-2 items-center">
        <input
          aria-label="Tìm đơn đăng theo tiêu đề hoặc địa chỉ"
          placeholder="Tìm theo tiêu đề hoặc địa chỉ..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          className="border rounded-lg px-3 py-2 text-sm w-full sm:w-72"
        />
        {STATUS_FILTERS.map((s) => (
          <button
            key={s}
            type="button"
            onClick={() => setStatusFilter(s)}
            className={`px-3 py-1.5 rounded-lg text-xs font-semibold border ${
              statusFilter === s ? 'bg-brand text-white border-brand' : 'bg-white text-slate-600 border-slate-200'
            }`}
          >
            {s} ({s === 'Tất cả' ? posts.length : posts.filter((p) => p.trangThai === s).length})
          </button>
        ))}
      </div>

      {loading && <div className="p-6 text-sm text-slate-500">Đang tải...</div>}

      {!loading && filteredPosts.length === 0 && (
        <div className="bg-white rounded-2xl border border-slate-200 p-8 text-center text-sm text-slate-500">
          Không có đơn hàng nào phù hợp.
        </div>
      )}

      {filteredPosts.map((p) => {
        const quotes = quotesByPost[p.maBD] || [];
        const isOpen = openId === p.maBD;
        const canChoose = p.trangThai === 'Đã duyệt';
        const soBaoGia = Number(p.soBaoGia || 0);
        const tongBaoGia = Number(p.tongBaoGia || 0);
        return (
          <div key={p.maBD} className="bg-white rounded-2xl border border-slate-200">
            <div className="p-4 flex flex-wrap justify-between gap-3 items-start">
              <div className="space-y-1 min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-semibold text-slate-900">#{p.maBD} — {p.tieuDe}</span>
                  <span className={`text-xs px-2 py-0.5 rounded-full font-semibold ${POST_STATUS_STYLE[p.trangThai] || 'bg-slate-100 text-slate-700'}`}>
                    {p.trangThai}
                  </span>
                  {p.giaoNhanh && <span className="text-xs bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full">Giao nhanh</span>}
                  {soBaoGia > 0 && (
                    <span className="text-xs bg-amber-500 text-white px-2 py-0.5 rounded-full font-semibold">
                      {soBaoGia} báo giá đang chờ
                    </span>
                  )}
                  {tongBaoGia > 0 && tongBaoGia !== soBaoGia && (
                    <span className="text-xs bg-slate-100 text-slate-600 px-2 py-0.5 rounded-full">
                      Tổng {tongBaoGia} báo giá
                    </span>
                  )}
                </div>
                <div className="text-sm text-slate-600 flex items-center gap-2 flex-wrap">
                  <span className="w-2 h-2 rounded-full bg-brand inline-block" />
                  <span className="truncate max-w-[240px]">{p.diemLay}</span>
                  <span className="text-slate-400">→</span>
                  <span className="w-2 h-2 rounded-full bg-emerald-500 inline-block" />
                  <span className="truncate max-w-[240px]">{p.diemGiao}</span>
                </div>
                <div className="text-xs text-slate-500">
                  {p.khoiLuongKg} kg • {p.tenLoaiXe} • {p.tenLoaiHang} • {formatVND(p.giaMongMuon)} • {formatDateTime(p.ngayDang)}
                </div>
              </div>
              <div className="flex flex-wrap gap-2">
                <button
                  type="button"
                  onClick={() => toggleOpen(p.maBD)}
                  className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg text-xs font-semibold"
                >
                  {isOpen ? 'Thu gọn' : `Xem báo giá (${tongBaoGia})`}
                </button>
                {p.maChuyen && (
                  <Link to={`/customer/escrow?maChuyen=${p.maChuyen}`} className="px-3 py-1.5 bg-emerald-50 text-emerald-700 rounded-lg text-xs font-semibold">
                    Thanh toán Escrow
                  </Link>
                )}
                {p.maChuyen && (
                  <Link to={`/trips?maChuyen=${p.maChuyen}`} className="px-3 py-1.5 bg-brand-soft text-brand-dark rounded-lg text-xs font-semibold">
                    Theo dõi chuyến
                  </Link>
                )}
                {(p.trangThai === 'Chờ duyệt' || p.trangThai === 'Đã duyệt') && (
                  <button
                    type="button"
                    onClick={() => setCancelId(p.maBD)}
                    className="px-3 py-1.5 bg-red-50 text-red-600 rounded-lg text-xs font-semibold"
                  >
                    Hủy bài
                  </button>
                )}
              </div>
            </div>

            {isOpen && (
              <div className="border-t border-slate-100 p-4 space-y-2 bg-slate-50/60 rounded-b-2xl">
                {loadingQuotes && quotes.length === 0 && <div className="text-sm text-slate-500">Đang tải báo giá...</div>}
                {!loadingQuotes && quotes.length === 0 && <div className="text-sm text-slate-500">Chưa có tài xế nào báo giá.</div>}
                {quotes.map((q) => (
                  <div key={q.maBG} className="bg-white rounded-xl border border-slate-200 p-3 flex flex-wrap justify-between gap-3">
                    <div className="space-y-1">
                      <div className="flex items-center gap-2">
                        <span className="font-semibold text-slate-900">{q.tenTaiXe}</span>
                        <span className={`text-[11px] px-2 py-0.5 rounded-full font-semibold ${QUOTE_STATUS_STYLE[q.trangThai] || 'bg-slate-100 text-slate-700'}`}>
                          {q.trangThai}
                        </span>
                      </div>
                      <div className="text-xs text-slate-500">
                        {q.sdtTaiXe} • {q.bienSo} ({q.tenLoaiXe}) • Lấy {formatDateTime(q.tgLayDuKien)} • Giao {formatDateTime(q.tgGiaoDuKien)}
                      </div>
                      <div className="text-xs text-slate-500">Hiệu lực đến {formatDateTime(q.hieuLucDen)}</div>
                      {q.ghiChu && <div className="text-xs italic text-slate-500">“{q.ghiChu}”</div>}
                    </div>
                    <div className="flex flex-col items-end gap-2">
                      <div className="text-lg font-bold text-brand-dark">{formatVND(q.giaBao)}</div>
                      <div className="flex flex-wrap gap-2">
                        <Link
                          to={`/chat?maBD=${p.maBD}&maBG=${q.maBG}&doiTacId=${q.maTX}`}
                          className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg text-xs font-semibold"
                        >
                          Chat 1-1
                        </Link>
                        {canChoose && q.trangThai === 'Còn hiệu lực' && (
                          q.taiXeDangBan ? (
                            <span className="px-3 py-1.5 bg-amber-100 text-amber-800 rounded-lg text-xs font-semibold">
                              Tài xế đang bận chuyến khác
                            </span>
                          ) : (
                            <button
                              type="button"
                              onClick={() => setConfirmQuote({ maBD: p.maBD, quote: q })}
                              className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold"
                            >
                              Chốt ngay
                            </button>
                          )
                        )}
                      </div>
                    </div>
                  </div>
                ))}
                <div className="pt-1">
                  <Link to={`/quotes?maBD=${p.maBD}`} className="text-xs font-semibold text-brand-dark underline">
                    Mở trang so sánh báo giá
                  </Link>
                </div>
              </div>
            )}
          </div>
        );
      })}

      <ConfirmModal
        open={!!cancelId}
        title={`Hủy bài đăng #${cancelId}?`}
        description="Thao tác này không thể hoàn tác."
        confirmLabel="Hủy bài đăng"
        danger
        loading={cancelling}
        onConfirm={() => handleCancel(cancelId)}
        onCancel={() => setCancelId(null)}
      />

      <ConfirmModal
        open={!!confirmQuote}
        title="Chốt tài xế này?"
        description={
          confirmQuote
            ? `Bạn chọn ${confirmQuote.quote.tenTaiXe} với giá ${formatVND(confirmQuote.quote.giaBao)}. Các báo giá khác sẽ không còn hiệu lực.`
            : ''
        }
        confirmLabel="Xác nhận chốt"
        onConfirm={handleChoose}
        onCancel={() => setConfirmQuote(null)}
      />
    </div>
  );
}
