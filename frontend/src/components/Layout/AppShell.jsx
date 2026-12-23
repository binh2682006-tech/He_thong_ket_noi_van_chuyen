import { useEffect, useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  ClipboardList,
  CreditCard,
  IdCard,
  LogOut,
  MapPin,
  MessageSquare,
  ListChecks,
  PackagePlus,
  Settings,
  ShieldCheck,
  Star,
  Tags,
  Truck,
  User,
  Wallet,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import NotificationBell from '../NotificationBell';
import { viApi } from '../../api/viApi';
import { tinNhanApi } from '../../api/tinNhanApi';

const MENU_ICONS = {
  '/profile': User,
  '/driver/profile': IdCard,
  '/customer/posts': PackagePlus,
  '/customer/my-posts': ListChecks,
  '/driver/feed': ClipboardList,
  '/quotes': Tags,
  '/chat': MessageSquare,
  '/trips': MapPin,
  '/customer/escrow': CreditCard,
  '/driver/wallet': Wallet,
  '/disputes': Star,
  '/admin/moderation': ShieldCheck,
  '/admin/operations': Settings,
};

export default function AppShell({ headerExtra }) {
  const { user, menus, logout } = useAuth();
  const navigate = useNavigate();
  const [balance, setBalance] = useState(null);
  const [unreadChat, setUnreadChat] = useState(0);

  useEffect(() => {
    if (!user?.maTK) {
      setUnreadChat(0);
      return;
    }
    const fetchUnreadChat = () => {
      tinNhanApi
        .getUnreadCount()
        .then((res) => setUnreadChat(Number(res?.unreadCount || 0)))
        .catch(() => {});
    };
    fetchUnreadChat();
    const timer = setInterval(fetchUnreadChat, 5000);
    window.addEventListener('chat-unread-changed', fetchUnreadChat);
    return () => {
      clearInterval(timer);
      window.removeEventListener('chat-unread-changed', fetchUnreadChat);
    };
  }, [user?.maTK]);

  useEffect(() => {
    if (user?.maNhom !== 2) {
      setBalance(null);
      return;
    }
    viApi
      .getWallet()
      .then((w) => setBalance(Number(w?.soDu || 0)))
      .catch(() => setBalance(null));
  }, [user?.maNhom]);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const visibleMenus = (menus || []).filter(
    (item) => !(user?.maNhom === 1 && item.url === '/quotes'),
  );

  const grouped = visibleMenus.reduce((acc, item) => {
    const g = item.nhom || 'Chức năng';
    if (!acc[g]) acc[g] = [];
    acc[g].push(item);
    return acc;
  }, {});

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-slate-50">
      {/* Desktop Sidebar */}
      <aside className="hidden md:flex md:flex-col md:w-64 bg-white border-r border-slate-200 p-4">
        <Link to="/" className="flex items-center gap-2.5 mb-6 px-2">
          <span className="w-9 h-9 rounded-xl bg-brand text-white flex items-center justify-center">
            <Truck className="w-5 h-5" />
          </span>
          <span className="font-bold text-lg text-slate-900 leading-tight">
            TTNPB <span className="text-brand">Logistics</span>
          </span>
        </Link>
        <nav className="flex-1 space-y-5 overflow-y-auto">
          {Object.entries(grouped).map(([groupName, items]) => (
            <div key={groupName}>
              <div className="text-[11px] font-semibold uppercase tracking-wider text-slate-400 px-3 mb-1.5">
                {groupName}
              </div>
              <div className="space-y-1">
                {items.map((item) => {
                  const Icon = MENU_ICONS[item.url] || ClipboardList;
                  return (
                    <NavLink
                      key={item.maCN}
                      to={item.url}
                      className={({ isActive }) =>
                        `flex items-center gap-2.5 px-3 py-2 rounded-xl text-sm transition ${
                          isActive
                            ? 'bg-brand-soft text-brand-dark font-semibold'
                            : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                        }`
                      }
                    >
                      <Icon className="w-4 h-4 shrink-0" />
                      <span className="truncate">{item.tenCN}</span>
                      {item.url === '/chat' && unreadChat > 0 && (
                        <span
                          aria-label={`${unreadChat} tin nhắn chưa đọc`}
                          className="ml-auto inline-flex items-center justify-center min-w-[20px] h-5 px-1.5 rounded-full bg-red-600 text-white text-[10px] font-bold"
                        >
                          {unreadChat > 99 ? '99+' : unreadChat}
                        </span>
                      )}
                    </NavLink>
                  );
                })}
              </div>
            </div>
          ))}
        </nav>
        <button
          onClick={handleLogout}
          className="mt-4 flex items-center justify-center gap-2 w-full py-2 text-sm font-medium text-red-600 hover:bg-red-50 rounded-xl border border-red-200"
        >
          <LogOut className="w-4 h-4" /> Đăng xuất
        </button>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col min-w-0 pb-16 md:pb-0">
        <header className="h-14 bg-white border-b border-slate-200 px-4 flex items-center justify-between sticky top-0 z-20">
          <div className="flex items-center gap-2 md:hidden font-bold text-slate-900">
            <span className="w-7 h-7 rounded-lg bg-brand text-white flex items-center justify-center">
              <Truck className="w-4 h-4" />
            </span>
            <span>TTNPB</span>
          </div>
          <div className="hidden md:flex items-center gap-2 text-sm text-slate-500">
            <span>
              Xin chào, <span className="font-semibold text-slate-800">{user?.hoTen}</span>
            </span>
            <span className="px-2 py-0.5 rounded-full bg-brand-soft text-brand-dark text-xs font-semibold">
              {user?.vaiTro}
            </span>
          </div>
          <div className="flex items-center gap-3">
            {balance != null && (
              <Link
                to="/driver/wallet"
                className="hidden sm:flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-slate-900 text-white text-xs font-semibold"
              >
                <Wallet className="w-3.5 h-3.5" />
                {balance.toLocaleString()} đ
              </Link>
            )}
            <NotificationBell />
            {headerExtra}
            <Link
              to="/profile"
              className="flex items-center gap-1.5 text-sm text-slate-700 hover:text-brand"
            >
              <User className="w-4 h-4" />
              <span className="hidden sm:inline max-w-[120px] truncate">{user?.hoTen}</span>
            </Link>
            <button
              onClick={handleLogout}
              className="md:hidden p-1.5 text-red-600 hover:bg-red-50 rounded-lg"
              title="Đăng xuất"
            >
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        </header>

        <main className="flex-1 p-4 md:p-6 max-w-7xl w-full mx-auto">
          <Outlet />
        </main>
      </div>

      {/* Mobile Bottom Tab Bar */}
      <nav className="md:hidden fixed bottom-0 left-0 right-0 bg-white border-t border-slate-200 flex justify-around py-2 z-30">
        {visibleMenus.slice(0, 5).map((item) => (
          <NavLink
            key={item.maCN}
            to={item.url}
            className={({ isActive }) =>
              `relative text-[11px] text-center px-2 py-1 rounded ${
                isActive ? 'text-brand font-bold' : 'text-slate-600'
              }`
            }
          >
            {item.tenCN.split(' ').slice(0, 2).join(' ')}
            {item.url === '/chat' && unreadChat > 0 && (
              <span className="absolute top-0.5 right-0.5 w-2 h-2 rounded-full bg-red-600" />
            )}
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
