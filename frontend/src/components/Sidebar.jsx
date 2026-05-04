import { NavLink } from 'react-router-dom';
import { LayoutDashboard, AlertTriangle, Map as MapIcon, Settings, Activity } from 'lucide-react';

const Sidebar = () => {
  const navItems = [
    { path: '/dashboard', name: 'Dashboard', icon: LayoutDashboard },
    { path: '/alerts', name: 'Alerts', icon: AlertTriangle },
    { path: '/map', name: 'Live Map', icon: MapIcon },
    { path: '/settings', name: 'Settings', icon: Settings },
  ];

  return (
    <aside className="w-64 glass-panel flex flex-col my-4 ml-4 z-20 border-r-0 rounded-l-2xl rounded-r-none relative overflow-hidden">
      {/* Glow Effect */}
      <div className="absolute top-0 left-1/2 -translate-x-1/2 w-32 h-1 bg-gradient-to-r from-blue-500 to-emerald-400 blur-sm"></div>

      <div className="p-6 flex items-center space-x-3">
        <div className="w-10 h-10 rounded-lg bg-gradient-to-br from-blue-500 to-emerald-400 flex items-center justify-center shadow-lg shadow-blue-500/20">
          <Activity size={24} className="text-white" />
        </div>
        <span className="text-xl font-bold text-transparent bg-clip-text bg-gradient-to-r from-slate-100 to-slate-400">
          SmartCity
        </span>
      </div>

      <nav className="flex-1 px-4 py-6 space-y-2">
        {navItems.map((item) => (
          <NavLink
            key={item.path}
            to={item.path}
            className={({ isActive }) =>
              `flex items-center space-x-3 px-4 py-3 rounded-lg transition-all duration-300 ${
                isActive
                  ? 'bg-blue-500/10 text-blue-400 border border-blue-500/20 shadow-[inset_0_0_20px_rgba(59,130,246,0.05)]'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
              }`
            }
          >
            <item.icon size={20} className="stroke-[1.5]" />
            <span className="font-medium tracking-wide">{item.name}</span>
          </NavLink>
        ))}
      </nav>

      <div className="p-4 mt-auto">
        <div className="glass-card p-4 rounded-xl flex items-center space-x-3">
          <div className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse-slow"></div>
          <span className="text-xs font-semibold text-emerald-400">System Online</span>
        </div>
      </div>
    </aside>
  );
};

export default Sidebar;
