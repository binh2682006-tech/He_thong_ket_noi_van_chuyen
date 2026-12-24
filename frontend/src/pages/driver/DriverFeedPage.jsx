import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { banTinApi } from '../../api/banTinApi';
import { baiDangApi } from '../../api/baiDangApi';
import { baoGiaApi } from '../../api/baoGiaApi';
import { chuyenApi } from '../../api/chuyenApi';
import { fetchDrivingRoute, parseCoord } from '../../utils/geocoding';
import { estimatePrice, formatVND } from '../../utils/pricing';
import ConfirmModal from '../../components/UI/ConfirmModal';

const QUOTE_LABEL = {
  'Còn hiệu lực': 'Còn hiệu lực',
  'Được chọn': 'Được chọn',
  'Hết hạn': 'Bị từ chối',
  'Rút lại': 'Đã rút',
};

const QUOTE_STYLE = {
  'Còn hiệu lực': 'bg-emerald-100 text-emerald-800',
  'Được chọn': 'bg-sky-100 text-sky-800',
  'Hết hạn': 'bg-red-100 text-red-700',
  'Rút lại': 'bg-slate-200 text-slate-600',
};

const QUOTE_FILTERS = [
  { label: 'Tất cả', value: 'Tất cả' },
  { label: 'Còn hiệu lực', value: 'Còn hiệu lực' },
  { label: 'Được chọn', value: 'Được chọn' },
  { label: 'Bị từ chối', value: 'Hết hạn' },
  { label: 'Đã rút', value: 'Rút lại' },
];

const formatWeight = (kg) => (Number(kg) >= 1000 ? `${(Number(kg) / 1000).toFixed(2)} Tấn` : `${kg} kg`);
const pad2 = (n) => String(n).padStart(2, '0');
const formatDeadline = (value) => {
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return '';
  return `${pad2(d.getHours())}:${pad2(d.getMinutes())} ${pad2(d.getDate())}/${pad2(d.getMonth() + 1)}`;
};
const toLocalInput = (date) => {
  const pad = (n) => String(n).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
};
const minDateTime = (plusMinutes = 10) => toLocalInput(new Date(Date.now() + plusMinutes * 60 * 1000));

