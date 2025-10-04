import axios from 'axios';

const API_BASE_URL = 'http://localhost:9080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add token to requests
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle token expiration
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  register: (userData) => api.post('/auth/register', userData),
  validateToken: (token) => api.post('/auth/validate', null, { params: { token } }),
};

export const internshipAPI = {
  search: (keyword, page = 0, size = 10) => 
    api.get('/internships/search', { params: { keyword, page, size } }),
  getActive: (page = 0, size = 10) => 
    api.get('/internships/recent', { params: { page, size } }),
  filter: (filters) => 
    api.get('/internships/filter', { params: filters }),
  getById: (id) => api.get(`/internships/${id}`),
};

export const applicationAPI = {
  getMyApplications: (page = 0, size = 10) => 
    api.get('/applications/my-applications', { params: { userId: 1, page, size } }),
  trackApplication: (applicationData) => 
    api.post('/applications', { ...applicationData, userId: 1 }),
  updateStatus: (id, status) => 
    api.put(`/applications/${id}/status`, null, { params: { status } }),
  updateNotes: (id, notes) => 
    api.put(`/applications/${id}/notes`, { notes }),
};

export const userAPI = {
  getProfile: () => api.get('/users/profile'),
  updateProfile: (profileData) => api.put('/users/profile', profileData),
};

export default api;