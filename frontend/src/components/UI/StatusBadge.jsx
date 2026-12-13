// Badge trạng thái dùng chung cho mọi màn hình.
// Xanh dương chỉ dùng cho thông tin (đã chọn / đang vận chuyển).
const TONE = {
  amber: 'bg-amber-100 text-amber-800',
  green: 'bg-emerald-100 text-emerald-800',
  sky: 'bg-sky-100 text-sky-800',
  slate: 'bg-slate-200 text-slate-700',
  red: 'bg-red-100 text-red-700',
};

const STATUS_TONE = {
  'Chờ duyệt': 'amber',
  'Chờ xác nhận': 'amber',
  'Chờ xử lý': 'amber',
  'Đang giữ trung gian': 'amber',
  'Đã duyệt': 'green',
  'Còn hiệu lực': 'green',
  'Đã thanh toán': 'green',
  'Hoàn thành': 'green',
  'Đã giải ngân': 'green',
  'Đã hoàn tiền': 'green',
  'Đã chọn tài xế': 'sky',
  'Đang vận chuyển': 'sky',
  'Đang giao hàng': 'sky',
  'Được chọn': 'sky',
  'Đã hủy': 'red',
  'Bị khóa': 'red',
  Từ chối: 'red',
  'Từ chối duyệt': 'red',
  'Thất bại': 'red',
  'Rút lại': 'red',
  'Hết hạn': 'slate',
  'Chưa thanh toán': 'slate',
};

export default function StatusBadge({ status, label, tone, className = '' }) {
  const text = label ?? status ?? '';
  const resolved = tone || STATUS_TONE[text] || 'slate';
  return (
    <span
      className={`inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold whitespace-nowrap ${
        TONE[resolved] || TONE.slate
      } ${className}`}
    >
      {text}
    </span>
  );
}
