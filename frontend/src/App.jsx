import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import AppShell from './components/Layout/AppShell';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import ForgotPasswordPage from './pages/ForgotPasswordPage';
import ProfilePage from './pages/ProfilePage';
import DriverProfilePage from './pages/driver/DriverProfilePage';
import AdminModerationPage from './pages/admin/AdminModerationPage';
import CustomerPostsPage from './pages/customer/CustomerPostsPage';
import DriverFeedPage from './pages/driver/DriverFeedPage';
import QuoteComparePage from './pages/shared/QuoteComparePage';
import ChatPage from './pages/shared/ChatPage';
import EscrowPaymentPage from './pages/customer/EscrowPaymentPage';
import TripTrackingPage from './pages/shared/TripTrackingPage';
import DriverWalletPage from './pages/driver/DriverWalletPage';
import RatingDisputePage from './pages/shared/RatingDisputePage';
import AdminOperationsPage from './pages/admin/AdminOperationsPage';

function HomeRedirect() {
  const { user, defaultRouteForRole } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return <Navigate to={defaultRouteForRole(user.maNhom)} replace />;
}

function PlaceholderPage({ title }) {
  return (
    <div className="bg-white rounded-xl shadow-sm border border-slate-200 p-6">
      <h2 className="text-xl font-bold text-slate-800">{title}</h2>
      <p className="text-sm text-slate-500 mt-1">Màn hình đang được kết nối theo kế hoạch 20 phần.</p>
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
          <Route
            path="/"
            element={
              <ProtectedRoute>
                <AppShell />
              </ProtectedRoute>
            }
          >
            <Route index element={<HomeRedirect />} />
            <Route path="profile" element={<ProfilePage />} />
            <Route path="driver/profile" element={<ProtectedRoute allowedRoles={[2]}><DriverProfilePage /></ProtectedRoute>} />
            <Route path="customer/posts" element={<ProtectedRoute allowedRoles={[1]}><CustomerPostsPage /></ProtectedRoute>} />
            <Route path="driver/feed" element={<ProtectedRoute allowedRoles={[2]}><DriverFeedPage /></ProtectedRoute>} />
            <Route path="quotes" element={<QuoteComparePage />} />
            <Route path="chat" element={<ChatPage />} />
            <Route path="customer/escrow" element={<ProtectedRoute allowedRoles={[1]}><EscrowPaymentPage /></ProtectedRoute>} />
            <Route path="trips" element={<TripTrackingPage />} />
            <Route path="driver/wallet" element={<ProtectedRoute allowedRoles={[2]}><DriverWalletPage /></ProtectedRoute>} />
            <Route path="disputes" element={<RatingDisputePage />} />
            <Route path="admin/operations" element={<ProtectedRoute allowedRoles={[3]}><AdminOperationsPage /></ProtectedRoute>} />
            <Route path="admin/moderation" element={<ProtectedRoute allowedRoles={[3]}><AdminModerationPage /></ProtectedRoute>} />
          </Route>
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
