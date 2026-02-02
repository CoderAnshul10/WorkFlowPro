import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import taskService from '../services/taskService';
import TaskCard from '../components/TaskCard';
import Loading from '../components/Loading';

const TaskList = () => {
  const { user } = useAuth();
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filters, setFilters] = useState({ status: '', priority: '' });

  // refetch when filters change
  useEffect(() => { loadTasks(); }, [filters]);

  const loadTasks = async () => {
    try {
      setLoading(true);
      const data = await taskService.getAllTasks(filters);
      setTasks(data);
    } catch (err) {
      setError(err.message || 'Failed to load tasks');
    } finally {
      setLoading(false);
    }
  };

  const handleFilterChange = (e) => {
    setFilters(prev => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const clearFilters = () => setFilters({ status: '', priority: '' });

  if (loading && tasks.length === 0) {
    return <Loading message="Loading tasks..." />;
  }

  return (
    <div className="task-list-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h1 className="page-title">Tasks</h1>
          <p className="page-subtitle">
            {user?.role === 'EMPLOYEE' 
              ? 'Your assigned tasks' 
              : user?.role === 'MANAGER' 
                ? 'Tasks you created' 
                : 'All tasks in the system'}
          </p>
        </div>
        {user?.role === 'MANAGER' && (
          <Link to="/tasks/create" className="btn btn-primary">
            + Create Task
          </Link>
        )}
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="filters">
        <select
          name="status"
          className="filter-select"
          value={filters.status}
          onChange={handleFilterChange}
        >
          <option value="">All Statuses</option>
          <option value="TODO">To Do</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="COMPLETED">Completed</option>
        </select>

        <select
          name="priority"
          className="filter-select"
          value={filters.priority}
          onChange={handleFilterChange}
        >
          <option value="">All Priorities</option>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
        </select>

        {(filters.status || filters.priority) && (
          <button onClick={clearFilters} className="btn btn-secondary btn-sm">
            Clear Filters
          </button>
        )}
      </div>

      {tasks.length > 0 ? (
        <div className="task-grid">
          {tasks.map(task => (
            <TaskCard key={task.id} task={task} />
          ))}
        </div>
      ) : (
        <div className="card">
          <div className="empty-state">
            <p>No tasks found.</p>
            {filters.status || filters.priority ? (
              <button onClick={clearFilters} className="btn btn-secondary" style={{ marginTop: '1rem' }}>
                Clear Filters
              </button>
            ) : user?.role === 'MANAGER' ? (
              <Link to="/tasks/create" className="btn btn-primary" style={{ marginTop: '1rem' }}>
                Create Your First Task
              </Link>
            ) : null}
          </div>
        </div>
      )}
    </div>
  );
};

export default TaskList;
