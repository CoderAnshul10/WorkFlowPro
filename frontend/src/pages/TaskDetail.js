import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import taskService from '../services/taskService';
import Loading from '../components/Loading';

const TaskDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [task, setTask] = useState(null);
  const [comments, setComments] = useState([]);
  const [newComment, setNewComment] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [statusUpdating, setStatusUpdating] = useState(false);
  const [commentSubmitting, setCommentSubmitting] = useState(false);

  useEffect(() => { loadTask(); }, [id]);

  const loadTask = async () => {
    try {
      setLoading(true);
      const data = await taskService.getTaskById(id);
      setTask(data);
      setComments(data.comments || []);
    } catch (err) {
      setError(err.message || 'Failed to load task');
    } finally {
      setLoading(false);
    }
  };

  const handleStatusChange = async (newStatus) => {
    try {
      setStatusUpdating(true);
      await taskService.updateTaskStatus(id, newStatus);
      setTask(prev => ({ ...prev, status: newStatus }));
    } catch (err) {
      setError(err.message || 'Failed to update status');
    } finally {
      setStatusUpdating(false);
    }
  };

  const handleDeleteTask = async () => {
    if (!window.confirm('Are you sure you want to delete this task?')) return;
    try {
      await taskService.deleteTask(id);
      navigate('/tasks');
    } catch (err) {
      setError(err.message || 'Failed to delete task');
    }
  };

  const handleCommentSubmit = async (e) => {
    e.preventDefault();
    if (!newComment.trim()) return;
    try {
      setCommentSubmitting(true);
      const comment = await taskService.addComment(id, newComment);
      setComments(prev => [...prev, comment]);
      setNewComment('');
    } catch (err) {
      setError(err.message || 'Failed to add comment');
    } finally {
      setCommentSubmitting(false);
    }
  };

  // date formatters
  const formatDate = (dateStr) => {
    if (!dateStr) return 'Not set';
    return new Date(dateStr).toLocaleDateString('en-US', { 
      weekday: 'long', month: 'long', day: 'numeric', year: 'numeric' 
    });
  };

  const formatDateTime = (dateStr) => {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleString('en-US', { 
      month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit'
    });
  };

  // class mappings for badges
  const statusClasses = { TODO: 'badge todo', IN_PROGRESS: 'badge in-progress', COMPLETED: 'badge completed' };
  const priorityClasses = { LOW: 'badge low', MEDIUM: 'badge medium', HIGH: 'badge high' };

  // permission checks
  const canEdit = () => user?.role === 'ADMIN' || (user?.role === 'MANAGER' && Number(task?.createdBy?.id) === Number(user?.userId));

  const canUpdateStatus = () => {
    const isAdmin = user?.role === 'ADMIN';
    const isManagerCreator = user?.role === 'MANAGER' && Number(task?.createdBy?.id) === Number(user?.userId);
    const isAssignee = user?.role === 'EMPLOYEE' && task?.assignedTo?.id && Number(task?.assignedTo?.id) === Number(user?.userId);
    return isAdmin || isManagerCreator || isAssignee;
  };

  // same as status - might refactor later
  const canComment = () => canUpdateStatus();

  if (loading) return <Loading message="Loading task details..." />;

  if (!task) {
    return (
      <div className="card">
        <div className="empty-state">
          <p>Task not found.</p>
          <Link to="/tasks" className="btn btn-primary" style={{ marginTop: '1rem' }}>Back to Tasks</Link>
        </div>
      </div>
    );
  }

  const isOverdue = task.dueDate && task.status !== 'COMPLETED' && new Date(task.dueDate) < new Date();

  return (
    <div className="task-detail">
      <div style={{ marginBottom: '1rem' }}>
        <Link to="/tasks" className="btn btn-secondary btn-sm">
          ← Back to Tasks
        </Link>
      </div>

      {error && <div className="error-message">{error}</div>}

      <div className="card">
        <div className="card-body">
          <div className="task-detail-header">
            <div>
              <div className="task-badges" style={{ marginBottom: '0.5rem' }}>
                <span className={statusClasses[task.status] || 'badge'}>
                  {task.status.replace('_', ' ')}
                </span>
                <span className={priorityClasses[task.priority] || 'badge'}>
                  {task.priority} PRIORITY
                </span>
                {isOverdue && <span className="badge overdue">OVERDUE</span>}
              </div>
              <h1 className="task-detail-title">{task.title}</h1>
            </div>
            
            {canEdit() && (
              <div className="task-detail-actions">
                <Link to={`/tasks/${id}/edit`} className="btn btn-secondary">
                  Edit
                </Link>
                <button onClick={handleDeleteTask} className="btn btn-danger">
                  Delete
                </button>
              </div>
            )}
          </div>

          {task.description && (
            <div className="task-section">
              <h3 className="section-title">Description</h3>
              <p className="task-description">{task.description}</p>
            </div>
          )}

          <div className="task-section">
            <h3 className="section-title">Details</h3>
            <div className="task-info-grid">
              <div className="info-item">
                <span className="info-label">Due Date</span>
                <span className="info-value" style={{ color: isOverdue ? 'var(--danger-color)' : 'inherit' }}>
                  {formatDate(task.dueDate)}
                </span>
              </div>
              <div className="info-item">
                <span className="info-label">Assigned To</span>
                <span className="info-value">
                  {task.assignedTo?.fullName || 'Unassigned'}
                </span>
              </div>
              <div className="info-item">
                <span className="info-label">Created By</span>
                <span className="info-value">{task.createdBy?.fullName}</span>
              </div>
              <div className="info-item">
                <span className="info-label">Created</span>
                <span className="info-value">{formatDate(task.createdAt)}</span>
              </div>
            </div>
          </div>

          {canUpdateStatus() && (
            <div className="task-section">
              <h3 className="section-title">Update Status</h3>
              <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                <button
                  onClick={() => handleStatusChange('TODO')}
                  className={`btn ${task.status === 'TODO' ? 'btn-primary' : 'btn-secondary'}`}
                  disabled={statusUpdating || task.status === 'TODO'}
                >
                  To Do
                </button>
                <button
                  onClick={() => handleStatusChange('IN_PROGRESS')}
                  className={`btn ${task.status === 'IN_PROGRESS' ? 'btn-primary' : 'btn-secondary'}`}
                  disabled={statusUpdating || task.status === 'IN_PROGRESS'}
                >
                  In Progress
                </button>
                <button
                  onClick={() => handleStatusChange('COMPLETED')}
                  className={`btn ${task.status === 'COMPLETED' ? 'btn-success' : 'btn-secondary'}`}
                  disabled={statusUpdating || task.status === 'COMPLETED'}
                >
                  Completed
                </button>
              </div>
            </div>
          )}
        </div>
      </div>

      <div className="card comments-section" style={{ marginTop: '1.5rem' }}>
        <div className="card-header">
          <h3 className="section-title" style={{ margin: 0 }}>
            Comments ({comments.length})
          </h3>
        </div>
        <div className="card-body">
          {comments.length > 0 ? (
            <div className="comment-list">
              {comments.map(comment => (
                <div key={comment.id} className="comment-item">
                  <div className="comment-header">
                    <span className="comment-author">
                      {comment.author?.fullName || comment.author}
                    </span>
                    <span className="comment-date">
                      {formatDateTime(comment.createdAt)}
                    </span>
                  </div>
                  <p className="comment-content">{comment.content}</p>
                </div>
              ))}
            </div>
          ) : (
            <p style={{ color: 'var(--text-muted)', marginBottom: '1rem' }}>
              No comments yet.
            </p>
          )}

          {canComment() && (
            <form onSubmit={handleCommentSubmit} className="comment-form">
              <textarea
                className="form-textarea"
                value={newComment}
                onChange={(e) => setNewComment(e.target.value)}
                placeholder="Add a comment..."
                rows={2}
              />
              <button 
                type="submit" 
                className="btn btn-primary"
                disabled={commentSubmitting || !newComment.trim()}
              >
                {commentSubmitting ? 'Posting...' : 'Post'}
              </button>
            </form>
          )}
        </div>
      </div>
    </div>
  );
};

export default TaskDetail;
