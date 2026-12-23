import { useEffect, useState } from 'react';
import { adminApi } from '../../api/adminApi';
import { useAuth } from '../../context/AuthContext';
import ConfirmModal from '../../components/UI/ConfirmModal';

export default function AdminOperationsPage() {
  const { user } = useAuth();
  const [tab, setTab] = useState('accounts');
  const [accounts, setAccounts] = useState([]);
  const [logs, setLogs] = useState([]);
  const [params, setParams] = useState([]);
  const [report, setReport] = useState(null);
  const [reconcile, setReconcile] = useState([]);
  const [penalties, setPenalties] = useState(null);
  const [penaltyTypeFilter, setPenaltyTypeFilter] = useState('');
  const [penaltySearch, setPenaltySearch] = useState('');
  const [withdrawals, setWithdrawals] = useState([]);
  const [withdrawFilter, setWithdrawFilter] = useState('Chờ xử lý');
  const [withdrawAction, setWithdrawAction] = useState(null);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [range, setRange] = useState({ tuNgay: '', denNgay: '' });
  const [lockFor, setLockFor] = useState(null);
  const [lyDoKhoa, setLyDoKhoa] = useState('');
  const [lockErr, setLockErr] = useState('');
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState('');
  const [unlockAcc, setUnlockAcc] = useState(null);

  const rangeParams = () => {
    const params = {};
    if (range.tuNgay) params.tuNgay = range.tuNgay;
    if (range.denNgay) params.denNgay = range.denNgay;
    return params;
  };

  const loadAll = async () => {
    const [aRes, lRes, pRes, rRes, dRes, penRes, wRes] = await Promise.allSettled([
      adminApi.getAccounts(),
      adminApi.getAuditLogs(),
      adminApi.getParams(),
      adminApi.getReport(rangeParams()),
      adminApi.getReconciliation(),
      adminApi.getPenalizedTrips(),
      adminApi.getWithdrawals(),
    ]);
    if (aRes.status === 'fulfilled') setAccounts(aRes.value || []);
    if (lRes.status === 'fulfilled') setLogs(lRes.value || []);
    if (pRes.status === 'fulfilled') setParams(pRes.value || []);
    if (rRes.status === 'fulfilled') setReport(rRes.value);
    if (dRes.status === 'fulfilled') setReconcile(dRes.value || []);
    if (penRes.status === 'fulfilled') {
      setPenalties(penRes.value || null);
    } else {
      setPenalties(null);
    }
    if (wRes.status === 'fulfilled') setWithdrawals(wRes.value || []);
  };

  const reloadReport = async () => {
    setErr('');
    try {
      const r = await adminApi.getReport(rangeParams());
      setReport(r);
      setMsg('Đã cập nhật báo cáo theo khoảng ngày.');
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi tải báo cáo');
    }
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const handleToggleLock = async (acc) => {
    if (acc.trangThai === 'Bị khóa') {
      setUnlockAcc(acc);
      return;
    }
    setLockFor(acc);
    setLyDoKhoa('');
    setLockErr('');
  };

  const confirmLock = async () => {
    if (!lockFor) return;
    if (lyDoKhoa.trim().length < 5) {
      setLockErr('Lý do khóa phải có ít nhất 5 ký tự');
      return;
    }
    try {
      await adminApi.toggleAccount(lockFor.maTK, { trangThai: 'Bị khóa', lyDoKhoa: lyDoKhoa.trim() });
      setMsg(`Đã khóa tài khoản #${lockFor.maTK} với lý do: ${lyDoKhoa.trim()}`);
      setLockFor(null);
      setLyDoKhoa('');
      await loadAll();
    } catch (error) {
      setLockErr(error.response?.data?.message || 'Lỗi khóa tài khoản');
    }
  };

  const filteredAccounts = accounts.filter((a) => {
    const kw = search.trim().toLowerCase();
    const matchKw =
      !kw ||
      (a.hoTen || '').toLowerCase().includes(kw) ||
      (a.email || '').toLowerCase().includes(kw) ||
      (a.sdt || '').toLowerCase().includes(kw);
    const matchRole = !roleFilter || a.vaiTro === roleFilter;
    return matchKw && matchRole;
  });

  const handleSaveParam = async (ts) => {
    try {
      await adminApi.updateParam({ maTS: ts.maTS, giaTri: Number(ts.giaTri), ghiChu: ts.ghiChu });
      setMsg(`Đã cập nhật tham số ${ts.maTS} = ${ts.giaTri}`);
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi lưu tham số');
    }
  };

  const handleExport = async (type) => {
    const blob = await adminApi.exportReport(type, rangeParams());
    const url = window.URL.createObjectURL(new Blob([blob]));
    const a = document.createElement('a');
    a.href = url;
    a.download = type === 'pdf' ? 'bao_cao_van_tai.pdf' : 'bao_cao_van_tai.xlsx';
    a.click();
  };

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Quản trị Hệ thống, Báo cáo & Tham số</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      <div className="flex flex-wrap gap-2">
        {[
          { id: 'accounts', label: 'Tài khoản & Nhật ký' },
          {
            id: 'withdrawals',
            label: `Duyệt rút tiền (${withdrawals.filter((w) => w.trangThai === 'Chờ xử lý').length} chờ)`,
          },
          { id: 'report', label: 'Báo cáo & Xuất Excel/PDF' },
          { id: 'penalties', label: `Chuyến bị phạt & Hoàn tiền (${penalties?.tongSoVuPhat || 0})` },
          { id: 'reconcile', label: 'Đối soát giao dịch' },
          { id: 'params', label: 'Tham số hệ thống (TS01–TS13)' },
        ].map((t) => (
          <button
            key={t.id}
            onClick={() => setTab(t.id)}
            className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === t.id ? 'bg-brand text-white' : 'bg-white border'}`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'accounts' && (
        <div className="space-y-4">
          <div className="bg-white rounded-xl border p-4 overflow-x-auto">
            <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
              <h2 className="font-semibold">Danh sách tài khoản ({filteredAccounts.length}/{accounts.length})</h2>
              <div className="flex flex-wrap gap-2">
                <input
                  aria-label="Tìm tài khoản theo tên, email hoặc số điện thoại"
                  placeholder="Tìm theo tên / email / SĐT"
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="border rounded-lg px-3 py-1.5 text-sm w-56"
                />
                <select
                  value={roleFilter}
                  onChange={(e) => setRoleFilter(e.target.value)}
                  className="border rounded-lg px-3 py-1.5 text-sm"
                >
                  <option value="">Mọi vai trò</option>
                  <option value="Admin">Admin</option>
                  <option value="Khách hàng">Khách hàng</option>
                  <option value="Tài xế">Tài xế</option>
                </select>
              </div>
            </div>
            <table className="w-full text-sm">
              <thead><tr className="bg-slate-100 text-left"><th className="p-2">ID</th><th className="p-2">Họ tên</th><th className="p-2">Vai trò</th><th className="p-2">Trạng thái</th><th className="p-2">Thao tác</th></tr></thead>
              <tbody>
                {filteredAccounts.map((a) => (
                  <tr key={a.maTK} className="border-t">
                    <td className="p-2">#{a.maTK}</td>
                    <td className="p-2">{a.hoTen} ({a.email})</td>
                    <td className="p-2">{a.vaiTro}</td>
                    <td className="p-2 font-semibold">{a.trangThai}</td>
                    <td className="p-2">
                      {a.vaiTro === 'Admin' || a.maTK === user?.maTK ? (
                        <span className="text-xs text-slate-400" title="Không được khóa tài khoản Admin">Không thể thao tác</span>
                      ) : (
                        <button onClick={() => handleToggleLock(a)} className="px-2.5 py-1 bg-slate-800 text-white rounded text-xs">
                          {a.trangThai === 'Hoạt động' ? 'Khóa' : 'Mở khóa'}
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="bg-white rounded-xl border p-4 overflow-x-auto">
            <h2 className="font-semibold mb-3">Nhật ký kiểm toán (NHATKY)</h2>
            <table className="w-full text-xs">
              <thead><tr className="bg-slate-100 text-left"><th className="p-2">Hành động</th><th className="p-2">Đối tượng</th><th className="p-2">Chi tiết</th><th className="p-2">Người thực hiện</th></tr></thead>
              <tbody>
                {logs.slice(0, 20).map((l) => (
                  <tr key={l.maNK} className="border-t">
                    <td className="p-2 font-semibold">{l.hanhDong}</td>
                    <td className="p-2">{l.doiTuong} #{l.maDoiTuong}</td>
                    <td className="p-2">{l.chiTiet}</td>
                    <td className="p-2">{l.nguoiThucHien}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'withdrawals' && (() => {
        const pendingList = withdrawals.filter((w) => w.trangThai === 'Chờ xử lý');
        const doneList = withdrawals.filter((w) => w.trangThai === 'Hoàn tất');
        const pendingSum = pendingList.reduce((acc, w) => acc + Number(w.soTien || 0), 0);
        const doneSum = doneList.reduce((acc, w) => acc + Number(w.soTien || 0), 0);
        const visibleWithdrawals = [...withdrawals]
          .filter((w) => (!withdrawFilter ? true : w.trangThai === withdrawFilter))
          .sort((a, b) => new Date(b.thoiGianYC) - new Date(a.thoiGianYC));

        return (
          <div className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              <div className="bg-amber-50 border border-amber-200 rounded-xl p-4">
                <div className="text-xs font-semibold text-amber-800">Lệnh chờ chuyển tiền</div>
                <div className="text-2xl font-bold text-amber-900 mt-1">{pendingList.length} lệnh</div>
                <div className="text-xs text-amber-700 mt-0.5">{pendingSum.toLocaleString('vi-VN')} đ</div>
              </div>
              <div className="bg-emerald-50 border border-emerald-200 rounded-xl p-4">
                <div className="text-xs font-semibold text-emerald-800">Đã chuyển hoàn tất</div>
                <div className="text-2xl font-bold text-emerald-900 mt-1">{doneList.length} lệnh</div>
                <div className="text-xs text-emerald-700 mt-0.5">{doneSum.toLocaleString('vi-VN')} đ</div>
              </div>
              <div className="bg-slate-50 border border-slate-200 rounded-xl p-4">
                <div className="text-xs font-semibold text-slate-600">Tổng yêu cầu rút tiền</div>
                <div className="text-2xl font-bold text-slate-900 mt-1">{withdrawals.length} lệnh</div>
                <div className="text-xs text-slate-500 mt-0.5">Từ chối sẽ tự động hoàn lại tiền vào ví tài xế</div>
              </div>
            </div>

            <div className="bg-white rounded-xl border p-4 space-y-3 overflow-x-auto">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="font-semibold text-slate-800">
                  Danh sách yêu cầu rút tiền của Tài xế ({visibleWithdrawals.length})
                </h2>
                <div className="flex flex-wrap gap-1.5">
                  {[
                    { id: 'Chờ xử lý', label: 'Chờ xử lý' },
                    { id: 'Hoàn tất', label: 'Hoàn tất' },
                    { id: 'Từ chối', label: 'Từ chối' },
                    { id: '', label: 'Tất cả' },
                  ].map((f) => (
                    <button
                      key={f.id || 'all'}
                      onClick={() => setWithdrawFilter(f.id)}
                      className={`px-3 py-1.5 rounded-lg border text-xs font-semibold ${
                        withdrawFilter === f.id
                          ? 'bg-brand text-white border-brand'
                          : 'bg-white text-slate-700 hover:bg-slate-50'
                      }`}
                    >
                      {f.label}
                    </button>
                  ))}
                </div>
              </div>

              <table className="w-full min-w-[780px] text-sm">
                <thead className="bg-slate-50 text-left">
                  <tr>
                    <th className="p-2.5">Mã lệnh</th>
                    <th className="p-2.5">Tài xế</th>
                    <th className="p-2.5">Ngân hàng</th>
                    <th className="p-2.5">Số tài khoản</th>
                    <th className="p-2.5">Chủ tài khoản</th>
                    <th className="p-2.5 text-right">Số tiền</th>
                    <th className="p-2.5">Thời gian YC</th>
                    <th className="p-2.5">Trạng thái</th>
                    <th className="p-2.5">Thao tác</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {visibleWithdrawals.length === 0 && (
                    <tr>
                      <td colSpan={9} className="p-6 text-center text-slate-400">
                        Không có yêu cầu rút tiền nào trong mục này.
                      </td>
                    </tr>
                  )}
                  {visibleWithdrawals.map((w) => (
                    <tr key={w.maRT}>
                      <td className="p-2.5 font-semibold">#{w.maRT}</td>
                      <td className="p-2.5 font-medium">{w.tenTaiXe}</td>
                      <td className="p-2.5">{w.tenNH}</td>
                      <td className="p-2.5 font-mono text-xs">{w.soTaiKhoan}</td>
                      <td className="p-2.5">{w.tenChuTK}</td>
                      <td className="p-2.5 text-right font-bold text-emerald-700">
                        {Number(w.soTien).toLocaleString('vi-VN')} đ
                      </td>
                      <td className="p-2.5 text-xs text-slate-500">
                        {w.thoiGianYC ? new Date(w.thoiGianYC).toLocaleString('vi-VN') : '—'}
                      </td>
                      <td className="p-2.5">
                        <span
                          className={`px-2 py-0.5 rounded-full text-xs font-semibold ${
                            w.trangThai === 'Hoàn tất'
                              ? 'bg-emerald-100 text-emerald-800'
                              : w.trangThai === 'Từ chối'
                              ? 'bg-red-100 text-red-700'
                              : 'bg-amber-100 text-amber-800'
                          }`}
                        >
                          {w.trangThai}
                        </span>
                      </td>
                      <td className="p-2.5">
                        {w.trangThai === 'Chờ xử lý' ? (
                          <div className="flex gap-1.5">
                            <button
                              onClick={() => setWithdrawAction({ item: w, ketQua: 'Hoàn tất' })}
                              className="px-2.5 py-1 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold"
                            >
                              Đã chuyển
                            </button>
                            <button
                              onClick={() => setWithdrawAction({ item: w, ketQua: 'Từ chối' })}
                              className="px-2.5 py-1 rounded-lg bg-red-50 hover:bg-red-100 text-red-700 border border-red-200 text-xs font-semibold"
                            >
                              Từ chối
                            </button>
                          </div>
                        ) : (
                          <span className="text-xs text-slate-400">Đã xử lý</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        );
      })()}

      {tab === 'report' && report && (
        <div className="bg-white rounded-xl border p-5 space-y-4">
          <div className="flex flex-wrap items-end gap-2">
            <div>
              <label className="block text-xs text-slate-500 mb-1">Từ ngày</label>
              <input
                type="date"
                value={range.tuNgay}
                onChange={(e) => setRange({ ...range, tuNgay: e.target.value })}
                className="border rounded-lg px-3 py-1.5 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs text-slate-500 mb-1">Đến ngày</label>
              <input
                type="date"
                value={range.denNgay}
                onChange={(e) => setRange({ ...range, denNgay: e.target.value })}
                className="border rounded-lg px-3 py-1.5 text-sm"
              />
            </div>
            <button onClick={reloadReport} className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold">
              Xem báo cáo
            </button>
            <span className="text-xs text-slate-500">
              Kỳ báo cáo: {report.tuNgay} → {report.denNgay}
            </span>
          </div>
          <div className="flex gap-3">
            <button onClick={() => handleExport('excel')} className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">Xuất Excel (.xlsx)</button>
            <button onClick={() => handleExport('pdf')} className="px-4 py-2 bg-red-600 text-white rounded-lg text-sm font-semibold">Xuất PDF (.pdf)</button>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
            <div className="p-4 bg-slate-50 rounded-xl"><div>Tổng bài đăng</div><div className="text-xl font-bold">{report.tongBaiDang}</div></div>
            <div className="p-4 bg-slate-50 rounded-xl"><div>Chuyến hoàn thành</div><div className="text-xl font-bold">{report.tongChuyenHoanThanh}</div></div>
            <div className="p-4 bg-slate-50 rounded-xl"><div>Doanh thu cước</div><div className="text-xl font-bold text-brand-dark">{Number(report.tongDoanhThuCuoc || 0).toLocaleString()} đ</div></div>
            <div className="p-4 bg-slate-50 rounded-xl"><div>Hoa hồng nền tảng</div><div className="text-xl font-bold text-emerald-700">{Number(report.tongHoaHong || 0).toLocaleString()} đ</div></div>
          </div>
        </div>
      )}

      {tab === 'penalties' && !penalties && (
        <div className="bg-amber-50 border border-amber-200 text-amber-900 rounded-xl p-4 text-sm">
          Chưa tải được dữ liệu <b>Chuyến bị phạt & Hoàn tiền</b>. Hãy khởi động lại Backend (<code>run-backend.cmd</code>) để kích hoạt API mới rồi tải lại trang.
        </div>
      )}

      {tab === 'penalties' && penalties && (
        <div className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
            <div className="bg-white rounded-xl border p-4">
              <div className="text-xs text-slate-500">Tổng số vụ phạt / hoàn tiền</div>
              <div className="text-2xl font-bold text-slate-900 mt-1">{penalties.tongSoVuPhat || 0}</div>
              <div className="text-xs text-slate-500 mt-1">
                Tổng tiền: <b className="text-red-600">{Number(penalties.tongTienPhatVaHoan || 0).toLocaleString()} đ</b>
              </div>
            </div>
            <div className="bg-white rounded-xl border p-4">
              <div className="text-xs text-slate-500">Hủy chuyến bị phạt ({penalties.soVuHuyPhat || 0} vụ)</div>
              <div className="text-xl font-bold text-amber-700 mt-1">{Number(penalties.tongPhiHuy || 0).toLocaleString()} đ</div>
            </div>
            <div className="bg-white rounded-xl border p-4">
              <div className="text-xs text-slate-500">Khiếu nại hoàn / truy thu ({penalties.soVuKhieuNaiHoan || 0} vụ)</div>
              <div className="text-xl font-bold text-red-700 mt-1">{Number(penalties.tongTienHoanKhieuNai || 0).toLocaleString()} đ</div>
            </div>
            <div className="bg-white rounded-xl border p-4">
              <div className="text-xs text-slate-500">Giao nhanh 1h bị trễ ({penalties.soVuGiaoTre1h || 0} vụ)</div>
              <div className="text-xl font-bold text-brand-dark mt-1">{Number(penalties.tongPhiGiaoNhanhTre || 0).toLocaleString()} đ</div>
            </div>
          </div>

          <div className="bg-white rounded-xl border p-4 space-y-3 overflow-x-auto">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="flex flex-wrap gap-1.5">
                {['', 'Hủy chuyến bị phạt', 'Khiếu nại hoàn / truy thu', 'Giao nhanh 1h bị trễ'].map((t) => (
                  <button
                    key={t || 'all'}
                    onClick={() => setPenaltyTypeFilter(t)}
                    className={`px-3 py-1.5 rounded-lg text-xs font-semibold ${
                      penaltyTypeFilter === t ? 'bg-slate-800 text-white' : 'bg-slate-100 text-slate-600'
                    }`}
                  >
                    {t || 'Tất cả'}
                  </button>
                ))}
              </div>
              <input
                placeholder="Tìm mã chuyến, tài xế, khách hàng..."
                value={penaltySearch}
                onChange={(e) => setPenaltySearch(e.target.value)}
                className="border rounded-lg px-3 py-1.5 text-xs w-64"
              />
            </div>

            <table className="w-full min-w-[780px] text-sm">
              <thead>
                <tr className="bg-slate-100 text-left">
                  <th className="p-2.5">Loại phạt</th>
                  <th className="p-2.5">Chuyến</th>
                  <th className="p-2.5">Khách hàng / Tài xế</th>
                  <th className="p-2.5">Số tiền phạt / hoàn</th>
                  <th className="p-2.5">Chi tiết lý do</th>
                  <th className="p-2.5">Trạng thái xử lý</th>
                  <th className="p-2.5">Thời gian</th>
                </tr>
              </thead>
              <tbody>
                {(penalties.danhSach || [])
                  .filter((r) => !penaltyTypeFilter || r.loaiPhat === penaltyTypeFilter)
                  .filter((r) => {
                    const q = penaltySearch.trim().toLowerCase();
                    if (!q) return true;
                    return (
                      String(r.maChuyen).includes(q) ||
                      (r.tieuDe || '').toLowerCase().includes(q) ||
                      (r.tenKH || '').toLowerCase().includes(q) ||
                      (r.tenTaiXe || '').toLowerCase().includes(q) ||
                      (r.lyDo || '').toLowerCase().includes(q)
                    );
                  })
                  .map((r) => (
                    <tr key={r.id} className="border-t hover:bg-slate-50">
                      <td className="p-2.5">
                        <span
                          className={`inline-block px-2 py-0.5 rounded-full text-xs font-semibold ${
                            r.loaiPhat === 'Khiếu nại hoàn / truy thu'
                              ? 'bg-red-100 text-red-700'
                              : r.loaiPhat === 'Giao nhanh 1h bị trễ'
                              ? 'bg-amber-100 text-amber-800'
                              : 'bg-slate-200 text-slate-800'
                          }`}
                        >
                          {r.loaiPhat}
                        </span>
                      </td>
                      <td className="p-2.5 text-xs">
                        <div className="font-semibold">#{r.maChuyen}</div>
                        <div className="text-slate-500">{r.tieuDe}</div>
                      </td>
                      <td className="p-2.5 text-xs">
                        <div>KH: <b>{r.tenKH}</b></div>
                        <div>TX: <b>{r.tenTaiXe}</b> ({r.bienSo})</div>
                      </td>
                      <td className="p-2.5 font-bold text-red-600">{Number(r.soTienPhat || 0).toLocaleString()} đ</td>
                      <td className="p-2.5 text-xs text-slate-700 max-w-xs">{r.lyDo}</td>
                      <td className="p-2.5 text-xs font-medium text-emerald-700">{r.trangThaiXuLy}</td>
                      <td className="p-2.5 text-xs text-slate-500">
                        {r.thoiGian ? new Date(r.thoiGian).toLocaleString('vi-VN') : '—'}
                      </td>
                    </tr>
                  ))}
                {(penalties.danhSach || []).length === 0 && (
                  <tr>
                    <td colSpan={7} className="p-6 text-center text-slate-400">
                      Chưa ghi nhận chuyến nào bị phạt tiền, hoàn tiền khiếu nại hoặc giao trễ 1h.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {tab === 'reconcile' && (
        <div className="bg-white rounded-xl border p-4 overflow-x-auto">
          <table className="w-full text-sm">
            <thead><tr className="bg-slate-100 text-left"><th className="p-2">Mã GD Cổng</th><th className="p-2">Chuyến</th><th className="p-2">Hệ thống</th><th className="p-2">Cổng TT</th><th className="p-2">Chênh lệch</th><th className="p-2">Trạng thái</th></tr></thead>
            <tbody>
              {reconcile.map((r) => (
                <tr key={r.maGD} className="border-t">
                  <td className="p-2 font-mono text-xs">{r.maGDCong}</td>
                  <td className="p-2">#{r.maChuyen}</td>
                  <td className="p-2">{Number(r.soTienHeThong).toLocaleString()} đ</td>
                  <td className="p-2">{Number(r.soTienCongThanhToan).toLocaleString()} đ</td>
                  <td className="p-2 font-bold text-emerald-600">{Number(r.chenhLech).toLocaleString()} đ</td>
                  <td className="p-2">{r.trangThai}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'params' && (
        <div className="bg-white rounded-xl border p-4 overflow-x-auto">
          <table className="w-full text-sm">
            <thead><tr className="bg-slate-100 text-left"><th className="p-2">Mã TS</th><th className="p-2">Giá trị</th><th className="p-2">Ghi chú</th><th className="p-2"></th></tr></thead>
            <tbody>
              {params.map((ts, idx) => (
                <tr key={ts.maTS} className="border-t">
                  <td className="p-2 font-bold">{ts.maTS}</td>
                  <td className="p-2">
                    <input
                      type="number"
                      value={ts.giaTri}
                      onChange={(e) => setParams((prev) => prev.map((x, i) => (i === idx ? { ...x, giaTri: e.target.value } : x)))}
                      className="border rounded px-2 py-1 w-32"
                    />
                  </td>
                  <td className="p-2 text-slate-600">{ts.ghiChu}</td>
                  <td className="p-2">
                    <button onClick={() => handleSaveParam(ts)} className="px-3 py-1 bg-brand text-white rounded text-xs">Lưu</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {lockFor && (
        <div className="fixed inset-0 z-50 bg-black/40 flex items-center justify-center p-4" onClick={() => setLockFor(null)}>
          <div onClick={(e) => e.stopPropagation()} className="w-full max-w-sm bg-white rounded-2xl p-5 space-y-3">
            <div className="font-bold text-slate-900">Khóa tài khoản #{lockFor.maTK}</div>
            <p className="text-sm text-slate-600">
              {lockFor.hoTen} ({lockFor.email}). Nhập lý do khóa, tối thiểu 5 ký tự.
            </p>
            <textarea
              rows={3}
              value={lyDoKhoa}
              onChange={(e) => setLyDoKhoa(e.target.value)}
              placeholder="Ví dụ: Vi phạm điều khoản sử dụng lần 2"
              className={`w-full border rounded-lg px-3 py-2 text-sm ${lockErr ? 'border-red-400 bg-red-50' : ''}`}
            />
            {lockErr && <p className="text-xs text-red-600">{lockErr}</p>}
            <div className="flex gap-2 pt-1">
              <button onClick={() => setLockFor(null)} className="flex-1 py-2 border rounded-lg text-sm font-semibold">
                Hủy
              </button>
              <button onClick={confirmLock} className="flex-1 py-2 bg-red-600 text-white rounded-lg text-sm font-semibold">
                Xác nhận khóa
              </button>
            </div>
          </div>
        </div>
      )}

      <ConfirmModal
        open={!!withdrawAction}
        title={
          withdrawAction?.ketQua === 'Hoàn tất'
            ? `Xác nhận đã chuyển tiền lệnh #${withdrawAction?.item?.maRT}?`
            : `Từ chối lệnh rút tiền #${withdrawAction?.item?.maRT}?`
        }
        description={
          withdrawAction
            ? withdrawAction.ketQua === 'Hoàn tất'
              ? `Xác nhận đã chuyển ${Number(withdrawAction.item.soTien).toLocaleString('vi-VN')} đ tới ${withdrawAction.item.tenNH} - STK ${withdrawAction.item.soTaiKhoan} (${withdrawAction.item.tenChuTK})?`
              : `Từ chối lệnh rút ${Number(withdrawAction.item.soTien).toLocaleString('vi-VN')} đ của ${withdrawAction.item.tenTaiXe}? Hệ thống sẽ tự động hoàn lại tiền vào ví tài xế.`
            : ''
        }
        confirmLabel={withdrawAction?.ketQua === 'Hoàn tất' ? 'Xác nhận đã chuyển' : 'Từ chối & Hoàn ví'}
        danger={withdrawAction?.ketQua === 'Từ chối'}
        onConfirm={async () => {
          const act = withdrawAction;
          setWithdrawAction(null);
          if (!act) return;
          setErr('');
          setMsg('');
          try {
            await adminApi.processWithdrawal(act.item.maRT, act.ketQua);
            setMsg(
              act.ketQua === 'Hoàn tất'
                ? `Đã duyệt chuyển tiền lệnh rút #${act.item.maRT} (${Number(act.item.soTien).toLocaleString('vi-VN')} đ).`
                : `Đã từ chối lệnh rút #${act.item.maRT} và hoàn tiền vào ví tài xế.`,
            );
            await loadAll();
          } catch (error) {
            setErr(error.response?.data?.message || 'Lỗi xử lý lệnh rút tiền');
          }
        }}
        onCancel={() => setWithdrawAction(null)}
      />

      <ConfirmModal
        open={!!unlockAcc}
        title="Mở khóa tài khoản?"
        description={unlockAcc ? `Mở khóa tài khoản #${unlockAcc.maTK} (${unlockAcc.hoTen})?` : ''}
        confirmLabel="Mở khóa"
        onConfirm={async () => {
          const acc = unlockAcc;
          setUnlockAcc(null);
          if (!acc) return;
          try {
            await adminApi.toggleAccount(acc.maTK, { trangThai: 'Hoạt động', lyDoKhoa: '' });
            setMsg(`Đã mở khóa tài khoản #${acc.maTK}`);
            await loadAll();
          } catch (error) {
            setErr(error.response?.data?.message || 'Lỗi cập nhật tài khoản');
          }
        }}
        onCancel={() => setUnlockAcc(null)}
      />
    </div>
  );
}
