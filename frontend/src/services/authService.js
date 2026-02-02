import api from './api';

const authService = {
  login: async (email, password) => (await api.post('/auth/login', { email, password })).data,
  register: async (userData) => (await api.post('/auth/register', userData)).data,
  getCurrentUser: async () => (await api.get('/users/me')).data
};

export default authService;
