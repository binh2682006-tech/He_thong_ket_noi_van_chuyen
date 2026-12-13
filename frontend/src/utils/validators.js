// Bộ hàm kiểm tra dữ liệu dùng chung cho các form.
export const PHONE_REGEX = /^0[0-9]{9}$/;
export const CCCD_REGEX = /^[0-9]{12}$/;
export const PASSWORD_REGEX = /^(?=.*[A-Za-z])(?=.*\d).{8,}$/;
export const BANK_ACCOUNT_REGEX = /^[0-9]{8,20}$/;
export const BIEN_SO_REGEX = /^[0-9]{2}[A-Za-z0-9]{1,3}[- .]?[0-9]{3,5}(\.[0-9]{2})?$/;
// Tên người: chỉ chữ cái (kể cả tiếng Việt có dấu) và khoảng trắng giữa các từ.
export const NAME_REGEX = /^\p{L}+(?:\s\p{L}+)*$/u;

// Gộp nhiều khoảng trắng liên tiếp thành 1 và cắt đầu/cuối.
export function normalizeSpaces(value) {
  return (value || '').trim().replace(/\s+/g, ' ');
}

export function isValidName(value) {
  const v = normalizeSpaces(value);
  return v.length >= 2 && v.length <= 100 && NAME_REGEX.test(v);
}

export function isPhone(value) {
  return PHONE_REGEX.test((value || '').trim());
}

export function isCccd(value) {
  return CCCD_REGEX.test((value || '').trim());
}

export function isStrongPassword(value) {
  return PASSWORD_REGEX.test(value || '');
}

export function isBankAccount(value) {
  return BANK_ACCOUNT_REGEX.test((value || '').trim());
}

export function isBienSo(value) {
  return BIEN_SO_REGEX.test((value || '').trim());
}

// Ngày (YYYY-MM-DD) phải sau hôm nay.
export function isFutureDate(value) {
  if (!value) return false;
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return false;
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return d.getTime() > today.getTime();
}

// Đủ 18 tuổi tại thời điểm hiện tại.
export function isAdult(value, minAge = 18) {
  if (!value) return false;
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return false;
  const now = new Date();
  let age = now.getFullYear() - d.getFullYear();
  const m = now.getMonth() - d.getMonth();
  if (m < 0 || (m === 0 && now.getDate() < d.getDate())) age -= 1;
  return age >= minAge;
}

export function isPositiveNumber(value) {
  const n = Number(value);
  return Number.isFinite(n) && n > 0;
}

// Lấy thông báo lỗi đầu tiên theo từng ô từ phản hồi lỗi của backend.
export function fieldErrorsFrom(error) {
  const data = error?.response?.data;
  if (data?.errors && typeof data.errors === 'object') return data.errors;
  return {};
}
