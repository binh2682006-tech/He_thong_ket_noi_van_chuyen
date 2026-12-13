import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { danhGiaKhieuNaiApi } from '../../api/danhGiaKhieuNaiApi';
import { chuyenApi } from '../../api/chuyenApi';
import { profileApi } from '../../api/profileApi';
import { useAuth } from '../../context/AuthContext';

export default function RatingDisputePage() {
  const { user } = useAuth();
  const [params] = useSearchParams();
  const [trips, setTrips] = useState([]);
  const [ratings, setRatings] = useState({ danhSach: [], daGui: [] });
  const [disputes, setDisputes] = useState([]);
  const [types, setTypes] = useState([]);
  const [rateForm, setRateForm] = useState({ maChuyen: '', soSao: 5, nhanXet: '' });
  const [knForm, setKnForm] = useState({ maChuyen: '', maLoaiKN: '', noiDung: '', deNghi: '', danhSachBangChung: [] });
  const [resolveNote, setResolveNote] = useState('');
  const [refundAmount, setRefundAmount] = useState(0);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const loadAll = async () => {
    const [ts, ds, chuyen, rating] = await Promise.all([
      danhGiaKhieuNaiApi.getDisputeTypes(),
      danhGiaKhieuNaiApi.listDisputes(),
      chuyenApi.getMyTrips(),
      user?.maTK ? danhGiaKhieuNaiApi.getUserRatings(user.maTK) : Promise.resolve(null),
    ]);
    const tripList = chuyen || [];
    const maTuUrl = params.get('maChuyen') ? Number(params.get('maChuyen')) : null;

    setTypes(ts || []);
    setDisputes(ds || []);
    setTrips(tripList);
    if (rating) setRatings({ danhSach: rating.danhSach || [], daGui: rating.daGui || [] });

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
  }, []);

  const nhanVat = (t) => (user?.maNhom === 1 ? t.tenTaiXe : t.tenKH);
  const nhanChuyen = (t, coDanhGia) =>
    `#${t.maChuyen} — ${t.tieuDe} (${t.diemLay} → ${t.diemGiao}) • ${nhanVat(t) || 'chưa rõ'}` +
    (coDanhGia ? ` [${t.daDanhGia ? 'Đã đánh giá' : 'Chưa đánh giá'}]` : '');

  const chuyenDaDanhGia = trips.filter((t) => t.thuTu === 5 && !t.daHuy);
  const chuyenKhieuNai = trips.filter((t) => (t.thuTu === 4 || t.thuTu === 5) && !t.daHuy);
  const daDanhGiaChon = chuyenDaDanhGia.find((t) => String(t.maChuyen) === String(rateForm.maChuyen))?.daDanhGia;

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
    const res = await profileApi.uploadFile(file, 'disputes');
    setKnForm((f) => ({ ...f, danhSachBangChung: [...f.danhSachBangChung, res.url] }));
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
      <div>
        <h1 className="text-2xl font-bold text-slate-800">Đánh giá 2 chiều & Khiếu nại</h1>
        <p className="text-sm text-slate-500">Chọn chuyến từ danh sách lịch sử bên dưới, không cần nhớ mã chuyến.</p>
      </div>
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg text-sm">{err}</div>}

      {user?.maNhom !== 3 && (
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
            <select value={rateForm.soSao} onChange={(e) => setRateForm({ ...rateForm, soSao: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm">
              {[5, 4, 3, 2, 1].map((s) => <option key={s} value={s}>{s} sao</option>)}
            </select>
            <textarea placeholder="Nhận xét..." value={rateForm.nhanXet} onChange={(e) => setRateForm({ ...rateForm, nhanXet: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm" />
            <button className="px-4 py-2 bg-brand text-white rounded-lg text-sm font-semibold">Gửi đánh giá</button>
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
            <p className="text-xs text-slate-500">Chỉ khiếu nại được trong 24 giờ kể từ khi chuyến hoàn thành (TS04).</p>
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
        <h2 className="font-semibold text-lg">Lịch sử đánh giá</h2>
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
          <div>
            <div className="text-sm font-semibold text-slate-700 mb-2">Đánh giá đã nhận ({ratings.danhSach.length})</div>
            <div className="space-y-2">
              {ratings.danhSach.length === 0 && <p className="text-xs text-slate-500">Chưa có đánh giá nào.</p>}
              {ratings.danhSach.map((d) => (
                <div key={d.maDG} className="rounded-lg border border-slate-200 p-2 text-sm">
                  <div className="font-semibold text-slate-800">{d.soSao} sao • chuyến #{d.maChuyen}</div>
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
                <div key={d.maDG} className="rounded-lg border border-slate-200 p-2 text-sm">
                  <div className="font-semibold text-slate-800">{d.soSao} sao • chuyến #{d.maChuyen}</div>
                  <div className="text-xs text-slate-600">Gửi cho {d.nguoiDuocDG}: {d.nhanXet || '(không có nhận xét)'}</div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>

      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
        <h2 className="font-semibold text-lg">Danh sách khiếu nại ({disputes.length})</h2>
        {user?.maNhom === 3 && (
          <div className="flex flex-wrap gap-2">
            <input type="number" placeholder="Số tiền hoàn (đ)" value={refundAmount} onChange={(e) => setRefundAmount(e.target.value)} className="border rounded-lg px-3 py-1.5 text-sm w-44" />
            <input placeholder="Ghi chú xử lý..." value={resolveNote} onChange={(e) => setResolveNote(e.target.value)} className="border rounded-lg px-3 py-1.5 text-sm flex-1" />
          </div>
        )}
        <div className="overflow-x-auto">
        <table className="w-full min-w-[640px] text-sm">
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
    </div>
  );
}