export default function DriverFeedPage() {
  const [tab, setTab] = useState('feed');
  const [items, setItems] = useState([]);
  const [myQuotes, setMyQuotes] = useState([]);
  const [myQuoteLoading, setMyQuoteLoading] = useState(false);
  const [quoteFilter, setQuoteFilter] = useState('Tất cả');
  const [showClosedQuotes, setShowClosedQuotes] = useState(false);
  const [loaiXes, setLoaiXes] = useState([]);
  const [loaiHangs, setLoaiHangs] = useState([]);
  const [filters, setFilters] = useState({ tuKhoa: '', maLoaiXe: '', maLoaiHang: '', giaoNhanh: false });
  const [err, setErr] = useState('');
  const [msg, setMsg] = useState('');
  const [quoteFor, setQuoteFor] = useState(null);
  const [qForm, setQForm] = useState({ bienSo: '', giaBao: '', tgLayDuKien: '', tgGiaoDuKien: '', ghiChu: '' });
  const [qErr, setQErr] = useState('');
  const [qKm, setQKm] = useState(null);
  const [saving, setSaving] = useState(false);
  const [pendingConfirm, setPendingConfirm] = useState(null);
  const [activeTrip, setActiveTrip] = useState(null);

  const loadActiveTrip = () => {
    chuyenApi.getActiveTrip().then((res) => setActiveTrip(res || null)).catch(() => setActiveTrip(null));
  };

  const loadFeed = async () => {
    setErr('');
    try {
      const params = {};
      if (filters.tuKhoa.trim()) params.tuKhoa = filters.tuKhoa.trim();
      if (filters.maLoaiXe) params.maLoaiXe = Number(filters.maLoaiXe);
      if (filters.maLoaiHang) params.maLoaiHang = Number(filters.maLoaiHang);
      if (filters.giaoNhanh) params.giaoNhanh = true;
      const res = await banTinApi.getFeed(params);
      setItems(res || []);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không tải được bản tin đơn hàng');
    }
  };

  const loadMyQuotes = async () => {
    setMyQuoteLoading(true);
    try {
      const res = await baoGiaApi.getMyQuotes();
      setMyQuotes(res || []);
    } catch {
      setMyQuotes([]);
    } finally {
      setMyQuoteLoading(false);
    }
  };

  useEffect(() => {
    Promise.all([baiDangApi.getLoaiXe(), baiDangApi.getLoaiHang()])
      .then(([lx, lh]) => {
        setLoaiXes(lx || []);
        setLoaiHangs(lh || []);
      })
      .catch(() => {});
    loadFeed();
    loadMyQuotes();
    loadActiveTrip();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleWithdraw = async (q) => {
    try {
      await baoGiaApi.withdrawQuote(q.maBG);
      setMsg(`Đã rút báo giá cho đơn #${q.maBD}.`);
      await Promise.all([loadFeed(), loadMyQuotes()]);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không rút được báo giá');
    }
  };

  const isClosedQuote = (q) =>
    q.trangThaiBaiDang === 'Hoàn thành' ||
    q.trangThaiBaiDang === 'Đã hủy' ||
    q.trangThaiBaiDang === 'Từ chối' ||
    q.daHuyChuyen === true ||
    q.thuTuChuyen === 5;
  const scopedMyQuotes = showClosedQuotes
    ? myQuotes.filter(isClosedQuote)
    : myQuotes.filter((q) => !isClosedQuote(q));
  const filteredMyQuotes =
    quoteFilter === 'Tất cả' ? scopedMyQuotes : scopedMyQuotes.filter((q) => q.trangThai === quoteFilter);
  const quotedPostIds = new Set(myQuotes.map((q) => q.maBD));
  const activeQuoteOf = (maBD) => myQuotes.find((q) => q.maBD === maBD && q.trangThai === 'Còn hiệu lực');

  const openQuote = (post) => {
    setQuoteFor(post);
    setQErr('');
    setQKm(null);
    const p1 = parseCoord(post.toaDoLay);
    const p2 = parseCoord(post.toaDoGiao);
    if (p1 && p2) fetchDrivingRoute(p1, p2).then((r) => setQKm(r?.distanceKm ?? null));
    const defaultPick = minDateTime(15);
    const defaultDrop = minDateTime(post.giaoNhanh ? 75 : 135);
    setQForm({
      bienSo: post.xePhuHop?.[0]?.bienSo || '',
      giaBao: post.giaMongMuon ? String(post.giaMongMuon) : '',
      tgLayDuKien: defaultPick,
      tgGiaoDuKien: defaultDrop,
      ghiChu: '',
    });
  };

  const handleQuote = async (e) => {
    e.preventDefault();
    const errors = [];
    if (!qForm.bienSo) errors.push('Vui lòng chọn xe');
    const gia = Number(qForm.giaBao);
    if (!Number.isFinite(gia) || gia < 1000) errors.push('Giá báo tối thiểu 1.000 đ');
    if (gia > 100000000) errors.push('Giá báo tối đa 100.000.000 đ');
    if (qPrice && (gia < qPrice.giaMin || gia > qPrice.giaMax)) {
      errors.push(`Giá phải nằm trong khung hợp lệ ${formatVND(qPrice.giaMin)} – ${formatVND(qPrice.giaMax)}`);
    }
    if (!qForm.tgLayDuKien || new Date(qForm.tgLayDuKien).getTime() <= Date.now()) {
      errors.push('Thời gian lấy dự kiến phải ở tương lai');
    }
    if (!qForm.tgGiaoDuKien || new Date(qForm.tgGiaoDuKien) <= new Date(qForm.tgLayDuKien)) {
      errors.push('Thời gian giao phải sau thời gian lấy');
    } else if (
      quoteFor.giaoNhanh &&
      new Date(qForm.tgGiaoDuKien).getTime() - new Date(qForm.tgLayDuKien).getTime() > 60 * 60 * 1000
    ) {
      errors.push('Đơn Giao nhanh 1h yêu cầu thời gian giao không quá 60 phút kể từ thời gian lấy');
    }
    if (errors.length) {
      setQErr(errors[0]);
      return;
    }
    setSaving(true);
    setQErr('');
    try {
      await baoGiaApi.createQuote({
        maBD: quoteFor.maBD,
        bienSo: qForm.bienSo,
        giaBao: gia,
        tgLayDuKien: qForm.tgLayDuKien,
        tgGiaoDuKien: qForm.tgGiaoDuKien,
        ghiChu: qForm.ghiChu,
      });
      setQuoteFor(null);
      setMsg(`Đã gửi báo giá cho đơn #${quoteFor.maBD}.`);
      await Promise.all([loadFeed(), loadMyQuotes()]);
    } catch (error) {
      setQErr(error.response?.data?.message || 'Lỗi gửi báo giá');
    } finally {
      setSaving(false);
    }
  };

  const qPrice = quoteFor
    ? estimatePrice({
        tenLoaiXe: quoteFor.tenLoaiXe,
        distanceKm: qKm,
        khoiLuongKg: quoteFor.khoiLuongKg,
        giaoNhanh: quoteFor.giaoNhanh,
        phiGiaoNhanh: quoteFor.phiDichVuThem,
      })
    : null;

  const handleQuickAccept = async (post) => {
    if (!post.giaMongMuon) return;
    const bienSo = post.xePhuHop?.[0]?.bienSo;
    if (!bienSo) return setErr('Không có xe phù hợp để nhận đơn');
    try {
      await baoGiaApi.quickAccept({ maBD: post.maBD, bienSo });
      setMsg(`Đã nhận đơn #${post.maBD}.`);
      await Promise.all([loadFeed(), loadMyQuotes()]);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không nhận đơn nhanh được');
    }
  };

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Bản tin đơn hàng</h1>
          <p className="text-sm text-slate-500">Đơn hàng trong tải trọng xe của bạn, sắp mới nhất trước.</p>
        </div>
        <div className="flex rounded-xl bg-slate-100 p-1 text-sm font-semibold">
          <button
            type="button"
            onClick={() => setTab('feed')}
            className={`px-4 py-2 rounded-lg transition ${tab === 'feed' ? 'bg-white text-brand-dark shadow-sm' : 'text-slate-600'}`}
          >
            Đơn phù hợp ({items.length})
          </button>
          <button
            type="button"
            onClick={() => {
              setTab('quoted');
              loadMyQuotes();
            }}
            className={`px-4 py-2 rounded-lg transition ${tab === 'quoted' ? 'bg-white text-brand-dark shadow-sm' : 'text-slate-600'}`}
          >
            Đơn đã báo giá ({myQuotes.length})
          </button>
        </div>
      </div>

      {tab === 'quoted' && (
        <div className="space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex flex-wrap gap-2">
              {QUOTE_FILTERS.map((f) => (
                <button
                  key={f.value}
                  type="button"
                  onClick={() => setQuoteFilter(f.value)}
                  className={`px-3 py-1.5 rounded-lg text-xs font-semibold border ${
                    quoteFilter === f.value ? 'bg-brand text-white border-brand' : 'bg-white text-slate-600 border-slate-200'
                  }`}
                >
                  {f.label} ({f.value === 'Tất cả' ? scopedMyQuotes.length : scopedMyQuotes.filter((q) => q.trangThai === f.value).length})
                </button>
              ))}
            </div>
            <button
              type="button"
              onClick={() => {
                setShowClosedQuotes((v) => !v);
                setQuoteFilter('Tất cả');
              }}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold border ${
                showClosedQuotes ? 'bg-slate-800 text-white border-slate-800' : 'bg-white text-slate-600 border-slate-200'
              }`}
            >
              {showClosedQuotes
                ? `Đang xem lịch sử đã xong/hủy (${myQuotes.filter(isClosedQuote).length}) — Quay lại đơn đang mở`
                : `Xem lịch sử đã xong / đã hủy (${myQuotes.filter(isClosedQuote).length})`}
            </button>
          </div>
          {myQuoteLoading && <div className="p-6 text-sm text-slate-500">Đang tải...</div>}
          {!myQuoteLoading && filteredMyQuotes.length === 0 && (
            <div className="bg-white rounded-2xl border border-slate-200 p-8 text-center text-sm text-slate-500">
              Không có báo giá nào ở trạng thái này.
            </div>
          )}
          {filteredMyQuotes.map((q) => (
            <div key={q.maBG} className="bg-white rounded-2xl border border-slate-200 p-4 space-y-2">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="font-semibold text-slate-900">#{q.maBD} — {q.tieuDe}</div>
                <span className={`text-xs px-2 py-0.5 rounded-full font-semibold ${QUOTE_STYLE[q.trangThai] || 'bg-slate-100 text-slate-700'}`}>
                  {QUOTE_LABEL[q.trangThai] || q.trangThai}
                </span>
              </div>
              <div className="text-sm text-slate-600">{q.diemLay} → {q.diemGiao}</div>
              <div className="text-xs text-slate-500">
                {q.khoiLuongKg} kg • {q.tenLoaiXe} • {q.bienSo} • Khách: {q.tenKH}
              </div>
              <div className="text-xs text-slate-500">Hiệu lực đến: {q.hieuLucDen ? new Date(q.hieuLucDen).toLocaleString('vi-VN') : '-'}</div>
              <div className="flex flex-wrap items-center justify-between gap-2 pt-1">
                <div>
                  <div className="text-[11px] uppercase text-slate-400">Giá bạn đã báo</div>
                  <div className="text-lg font-bold text-brand-dark">{formatVND(q.giaBao)}</div>
                </div>
                <div className="flex flex-wrap gap-2">
                  <Link
                    to={`/chat?maBD=${q.maBD}&maBG=${q.maBG}&doiTacId=${q.maKH}`}
                    className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg text-xs font-semibold"
                  >
                    Chat
                  </Link>
                  {q.maChuyen && (
                    <Link to={`/trips?maChuyen=${q.maChuyen}`} className="px-3 py-1.5 bg-brand-soft text-brand-dark rounded-lg text-xs font-semibold">
                      Theo dõi chuyến
                    </Link>
                  )}
                  <Link to={`/quotes?maBD=${q.maBD}`} className="px-3 py-1.5 bg-brand-soft text-brand-dark rounded-lg text-xs font-semibold">
                    Xem đơn
                  </Link>
                  {q.trangThai === 'Còn hiệu lực' && (
                    <button
                      type="button"
                      onClick={() =>
                        setPendingConfirm({
                          title: `Rút lại báo giá cho đơn #${q.maBD}?`,
                          description: 'Báo giá sẽ không còn hiệu lực với đơn hàng này.',
                          confirmLabel: 'Rút lại',
                          danger: true,
                          run: () => handleWithdraw(q),
                        })
                      }
                      className="px-3 py-1.5 bg-red-50 text-red-600 rounded-lg text-xs font-semibold"
                    >
                      Rút lại báo giá
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      <div className={`${tab === 'feed' ? 'grid' : 'hidden'} bg-white p-4 rounded-2xl border border-slate-200 grid-cols-1 md:grid-cols-5 gap-2 items-center`}>
        <input
          aria-label="Tìm đơn hàng theo từ khóa hoặc khu vực"
          placeholder="Từ khóa / khu vực (Quận 5...)"
          value={filters.tuKhoa}
          onChange={(e) => setFilters({ ...filters, tuKhoa: e.target.value })}
          className="border rounded-lg px-3 py-2 text-sm md:col-span-2"
        />
        <select
          value={filters.maLoaiXe}
          onChange={(e) => setFilters({ ...filters, maLoaiXe: e.target.value })}
          className="border rounded-lg px-3 py-2 text-sm"
        >
          <option value="">Mọi loại xe</option>
          {loaiXes.map((x) => (
            <option key={x.maLoaiXe} value={x.maLoaiXe}>{x.tenLoaiXe}</option>
          ))}
        </select>
        <select
          value={filters.maLoaiHang}
          onChange={(e) => setFilters({ ...filters, maLoaiHang: e.target.value })}
          className="border rounded-lg px-3 py-2 text-sm"
        >
          <option value="">Mọi loại hàng</option>
          {loaiHangs.map((h) => (
            <option key={h.maLoaiHang} value={h.maLoaiHang}>{h.tenLoaiHang}</option>
          ))}
        </select>
        <div className="flex items-center gap-2">
          <label className="flex items-center gap-1.5 text-sm">
            <input
              type="checkbox"
              checked={filters.giaoNhanh}
              onChange={(e) => setFilters({ ...filters, giaoNhanh: e.target.checked })}
            />
            Giao nhanh
          </label>
          <button onClick={loadFeed} className="flex-1 px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold">
            Lọc
          </button>
        </div>
      </div>

      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-xl text-sm">{msg}</div>}
      {activeTrip?.dangBan && (
        <div className="p-4 bg-amber-50 border border-amber-300 rounded-2xl flex flex-wrap items-center justify-between gap-3 text-sm text-amber-900">
          <div>
            <b>Bạn đang thực hiện Chuyến #{activeTrip.maChuyen}</b> ({activeTrip.trangThai}) — {activeTrip.tieuDe}.
            <div className="text-xs text-amber-800 mt-0.5">
              Mỗi tài xế chỉ thực hiện tối đa 1 chuyến tại 1 thời điểm. Hãy hoàn tất giao hàng (bước 4) trước khi gửi báo giá hoặc nhận đơn mới.
            </div>
          </div>
          <Link
            to={`/trips?maChuyen=${activeTrip.maChuyen}`}
            className="px-3.5 py-2 bg-brand hover:bg-brand-dark text-white rounded-xl text-xs font-semibold shrink-0"
          >
            Đi tới chuyến đang chạy →
          </Link>
        </div>
      )}
      {err && (
        <div className="p-4 bg-amber-50 border border-amber-200 rounded-xl text-sm text-amber-800">
          {err}{' '}
          <Link to="/driver/profile" className="underline font-semibold">
            Cập nhật hồ sơ tài xế
          </Link>
        </div>
      )}

      <div className={`${tab === 'feed' ? 'grid' : 'hidden'} grid-cols-1 md:grid-cols-2 gap-4`}>
        {items.map((p) => (
          <div key={p.maBD} className="bg-white rounded-2xl border border-slate-200 p-4 space-y-3 shadow-sm">
            <div className="flex justify-between items-start gap-2">
              <div className="font-bold text-slate-900">
                #{p.maBD} — {p.tieuDe}
              </div>
              <div className="flex flex-wrap gap-1 justify-end shrink-0">
                {(p.daBaoGia || quotedPostIds.has(p.maBD)) && (
                  <span className="text-xs bg-brand-soft text-brand-dark px-2 py-0.5 rounded-full font-semibold">
                    Đã báo giá{p.giaDaBao ? `: ${formatVND(p.giaDaBao)}` : ''}
                    {p.trangThaiBaoGiaCuaToi ? ` (${QUOTE_LABEL[p.trangThaiBaoGiaCuaToi] || p.trangThaiBaoGiaCuaToi})` : ''}
                  </span>
                )}
                {p.giaoNhanh && (
                  <span className="text-xs bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full font-semibold">
                    Giao nhanh 1h{p.phiDichVuThem > 0 ? ` (+${formatVND(p.phiDichVuThem)})` : ''}
                  </span>
                )}
                {p.hanTuHuy && (
                  <span
                    className={`text-xs px-2 py-0.5 rounded-full font-semibold ${
                      (new Date(p.hanTuHuy).getTime() - Date.now()) / 60000 < 15
                        ? 'bg-red-100 text-red-700'
                        : 'bg-orange-100 text-orange-700'
                    }`}
                  >
                    Tự hủy lúc {formatDeadline(p.hanTuHuy)}
                  </span>
                )}
              </div>
            </div>

            <div className="text-sm space-y-2">
              <div className="flex items-start gap-2">
                <span className="w-2.5 h-2.5 rounded-full bg-brand mt-1.5 shrink-0" />
                <span className="text-slate-700">{p.diemLay}</span>
              </div>
              <div className="ml-[4px] h-3 border-l border-dashed border-slate-300" />
              <div className="flex items-start gap-2">
                <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 mt-1.5 shrink-0" />
                <span className="text-slate-700">{p.diemGiao}</span>
              </div>
            </div>

            <div className="flex flex-wrap gap-2 text-xs text-slate-600">
              <span className="px-2 py-0.5 rounded-full bg-slate-100">{formatWeight(p.khoiLuongKg)}</span>
              <span className="px-2 py-0.5 rounded-full bg-slate-100">{p.tenLoaiXe}</span>
              <span className="px-2 py-0.5 rounded-full bg-slate-100">{p.tenLoaiHang}</span>
            </div>

            <div className="flex items-center justify-between gap-2 pt-1">
              <div>
                <div className="text-[11px] uppercase text-slate-400">Giá mong muốn</div>
                <div className="text-lg font-bold text-brand-dark">
                  {p.giaMongMuon ? `${Number(p.giaMongMuon).toLocaleString()} đ` : 'Thương lượng'}
                </div>
              </div>
              <div className="flex gap-2">
                <Link to={`/quotes?maBD=${p.maBD}`} className="px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg text-xs font-semibold">
                  Xem báo giá
                </Link>
                {p.giaMongMuon && (
                  <button
                    disabled={!!activeTrip?.dangBan}
                    onClick={() =>
                      setPendingConfirm({
                        title: `Nhận đơn #${p.maBD}?`,
                        description: `Giá ${Number(p.giaMongMuon).toLocaleString()} đ. Bạn sẽ gửi báo giá ngay cho đơn này.`,
                        confirmLabel: 'Nhận đơn',
                        run: () => handleQuickAccept(p),
                      })
                    }
                    className="px-3 py-1.5 bg-emerald-600 text-white rounded-lg text-xs font-semibold disabled:opacity-40 disabled:cursor-not-allowed"
                  >
                    Nhận ngay
                  </button>
                )}
                {activeQuoteOf(p.maBD) ? (
                  <Link to={`/quotes?maBD=${p.maBD}`} className="px-3 py-1.5 bg-brand-soft text-brand-dark rounded-lg text-xs font-semibold">
                    Đã báo giá
                  </Link>
                ) : (
                  <button
                    disabled={!!activeTrip?.dangBan}
                    onClick={() => openQuote(p)}
                    className="px-3 py-1.5 bg-brand hover:bg-brand-dark text-white rounded-lg text-xs font-semibold disabled:opacity-40 disabled:cursor-not-allowed"
                  >
                    Gửi báo giá
                  </button>
                )}
              </div>
            </div>
          </div>
        ))}
        {!err && items.length === 0 && (
          <div className="col-span-full text-center py-10 text-slate-400 bg-white rounded-2xl border">
            Hiện chưa có đơn hàng phù hợp với loại xe, tải trọng và các xe đủ giấy tờ đã duyệt của bạn.
          </div>
        )}
      </div>

      {quoteFor && (
        <div className="fixed inset-0 z-50 bg-black/40 flex items-center justify-center p-4" onClick={() => setQuoteFor(null)}>
          <form
            onClick={(e) => e.stopPropagation()}
            onSubmit={handleQuote}
            className="w-full max-w-md bg-white rounded-2xl p-5 space-y-3"
          >
            <div className="flex items-start justify-between">
              <div>
                <div className="font-bold text-slate-900">Gửi báo giá</div>
                <div className="text-xs text-slate-500">Đơn #{quoteFor.maBD} — {quoteFor.tieuDe}</div>
              </div>
              <button type="button" onClick={() => setQuoteFor(null)} className="text-slate-400 hover:text-slate-700">✕</button>
            </div>
            {qErr && <div className="p-2 text-xs bg-red-50 text-red-700 rounded-lg">{qErr}</div>}
            <select
              value={qForm.bienSo}
              onChange={(e) => setQForm({ ...qForm, bienSo: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            >
              <option value="">-- Chọn xe --</option>
              {(quoteFor.xePhuHop || []).map((x) => (
                <option key={x.bienSo} value={x.bienSo}>
                  {x.bienSo} ({x.tenLoaiXe} — {formatWeight(x.taiTrongKg)})
                </option>
              ))}
            </select>
            <input
              required
              type="number"
              min="1000"
              max="100000000"
              step="1000"
              placeholder="Giá báo (đ)"
              value={qForm.giaBao}
              onChange={(e) => setQForm({ ...qForm, giaBao: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            />
            {qPrice && (
              <div className="rounded-lg bg-slate-50 border border-slate-200 p-2 text-xs space-y-1">
                <div className="text-slate-700">
                  Khung giá tham khảo: <b className="text-brand-dark">{formatVND(qPrice.giaMin)} – {formatVND(qPrice.giaMax)}</b>
                  {' '}(đề xuất {formatVND(qPrice.giaDeXuat)})
                </div>
                <div className="text-slate-500">
                  {quoteFor.tenLoaiXe} • {qPrice.distanceKm} km • {quoteFor.khoiLuongKg} kg
                </div>
                <button
                  type="button"
                  onClick={() => setQForm({ ...qForm, giaBao: String(qPrice.giaDeXuat) })}
                  className="px-2 py-1 rounded-md bg-brand hover:bg-brand-dark text-white font-semibold"
                >
                  Dùng giá đề xuất
                </button>
              </div>
            )}
            {quoteFor.giaoNhanh && (
              <div className="p-2.5 rounded-lg bg-amber-50 border border-amber-200 text-xs text-amber-900">
                <b>Cam kết Giao nhanh 1h{quoteFor.phiDichVuThem > 0 ? ` (+${formatVND(quoteFor.phiDichVuThem)})` : ''}:</b> Thời gian giao dự kiến bắt buộc <b>≤ 60 phút</b> tính từ thời gian lấy hàng.
              </div>
            )}
            <div className="grid grid-cols-2 gap-2">
              <input
                required
                type="datetime-local"
                min={minDateTime()}
                value={qForm.tgLayDuKien}
                onChange={(e) => {
                  const val = e.target.value;
                  if (quoteFor.giaoNhanh && val) {
                    const maxDrop = toLocalInput(new Date(new Date(val).getTime() + 60 * 60 * 1000));
                    setQForm({ ...qForm, tgLayDuKien: val, tgGiaoDuKien: maxDrop });
                  } else {
                    setQForm({ ...qForm, tgLayDuKien: val });
                  }
                }}
                className="border rounded-lg px-3 py-2 text-sm"
                title="Thời gian lấy dự kiến"
              />
              <input
                required
                type="datetime-local"
                min={qForm.tgLayDuKien || minDateTime()}
                max={
                  quoteFor.giaoNhanh && qForm.tgLayDuKien
                    ? toLocalInput(new Date(new Date(qForm.tgLayDuKien).getTime() + 60 * 60 * 1000))
                    : undefined
                }
                value={qForm.tgGiaoDuKien}
                onChange={(e) => setQForm({ ...qForm, tgGiaoDuKien: e.target.value })}
                className="border rounded-lg px-3 py-2 text-sm"
                title="Thời gian giao dự kiến"
              />
            </div>
            <input
              placeholder="Ghi chú (không bắt buộc)"
              value={qForm.ghiChu}
              onChange={(e) => setQForm({ ...qForm, ghiChu: e.target.value })}
              className="w-full border rounded-lg px-3 py-2 text-sm"
            />
            <div className="flex gap-2 pt-1">
              <button type="button" onClick={() => setQuoteFor(null)} className="flex-1 py-2 border rounded-lg text-sm font-semibold">
                Hủy
              </button>
              <button disabled={saving} className="flex-1 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold disabled:opacity-50">
                {saving ? 'Đang gửi...' : 'Gửi báo giá'}
              </button>
            </div>
          </form>
        </div>
      )}

      <ConfirmModal
        open={!!pendingConfirm}
        title={pendingConfirm?.title || 'Xác nhận'}
        description={pendingConfirm?.description || ''}
        confirmLabel={pendingConfirm?.confirmLabel || 'Xác nhận'}
        danger={!!pendingConfirm?.danger}
        onConfirm={() => {
          const run = pendingConfirm?.run;
          setPendingConfirm(null);
          run?.();
        }}
        onCancel={() => setPendingConfirm(null)}
      />
    </div>
  );
}
