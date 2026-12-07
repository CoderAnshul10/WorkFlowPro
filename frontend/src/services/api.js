import axios from 'axios';

/**
 * Axios instance with JWT handling.
 * Using proxy in package.json for dev so no CORS issues.
 */
const api = axios.create({
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json'
  }
});

// attach JWT to every request
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// handle responses - especially auth failures
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response) {
      // kick user to login if token expired/invalid
      if (error.response.status === 401) {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        window.location.href = '/login'; // bit aggressive but works
      }
      
      // try to get useful error msg from backend
      const message = error.response.data?.error || 
                      error.response.data?.message || 
                      'Something went wrong';
      return Promise.reject(new Error(message));
    }
    
    return Promise.reject(new Error('Network error - check your connection'));
  }
);

export default api;
