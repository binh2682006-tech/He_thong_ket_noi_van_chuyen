import { useEffect, useState } from 'react';
import { danhGiaKhieuNaiApi } from '../../api/danhGiaKhieuNaiApi';
import { profileApi } from '../../api/profileApi';
import { useAuth } from '../../context/AuthContext';

export default function RatingDisputePage() {
  const { user } = useAuth();
  const [disputes, setDisputes] = useState([]);
  const [types, setTypes] = useState([]);
  const [rateForm, setRateForm] = useState({ maChuyen: '', soSao: 5, nhanXet: '' });
  const [knForm, setKnForm] = useState({ maChuyen: '', maLoaiKN: '', noiDung: '', deNghi: '', danhSachBangChung: [] });
  const [resolveNote, setResolveNote] = useState('');
  const [refundAmount, setRefundAmount] = useState(0);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = async () => {
    const [ds, ts] = await Promise.all([danhGiaKhieuNaiApi.listDisputes(), danhGiaKhieuNaiApi.getDisputeTypes()]);
    setDisputes(ds || []);
    setTypes(ts || []);
    if (ts?.length && !knForm.maLoaiKN) setKnForm((f) => ({ ...f, maLoaiKN: ts[0].maLoaiKN }));
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const handleRate = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await danhGiaKhieuNaiApi.createRating({
        maChuyen: Number(rateForm.maChuyen),
        soSao: Number(rateForm.soSao),
        nhanXet: rateForm.nhanXet,
      });
      setMsg('Gửi đánh giá thành công!');
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi gửi đánh giá');
    }
  };

  const handleUploadEvidence = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const res = await profileApi.uploadFile(file, 'disputes');
    setKnForm((f) => ({ ...f, danhSachBangChung: [...f.danhSachBangChung, res.url] }));
  };

  const handleCreateDispute = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    try {
      await danhGiaKhieuNaiApi.createDispute({
        ...knForm,
        maChuyen: Number(knForm.maChuyen),
        maLoaiKN: Number(knForm.maLoaiKN),
      });
      setMsg('Đã gửi khiếu nại (tạm đóng băng giải ngân).');
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi gửi khiếu nại');
    }
  };

  const handleResolve = async (maKN, ketQua) => {
    setErr('');
    try {
      await danhGiaKhieuNaiApi.resolveDispute(maKN, {
        ketQua,
        soTienHoan: ketQua === 'Chấp nhận' ? Number(refundAmount || 0) : 0,
        ghiChuXL: resolveNote,
      });
      setMsg(`Đã xử lý khiếu nại #${maKN}: ${ketQua}`);
      await loadAll();
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi xử lý khiếu nại');
    }
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-slate-800">Đánh giá 2 chiều & Khiếu nại (MH13)</h1>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      {user?.maNhom !== 3 && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
          <form onSubmit={handleRate} className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
            <h2 className="font-semibold text-lg">Đánh giá chuyến đã hoàn thành (QĐ11)</h2>
            <input required type="number" placeholder="Mã chuyến" value={rateForm.maChuyen} onChange={(e) => setRateForm({ ...rateForm, maChuyen: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <select value={rateForm.soSao} onChange={(e) => setRateForm({ ...rateForm, soSao: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm">
              {[5, 4, 3, 2, 1].map((s) => <option key={s} value={s}>{s} sao</option>)}
            </select>
            <textarea placeholder="Nhận xét..." value={rateForm.nhanXet} onChange={(e) => setRateForm({ ...rateForm, nhanXet: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <button className="px-4 py-2 bg-blue-600 text-white rounded-lg text-sm font-semibold">Gửi đánh giá</button>
          </form>

          <form onSubmit={handleCreateDispute} className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
            <h2 className="font-semibold text-lg">Gửi khiếu nại trong 24h (QĐ10)</h2>
            <input required type="number" placeholder="Mã chuyến" value={knForm.maChuyen} onChange={(e) => setKnForm({ ...knForm, maChuyen: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <select value={knForm.maLoaiKN} onChange={(e) => setKnForm({ ...knForm, maLoaiKN: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm">
              {types.map((t) => <option key={t.maLoaiKN} value={t.maLoaiKN}>{t.tenLoaiKN}</option>)}
            </select>
            <textarea required minLength={20} placeholder="Nội dung khiếu nại (tối thiểu 20 ký tự)..." value={knForm.noiDung} onChange={(e) => setKnForm({ ...knForm, noiDung: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <input placeholder="Đề nghị giải quyết" value={knForm.deNghi} onChange={(e) => setKnForm({ ...knForm, deNghi: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <div className="text-xs">Bằng chứng ({knForm.danhSachBangChung.length}): <input type="file" accept=".jpg,.jpeg,.png,.pdf" onChange={handleUploadEvidence} /></div>
            <button className="px-4 py-2 bg-red-600 text-white rounded-lg text-sm font-semibold">Gửi khiếu nại</button>
          </form>
        </div>
      )}

      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
        <h2 className="font-semibold text-lg">Danh sách khiếu nại ({disputes.length})</h2>
        {user?.maNhom === 3 && (
          <div className="flex flex-wrap gap-2">
            <input type="number" placeholder="Số tiền hoàn (đ)" value={refundAmount} onChange={(e) => setRefundAmount(e.target.value)} className="border rounded-lg px-3 py-1.5 text-sm w-44" />
            <input placeholder="Ghi chú xử lý..." value={resolveNote} onChange={(e) => setResolveNote(e.target.value)} className="border rounded-lg px-3 py-1.5 text-sm flex-1" />
          </div>
        )}
        <table className="w-full text-sm">
          <thead>
            <tr className="bg-slate-100 text-left">
              <th className="p-2">Mã KN</th>
              <th className="p-2">Chuyến</th>
              <th className="p-2">Loại / Nội dung</th>
              <th className="p-2">Kết quả</th>
              {user?.maNhom === 3 && <th className="p-2">Xử lý</th>}
            </tr>
          </thead>
          <tbody>
            {disputes.map((d) => (
              <tr key={d.maKN} className="border-t">
                <td className="p-2">#{d.maKN}</td>
                <td className="p-2">#{d.maChuyen}</td>
                <td className="p-2"><b>{d.loaiKN}</b>: {d.noiDung}</td>
                <td className="p-2">{d.ketQua || 'Đang chờ xử lý'}</td>
                {user?.maNhom === 3 && (
                  <td className="p-2 flex gap-2">
                    {!d.ketQua && (
                      <>
                        <button onClick={() => handleResolve(d.maKN, 'Chấp nhận')} className="px-2.5 py-1 bg-emerald-600 text-white rounded text-xs">Chấp nhận</button>
                        <button onClick={() => handleResolve(d.maKN, 'Từ chối')} className="px-2.5 py-1 bg-red-600 text-white rounded text-xs">Từ chối</button>
                      </>
                    )}
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
