import React, { useState, useEffect } from 'react';
import userService from '../services/userService';
import Loading from '../components/Loading';

const UserList = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filterRole, setFilterRole] = useState('');

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      setLoading(true);
      const data = await userService.getAllUsers();
      setUsers(data);
    } catch (err) {
      setError(err.message || 'Failed to load users');
    } finally {
      setLoading(false);
    }
  };

  const roleClasses = { ADMIN: 'role-badge admin', MANAGER: 'role-badge manager', EMPLOYEE: 'role-badge employee' };

  const getInitials = (name) => {
    if (!name) return '?';
    return name.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2);
  };

  const formatDate = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { 
      month: 'short', 
      day: 'numeric', 
      year: 'numeric' 
    });
  };

  const filteredUsers = filterRole 
    ? users.filter(user => user.role === filterRole)
    : users;

  if (loading) return <Loading message="Loading users..." />;

  return (
    <div className="user-list-page">
      <div className="page-header">
        <h1 className="page-title">Users</h1>
        <p className="page-subtitle">Manage system users</p>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="filters">
        <select
          className="filter-select"
          value={filterRole}
          onChange={(e) => setFilterRole(e.target.value)}
        >
          <option value="">All Roles</option>
          <option value="ADMIN">Admin</option>
          <option value="MANAGER">Manager</option>
          <option value="EMPLOYEE">Employee</option>
        </select>

        <span style={{ color: 'var(--text-muted)', alignSelf: 'center' }}>
          {filteredUsers.length} user{filteredUsers.length !== 1 ? 's' : ''}
        </span>
      </div>

      {filteredUsers.length > 0 ? (
        <div className="user-list">
          {filteredUsers.map(user => (
            <div key={user.id} className="card user-card">
              <div className="user-details">
                <div className="user-avatar">
                  {getInitials(user.fullName)}
                </div>
                <div>
                  <div className="user-name">{user.fullName}</div>
                  <div className="user-email">{user.email}</div>
                </div>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                <span className={roleClasses[user.role] || 'role-badge'}>
                  {user.role}
                </span>
                <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                  Joined {formatDate(user.createdAt)}
                </span>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="card">
          <div className="empty-state">
            <p>No users found.</p>
          </div>
        </div>
      )}
    </div>
  );
};

export default UserList;
