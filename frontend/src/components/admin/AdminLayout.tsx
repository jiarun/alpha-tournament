import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../../hooks/useAuth";
import {
  Trophy, Users, ClipboardList, Grid, Calendar,
  Target, GitBranch, LogOut, Menu
} from "lucide-react";
import { useState } from "react";

const navItems = [
  { to: "/admin", label: "Tournaments", icon: Trophy, end: true },
  { to: "/admin/players", label: "Players", icon: Users },
  { to: "/admin/registrations", label: "Registrations", icon: ClipboardList },
  { to: "/admin/groups", label: "Groups", icon: Grid },
  { to: "/admin/scheduling", label: "Scheduling", icon: Calendar },
  { to: "/admin/scoring", label: "Scoring", icon: Target },
  { to: "/admin/knockout", label: "Knockout", icon: GitBranch },
];

export default function AdminLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  const handleLogout = () => { logout(); navigate("/login"); };

  return (
    <div className="flex h-screen bg-gray-50">
      {/* Sidebar */}
      <aside className={`fixed inset-y-0 left-0 z-50 w-64 bg-primary-800 text-white flex flex-col
        transform transition-transform lg:relative lg:translate-x-0
        ${open ? "translate-x-0" : "-translate-x-full"}`}>
        <div className="flex items-center gap-3 px-6 py-5 border-b border-primary-700">
          <Trophy className="w-6 h-6 text-primary-300" />
          <span className="font-bold text-lg">Alpha Tournament</span>
        </div>
        <nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
          {navItems.map(({ to, label, icon: Icon, end }) => (
            <NavLink key={to} to={to} end={end}
              onClick={() => setOpen(false)}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors
                ${isActive ? "bg-primary-600 text-white" : "text-primary-100 hover:bg-primary-700"}`}>
              <Icon className="w-4 h-4" />
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="px-3 py-4 border-t border-primary-700">
          <div className="px-3 py-2 text-xs text-primary-300 mb-1">
            {user?.username} · {user?.role}
          </div>
          <button onClick={handleLogout}
            className="flex items-center gap-3 px-3 py-2.5 w-full rounded-lg text-sm
              text-primary-100 hover:bg-primary-700 transition-colors">
            <LogOut className="w-4 h-4" /> Logout
          </button>
        </div>
      </aside>

      {/* Mobile overlay */}
      {open && <div className="fixed inset-0 z-40 bg-black/40 lg:hidden" onClick={() => setOpen(false)} />}

      {/* Main content */}
      <div className="flex-1 flex flex-col min-w-0 overflow-hidden">
        <header className="bg-white border-b border-gray-200 px-4 py-3 flex items-center gap-3 lg:hidden">
          <button onClick={() => setOpen(true)} className="p-1 rounded-lg hover:bg-gray-100">
            <Menu className="w-5 h-5" />
          </button>
          <span className="font-semibold text-primary-700">Alpha Tournament</span>
        </header>
        <main className="flex-1 overflow-y-auto p-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
