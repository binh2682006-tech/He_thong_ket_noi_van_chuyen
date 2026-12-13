import { useEffect, useState } from 'react';
import { API_ORIGIN } from '../../api/axiosClient';
import { profileApi } from '../../api/profileApi';
import { taiXeApi } from '../../api/taiXeApi';
import { fieldErrorsFrom, isAdult, isBienSo, isCccd, isFutureDate } from '../../utils/validators';
import ConfirmModal from '../../components/UI/ConfirmModal';

export default function DriverProfilePage() {
  const [hoSo, setHoSo] = useState({
    daKhaiBao: false,
    ngaySinh: '',
    cccd: '',
    soGPLX: '',
    maHang: 'A1',
    ngayHetHanGPLX: '',
    trangThaiDuyet: '',
    lyDoTuChoi: '',
  });
  const [xeList, setXeList] = useState([]);
  const [giayToList, setGiayToList] = useState([]);
  const [hangList, setHangList] = useState([]);
  const [loaiXeList, setLoaiXeList] = useState([]);
  const [xeForm, setXeForm] = useState({
    bienSo: '',
    maLoaiXe: '',
    taiTrongKg: '',
    kichThuoc: '',
    hanDangKiem: '',
    hanBaoHiem: '',
  });
  const [loaiGT, setLoaiGT] = useState('CCCD mặt trước');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [deleteBienSo, setDeleteBienSo] = useState(null);

  const loadAll = async () => {
    const [hs, xes, gts, hangs, loais] = await Promise.all([
      taiXeApi.getHoSo(),
      taiXeApi.getXeList(),
      taiXeApi.getGiayToList(),
      taiXeApi.getHangGplx(),
      taiXeApi.getLoaiXe(),
    ]);
    if (hs.daKhaiBao) setHoSo(hs);
    setXeList(xes || []);
    setGiayToList(gts || []);
    setHangList(hangs || []);
    setLoaiXeList(loais || []);
    if (loais?.length && !xeForm.maLoaiXe) {
      setXeForm((f) => ({ ...f, maLoaiXe: loais[0].maLoaiXe }));
    }
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const selectedLoaiXe = loaiXeList.find((x) => String(x.maLoaiXe) === String(xeForm.maLoaiXe));
  const isMotorbike = selectedLoaiXe?.tenLoaiXe?.toLowerCase() === 'xe máy';

  const inputClass = (name) =>
    `w-full border rounded-lg px-3 py-2 text-sm ${fieldErrors[name] ? 'border-red-400 bg-red-50' : ''}`;
  const errorText = (name) =>
    fieldErrors[name] ? <p className="text-xs text-red-600 mt-1">{fieldErrors[name]}</p> : null;
  const today = new Date().toISOString().slice(0, 10);

  const handleSaveHoSo = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    const errors = {};
    if (!isAdult(hoSo.ngaySinh)) errors.ngaySinh = 'Tài xế phải đủ 18 tuổi';
    if (!isCccd(hoSo.cccd)) errors.cccd = 'CCCD phải gồm đúng 12 chữ số';
    if (!(hoSo.soGPLX || '').trim()) errors.soGPLX = 'Vui lòng nhập số GPLX';
    if (!isFutureDate(hoSo.ngayHetHanGPLX)) errors.ngayHetHanGPLX = 'GPLX phải còn hạn sử dụng';
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setErr('Hồ sơ chưa hợp lệ, vui lòng kiểm tra các ô được tô đỏ.');
      return;
    }
    try {
      const saved = await taiXeApi.saveHoSo({
        ngaySinh: hoSo.ngaySinh,
        cccd: hoSo.cccd,
        soGPLX: hoSo.soGPLX,
        maHang: hoSo.maHang,
        ngayHetHanGPLX: hoSo.ngayHetHanGPLX,
      });
      setHoSo(saved);
      setFieldErrors({});
      setMsg('Lưu hồ sơ tài xế thành công (Trạng thái: Chờ duyệt).');
    } catch (error) {
      setFieldErrors(fieldErrorsFrom(error));
      setErr(error.response?.data?.message || 'Lỗi lưu hồ sơ');
    }
  };

  const handleAddXe = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    const errors = {};
    if (!isBienSo(xeForm.bienSo)) errors.bienSo = 'Biển số không đúng định dạng (ví dụ: 59X1-99999)';
    if (!Number(xeForm.taiTrongKg) || Number(xeForm.taiTrongKg) < 1) {
      errors.taiTrongKg = 'Tải trọng phải từ 1 kg trở lên';
    }
    if (!isMotorbike && !isFutureDate(xeForm.hanDangKiem)) {
      errors.hanDangKiem = 'Hạn đăng kiểm phải còn hiệu lực';
    }
    if (!isFutureDate(xeForm.hanBaoHiem)) errors.hanBaoHiem = 'Hạn bảo hiểm phải còn hiệu lực';
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setErr('Thông tin xe chưa hợp lệ, vui lòng kiểm tra các ô được tô đỏ.');
      return;
    }
    try {
      await taiXeApi.addXe({
        ...xeForm,
        maLoaiXe: Number(xeForm.maLoaiXe),
        taiTrongKg: Number(xeForm.taiTrongKg),
        hanDangKiem: isMotorbike ? null : xeForm.hanDangKiem || null,
      });
      setXeForm({ bienSo: '', maLoaiXe: loaiXeList[0]?.maLoaiXe || '', taiTrongKg: '', kichThuoc: '', hanDangKiem: '', hanBaoHiem: '' });
      await loadAll();
      setFieldErrors({});
      setMsg('Thêm phương tiện thành công!');
    } catch (error) {
      setFieldErrors(fieldErrorsFrom(error));
      setErr(error.response?.data?.message || 'Không thêm được xe');
    }
  };

  const handleDeleteXe = async (bienSo) => {
    try {
      await taiXeApi.deleteXe(bienSo);
      setDeleteBienSo(null);
      await loadAll();
      setMsg(`Đã xóa xe ${bienSo}.`);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không xóa được xe');
    }
  };

  const handleUploadDoc = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setErr('');
    try {
      const uploaded = await profileApi.uploadFile(file, 'drivers');
      await taiXeApi.addGiayTo({ loaiGT, duongDan: uploaded.url });
      await loadAll();
      setMsg('Đã tải giấy tờ lên hồ sơ.');
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi tải giấy tờ');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-800">Hồ sơ Tài xế & Phương tiện</h1>
        {hoSo.daKhaiBao && (
          <span className="px-3 py-1 rounded-full text-sm font-semibold bg-sky-100 text-sky-800">
            Trạng thái: {hoSo.trangThaiDuyet}
          </span>
        )}
      </div>

      {hoSo.lyDoTuChoi && (
        <div className="p-3 bg-amber-50 border border-amber-200 rounded-lg text-sm text-amber-800">
          Lý do từ chối: <b>{hoSo.lyDoTuChoi}</b>
        </div>
      )}
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg border border-green-200 text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg border border-red-200 text-sm">{err}</div>}

      <form onSubmit={handleSaveHoSo} className="bg-white p-5 rounded-xl border border-slate-200 grid grid-cols-1 md:grid-cols-3 gap-4">
        <h2 className="md:col-span-3 font-semibold text-lg">1. Thông tin CCCD & GPLX (QĐ2)</h2>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Ngày sinh (≥ 18 tuổi)</label>
          <input required type="date" max={today} value={hoSo.ngaySinh || ''} onChange={(e) => setHoSo({ ...hoSo, ngaySinh: e.target.value })} className={inputClass('ngaySinh')} />
          {errorText('ngaySinh')}
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">CCCD (12 số)</label>
          <input required inputMode="numeric" maxLength={12} value={hoSo.cccd || ''} onChange={(e) => setHoSo({ ...hoSo, cccd: e.target.value })} className={inputClass('cccd')} />
          {errorText('cccd')}
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Số GPLX</label>
          <input required value={hoSo.soGPLX || ''} onChange={(e) => setHoSo({ ...hoSo, soGPLX: e.target.value })} className={inputClass('soGPLX')} />
          {errorText('soGPLX')}
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Hạng GPLX</label>
          <select value={hoSo.maHang || 'A1'} onChange={(e) => setHoSo({ ...hoSo, maHang: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm">
            {hangList.map((h) => (
              <option key={h.maHang} value={h.maHang}>{h.maHang} — {h.tenhang || h.tenHang}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Ngày hết hạn GPLX</label>
          <input required type="date" min={today} value={hoSo.ngayHetHanGPLX || ''} onChange={(e) => setHoSo({ ...hoSo, ngayHetHanGPLX: e.target.value })} className={inputClass('ngayHetHanGPLX')} />
          {errorText('ngayHetHanGPLX')}
        </div>
        <div className="flex items-end">
          <button className="w-full py-2 bg-brand text-white rounded-lg text-sm font-semibold hover:bg-brand-dark">
            Lưu hồ sơ tài xế
          </button>
        </div>
      </form>

      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-4">
        <h2 className="font-semibold text-lg">2. Phương tiện đã đăng ký ({xeList.length})</h2>
        <form onSubmit={handleAddXe} className="grid grid-cols-1 md:grid-cols-6 gap-3">
          <div>
            <input required placeholder="Biển số (vd 59X1-99999)" value={xeForm.bienSo} onChange={(e) => setXeForm({ ...xeForm, bienSo: e.target.value })} className={inputClass('bienSo')} />
            {errorText('bienSo')}
          </div>
          <select value={xeForm.maLoaiXe} onChange={(e) => setXeForm({ ...xeForm, maLoaiXe: e.target.value })} className="border rounded-lg px-3 py-2 text-sm">
            {loaiXeList.map((lx) => (
              <option key={lx.maLoaiXe} value={lx.maLoaiXe}>{lx.tenLoaiXe}</option>
            ))}
          </select>
          <div>
            <input required type="number" min="1" placeholder="Tải trọng (kg)" value={xeForm.taiTrongKg} onChange={(e) => setXeForm({ ...xeForm, taiTrongKg: e.target.value })} className={inputClass('taiTrongKg')} />
            {errorText('taiTrongKg')}
          </div>
          {!isMotorbike && (
            <div>
              <input required type="date" min={today} title="Hạn đăng kiểm" value={xeForm.hanDangKiem} onChange={(e) => setXeForm({ ...xeForm, hanDangKiem: e.target.value })} className={inputClass('hanDangKiem')} />
              {errorText('hanDangKiem')}
            </div>
          )}
          <div>
            <input required type="date" min={today} title="Hạn bảo hiểm" value={xeForm.hanBaoHiem} onChange={(e) => setXeForm({ ...xeForm, hanBaoHiem: e.target.value })} className={inputClass('hanBaoHiem')} />
            {errorText('hanBaoHiem')}
          </div>
          <button className="py-2 bg-emerald-600 text-white rounded-lg text-sm font-semibold hover:bg-emerald-700">
            + Thêm xe
          </button>
        </form>
        <div className="overflow-x-auto">
          <table className="w-full text-sm border-collapse">
            <thead>
              <tr className="bg-slate-100 text-left">
                <th className="p-2">Biển số</th>
                <th className="p-2">Loại xe</th>
                <th className="p-2">Tải trọng</th>
                <th className="p-2">Hạn đăng kiểm</th>
                <th className="p-2">Hạn bảo hiểm</th>
                <th className="p-2"></th>
              </tr>
            </thead>
            <tbody>
              {xeList.map((x) => (
                <tr key={x.bienSo} className="border-t">
                  <td className="p-2 font-semibold">{x.bienSo}</td>
                  <td className="p-2">{x.tenLoaiXe}</td>
                  <td className="p-2">{x.taiTrongKg} kg</td>
                  <td className="p-2">{x.hanDangKiem || 'Không áp dụng'}</td>
                  <td className="p-2">{x.hanBaoHiem}</td>
                  <td className="p-2">
                    <button type="button" onClick={() => setDeleteBienSo(x.bienSo)} className="text-red-600 hover:underline text-xs">Xóa</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-3">
        <h2 className="font-semibold text-lg">3. Giấy tờ minh chứng ({giayToList.length})</h2>
        <div className="flex flex-wrap gap-3 items-center">
          <select value={loaiGT} onChange={(e) => setLoaiGT(e.target.value)} className="border rounded-lg px-3 py-2 text-sm">
            <option>CCCD mặt trước</option>
            <option>CCCD mặt sau</option>
            <option>GPLX</option>
            <option>Cà-vẹt xe</option>
            <option>Đăng kiểm</option>
            <option>Bảo hiểm</option>
          </select>
          <input type="file" accept=".jpg,.jpeg,.png,.pdf" onChange={handleUploadDoc} className="text-sm" />
        </div>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
          {giayToList.map((gt) => (
            <div key={gt.maGT} className="border rounded-lg p-2 text-xs space-y-1">
              <div className="font-semibold">{gt.loaiGT}</div>
              <a href={`${API_ORIGIN}${gt.duongDan}`} target="_blank" rel="noreferrer" className="text-brand hover:underline block truncate">
                Xem tệp
              </a>
            </div>
          ))}
        </div>
      </div>

      <ConfirmModal
        open={!!deleteBienSo}
        title={`Xóa xe ${deleteBienSo || ''}?`}
        description="Thao tác này không thể hoàn tác."
        confirmLabel="Xóa xe"
        danger
        onConfirm={() => handleDeleteXe(deleteBienSo)}
        onCancel={() => setDeleteBienSo(null)}
      />
    </div>
  );
}
