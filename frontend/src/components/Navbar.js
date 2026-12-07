import React from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * Navigation bar - shows different links based on user role.
 */
const Navbar = () => {
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  // highlight current page in nav
  const isActive = (path) => location.pathname === path ? 'nav-link active' : 'nav-link';

  const roleClasses = { ADMIN: 'role-badge admin', MANAGER: 'role-badge manager', EMPLOYEE: 'role-badge employee' };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-brand">
          {/* simple clipboard icon */}
          <svg width="24" height="24" viewBox="0 0 24 24" fill="currentColor">
            <path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4" />
          </svg>
          <span>WorkFlowPro</span>
        </Link>

        {isAuthenticated() ? (
          <>
            <div className="navbar-nav">
              <Link to="/dashboard" className={isActive('/dashboard')}>Dashboard</Link>
              <Link to="/tasks" className={isActive('/tasks')}>Tasks</Link>
              {user?.role === 'MANAGER' && <Link to="/tasks/create" className={isActive('/tasks/create')}>Create Task</Link>}
              {user?.role === 'ADMIN' && <Link to="/users" className={isActive('/users')}>Users</Link>}
            </div>

            <div className="user-info">
              <div className="user-badge">
                <span>{user?.fullName}</span>
                <span className={roleClasses[user?.role] || 'role-badge'}>{user?.role}</span>
              </div>
              <button onClick={handleLogout} className="btn btn-secondary btn-sm">Logout</button>
            </div>
          </>
        ) : (
          <div className="navbar-nav">
            <Link to="/login" className={isActive('/login')}>Login</Link>
            <Link to="/register" className="btn btn-primary btn-sm">Register</Link>
          </div>
        )}
      </div>
    </nav>
  );
};

export default Navbar;
