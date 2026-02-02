import api from './api';

// user related endpoints
const userService = {
  getAllUsers: async () => (await api.get('/users')).data,
  getUserById: async (id) => (await api.get(`/users/${id}`)).data,
  getUsersByRole: async (role) => (await api.get(`/users/role/${role}`)).data,
  getEmployees: async () => (await api.get('/users/role/EMPLOYEE')).data, // shortcut for employee dropdown
  getProfile: async () => (await api.get('/users/me')).data
};

export default userService;
