import { useEffect, useState } from 'react';
import { API_ORIGIN } from '../../api/axiosClient';
import { profileApi } from '../../api/profileApi';
import { taiXeApi } from '../../api/taiXeApi';
import { fieldErrorsFrom, isAdult, isBienSo, isCccd, isFutureDate } from '../../utils/validators';
import ConfirmModal from '../../components/UI/ConfirmModal';

const isImageUrl = (url = '') => /\.(jpg|jpeg|png|webp)$/i.test(url);

function docStatusBadge(status) {
  if (status === 'Đã duyệt') return 'bg-emerald-100 text-emerald-800';
  if (status === 'Từ chối') return 'bg-red-100 text-red-700';
  if (status === 'Chờ duyệt') return 'bg-amber-100 text-amber-800';
  return 'bg-slate-200 text-slate-600';
}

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
  const [initialHoSo, setInitialHoSo] = useState(null);
  const [xeList, setXeList] = useState([]);
  const [giayToList, setGiayToList] = useState([]);
  const [hangList, setHangList] = useState([]);
  const [loaiXeList, setLoaiXeList] = useState([]);

  // Ảnh đính kèm ngay trong Form 1 (CCCD 2 mặt / GPLX)
  const [hoSoDocs, setHoSoDocs] = useState({ cccdFrontUrl: '', cccdBackUrl: '', gplxUrl: '' });
  // Modal gia hạn / sửa thông tin xe
  const [editXe, setEditXe] = useState(null);
  const [editXeDocs, setEditXeDocs] = useState({ baoHiemUrl: '', dangKiemUrl: '' });
  const [editXeErr, setEditXeErr] = useState('');
  const [savingEditXe, setSavingEditXe] = useState(false);

  // Form 2 (Thêm xe + ảnh bắt buộc theo xe)
  const [xeForm, setXeForm] = useState({
    bienSo: '',
    maLoaiXe: '',
    taiTrongKg: '',
    kichThuoc: '',
    hanDangKiem: '',
    hanBaoHiem: '',
  });
  const [xeDocs, setXeDocs] = useState({ caVetUrl: '', baoHiemUrl: '', dangKiemUrl: '' });

  const [uploadingKey, setUploadingKey] = useState('');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [deleteBienSo, setDeleteBienSo] = useState(null);
  const [deleteDoc, setDeleteDoc] = useState(null);
  const [previewImg, setPreviewImg] = useState(null);

  const loadAll = async () => {
    const [hs, xes, gts, hangs, loais] = await Promise.all([
      taiXeApi.getHoSo(),
      taiXeApi.getXeList(),
      taiXeApi.getGiayToList(),
      taiXeApi.getHangGplx(),
      taiXeApi.getLoaiXe(),
    ]);
    if (hs.daKhaiBao) {
      setHoSo(hs);
      setInitialHoSo(hs);
    }
    setXeList(xes || []);
    setGiayToList(gts || []);
    setHangList(hangs || []);
    setLoaiXeList(loais || []);
    if (loais?.length) {
      setXeForm((f) => (f.maLoaiXe ? f : { ...f, maLoaiXe: loais[0].maLoaiXe }));
    }
  };

  useEffect(() => {
    loadAll().catch(() => {});
  }, []);

  const selectedLoaiXe = loaiXeList.find((x) => String(x.maLoaiXe) === String(xeForm.maLoaiXe));
  const isMotorbike = selectedLoaiXe?.tenLoaiXe?.toLowerCase() === 'xe máy';

  const hasExistingCccdFront = giayToList.some(
    (g) => !g.bienSo && (g.loaiGT || '').toLowerCase() === 'cccd mặt trước'
  );
  const hasExistingCccdBack = giayToList.some(
    (g) => !g.bienSo && (g.loaiGT || '').toLowerCase() === 'cccd mặt sau'
  );
  const hasExistingGplxDoc = giayToList.some((g) => !g.bienSo && (g.loaiGT || '').toLowerCase().includes('gplx'));

  const cccdChanged = !initialHoSo?.daKhaiBao || initialHoSo.cccd !== hoSo.cccd;
  const gplxChanged =
    !initialHoSo?.daKhaiBao ||
    initialHoSo.soGPLX !== hoSo.soGPLX ||
    initialHoSo.maHang !== hoSo.maHang ||
    initialHoSo.ngayHetHanGPLX !== hoSo.ngayHetHanGPLX;

  const needCccdFront = !hasExistingCccdFront || cccdChanged;
  const needCccdBack = !hasExistingCccdBack || cccdChanged;
  const needGplxPhoto = !hasExistingGplxDoc || gplxChanged;

  const inputClass = (name) =>
    `w-full border rounded-lg px-3 py-2 text-sm ${fieldErrors[name] ? 'border-red-400 bg-red-50' : ''}`;
  const errorText = (name) =>
    fieldErrors[name] ? <p className="text-xs text-red-600 mt-1">{fieldErrors[name]}</p> : null;
  const today = new Date().toISOString().slice(0, 10);

  const uploadSingleImage = async (file, key, onSuccess) => {
    if (!file) return;
    setErr('');
    setUploadingKey(key);
    try {
      const res = await profileApi.uploadFile(file, 'drivers');
      if (res?.url) {
        onSuccess(res.url);
        setFieldErrors((prev) => ({ ...prev, [key]: undefined }));
      }
    } catch (error) {
      setErr(error.response?.data?.message || 'Tải tệp thất bại (chỉ hỗ trợ JPG/PNG/PDF tối đa 5MB)');
    } finally {
      setUploadingKey('');
    }
  };

  const handleSaveHoSo = async (e) => {
    e.preventDefault();
    setErr('');
    setMsg('');
    const errors = {};
    if (!isAdult(hoSo.ngaySinh)) errors.ngaySinh = 'Tài xế phải đủ 18 tuổi';
    if (!isCccd(hoSo.cccd)) errors.cccd = 'CCCD phải gồm đúng 12 chữ số';
    if (!(hoSo.soGPLX || '').trim()) errors.soGPLX = 'Vui lòng nhập số GPLX';
    if (!isFutureDate(hoSo.ngayHetHanGPLX)) errors.ngayHetHanGPLX = 'GPLX phải còn hạn sử dụng';
    if (needCccdFront && !hoSoDocs.cccdFrontUrl) {
      errors.cccdFrontUrl = 'Bắt buộc tải ảnh CCCD mặt trước khi khai báo mới hoặc đổi số CCCD';
    }
    if (needCccdBack && !hoSoDocs.cccdBackUrl) {
      errors.cccdBackUrl = 'Bắt buộc tải ảnh CCCD mặt sau khi khai báo mới hoặc đổi số CCCD';
    }
    if (needGplxPhoto && !hoSoDocs.gplxUrl) {
      errors.gplxUrl = 'Bắt buộc tải ảnh GPLX khi khai báo mới hoặc nâng hạng / đổi thông tin GPLX';
    }
    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setErr('Hồ sơ chưa đầy đủ hoặc thiếu ảnh giấy tờ bắt buộc, vui lòng kiểm tra các ô được tô đỏ.');
      return;
    }
    try {
      await taiXeApi.saveHoSo({
        ngaySinh: hoSo.ngaySinh,
        cccd: hoSo.cccd,
        soGPLX: hoSo.soGPLX,
        maHang: hoSo.maHang,
        ngayHetHanGPLX: hoSo.ngayHetHanGPLX,
      });
      if (hoSoDocs.cccdFrontUrl) {
        await taiXeApi.addGiayTo({ loaiGT: 'CCCD mặt trước', duongDan: hoSoDocs.cccdFrontUrl, boQuaThongBao: true });
      }
      if (hoSoDocs.cccdBackUrl) {
        await taiXeApi.addGiayTo({ loaiGT: 'CCCD mặt sau', duongDan: hoSoDocs.cccdBackUrl, boQuaThongBao: true });
      }
      if (hoSoDocs.gplxUrl) {
        await taiXeApi.addGiayTo({ loaiGT: `GPLX hạng ${hoSo.maHang}`, duongDan: hoSoDocs.gplxUrl, boQuaThongBao: true });
      }
      setHoSoDocs({ cccdFrontUrl: '', cccdBackUrl: '', gplxUrl: '' });
      await loadAll();
      setFieldErrors({});
      setMsg('Lưu hồ sơ tài xế và ảnh minh chứng thành công (Trạng thái: Chờ duyệt).');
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
    if (!xeDocs.caVetUrl) errors.caVetUrl = 'Bắt buộc tải ảnh Cà-vẹt xe';
    if (!xeDocs.baoHiemUrl) errors.baoHiemUrl = 'Bắt buộc tải ảnh Bảo hiểm xe';
    if (!isMotorbike && !xeDocs.dangKiemUrl) errors.dangKiemUrl = 'Xe tải/bán tải bắt buộc tải ảnh Đăng kiểm';

    setFieldErrors(errors);
    if (Object.keys(errors).length > 0) {
      setErr('Thông tin xe hoặc ảnh giấy tờ xe chưa đầy đủ, vui lòng kiểm tra các ô được tô đỏ.');
      return;
    }
    try {
      const normalizedBienSo = xeForm.bienSo.trim().toUpperCase();
      await taiXeApi.addXe({
        ...xeForm,
        bienSo: normalizedBienSo,
        maLoaiXe: Number(xeForm.maLoaiXe),
        taiTrongKg: Number(xeForm.taiTrongKg),
        hanDangKiem: isMotorbike ? null : xeForm.hanDangKiem || null,
      });
      await taiXeApi.addGiayTo({ bienSo: normalizedBienSo, loaiGT: 'Cà-vẹt xe', duongDan: xeDocs.caVetUrl, boQuaThongBao: true });
      await taiXeApi.addGiayTo({ bienSo: normalizedBienSo, loaiGT: 'Bảo hiểm', duongDan: xeDocs.baoHiemUrl, boQuaThongBao: true });
      if (!isMotorbike && xeDocs.dangKiemUrl) {
        await taiXeApi.addGiayTo({ bienSo: normalizedBienSo, loaiGT: 'Đăng kiểm', duongDan: xeDocs.dangKiemUrl, boQuaThongBao: true });
      }
      setXeForm({
        bienSo: '',
        maLoaiXe: loaiXeList[0]?.maLoaiXe || '',
        taiTrongKg: '',
        kichThuoc: '',
        hanDangKiem: '',
        hanBaoHiem: '',
      });
      setXeDocs({ caVetUrl: '', baoHiemUrl: '', dangKiemUrl: '' });
      await loadAll();
      setFieldErrors({});
      setMsg(`Đã thêm xe ${normalizedBienSo} kèm ảnh giấy tờ (Giấy tờ xe mới đang Chờ Admin duyệt; các xe cũ đã duyệt vẫn hoạt động bình thường).`);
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

  const openEditXe = (x) => {
    setEditXe({
      bienSo: x.bienSo,
      maLoaiXe: x.maLoaiXe,
      tenLoaiXe: x.tenLoaiXe,
      taiTrongKg: x.taiTrongKg,
      kichThuoc: x.kichThuoc || '',
      hanDangKiem: x.hanDangKiem || '',
      hanBaoHiem: x.hanBaoHiem || '',
    });
    setEditXeDocs({ baoHiemUrl: '', dangKiemUrl: '' });
    setEditXeErr('');
  };

  const handleSaveEditXe = async (e) => {
    e.preventDefault();
    if (!editXe) return;
    setEditXeErr('');
    const editIsMoto = (editXe.tenLoaiXe || '').toLowerCase() === 'xe máy';
    if (!Number(editXe.taiTrongKg) || Number(editXe.taiTrongKg) < 1) {
      setEditXeErr('Tải trọng phải từ 1 kg trở lên');
      return;
    }
    if (!isFutureDate(editXe.hanBaoHiem)) {
      setEditXeErr('Hạn bảo hiểm phải lớn hơn ngày hôm nay');
      return;
    }
    if (!editIsMoto && !isFutureDate(editXe.hanDangKiem)) {
      setEditXeErr('Xe tải/bán tải bắt buộc nhập hạn đăng kiểm còn hiệu lực');
      return;
    }
    setSavingEditXe(true);
    try {
      await taiXeApi.updateXe(editXe.bienSo, {
        bienSo: editXe.bienSo,
        maLoaiXe: Number(editXe.maLoaiXe),
        taiTrongKg: Number(editXe.taiTrongKg),
        kichThuoc: editXe.kichThuoc,
        hanDangKiem: editIsMoto ? null : editXe.hanDangKiem || null,
        hanBaoHiem: editXe.hanBaoHiem,
      });
      if (editXeDocs.baoHiemUrl) {
        await taiXeApi.addGiayTo({ bienSo: editXe.bienSo, loaiGT: 'Bảo hiểm', duongDan: editXeDocs.baoHiemUrl, boQuaThongBao: true });
      }
      if (!editIsMoto && editXeDocs.dangKiemUrl) {
        await taiXeApi.addGiayTo({ bienSo: editXe.bienSo, loaiGT: 'Đăng kiểm', duongDan: editXeDocs.dangKiemUrl, boQuaThongBao: true });
      }
      const bs = editXe.bienSo;
      setEditXe(null);
      await loadAll();
      setMsg(`Đã cập nhật / gia hạn giấy tờ xe ${bs} thành công!`);
    } catch (error) {
      setEditXeErr(error.response?.data?.message || 'Lỗi cập nhật phương tiện');
    } finally {
      setSavingEditXe(false);
    }
  };

  const handleUploadSlotDoc = async (file, targetLoaiGT, targetBienSo, slotKey) => {
    if (!file) return;
    setErr('');
    setMsg('');
    if (!hoSo.daKhaiBao) {
      setErr('Vui lòng lưu Thông tin CCCD & GPLX ở Mục 1 trước khi tải giấy tờ riêng lẻ.');
      return;
    }
    setUploadingKey(slotKey);
    try {
      const uploaded = await profileApi.uploadFile(file, 'drivers');
      await taiXeApi.addGiayTo({
        bienSo: targetBienSo || null,
        loaiGT: targetLoaiGT,
        duongDan: uploaded.url,
      });
      await loadAll();
      setMsg(
        `Đã tải "${targetLoaiGT}"${targetBienSo ? ` (xe ${targetBienSo})` : ''} thành công! Hồ sơ chuyển sang Chờ duyệt và đã gửi thông báo cho Admin.`
      );
    } catch (error) {
      setErr(error.response?.data?.message || 'Lỗi tải giấy tờ (chỉ hỗ trợ JPG/PNG/PDF dưới 5MB)');
    } finally {
      setUploadingKey('');
    }
  };

  const findSlotDoc = (matchFn) => {
    const matched = giayToList.filter(matchFn);
    if (matched.length === 0) return null;
    return matched.sort((a, b) => (b.maGT || 0) - (a.maGT || 0))[0];
  };

  const pendingDocs = giayToList.filter((g) => g.trangThai === 'Chờ duyệt');

  const handleDeleteDoc = async (docItem) => {
    try {
      await taiXeApi.deleteGiayTo(docItem.maGT);
      setDeleteDoc(null);
      await loadAll();
      setMsg(`Đã xóa giấy tờ "${docItem.loaiGT}".`);
    } catch (error) {
      setErr(error.response?.data?.message || 'Không xóa được giấy tờ');
    }
  };

  const renderDocThumb = (url, label, onClear) =>
    url ? (
      <div className="mt-1.5 flex items-center gap-2">
        {isImageUrl(url) ? (
          <img
            src={`${API_ORIGIN}${url}`}
            alt={label}
            onClick={() => setPreviewImg({ url: `${API_ORIGIN}${url}`, title: label })}
            className="w-12 h-12 object-cover rounded border cursor-pointer"
          />
        ) : (
          <a href={`${API_ORIGIN}${url}`} target="_blank" rel="noreferrer" className="text-xs text-brand underline">
            Xem tệp PDF
          </a>
        )}
        <span className="text-[11px] text-emerald-700 font-medium">Đã tải lên</span>
        <button type="button" onClick={onClear} className="text-[11px] text-red-600 hover:underline">
          Gỡ
        </button>
      </div>
    ) : null;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold text-slate-800">Hồ sơ Tài xế & Phương tiện</h1>
        {hoSo.daKhaiBao && (
          <span
            className={`px-3 py-1 rounded-full text-sm font-semibold ${
              hoSo.trangThaiDuyet === 'Đã duyệt'
                ? 'bg-emerald-100 text-emerald-800'
                : hoSo.trangThaiDuyet === 'Từ chối'
                ? 'bg-red-100 text-red-800'
                : 'bg-amber-100 text-amber-800'
            }`}
          >
            Trạng thái: {hoSo.trangThaiDuyet}
          </span>
        )}
      </div>

      {hoSo.lyDoTuChoi && (
        <div className="p-3 bg-amber-50 border border-amber-200 rounded-lg text-sm text-amber-800">
          Lý do từ chối: <b>{hoSo.lyDoTuChoi}</b>
        </div>
      )}
      {pendingDocs.length > 0 && (
        <div className="p-3.5 bg-amber-50 border border-amber-200 rounded-xl text-sm text-amber-900 space-y-1.5">
          <div className="font-semibold">
            Đang chờ Admin duyệt ({pendingDocs.length} loại giấy tờ):
          </div>
          <div className="flex flex-wrap gap-1.5">
            {pendingDocs.map((g) => (
              <span key={g.maGT} className="px-2.5 py-0.5 rounded-full bg-amber-100 border border-amber-300 text-amber-900 text-xs font-semibold">
                {g.loaiGT}{g.bienSo ? ` (${g.bienSo})` : ''}
              </span>
            ))}
          </div>
        </div>
      )}
      {msg && <div className="p-3 bg-green-50 text-green-700 rounded-lg border border-green-200 text-sm">{msg}</div>}
      {err && <div className="p-3 bg-red-50 text-red-700 rounded-lg border border-red-200 text-sm">{err}</div>}

      {/* Form 1: CCCD & GPLX kèm ảnh bắt buộc khi khai báo / nâng hạng */}
      <form onSubmit={handleSaveHoSo} className="bg-white p-5 rounded-xl border border-slate-200 grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="md:col-span-3 flex flex-wrap items-center justify-between gap-2">
          <h2 className="font-semibold text-lg">1. Thông tin CCCD & GPLX (QĐ2)</h2>
          <span className="text-xs text-slate-500">Khi khai báo mới hoặc nâng hạng GPLX cần tải ảnh minh chứng đi kèm để Admin duyệt.</span>
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Ngày sinh (≥ 18 tuổi) <span className="text-red-600">*</span></label>
          <input required type="date" max={today} value={hoSo.ngaySinh || ''} onChange={(e) => setHoSo({ ...hoSo, ngaySinh: e.target.value })} className={inputClass('ngaySinh')} />
          {errorText('ngaySinh')}
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">CCCD (12 số) <span className="text-red-600">*</span></label>
          <input required inputMode="numeric" maxLength={12} value={hoSo.cccd || ''} onChange={(e) => setHoSo({ ...hoSo, cccd: e.target.value })} className={inputClass('cccd')} />
          {errorText('cccd')}
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Số GPLX <span className="text-red-600">*</span></label>
          <input required value={hoSo.soGPLX || ''} onChange={(e) => setHoSo({ ...hoSo, soGPLX: e.target.value })} className={inputClass('soGPLX')} />
          {errorText('soGPLX')}
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Hạng GPLX <span className="text-red-600">*</span></label>
          <select value={hoSo.maHang || 'A1'} onChange={(e) => setHoSo({ ...hoSo, maHang: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm">
            {hangList.map((h) => (
              <option key={h.maHang} value={h.maHang}>{h.maHang} — {h.tenhang || h.tenHang}</option>
            ))}
          </select>
        </div>
        <div>
          <label className="block text-xs font-medium text-slate-600 mb-1">Ngày hết hạn GPLX <span className="text-red-600">*</span></label>
          <input required type="date" min={today} value={hoSo.ngayHetHanGPLX || ''} onChange={(e) => setHoSo({ ...hoSo, ngayHetHanGPLX: e.target.value })} className={inputClass('ngayHetHanGPLX')} />
          {errorText('ngayHetHanGPLX')}
        </div>
        <div className="hidden md:block" />

        {/* Ảnh CCCD (2 mặt) & Ảnh GPLX ngay trong Form 1 */}
        <div className={`p-3 rounded-lg border ${fieldErrors.cccdFrontUrl ? 'border-red-400 bg-red-50' : 'border-slate-200 bg-slate-50'}`}>
          <label className="block text-xs font-semibold text-slate-700 mb-1">
            Ảnh CCCD mặt trước {needCccdFront ? <span className="text-red-600">* (bắt buộc)</span> : <span className="text-emerald-700">(đã có — tải nếu muốn đổi)</span>}
          </label>
          <input
            type="file"
            accept=".jpg,.jpeg,.png,.pdf"
            disabled={uploadingKey === 'cccdFrontUrl'}
            onChange={(e) => {
              const f = e.target.files?.[0];
              e.target.value = '';
              uploadSingleImage(f, 'cccdFrontUrl', (url) => setHoSoDocs((d) => ({ ...d, cccdFrontUrl: url })));
            }}
            className="text-xs w-full"
          />
          {uploadingKey === 'cccdFrontUrl' && <p className="text-xs text-brand-dark mt-1">Đang tải ảnh CCCD mặt trước...</p>}
          {renderDocThumb(hoSoDocs.cccdFrontUrl, 'Ảnh CCCD mặt trước', () => setHoSoDocs((d) => ({ ...d, cccdFrontUrl: '' })))}
          {errorText('cccdFrontUrl')}
        </div>

        <div className={`p-3 rounded-lg border ${fieldErrors.cccdBackUrl ? 'border-red-400 bg-red-50' : 'border-slate-200 bg-slate-50'}`}>
          <label className="block text-xs font-semibold text-slate-700 mb-1">
            Ảnh CCCD mặt sau {needCccdBack ? <span className="text-red-600">* (bắt buộc)</span> : <span className="text-emerald-700">(đã có — tải nếu muốn đổi)</span>}
          </label>
          <input
            type="file"
            accept=".jpg,.jpeg,.png,.pdf"
            disabled={uploadingKey === 'cccdBackUrl'}
            onChange={(e) => {
              const f = e.target.files?.[0];
              e.target.value = '';
              uploadSingleImage(f, 'cccdBackUrl', (url) => setHoSoDocs((d) => ({ ...d, cccdBackUrl: url })));
            }}
            className="text-xs w-full"
          />
          {uploadingKey === 'cccdBackUrl' && <p className="text-xs text-brand-dark mt-1">Đang tải ảnh CCCD mặt sau...</p>}
          {renderDocThumb(hoSoDocs.cccdBackUrl, 'Ảnh CCCD mặt sau', () => setHoSoDocs((d) => ({ ...d, cccdBackUrl: '' })))}
          {errorText('cccdBackUrl')}
        </div>

        <div className={`p-3 rounded-lg border ${fieldErrors.gplxUrl ? 'border-red-400 bg-red-50' : 'border-slate-200 bg-slate-50'}`}>
          <label className="block text-xs font-semibold text-slate-700 mb-1">
            Ảnh GPLX (hạng {hoSo.maHang}) {needGplxPhoto ? <span className="text-red-600">* (bắt buộc)</span> : <span className="text-emerald-700">(đã có — tải nếu nâng hạng)</span>}
          </label>
          <input
            type="file"
            accept=".jpg,.jpeg,.png,.pdf"
            disabled={uploadingKey === 'gplxUrl'}
            onChange={(e) => {
              const f = e.target.files?.[0];
              e.target.value = '';
              uploadSingleImage(f, 'gplxUrl', (url) => setHoSoDocs((d) => ({ ...d, gplxUrl: url })));
            }}
            className="text-xs w-full"
          />
          {uploadingKey === 'gplxUrl' && <p className="text-xs text-brand-dark mt-1">Đang tải ảnh GPLX...</p>}
          {renderDocThumb(hoSoDocs.gplxUrl, 'Ảnh GPLX', () => setHoSoDocs((d) => ({ ...d, gplxUrl: '' })))}
          {errorText('gplxUrl')}
        </div>

        <div className="md:col-span-3 flex justify-end">
          <button
            disabled={Boolean(uploadingKey)}
            className="px-6 py-2.5 bg-brand text-white rounded-lg text-sm font-semibold hover:bg-brand-dark disabled:opacity-50"
          >
            Lưu hồ sơ tài xế (gửi duyệt)
          </button>
        </div>
      </form>

      {/* Form 2: Phương tiện đã đăng ký + yêu cầu ảnh giấy tờ xe */}
      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="font-semibold text-lg">2. Phương tiện đã đăng ký ({xeList.length})</h2>
          <span className="text-xs text-slate-500">Thêm xe mới bắt buộc đính kèm ảnh Cà-vẹt, Bảo hiểm (và Đăng kiểm nếu là xe tải/bán tải).</span>
        </div>

        <form onSubmit={handleAddXe} className="space-y-3 p-4 rounded-xl bg-slate-50 border border-slate-200">
          <div className="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-6 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Biển số <span className="text-red-600">*</span></label>
              <input required placeholder="vd 59X1-99999" value={xeForm.bienSo} onChange={(e) => setXeForm({ ...xeForm, bienSo: e.target.value })} className={inputClass('bienSo')} />
              {errorText('bienSo')}
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Loại xe <span className="text-red-600">*</span></label>
              <select value={xeForm.maLoaiXe} onChange={(e) => setXeForm({ ...xeForm, maLoaiXe: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm bg-white">
                {loaiXeList.map((lx) => (
                  <option key={lx.maLoaiXe} value={lx.maLoaiXe}>{lx.tenLoaiXe}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Tải trọng (kg) <span className="text-red-600">*</span></label>
              <input required type="number" min="1" placeholder="vd 500" value={xeForm.taiTrongKg} onChange={(e) => setXeForm({ ...xeForm, taiTrongKg: e.target.value })} className={inputClass('taiTrongKg')} />
              {errorText('taiTrongKg')}
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Kích thước thùng</label>
              <input placeholder="vd 2.0x1.4x1.2m" value={xeForm.kichThuoc} onChange={(e) => setXeForm({ ...xeForm, kichThuoc: e.target.value })} className="w-full border rounded-lg px-3 py-2 text-sm bg-white" />
            </div>
            {!isMotorbike && (
              <div>
                <label className="block text-xs font-medium text-slate-600 mb-1">Hạn đăng kiểm <span className="text-red-600">*</span></label>
                <input required type="date" min={today} value={xeForm.hanDangKiem} onChange={(e) => setXeForm({ ...xeForm, hanDangKiem: e.target.value })} className={inputClass('hanDangKiem')} />
                {errorText('hanDangKiem')}
              </div>
            )}
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Hạn bảo hiểm <span className="text-red-600">*</span></label>
              <input required type="date" min={today} value={xeForm.hanBaoHiem} onChange={(e) => setXeForm({ ...xeForm, hanBaoHiem: e.target.value })} className={inputClass('hanBaoHiem')} />
              {errorText('hanBaoHiem')}
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-3 pt-1">
            <div className={`p-3 rounded-lg border bg-white ${fieldErrors.caVetUrl ? 'border-red-400 bg-red-50' : 'border-slate-200'}`}>
              <label className="block text-xs font-semibold text-slate-700 mb-1">
                Ảnh Cà-vẹt xe <span className="text-red-600">* (bắt buộc)</span>
              </label>
              <input
                type="file"
                accept=".jpg,.jpeg,.png,.pdf"
                disabled={uploadingKey === 'caVetUrl'}
                onChange={(e) => {
                  const f = e.target.files?.[0];
                  e.target.value = '';
                  uploadSingleImage(f, 'caVetUrl', (url) => setXeDocs((d) => ({ ...d, caVetUrl: url })));
                }}
                className="text-xs w-full"
              />
              {uploadingKey === 'caVetUrl' && <p className="text-xs text-brand-dark mt-1">Đang tải ảnh Cà-vẹt...</p>}
              {renderDocThumb(xeDocs.caVetUrl, 'Ảnh Cà-vẹt xe', () => setXeDocs((d) => ({ ...d, caVetUrl: '' })))}
              {errorText('caVetUrl')}
            </div>

            <div className={`p-3 rounded-lg border bg-white ${fieldErrors.baoHiemUrl ? 'border-red-400 bg-red-50' : 'border-slate-200'}`}>
              <label className="block text-xs font-semibold text-slate-700 mb-1">
                Ảnh Bảo hiểm xe <span className="text-red-600">* (bắt buộc)</span>
              </label>
              <input
                type="file"
                accept=".jpg,.jpeg,.png,.pdf"
                disabled={uploadingKey === 'baoHiemUrl'}
                onChange={(e) => {
                  const f = e.target.files?.[0];
                  e.target.value = '';
                  uploadSingleImage(f, 'baoHiemUrl', (url) => setXeDocs((d) => ({ ...d, baoHiemUrl: url })));
                }}
                className="text-xs w-full"
              />
              {uploadingKey === 'baoHiemUrl' && <p className="text-xs text-brand-dark mt-1">Đang tải ảnh Bảo hiểm...</p>}
              {renderDocThumb(xeDocs.baoHiemUrl, 'Ảnh Bảo hiểm xe', () => setXeDocs((d) => ({ ...d, baoHiemUrl: '' })))}
              {errorText('baoHiemUrl')}
            </div>

            {!isMotorbike && (
              <div className={`p-3 rounded-lg border bg-white ${fieldErrors.dangKiemUrl ? 'border-red-400 bg-red-50' : 'border-slate-200'}`}>
                <label className="block text-xs font-semibold text-slate-700 mb-1">
                  Ảnh Đăng kiểm xe <span className="text-red-600">* (bắt buộc)</span>
                </label>
                <input
                  type="file"
                  accept=".jpg,.jpeg,.png,.pdf"
                  disabled={uploadingKey === 'dangKiemUrl'}
                  onChange={(e) => {
                    const f = e.target.files?.[0];
                    e.target.value = '';
                    uploadSingleImage(f, 'dangKiemUrl', (url) => setXeDocs((d) => ({ ...d, dangKiemUrl: url })));
                  }}
                  className="text-xs w-full"
                />
                {uploadingKey === 'dangKiemUrl' && <p className="text-xs text-brand-dark mt-1">Đang tải ảnh Đăng kiểm...</p>}
                {renderDocThumb(xeDocs.dangKiemUrl, 'Ảnh Đăng kiểm xe', () => setXeDocs((d) => ({ ...d, dangKiemUrl: '' })))}
                {errorText('dangKiemUrl')}
              </div>
            )}
          </div>

          <div className="flex justify-end">
            <button
              disabled={Boolean(uploadingKey)}
              className="px-5 py-2 bg-brand text-white rounded-lg text-sm font-semibold hover:bg-brand-dark disabled:opacity-50"
            >
              + Thêm xe & Lưu ảnh giấy tờ
            </button>
          </div>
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
                <th className="p-2">Giấy tờ gắn xe</th>
                <th className="p-2"></th>
              </tr>
            </thead>
            <tbody>
              {xeList.map((x) => {
                const countDocs = giayToList.filter((g) => g.bienSo === x.bienSo).length;
                return (
                  <tr key={x.bienSo} className="border-t">
                    <td className="p-2 font-semibold">{x.bienSo}</td>
                    <td className="p-2">{x.tenLoaiXe}</td>
                    <td className="p-2">{x.taiTrongKg} kg</td>
                    <td className="p-2">{x.hanDangKiem || 'Không áp dụng'}</td>
                    <td className="p-2">{x.hanBaoHiem}</td>
                    <td className="p-2">
                      <span className={`px-2 py-0.5 rounded-full text-xs font-semibold ${countDocs > 0 ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700'}`}>
                        {countDocs} tệp
                      </span>
                    </td>
                    <td className="p-2 flex items-center gap-2">
                      <button type="button" onClick={() => openEditXe(x)} className="text-brand-dark hover:underline text-xs font-semibold">
                        Gia hạn / Sửa
                      </button>
                      <button type="button" onClick={() => setDeleteBienSo(x.bienSo)} className="text-red-600 hover:underline text-xs">
                        Xóa
                      </button>
                    </td>
                  </tr>
                );
              })}
              {xeList.length === 0 && (
                <tr><td colSpan={7} className="p-4 text-center text-slate-400">Chưa đăng ký phương tiện nào</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Mục 3: Upload riêng theo từng loại giấy tờ (Cá nhân & Từng phương tiện) */}
      <div className="bg-white p-5 rounded-xl border border-slate-200 space-y-5">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <h2 className="font-semibold text-lg">3. Giấy tờ minh chứng theo từng loại ({giayToList.length} đã nộp)</h2>
            <p className="text-xs text-slate-500 mt-0.5">
              Mỗi loại giấy tờ có ô tải lên / cập nhật riêng. Khi tải mới hoặc cập nhật, giấy tờ sẽ chuyển trạng thái <b>Chờ duyệt</b> và gửi thông báo tới Admin.
            </p>
          </div>
        </div>

        {/* 3A: Giấy tờ cá nhân tài xế */}
        <div className="space-y-2.5">
          <h3 className="text-sm font-semibold text-slate-700">3A. Giấy tờ cá nhân Tài xế</h3>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
            {[
              {
                key: 'personal-cccd-front',
                title: 'CCCD mặt trước',
                saveType: 'CCCD mặt trước',
                required: true,
                doc: findSlotDoc((g) => !g.bienSo && (g.loaiGT || '').toLowerCase() === 'cccd mặt trước'),
              },
              {
                key: 'personal-cccd-back',
                title: 'CCCD mặt sau',
                saveType: 'CCCD mặt sau',
                required: true,
                doc: findSlotDoc((g) => !g.bienSo && (g.loaiGT || '').toLowerCase() === 'cccd mặt sau'),
              },
              {
                key: 'personal-gplx',
                title: `GPLX (hạng ${hoSo.maHang || 'A1'})`,
                saveType: `GPLX hạng ${hoSo.maHang || 'A1'}`,
                required: true,
                doc: findSlotDoc((g) => !g.bienSo && (g.loaiGT || '').toLowerCase().includes('gplx')),
              },
            ].map((slot) => {
              const status = slot.doc ? slot.doc.trangThai || 'Chờ duyệt' : 'Chưa nộp';
              return (
                <div
                  key={slot.key}
                  className={`rounded-xl border p-3.5 space-y-2.5 flex flex-col justify-between ${
                    status === 'Chờ duyệt'
                      ? 'border-amber-300 bg-amber-50/40'
                      : status === 'Đã duyệt'
                      ? 'border-emerald-200 bg-emerald-50/30'
                      : status === 'Từ chối'
                      ? 'border-red-300 bg-red-50/40'
                      : 'border-slate-200 bg-slate-50'
                  }`}
                >
                  <div className="space-y-2">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-semibold text-sm text-slate-800">{slot.title}</span>
                      <span className={`px-2 py-0.5 rounded-full text-[11px] font-semibold ${docStatusBadge(status)}`}>
                        {status}
                      </span>
                    </div>
                    {slot.doc ? (
                      <>
                        {isImageUrl(slot.doc.duongDan) ? (
                          <img
                            src={`${API_ORIGIN}${slot.doc.duongDan}`}
                            alt={slot.title}
                            onClick={() => setPreviewImg({ url: `${API_ORIGIN}${slot.doc.duongDan}`, title: slot.doc.loaiGT })}
                            className="w-full h-32 object-cover rounded-lg border bg-white cursor-pointer hover:opacity-90"
                          />
                        ) : (
                          <div className="w-full h-32 rounded-lg border bg-white flex items-center justify-center text-slate-500 text-xs font-semibold">
                            Tệp PDF — {slot.doc.loaiGT}
                          </div>
                        )}
                        {slot.doc.ngayTaiLen && (
                          <div className="text-[11px] text-slate-500">
                            Cập nhật: {new Date(slot.doc.ngayTaiLen).toLocaleString('vi-VN')}
                          </div>
                        )}
                      </>
                    ) : (
                      <div className="w-full h-32 rounded-lg border border-dashed border-slate-300 bg-white flex items-center justify-center text-xs text-slate-400 text-center px-3">
                        Chưa tải ảnh {slot.title}
                      </div>
                    )}
                  </div>

                  <div className="flex items-center justify-between gap-2 pt-2 border-t border-slate-200/70">
                    <label className="cursor-pointer px-3 py-1.5 rounded-lg bg-brand hover:bg-brand-dark text-white text-xs font-semibold">
                      {uploadingKey === slot.key ? 'Đang tải...' : slot.doc ? 'Cập nhật ảnh' : 'Tải ảnh lên'}
                      <input
                        type="file"
                        accept=".jpg,.jpeg,.png,.pdf"
                        disabled={uploadingKey === slot.key}
                        onChange={(e) => {
                          const f = e.target.files?.[0];
                          e.target.value = '';
                          handleUploadSlotDoc(f, slot.saveType, null, slot.key);
                        }}
                        className="hidden"
                      />
                    </label>
                    {slot.doc && (
                      <div className="flex items-center gap-2 text-xs">
                        <a href={`${API_ORIGIN}${slot.doc.duongDan}`} target="_blank" rel="noreferrer" className="text-brand hover:underline font-medium">
                          Xem gốc
                        </a>
                        {!(slot.doc.trangThai === 'Đã duyệt' && hoSo.trangThaiDuyet === 'Đã duyệt') && (
                          <button type="button" onClick={() => setDeleteDoc(slot.doc)} className="text-red-600 hover:underline font-medium">
                            Xóa
                          </button>
                        )}
                      </div>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* 3B: Giấy tờ riêng cho từng phương tiện */}
        <div className="space-y-3 pt-2 border-t">
          <h3 className="text-sm font-semibold text-slate-700">3B. Giấy tờ theo từng Phương tiện ({xeList.length} xe)</h3>
          {xeList.length === 0 ? (
            <div className="p-4 rounded-xl bg-slate-50 border border-dashed text-center text-xs text-slate-500">
              Hãy thêm phương tiện ở Mục 2 để hiện các ô tải giấy tờ riêng cho từng biển số xe.
            </div>
          ) : (
            <div className="space-y-4">
              {xeList.map((xe) => {
                const xeIsMotorbike = (xe.tenLoaiXe || '').toLowerCase() === 'xe máy';
                const vehicleSlots = [
                  {
                    key: `xe-${xe.bienSo}-cavet`,
                    title: 'Cà-vẹt xe',
                    saveType: 'Cà-vẹt xe',
                    required: true,
                    doc: findSlotDoc((g) => g.bienSo === xe.bienSo && (g.loaiGT || '').toLowerCase().includes('cà-vẹt')),
                  },
                  {
                    key: `xe-${xe.bienSo}-baohiem`,
                    title: 'Bảo hiểm',
                    saveType: 'Bảo hiểm',
                    required: true,
                    doc: findSlotDoc((g) => g.bienSo === xe.bienSo && (g.loaiGT || '').toLowerCase().includes('bảo hiểm')),
                  },
                  {
                    key: `xe-${xe.bienSo}-dangkiem`,
                    title: xeIsMotorbike ? 'Đăng kiểm (không bắt buộc)' : 'Đăng kiểm',
                    saveType: 'Đăng kiểm',
                    required: !xeIsMotorbike,
                    doc: findSlotDoc((g) => g.bienSo === xe.bienSo && (g.loaiGT || '').toLowerCase().includes('đăng kiểm')),
                  },
                ];
                return (
                  <div key={xe.bienSo} className="rounded-xl border border-slate-200 p-4 space-y-3 bg-slate-50/60">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div className="font-bold text-sm text-slate-800">
                        Xe {xe.bienSo} — <span className="text-brand-dark">{xe.tenLoaiXe}</span> ({xe.taiTrongKg} kg)
                      </div>
                      <div className="text-xs text-slate-500">
                        Hạn bảo hiểm: <b>{xe.hanBaoHiem || '—'}</b>
                        {!xeIsMotorbike && <> • Hạn đăng kiểm: <b>{xe.hanDangKiem || '—'}</b></>}
                      </div>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                      {vehicleSlots.map((slot) => {
                        const status = slot.doc
                          ? slot.doc.trangThai || 'Chờ duyệt'
                          : slot.required
                          ? 'Chưa nộp'
                          : 'Không bắt buộc';
                        return (
                          <div
                            key={slot.key}
                            className={`rounded-xl border p-3 space-y-2 bg-white flex flex-col justify-between ${
                              status === 'Chờ duyệt'
                                ? 'border-amber-300'
                                : status === 'Đã duyệt'
                                ? 'border-emerald-200'
                                : status === 'Từ chối'
                                ? 'border-red-300'
                                : 'border-slate-200'
                            }`}
                          >
                            <div className="space-y-2">
                              <div className="flex items-center justify-between gap-1">
                                <span className="font-semibold text-xs text-slate-800">{slot.title}</span>
                                <span className={`px-2 py-0.5 rounded-full text-[10px] font-semibold ${docStatusBadge(status)}`}>
                                  {status}
                                </span>
                              </div>
                              {slot.doc ? (
                                <>
                                  {isImageUrl(slot.doc.duongDan) ? (
                                    <img
                                      src={`${API_ORIGIN}${slot.doc.duongDan}`}
                                      alt={`${slot.title} - ${xe.bienSo}`}
                                      onClick={() => setPreviewImg({ url: `${API_ORIGIN}${slot.doc.duongDan}`, title: `${slot.doc.loaiGT} — Xe ${xe.bienSo}` })}
                                      className="w-full h-28 object-cover rounded-lg border cursor-pointer hover:opacity-90"
                                    />
                                  ) : (
                                    <div className="w-full h-28 rounded-lg border bg-slate-50 flex items-center justify-center text-slate-500 text-xs font-semibold">
                                      Tệp PDF
                                    </div>
                                  )}
                                  {slot.doc.ngayTaiLen && (
                                    <div className="text-[10px] text-slate-500">
                                      Cập nhật: {new Date(slot.doc.ngayTaiLen).toLocaleString('vi-VN')}
                                    </div>
                                  )}
                                </>
                              ) : (
                                <div className="w-full h-28 rounded-lg border border-dashed border-slate-200 bg-slate-50 flex items-center justify-center text-[11px] text-slate-400 text-center px-2">
                                  {slot.required ? `Chưa tải ${slot.saveType}` : 'Không bắt buộc với xe máy'}
                                </div>
                              )}
                            </div>

                            <div className="flex items-center justify-between gap-2 pt-2 border-t">
                              <label className="cursor-pointer px-2.5 py-1 rounded-lg bg-brand hover:bg-brand-dark text-white text-[11px] font-semibold">
                                {uploadingKey === slot.key ? 'Đang tải...' : slot.doc ? 'Cập nhật' : 'Tải lên'}
                                <input
                                  type="file"
                                  accept=".jpg,.jpeg,.png,.pdf"
                                  disabled={uploadingKey === slot.key}
                                  onChange={(e) => {
                                    const f = e.target.files?.[0];
                                    e.target.value = '';
                                    handleUploadSlotDoc(f, slot.saveType, xe.bienSo, slot.key);
                                  }}
                                  className="hidden"
                                />
                              </label>
                              {slot.doc && (
                                <div className="flex items-center gap-2 text-[11px]">
                                  <a href={`${API_ORIGIN}${slot.doc.duongDan}`} target="_blank" rel="noreferrer" className="text-brand hover:underline font-medium">
                                    Xem gốc
                                  </a>
                                  {!(slot.doc.trangThai === 'Đã duyệt' && hoSo.trangThaiDuyet === 'Đã duyệt') && (
                                    <button type="button" onClick={() => setDeleteDoc(slot.doc)} className="text-red-600 hover:underline font-medium">
                                      Xóa
                                    </button>
                                  )}
                                </div>
                              )}
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>

      {/* Modal Gia hạn Bảo hiểm / Đăng kiểm & Sửa thông tin xe */}
      {editXe && (
        <div className="fixed inset-0 z-50 bg-black/50 flex items-center justify-center p-4" onClick={() => setEditXe(null)}>
          <form
            onSubmit={handleSaveEditXe}
            onClick={(e) => e.stopPropagation()}
            className="w-full max-w-lg bg-white rounded-2xl p-5 space-y-4"
          >
            <div className="flex items-center justify-between border-b pb-2.5">
              <div>
                <h3 className="font-bold text-slate-900">Gia hạn giấy tờ & Cập nhật xe {editXe.bienSo}</h3>
                <p className="text-xs text-slate-500">Loại xe: {editXe.tenLoaiXe} — cập nhật hạn mới và tải ảnh minh chứng nếu có.</p>
              </div>
              <button type="button" onClick={() => setEditXe(null)} className="px-2.5 py-1 bg-slate-100 rounded-lg text-xs font-semibold">
                Đóng
              </button>
            </div>

            {editXeErr && <div className="p-2.5 bg-red-50 text-red-700 border border-red-200 rounded-lg text-xs">{editXeErr}</div>}

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm">
              <div>
                <label className="block text-xs font-medium text-slate-600 mb-1">Tải trọng (kg) *</label>
                <input
                  required
                  type="number"
                  min="1"
                  value={editXe.taiTrongKg}
                  onChange={(e) => setEditXe({ ...editXe, taiTrongKg: e.target.value })}
                  className="w-full border rounded-lg px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-600 mb-1">Kích thước thùng</label>
                <input
                  value={editXe.kichThuoc}
                  onChange={(e) => setEditXe({ ...editXe, kichThuoc: e.target.value })}
                  className="w-full border rounded-lg px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-slate-600 mb-1">Hạn bảo hiểm mới *</label>
                <input
                  required
                  type="date"
                  min={today}
                  value={editXe.hanBaoHiem}
                  onChange={(e) => setEditXe({ ...editXe, hanBaoHiem: e.target.value })}
                  className="w-full border rounded-lg px-3 py-2 text-sm"
                />
              </div>
              {(editXe.tenLoaiXe || '').toLowerCase() !== 'xe máy' && (
                <div>
                  <label className="block text-xs font-medium text-slate-600 mb-1">Hạn đăng kiểm mới *</label>
                  <input
                    required
                    type="date"
                    min={today}
                    value={editXe.hanDangKiem}
                    onChange={(e) => setEditXe({ ...editXe, hanDangKiem: e.target.value })}
                    className="w-full border rounded-lg px-3 py-2 text-sm"
                  />
                </div>
              )}
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <div className="p-2.5 rounded-lg border bg-slate-50 space-y-1">
                <label className="block text-xs font-semibold text-slate-700">Ảnh Bảo hiểm mới (tùy chọn)</label>
                <input
                  type="file"
                  accept=".jpg,.jpeg,.png,.pdf"
                  disabled={uploadingKey === 'editBaoHiem'}
                  onChange={(e) => {
                    const f = e.target.files?.[0];
                    e.target.value = '';
                    uploadSingleImage(f, 'editBaoHiem', (url) => setEditXeDocs((d) => ({ ...d, baoHiemUrl: url })));
                  }}
                  className="text-xs w-full"
                />
                {renderDocThumb(editXeDocs.baoHiemUrl, 'Ảnh Bảo hiểm mới', () => setEditXeDocs((d) => ({ ...d, baoHiemUrl: '' })))}
              </div>
              {(editXe.tenLoaiXe || '').toLowerCase() !== 'xe máy' && (
                <div className="p-2.5 rounded-lg border bg-slate-50 space-y-1">
                  <label className="block text-xs font-semibold text-slate-700">Ảnh Đăng kiểm mới (tùy chọn)</label>
                  <input
                    type="file"
                    accept=".jpg,.jpeg,.png,.pdf"
                    disabled={uploadingKey === 'editDangKiem'}
                    onChange={(e) => {
                      const f = e.target.files?.[0];
                      e.target.value = '';
                      uploadSingleImage(f, 'editDangKiem', (url) => setEditXeDocs((d) => ({ ...d, dangKiemUrl: url })));
                    }}
                    className="text-xs w-full"
                  />
                  {renderDocThumb(editXeDocs.dangKiemUrl, 'Ảnh Đăng kiểm mới', () => setEditXeDocs((d) => ({ ...d, dangKiemUrl: '' })))}
                </div>
              )}
            </div>

            <div className="flex justify-end gap-2 pt-2 border-t">
              <button type="button" onClick={() => setEditXe(null)} className="px-4 py-2 border rounded-lg text-sm font-semibold">
                Hủy
              </button>
              <button
                type="submit"
                disabled={savingEditXe || Boolean(uploadingKey)}
                className="px-4 py-2 bg-brand hover:bg-brand-dark text-white rounded-lg text-sm font-semibold disabled:opacity-50"
              >
                {savingEditXe ? 'Đang lưu...' : 'Lưu gia hạn'}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Lightbox xem ảnh phóng to */}
      {previewImg && (
        <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4" onClick={() => setPreviewImg(null)}>
          <div onClick={(e) => e.stopPropagation()} className="max-w-3xl w-full bg-white rounded-2xl p-4 space-y-3">
            <div className="flex items-center justify-between">
              <div className="font-bold text-slate-900">{previewImg.title}</div>
              <button onClick={() => setPreviewImg(null)} className="px-3 py-1 rounded-lg bg-slate-100 text-sm font-semibold">Đóng</button>
            </div>
            <img src={previewImg.url} alt={previewImg.title} className="max-h-[75vh] mx-auto rounded-lg object-contain" />
          </div>
        </div>
      )}

      <ConfirmModal
        open={!!deleteBienSo}
        title={`Xóa xe ${deleteBienSo || ''}?`}
        description="Thao tác này không thể hoàn tác."
        confirmLabel="Xóa xe"
        danger
        onConfirm={() => handleDeleteXe(deleteBienSo)}
        onCancel={() => setDeleteBienSo(null)}
      />

      <ConfirmModal
        open={!!deleteDoc}
        title={`Xóa giấy tờ "${deleteDoc?.loaiGT || ''}"?`}
        description="Giấy tờ này sẽ bị gỡ khỏi hồ sơ tài xế."
        confirmLabel="Xóa giấy tờ"
        danger
        onConfirm={() => handleDeleteDoc(deleteDoc)}
        onCancel={() => setDeleteDoc(null)}
      />
    </div>
  );
}
