import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import taskService from '../services/taskService';
import TaskCard from '../components/TaskCard';
import Loading from '../components/Loading';

/**
 * Dashboard - main landing page after login.
 * Shows stats and recent tasks.
 */
const Dashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState(null);
  const [recentTasks, setRecentTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadDashboard();
  }, [user]);

  const loadDashboard = async () => {
    try {
      setLoading(true);
      
      // different stats endpoint based on role
      const statsData = user?.role === 'EMPLOYEE' 
        ? await taskService.getMyTasksSummary()
        : await taskService.getTaskStats();
      setStats(statsData);
      
      // grab recent tasks - just showing 5 for now
      const tasks = await taskService.getAllTasks();
      setRecentTasks(tasks.slice(0, 5));
      
    } catch (err) {
      setError(err.message || 'Failed to load dashboard');
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <Loading message="Loading dashboard..." />;

  // figure out greeting based on time
  const getGreeting = () => {
    const hr = new Date().getHours();
    if (hr < 12) return 'Good morning';
    if (hr < 18) return 'Good afternoon';
    return 'Good evening';
  };

  const firstName = user?.fullName?.split(' ')[0] || 'there';

  return (
    <div className="dashboard">
      <div className="page-header">
        <h1 className="page-title">{getGreeting()}, {firstName}!</h1>
        <p className="page-subtitle">Here's what's happening with your tasks</p>
      </div>

      {error && <div className="error-message">{error}</div>}

      {/* stats cards */}
      {stats && (
        <div className="stats-grid">
          <div className="card stat-card">
            <div className="stat-label">{user?.role === 'EMPLOYEE' ? 'My Tasks' : 'Total Tasks'}</div>
            <div className="stat-value">{stats?.totalTasks || 0}</div>
          </div>
          <div className="card stat-card todo">
            <div className="stat-label">To Do</div>
            <div className="stat-value">{stats?.todoCount || 0}</div>
          </div>
          <div className="card stat-card in-progress">
            <div className="stat-label">In Progress</div>
            <div className="stat-value">{stats?.inProgressCount || 0}</div>
          </div>
          <div className="card stat-card completed">
            <div className="stat-label">Completed</div>
            <div className="stat-value">{stats?.completedCount || 0}</div>
          </div>
        </div>
      )}

      {/* recent tasks section */}
      <div className="dashboard-section">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
          <h2 className="section-title" style={{ margin: 0 }}>Recent Tasks</h2>
          <Link to="/tasks" className="btn btn-secondary btn-sm">View All</Link>
        </div>

        {recentTasks.length > 0 ? (
          <div className="task-grid">
            {recentTasks.map(task => <TaskCard key={task.id} task={task} />)}
          </div>
        ) : (
          <div className="card">
            <div className="empty-state">
              <p>No tasks yet.</p>
              {user?.role === 'MANAGER' && (
                <Link to="/tasks/create" className="btn btn-primary" style={{ marginTop: '1rem' }}>
                  Create Your First Task
                </Link>
              )}
            </div>
          </div>
        )}
      </div>

      {user?.role === 'MANAGER' && (
        <div style={{ marginTop: '2rem' }}>
          <Link to="/tasks/create" className="btn btn-primary">
            + Create New Task
          </Link>
        </div>
      )}
    </div>
  );
};

export default Dashboard;
