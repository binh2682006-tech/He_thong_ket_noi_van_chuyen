import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { baiDangApi } from '../../api/baiDangApi';
import { baoGiaApi } from '../../api/baoGiaApi';
import { formatVND } from '../../utils/pricing';
import { formatDateTime } from '../../utils/format';
import ConfirmModal from '../../components/UI/ConfirmModal';

const POST_TABS = [
  {
    id: 'waiting',
    label: 'Đang đợi',
    statuses: ['Đã duyệt', 'Chờ duyệt', 'Đã chọn tài xế'],
    empty: 'Hiện chưa có đơn hàng nào đang đợi.',
  },
  {
    id: 'completed',
    label: 'Đã hoàn thành',
    statuses: ['Hoàn thành'],
    empty: 'Chưa có đơn hàng nào hoàn thành.',
  },
  {
    id: 'cancelled',
    label: 'Đã hủy',
    statuses: ['Đã hủy', 'Từ chối'],
    empty: 'Chưa có đơn hàng nào bị hủy.',
  },
];

const WAITING_SUB_FILTERS = [
  { id: 'all', label: 'Tất cả đang đợi' },
  { id: 'noQuote', label: 'Đang chờ báo giá' },
  { id: 'hasQuote', label: 'Đã có báo giá chờ chốt' },
  { id: 'chosen', label: 'Đã chọn tài xế' },
];

const POST_STATUS_STYLE = {
  'Chờ duyệt': 'bg-amber-100 text-amber-800',
  'Đã duyệt': 'bg-emerald-100 text-emerald-800',
  'Đã chọn tài xế': 'bg-sky-100 text-sky-800',
  'Hoàn thành': 'bg-slate-200 text-slate-700',
  'Đã hủy': 'bg-red-100 text-red-700',
  'Từ chối': 'bg-red-100 text-red-700',
};

const QUOTE_STATUS_STYLE = {
  'Còn hiệu lực': 'bg-emerald-100 text-emerald-800',
  'Được chọn': 'bg-sky-100 text-sky-800',
  'Hết hạn': 'bg-slate-200 text-slate-600',
  'Rút lại': 'bg-red-100 text-red-700',
};

const pad2 = (n) => String(n).padStart(2, '0');
const formatDeadline = (value) => {
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return '';
  return `${pad2(d.getHours())}:${pad2(d.getMinutes())} ${pad2(d.getDate())}/${pad2(d.getMonth() + 1)}`;
};
const minutesUntil = (value) => (new Date(value).getTime() - Date.now()) / 60000;

const QUOTE_SORT_OPTIONS = [
  { id: 'price-asc', label: 'Giá thấp nhất' },
  { id: 'rating-desc', label: '★ Sao cao nhất' },
  { id: 'price-desc', label: 'Giá cao nhất' },
  { id: 'date-asc', label: 'Lấy sớm nhất' },
];

const QUOTE_STAR_FILTERS = [
  { val: 0, label: 'Tất cả' },
  { val: 4.5, label: '≥ 4.5★' },
  { val: 4, label: '≥ 4★' },
  { val: 3, label: '≥ 3★' },
];

