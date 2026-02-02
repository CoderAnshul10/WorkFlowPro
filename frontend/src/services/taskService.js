import api from './api';

// all task related api calls
const taskService = {
  getAllTasks: async (filters = {}) => {
    const params = new URLSearchParams();
    if (filters.status) params.append('status', filters.status);
    if (filters.priority) params.append('priority', filters.priority);
    const query = params.toString();
    return (await api.get(query ? `/tasks?${query}` : '/tasks')).data;
  },

  getTaskById: async (id) => (await api.get(`/tasks/${id}`)).data,
  createTask: async (data) => (await api.post('/tasks', data)).data,
  updateTask: async (id, data) => (await api.put(`/tasks/${id}`, data)).data,
  updateTaskStatus: async (id, status) => (await api.patch(`/tasks/${id}/status`, { status })).data,
  deleteTask: async (id) => api.delete(`/tasks/${id}`),

  // for managers viewing employee workload
  getTasksByEmployee: async (employeeId) => (await api.get(`/tasks/employee/${employeeId}`)).data,

  // comments
  addComment: async (taskId, content) => (await api.post(`/tasks/${taskId}/comments`, { content })).data,
  getComments: async (taskId) => (await api.get(`/tasks/${taskId}/comments`)).data,

  // dashboard stats
  getTaskStats: async () => (await api.get('/stats/tasks')).data,
  getMyTasksSummary: async () => (await api.get('/stats/my-tasks')).data
};

export default taskService;
