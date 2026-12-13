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
    const [a, l, p, r, d] = await Promise.all([
      adminApi.getAccounts(),
      adminApi.getAuditLogs(),
      adminApi.getParams(),
      adminApi.getReport(rangeParams()),
      adminApi.getReconciliation(),
    ]);
    setAccounts(a || []);
    setLogs(l || []);
    setParams(p || []);
    setReport(r);
    setReconcile(d || []);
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
          { id: 'report', label: 'Báo cáo & Xuất Excel/PDF' },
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
