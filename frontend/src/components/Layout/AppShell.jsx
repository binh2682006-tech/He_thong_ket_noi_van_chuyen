import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { LogOut, Truck, User } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import NotificationBell from '../NotificationBell';

export default function AppShell({ headerExtra }) {
  const { user, menus, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const grouped = menus.reduce((acc, item) => {
    const g = item.nhom || 'Chức năng';
    if (!acc[g]) acc[g] = [];
    acc[g].push(item);
    return acc;
  }, {});

  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-slate-50">
      {/* Desktop Sidebar */}
      <aside className="hidden md:flex md:flex-col md:w-64 bg-white border-r border-slate-200 p-4">
        <Link to="/" className="flex items-center gap-2 text-blue-700 font-bold text-lg mb-6">
          <Truck className="w-6 h-6" />
          <span>TTNPB Logistics</span>
        </Link>
        <nav className="flex-1 space-y-5 overflow-y-auto">
          {Object.entries(grouped).map(([groupName, items]) => (
            <div key={groupName}>
              <div className="text-xs font-semibold uppercase tracking-wider text-slate-400 px-3 mb-2">
                {groupName}
              </div>
              <div className="space-y-1">
                {items.map((item) => (
                  <NavLink
                    key={item.maCN}
                    to={item.url}
                    className={({ isActive }) =>
                      `block px-3 py-2 rounded-lg text-sm font-medium transition ${
                        isActive
                          ? 'bg-blue-50 text-blue-700 font-semibold'
                          : 'text-slate-700 hover:bg-slate-100'
                      }`
                    }
                  >
                    {item.tenCN}
                  </NavLink>
                ))}
              </div>
            </div>
          ))}
        </nav>
        <button
          onClick={handleLogout}
          className="mt-4 flex items-center justify-center gap-2 w-full py-2 text-sm font-medium text-red-600 hover:bg-red-50 rounded-lg border border-red-200"
        >
          <LogOut className="w-4 h-4" /> Đăng xuất
        </button>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col min-w-0 pb-16 md:pb-0">
        <header className="h-14 bg-white border-b border-slate-200 px-4 flex items-center justify-between sticky top-0 z-20">
          <div className="flex items-center gap-2 md:hidden text-blue-700 font-bold">
            <Truck className="w-5 h-5" />
            <span>TTNPB</span>
          </div>
          <div className="hidden md:block text-sm text-slate-500">
            Xin chào, <span className="font-semibold text-slate-800">{user?.hoTen}</span> ({user?.vaiTro})
          </div>
          <div className="flex items-center gap-3">
            <NotificationBell />
            {headerExtra}
            <Link to="/profile" className="flex items-center gap-1.5 text-sm text-slate-700 hover:text-blue-600">
              <User className="w-4 h-4" />
              <span className="hidden sm:inline">{user?.hoTen}</span>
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
        {menus.slice(0, 5).map((item) => (
          <NavLink
            key={item.maCN}
            to={item.url}
            className={({ isActive }) =>
              `text-[11px] text-center px-2 py-1 rounded ${
                isActive ? 'text-blue-700 font-bold' : 'text-slate-600'
              }`
            }
          >
            {item.tenCN.split(' ').slice(0, 2).join(' ')}
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
