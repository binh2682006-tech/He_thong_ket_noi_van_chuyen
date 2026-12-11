import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ children, allowedRoles }) {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center text-slate-500">
        Đang tải phiên làm việc...
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.maNhom)) {
    return (
      <div className="p-8 text-center">
        <h2 className="text-2xl font-bold text-red-600">403 — Không có quyền truy cập</h2>
        <p className="text-slate-600 mt-2">Vai trò hiện tại ({user.vaiTro}) không được phép truy cập trang này.</p>
      </div>
    );
  }

  return children;
}
