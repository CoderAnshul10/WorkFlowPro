import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import taskService from '../services/taskService';
import userService from '../services/userService';
import Loading from '../components/Loading';

const EditTask = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    priority: 'MEDIUM',
    dueDate: '',
    assignedToId: ''
  });
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchData();
  }, [id]);

  const fetchData = async () => {
    try {
      const [taskData, employeesData] = await Promise.all([
        taskService.getTaskById(id),
        userService.getEmployees()
      ]);

      setFormData({
        title: taskData.title || '',
        description: taskData.description || '',
        priority: taskData.priority || 'MEDIUM',
        dueDate: taskData.dueDate || '',
        assignedToId: taskData.assignedTo?.id || ''
      });
      setEmployees(employeesData);
    } catch (err) {
      setError(err.message || 'Failed to load task');
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);

    try {
      const taskData = {
        ...formData,
        assignedToId: formData.assignedToId ? parseInt(formData.assignedToId) : null
      };

      await taskService.updateTask(id, taskData);
      navigate(`/tasks/${id}`);
    } catch (err) {
      setError(err.message || 'Failed to update task');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <Loading message="Loading task..." />;

  return (
    <div className="edit-task-page">
      <div style={{ marginBottom: '1rem' }}>
        <Link to={`/tasks/${id}`} className="btn btn-secondary btn-sm">
          ← Back to Task
        </Link>
      </div>

      <div className="page-header">
        <h1 className="page-title">Edit Task</h1>
        <p className="page-subtitle">Update task details</p>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="card">
        <div className="card-body">
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="title" className="form-label">
                Title <span style={{ color: 'var(--danger-color)' }}>*</span>
              </label>
              <input
                type="text"
                id="title"
                name="title"
                className="form-input"
                value={formData.title}
                onChange={handleChange}
                placeholder="Enter task title"
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="description" className="form-label">Description</label>
              <textarea
                id="description"
                name="description"
                className="form-textarea"
                value={formData.description}
                onChange={handleChange}
                placeholder="Enter task description (optional)"
                rows={4}
              />
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
              <div className="form-group">
                <label htmlFor="priority" className="form-label">Priority</label>
                <select
                  id="priority"
                  name="priority"
                  className="form-select"
                  value={formData.priority}
                  onChange={handleChange}
                >
                  <option value="LOW">Low</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HIGH">High</option>
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="dueDate" className="form-label">Due Date</label>
                <input
                  type="date"
                  id="dueDate"
                  name="dueDate"
                  className="form-input"
                  value={formData.dueDate}
                  onChange={handleChange}
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="assignedToId" className="form-label">Assign To</label>
              <select
                id="assignedToId"
                name="assignedToId"
                className="form-select"
                value={formData.assignedToId}
                onChange={handleChange}
              >
                <option value="">Unassigned</option>
                {employees.map(employee => (
                  <option key={employee.id} value={employee.id}>
                    {employee.fullName} ({employee.email})
                  </option>
                ))}
              </select>
            </div>

            <div style={{ display: 'flex', gap: '1rem', marginTop: '1.5rem' }}>
              <button 
                type="submit" 
                className="btn btn-primary"
                disabled={submitting}
              >
                {submitting ? 'Saving...' : 'Save Changes'}
              </button>
              <Link to={`/tasks/${id}`} className="btn btn-secondary">
                Cancel
              </Link>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default EditTask;
