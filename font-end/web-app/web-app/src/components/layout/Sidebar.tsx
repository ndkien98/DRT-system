import { NavLink } from 'react-router-dom';
import { Bus, MapPin, LayoutDashboard, Map } from 'lucide-react';

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <div className="logo-icon">🚌</div>
        <div>
          <h1>DRT System</h1>
          <span>Demand Responsive Transit</span>
        </div>
      </div>

      <nav className="sidebar-nav">
        <NavLink to="/" className={({ isActive }) => isActive ? 'active' : ''}>
          <MapPin size={20} />
          Đặt chuyến
        </NavLink>
        <NavLink to="/dashboard" className={({ isActive }) => isActive ? 'active' : ''}>
          <LayoutDashboard size={20} />
          Dashboard
        </NavLink>
        <NavLink to="/map" className={({ isActive }) => isActive ? 'active' : ''}>
          <Map size={20} />
          Giám sát bản đồ
        </NavLink>
      </nav>
    </aside>
  );
}
