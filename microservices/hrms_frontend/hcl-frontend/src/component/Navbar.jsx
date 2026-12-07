import React from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';

function Navbar({ user, onLogout }) {
  const location = useLocation();
  const navigate = useNavigate();

  const handleLogoutClick = () => {
    if (onLogout) onLogout();
    navigate('/login');
  };

  const navItems = [
    { path: '/dashboard', label: 'Dashboard' },
    { path: '/employees', label: 'Employees' },
    { path: '/attendance', label: 'Attendance' },
    { path: '/payroll', label: 'Payroll' },
  ];

  return (
    <nav className="hrms-navbar py-2">
      <div className="container d-flex flex-wrap align-items-center justify-content-between gap-3">
        <Link
          to={user ? '/dashboard' : '/login'}
          className="d-flex align-items-center gap-2 text-decoration-none"
        >
          <span className="hrms-brand-badge">HR</span>
          <div>
            <div className="fw-bold text-dark lh-1" style={{ fontSize: '1.05rem', fontFamily: 'var(--font-display)' }}>
              HRMS Studio
            </div>
            <small className="text-muted d-inline-flex align-items-center gap-1" style={{ fontSize: '0.72rem' }}>
              <span className="hrms-status-dot" />
              <span>Gateway :8080</span>
            </small>
          </div>
        </Link>

        {user ? (
          <div className="hrms-nav-pill-group d-flex flex-wrap align-items-center gap-1">
            {navItems.map((item) => (
              <Link
                key={item.path}
                to={item.path}
                className={`hrms-nav-link ${location.pathname === item.path ? 'active' : ''}`}
              >
                {item.label}
              </Link>
            ))}
          </div>
        ) : null}

        <div className="d-flex align-items-center gap-2">
          {!user ? (
            <>
              <Link
                className={`hrms-nav-link ${location.pathname === '/login' ? 'active' : ''}`}
                to="/login"
              >
                Login
              </Link>
              <Link
                className="btn btn-primary btn-sm px-3 py-2"
                to="/registeration"
              >
                Register Employee
              </Link>
            </>
          ) : (
            <>
              <span
                className={`hrms-pill ${
                  (user.role || '').toUpperCase() === 'ADMIN'
                    ? 'hrms-pill-coral'
                    : 'hrms-pill-blue'
                }`}
              >
                {(user.role || 'EMPLOYEE').toUpperCase()}
              </span>
              <span className="hrms-pill hrms-pill-mono" style={{ backgroundColor: 'var(--bg-subtle)', color: 'var(--text-primary)' }}>
                EMP #{user.emp_id}
              </span>
              <button
                className="btn btn-sm btn-outline-danger px-3"
                onClick={handleLogoutClick}
              >
                Logout
              </button>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}

export default Navbar;
