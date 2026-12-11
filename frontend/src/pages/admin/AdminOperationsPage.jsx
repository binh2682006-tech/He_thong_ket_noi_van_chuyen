import { useEffect, useState } from 'react';
import { adminApi } from '../../api/adminApi';

export default function AdminOperationsPage() {
  const [tab, setTab] = useState('accounts');
  const [accounts, setAccounts] = useState([]);
  const [logs, setLogs] = useState([]);
  const [params, setParams] = useState([]);
  const [report, setReport] = useState(null);
  const [reconcile, setReconcile] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = async () => {
    const [a, l, p, r, d] = await Promise.all([
      adminApi.getAccounts(),
      adminApi.getAuditLogs(),
      adminApi.getParams(),
      adminApi.getReport(),
      adminApi.getReconciliation(),
    ]);
    setAccounts(a || []);
    setLogs(l || []);
    setParams(p || []);
    setReport(r);
    setReconcile(d || []);
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const handleToggleLock = async (acc) => {
    const nextStatus = acc.trangThai === 'Hoạt động' ? 'Bị khóa' : 'Hoạt động';
    const lyDoKhoa = nextStatus === 'Bị khóa' ? 'Admin khóa tài khoản do vi phạm' : '';
    try {
      await adminApi.toggleAccount(acc.maTK, { trangThai: nextStatus, lyDoKhoa });
      setMsg(`Đã cập nhật trạng thái tài khoản #${acc.maTK} -> ${nextStatus}`);
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi cập nhật tài khoản');
    }
  };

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
    const blob = await adminApi.exportReport(type);
    const url = window.URL.createObjectURL(new Blob([blob]));
    const a = document.createElement('a');
    a.href = url;
    a.download = type === 'pdf' ? 'bao_cao_van_tai.pdf' : 'bao_cao_van_tai.xlsx';
    a.click();
  };

  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold text-slate-800">Quản trị Hệ thống, Báo cáo & Tham số (MH14)</h1>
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
            className={`px-4 py-2 rounded-lg text-sm font-semibold ${tab === t.id ? 'bg-blue-600 text-white' : 'bg-white border'}`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'accounts' && (
        <div className="space-y-4">
          <div className="bg-white rounded-xl border p-4 overflow-x-auto">
            <h2 className="font-semibold mb-3">Danh sách tài khoản ({accounts.length})</h2>
            <table className="w-full text-sm">
              <thead><tr className="bg-slate-100 text-left"><th className="p-2">ID</th><th className="p-2">Họ tên</th><th className="p-2">Vai trò</th><th className="p-2">Trạng thái</th><th className="p-2">Thao tác</th></tr></thead>
              <tbody>
                {accounts.map((a) => (
                  <tr key={a.maTK} className="border-t">
                    <td className="p-2">#{a.maTK}</td>
                    <td className="p-2">{a.hoTen} ({a.email})</td>
                    <td className="p-2">{a.vaiTro}</td>
                    <td className="p-2 font-semibold">{a.trangThai}</td>
                    <td className="p-2">
                      <button onClick={() => handleToggleLock(a)} className="px-2.5 py-1 bg-slate-800 text-white rounded text-xs">
                        {a.trangThai === 'Hoạt động' ? 'Khóa' : 'Mở khóa'}
                      </button>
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
          <div className="flex gap-3">
            <button onClick={() => handleExport('excel')} className="px-4 py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold">Xuất Excel (.xlsx)</button>
            <button onClick={() => handleExport('pdf')} className="px-4 py-2 bg-red-600 text-white rounded-lg text-sm font-semibold">Xuất PDF (.pdf)</button>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
            <div className="p-4 bg-slate-50 rounded-xl"><div>Tổng bài đăng</div><div className="text-xl font-bold">{report.tongBaiDang}</div></div>
            <div className="p-4 bg-slate-50 rounded-xl"><div>Chuyến hoàn thành</div><div className="text-xl font-bold">{report.tongChuyenHoanThanh}</div></div>
            <div className="p-4 bg-slate-50 rounded-xl"><div>Doanh thu cước</div><div className="text-xl font-bold text-blue-700">{Number(report.tongDoanhThuCuoc || 0).toLocaleString()} đ</div></div>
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
                    <button onClick={() => handleSaveParam(ts)} className="px-3 py-1 bg-blue-600 text-white rounded text-xs">Lưu</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