export default function CustomerMyPostsPage() {
  const navigate = useNavigate();
  const [posts, setPosts] = useState([]);
  const [quotesByPost, setQuotesByPost] = useState({});
  const [activeTab, setActiveTab] = useState('waiting');
  const [waitingFilter, setWaitingFilter] = useState('all');
  const [keyword, setKeyword] = useState('');
  const [openId, setOpenId] = useState(null);
  const [quoteSortByPost, setQuoteSortByPost] = useState({});
  const [quoteMinStarByPost, setQuoteMinStarByPost] = useState({});
  const [quoteViewByPost, setQuoteViewByPost] = useState({});
  const [loading, setLoading] = useState(true);
  const [loadingQuotes, setLoadingQuotes] = useState(false);
  const [confirmQuote, setConfirmQuote] = useState(null);
  const [cancelId, setCancelId] = useState(null);
  const [cancelling, setCancelling] = useState(false);
  const [boostInputs, setBoostInputs] = useState({});
  const [boostingId, setBoostingId] = useState(null);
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

  const handleBoost = async (p, rawGia) => {
    setErr('');
    setMsg('');
    const gia = Number(rawGia);
    if (!Number.isFinite(gia) || gia <= 0) {
      setErr('Vui lòng nhập giá mới hợp lệ');
      return;
    }
    if (p.giaMongMuon && gia <= Number(p.giaMongMuon)) {
      setErr(`Giá mới phải cao hơn giá hiện tại (${formatVND(p.giaMongMuon)})`);
      return;
    }
    if (p.giaMin && (gia < Number(p.giaMin) || (p.giaMax && gia > Number(p.giaMax)))) {
      setErr(`Giá phải nằm trong khung hợp lệ ${formatVND(p.giaMin)} – ${formatVND(p.giaMax)}`);
      return;
    }
    setBoostingId(p.maBD);
    try {
      await baiDangApi.boostPrice(p.maBD, gia);
      setMsg('Đã tăng giá mong muốn và đẩy đơn lên đầu bản tin tài xế!');
      setBoostInputs((prev) => ({ ...prev, [p.maBD]: '' }));
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Không tăng giá được');
    } finally {
      setBoostingId(null);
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
  const matchKeyword = (p) =>
    !kw || `${p.tieuDe} ${p.diemLay} ${p.diemGiao}`.toLowerCase().includes(kw);
  const tabOf = (status) => POST_TABS.find((t) => t.statuses.includes(status))?.id;
  const tabCount = (tabId) => posts.filter((p) => tabOf(p.trangThai) === tabId).length;
  const currentTab = POST_TABS.find((t) => t.id === activeTab) || POST_TABS[0];
  const waitingPosts = posts.filter((p) => tabOf(p.trangThai) === 'waiting' && matchKeyword(p));
  const matchWaitingSub = (p) => {
    if (waitingFilter === 'noQuote') return p.trangThai === 'Đã duyệt' && Number(p.soBaoGia || 0) === 0;
    if (waitingFilter === 'hasQuote') return p.trangThai === 'Đã duyệt' && Number(p.soBaoGia || 0) > 0;
    if (waitingFilter === 'chosen') return p.trangThai === 'Đã chọn tài xế';
    return true;
  };
  const filteredPosts =
    activeTab === 'waiting'
      ? waitingPosts.filter(matchWaitingSub)
      : posts.filter((p) => tabOf(p.trangThai) === activeTab && matchKeyword(p));
  const waitingSubCount = (subId) => {
    const id = subId;
    if (id === 'noQuote') return waitingPosts.filter((p) => p.trangThai === 'Đã duyệt' && Number(p.soBaoGia || 0) === 0).length;
    if (id === 'hasQuote') return waitingPosts.filter((p) => p.trangThai === 'Đã duyệt' && Number(p.soBaoGia || 0) > 0).length;
    if (id === 'chosen') return waitingPosts.filter((p) => p.trangThai === 'Đã chọn tài xế').length;
    return waitingPosts.length;
  };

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

      <div className="flex flex-wrap items-center gap-2 border-b border-slate-200">
        {POST_TABS.map((t) => (
          <button
            key={t.id}
            type="button"
            onClick={() => setActiveTab(t.id)}
            className={`px-4 py-2 text-sm font-semibold -mb-px border-b-2 ${
              activeTab === t.id
                ? 'border-brand text-brand-dark'
                : 'border-transparent text-slate-500 hover:text-slate-700'
            }`}
          >
            {t.label} ({tabCount(t.id)})
          </button>
        ))}
      </div>

      <div className="flex flex-wrap gap-2 items-center">
        <input
          aria-label="Tìm đơn đăng theo tiêu đề hoặc địa chỉ"
          placeholder="Tìm theo tiêu đề hoặc địa chỉ..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          className="border rounded-lg px-3 py-2 text-sm w-full sm:w-72"
        />
        {activeTab === 'waiting' &&
          WAITING_SUB_FILTERS.map((f) => (
            <button
              key={f.id}
              type="button"
              onClick={() => setWaitingFilter(f.id)}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold border ${
                waitingFilter === f.id ? 'bg-brand text-white border-brand' : 'bg-white text-slate-600 border-slate-200'
              }`}
            >
              {f.label} ({waitingSubCount(f.id)})
            </button>
          ))}
      </div>

      {loading && <div className="p-6 text-sm text-slate-500">Đang tải...</div>}

      {!loading && filteredPosts.length === 0 && (
        <div className="bg-white rounded-2xl border border-slate-200 p-8 text-center text-sm text-slate-500">
          {kw ? 'Không có đơn hàng nào phù hợp.' : currentTab.empty}
        </div>
      )}

      {filteredPosts.map((p) => {
        const quotes = quotesByPost[p.maBD] || [];
        const isOpen = openId === p.maBD;
        const canChoose = p.trangThai === 'Đã duyệt';
        const soBaoGia = Number(p.soBaoGia || 0);
        const tongBaoGia = Number(p.tongBaoGia || 0);
        const showBoostBanner = p.trangThai === 'Đã duyệt' && (p.daGoiYTangGia === true || p.canGoiYTangGia === true);
        const giaGoc = Number(p.giaMongMuon || p.giaDeXuat || 0);
        const clampGiaMax = (v) => (p.giaMax ? Math.min(v, Number(p.giaMax)) : v);
        const goiY10 = clampGiaMax(Math.round((giaGoc * 1.1) / 1000) * 1000);
        const goiY20 = clampGiaMax(Math.round((giaGoc * 1.2) / 1000) * 1000);
        const hanConLai = p.hanTuHuy ? minutesUntil(p.hanTuHuy) : null;
        const quoteSort = quoteSortByPost[p.maBD] || 'price-asc';
        const quoteMinStar = quoteMinStarByPost[p.maBD] || 0;
        const quoteView = quoteViewByPost[p.maBD] || 'active';
        const activeQs = quotes.filter((q) => q.trangThai === 'Còn hiệu lực' || q.trangThai === 'Được chọn');
        const sourceQs = quoteView === 'all' ? quotes : activeQs;
        const minPrice =
          activeQs.length > 0 ? Math.min(...activeQs.map((q) => Number(q.giaBao || 0))) : null;
        const ratedActive = activeQs.filter((q) => Number(q.soLuotDanhGia || 0) > 0);
        const maxRating =
          ratedActive.length > 0
            ? Math.max(...ratedActive.map((q) => Number(q.diemDanhGia || 0)))
            : null;
        const visibleQs = [...sourceQs]
          .filter((q) => (quoteMinStar === 0 ? true : Number(q.diemDanhGia || 0) >= quoteMinStar))
          .sort((a, b) => {
            if (quoteSort === 'rating-desc') {
              const diffStar = Number(b.diemDanhGia || 0) - Number(a.diemDanhGia || 0);
              if (diffStar !== 0) return diffStar;
              const diffCount = Number(b.soLuotDanhGia || 0) - Number(a.soLuotDanhGia || 0);
              if (diffCount !== 0) return diffCount;
              return Number(a.giaBao) - Number(b.giaBao);
            }
            if (quoteSort === 'price-asc') return Number(a.giaBao) - Number(b.giaBao);
            if (quoteSort === 'price-desc') return Number(b.giaBao) - Number(a.giaBao);
            if (quoteSort === 'date-asc') return new Date(a.tgLayDuKien) - new Date(b.tgLayDuKien);
            return 0;
          });
        const needChoosing = p.trangThai === 'Đã duyệt' && soBaoGia > 0;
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
                  {needChoosing && (
                    <span className="text-xs bg-amber-500 text-white px-2 py-0.5 rounded-full font-semibold">
                      Chờ bạn chọn tài xế • {soBaoGia} báo giá
                    </span>
                  )}
                  {soBaoGia > 0 && !needChoosing && (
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
                {p.trangThai === 'Đã duyệt' && p.hanTuHuy && (
                  <div className="pt-0.5">
                    <span
                      className={`text-[11px] px-2 py-0.5 rounded-full font-semibold ${
                        hanConLai !== null && hanConLai < 15 ? 'bg-red-100 text-red-700' : 'bg-orange-100 text-orange-700'
                      }`}
                    >
                      Tự hủy lúc {formatDeadline(p.hanTuHuy)}
                    </span>
                  </div>
                )}
              </div>
              <div className="flex flex-wrap gap-2">
                <button
                  type="button"
                  onClick={() => toggleOpen(p.maBD)}
                  className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${
                    isOpen
                      ? 'bg-slate-200 text-slate-800'
                      : soBaoGia > 0 || tongBaoGia > 0
                      ? 'bg-brand hover:bg-brand-dark text-white'
                      : 'bg-brand-soft text-brand-dark hover:bg-brand'
                  }`}
                >
                  {isOpen ? 'Thu gọn báo giá ▲' : `Xem báo giá (${soBaoGia || tongBaoGia})`}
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

            {showBoostBanner && (
              <div className="mx-4 mb-3 p-3 rounded-xl bg-amber-50 border border-amber-300 space-y-2">
                <div className="text-xs text-amber-900">
                  <b>Đơn đang chờ lâu chưa có tài xế chốt</b> — Gợi ý tăng giá để ưu tiên lên đầu bản tin tài xế
                  {p.hanTuHuy ? ` (Đơn sẽ tự hủy lúc ${formatDeadline(p.hanTuHuy)} nếu chưa có tài xế).` : '.'}
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    disabled={boostingId === p.maBD || goiY10 <= giaGoc}
                    onClick={() => handleBoost(p, goiY10)}
                    className="px-3 py-1.5 bg-amber-500 hover:bg-amber-600 text-white rounded-lg text-xs font-semibold disabled:opacity-40"
                  >
                    +10% ({formatVND(goiY10)})
                  </button>
                  <button
                    type="button"
                    disabled={boostingId === p.maBD || goiY20 <= giaGoc}
                    onClick={() => handleBoost(p, goiY20)}
                    className="px-3 py-1.5 bg-orange-500 hover:bg-orange-600 text-white rounded-lg text-xs font-semibold disabled:opacity-40"
                  >
                    +20% ({formatVND(goiY20)})
                  </button>
                  <input
                    type="number"
                    min="1000"
                    step="1000"
                    placeholder="Tự nhập giá mới (đ)"
                    value={boostInputs[p.maBD] ?? ''}
                    onChange={(e) => setBoostInputs((prev) => ({ ...prev, [p.maBD]: e.target.value }))}
                    className="border rounded-lg px-2.5 py-1.5 text-xs w-44 bg-white"
                  />
                  <button
                    type="button"
                    disabled={boostingId === p.maBD}
                    onClick={() => handleBoost(p, boostInputs[p.maBD])}
                    className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold disabled:opacity-40"
                  >
                    {boostingId === p.maBD ? 'Đang cập nhật...' : 'Cập nhật & Đẩy đơn'}
                  </button>
                </div>
                {p.giaMin && p.giaMax && (
                  <div className="text-[11px] text-amber-800">
                    Khung giá hợp lệ: {formatVND(p.giaMin)} – {formatVND(p.giaMax)}
                  </div>
                )}
              </div>
            )}

            {(p.trangThai === 'Đã hủy' || p.trangThai === 'Từ chối') && (
              <div className="mx-4 mb-3 p-3 rounded-xl bg-red-50 border border-red-200 text-xs text-red-700 flex flex-wrap items-center justify-between gap-2">
                <span>
                  <b>{p.trangThai === 'Từ chối' ? 'Lý do từ chối:' : 'Lý do hủy:'}</b>{' '}
                  {p.lyDoTuChoi || (p.trangThai === 'Từ chối' ? 'Bài đăng bị từ chối duyệt.' : 'Khách hàng tự hủy đơn.')}
                </span>
                <button
                  type="button"
                  onClick={() => navigate('/customer/posts', { state: { draft: p } })}
                  className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold"
                >
                  Đăng lại đơn tương tự
                </button>
              </div>
            )}

            {isOpen && (
              <div className="border-t border-slate-200 bg-slate-50/80 p-4 rounded-b-2xl space-y-3">
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div className="text-xs text-slate-600">
                    So sánh báo giá cho đơn <b>#{p.maBD} — {p.tieuDe}</b> • Giá mong muốn:{' '}
                    <b>{formatVND(p.giaMongMuon)}</b>
                  </div>
                  <div className="flex flex-wrap items-center gap-1.5">
                    <div className="flex gap-1">
                      <button
                        type="button"
                        onClick={() => setQuoteViewByPost((prev) => ({ ...prev, [p.maBD]: 'active' }))}
                        className={`px-2.5 py-1 rounded-lg text-[11px] font-semibold border ${
                          quoteView === 'active'
                            ? 'bg-brand text-white border-brand'
                            : 'bg-white text-slate-600 border-slate-200'
                        }`}
                      >
                        Đang hiệu lực
                      </button>
                      <button
                        type="button"
                        onClick={() => setQuoteViewByPost((prev) => ({ ...prev, [p.maBD]: 'all' }))}
                        className={`px-2.5 py-1 rounded-lg text-[11px] font-semibold border ${
                          quoteView === 'all'
                            ? 'bg-slate-700 text-white border-slate-700'
                            : 'bg-white text-slate-600 border-slate-200'
                        }`}
                      >
                        Tất cả (kể cả đã hết hạn/rút)
                      </button>
                    </div>
                    <button
                      type="button"
                      onClick={() => loadQuotes(p.maBD)}
                      disabled={loadingQuotes}
                      title="Làm mới báo giá"
                      aria-label="Làm mới báo giá"
                      className="w-7 h-7 inline-flex items-center justify-center rounded-lg bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 text-sm font-bold disabled:opacity-50"
                    >
                      ↻
                    </button>
                  </div>
                </div>

                <div className="flex flex-wrap items-center justify-between gap-2 text-xs bg-white p-2.5 rounded-xl border border-slate-200">
                  <div className="flex flex-wrap items-center gap-1.5">
                    <span className="text-slate-500 font-semibold">Sắp xếp:</span>
                    {QUOTE_SORT_OPTIONS.map((s) => (
                      <button
                        key={s.id}
                        type="button"
                        onClick={() => setQuoteSortByPost((prev) => ({ ...prev, [p.maBD]: s.id }))}
                        className={`px-2.5 py-1 rounded-lg border font-semibold ${
                          quoteSort === s.id
                            ? 'bg-brand text-white border-brand'
                            : 'bg-white text-slate-700 border-slate-200 hover:bg-slate-50'
                        }`}
                      >
                        {s.label}
                      </button>
                    ))}
                  </div>
                  <div className="flex flex-wrap items-center gap-1.5">
                    <span className="text-slate-500 font-semibold">Lọc sao:</span>
                    {QUOTE_STAR_FILTERS.map((f) => (
                      <button
                        key={f.val}
                        type="button"
                        onClick={() => setQuoteMinStarByPost((prev) => ({ ...prev, [p.maBD]: f.val }))}
                        className={`px-2.5 py-1 rounded-lg border font-semibold ${
                          quoteMinStar === f.val
                            ? 'bg-amber-500 text-white border-amber-500'
                            : 'bg-amber-50/60 text-amber-800 border-amber-200 hover:bg-amber-100'
                        }`}
                      >
                        {f.label}
                      </button>
                    ))}
                    <span className="text-slate-500">
                      ({visibleQs.length}/{sourceQs.length})
                    </span>
                  </div>
                </div>

                {loadingQuotes && quotes.length === 0 && <div className="text-sm text-slate-500">Đang tải báo giá...</div>}
                {!loadingQuotes && quotes.length === 0 && <div className="text-sm text-slate-500">Chưa có tài xế nào báo giá.</div>}
                {!loadingQuotes && quotes.length > 0 && visibleQs.length === 0 && (
                  <div className="bg-white rounded-xl border border-slate-200 p-6 text-center text-sm text-slate-500">
                    {sourceQs.length > 0
                      ? `Không có tài xế nào đạt mức ≥ ${quoteMinStar}★ trong đơn này.`
                      : 'Chưa có báo giá nào còn hiệu lực.'}
                  </div>
                )}
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {visibleQs.map((q) => {
                    const isActiveQuote = q.trangThai === 'Còn hiệu lực' || q.trangThai === 'Được chọn';
                    const hasRating = Number(q.soLuotDanhGia || 0) > 0;
                    const isCheapest =
                      q.trangThai === 'Còn hiệu lực' && minPrice !== null && Number(q.giaBao) === minPrice;
                    const isTopRated =
                      q.trangThai === 'Còn hiệu lực' &&
                      hasRating &&
                      maxRating !== null &&
                      Number(q.diemDanhGia) === maxRating;
                    const diff = Number(q.giaBao) - Number(p.giaMongMuon || 0);
                    return (
                      <div key={q.maBG} className="bg-white rounded-xl border border-slate-200 p-3 space-y-2 flex flex-col">
                        <div className="flex items-start justify-between gap-2">
                          <div className="space-y-1 min-w-0">
                            <div className="flex flex-wrap items-center gap-1.5">
                              <span className="font-semibold text-slate-900">{q.tenTaiXe}</span>
                              <span
                                className={`text-[11px] px-2 py-0.5 rounded-full font-semibold ${
                                  hasRating ? 'bg-amber-100 text-amber-800' : 'bg-slate-100 text-slate-500'
                                }`}
                              >
                                ★ {hasRating ? `${Number(q.diemDanhGia).toFixed(1)} (${q.soLuotDanhGia} đánh giá)` : 'Mới'}
                              </span>
                            </div>
                            <div className="flex flex-wrap items-center gap-1.5">
                              {isCheapest && (
                                <span className="text-[11px] px-2 py-0.5 rounded-full font-semibold bg-emerald-100 text-emerald-800">
                                  Rẻ nhất
                                </span>
                              )}
                              {isTopRated && (
                                <span className="text-[11px] px-2 py-0.5 rounded-full font-semibold bg-yellow-100 text-yellow-800">
                                  Sao cao nhất
                                </span>
                              )}
                              <span className={`text-[11px] px-2 py-0.5 rounded-full font-semibold ${QUOTE_STATUS_STYLE[q.trangThai] || 'bg-slate-100 text-slate-700'}`}>
                                {q.trangThai}
                              </span>
                            </div>
                          </div>
                          <div className="text-right shrink-0">
                            <div className="text-lg font-bold text-brand-dark">{formatVND(q.giaBao)}</div>
                            {p.giaMongMuon != null && Number.isFinite(diff) && diff !== 0 && (
                              <div className={`text-[11px] font-semibold ${diff < 0 ? 'text-emerald-600' : 'text-orange-600'}`}>
                                {diff > 0 ? '+' : ''}{formatVND(diff)}
                              </div>
                            )}
                          </div>
                        </div>
                        <div className="text-xs text-slate-500 space-y-0.5">
                          <div>{q.sdtTaiXe} • {q.bienSo} ({q.tenLoaiXe})</div>
                          <div>Lấy dự kiến {formatDateTime(q.tgLayDuKien)} • Giao dự kiến {formatDateTime(q.tgGiaoDuKien)}</div>
                          <div>Hiệu lực đến {formatDateTime(q.hieuLucDen)}</div>
                        </div>
                        {q.ghiChu && (
                          <div className="text-xs italic text-slate-600 bg-slate-50 rounded-lg px-2.5 py-1.5">“{q.ghiChu}”</div>
                        )}
                        <div className="flex flex-wrap gap-2 pt-1 mt-auto">
                          <Link
                            to={`/chat?maBD=${p.maBD}&maBG=${q.maBG}&doiTacId=${q.maTX}`}
                            className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg text-xs font-semibold"
                          >
                            Chat 1-1
                          </Link>
                          {isActiveQuote && canChoose && q.trangThai === 'Còn hiệu lực' && (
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
                    );
                  })}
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
