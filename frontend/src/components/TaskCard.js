import React from 'react';
import { Link } from 'react-router-dom';

/**
 * Task card component for list views.
 * Shows title, status, priority, assignee, and due date.
 */
const TaskCard = ({ task }) => {
  const formatDate = (dateStr) => {
    if (!dateStr) return 'No due date';
    return new Date(dateStr).toLocaleDateString('en-US', { 
      month: 'short', day: 'numeric', year: 'numeric' 
    });
  };

  const isOverdue = task.dueDate && task.status !== 'COMPLETED' && new Date(task.dueDate) < new Date();

  // css class mappings
  const statusClasses = { TODO: 'badge todo', IN_PROGRESS: 'badge in-progress', COMPLETED: 'badge completed' };
  const priorityClasses = { LOW: 'badge low', MEDIUM: 'badge medium', HIGH: 'badge high' };

  return (
    <div className="card task-card">
      <div className="task-info">
        <h3 className="task-title">
          <Link to={`/tasks/${task.id}`}>{task.title}</Link>
        </h3>
        <div className="task-meta">
          {task.assignedTo && <span><strong>Assigned to:</strong> {task.assignedTo.fullName}</span>}
          <span><strong>Due:</strong> {formatDate(task.dueDate)}</span>
        </div>
      </div>
      <div className="task-badges">
        <span className={statusClasses[task.status] || 'badge'}>{task.status.replace('_', ' ')}</span>
        <span className={priorityClasses[task.priority] || 'badge'}>{task.priority}</span>
        {isOverdue && <span className="badge overdue">OVERDUE</span>}
      </div>
    </div>
  );
};

export default TaskCard;
