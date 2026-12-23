import axios from 'axios';

// Helper to extract cookie value by name
export function getCookie(name) {
  const match = document.cookie.match(new RegExp('(^|;\\s*)(' + name + ')=([^;]*)'));
  return match ? decodeURIComponent(match[3]) : null;
}

const apiClient = axios.create({
  baseURL: '', // Uses Vite proxy in development, direct host in production
  withCredentials: true,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  }
});

// Request interceptor to attach CSRF token for mutating requests
apiClient.interceptors.request.use((config) => {
  const method = config.method ? config.method.toUpperCase() : 'GET';
  if (['POST', 'PUT', 'DELETE', 'PATCH'].includes(method)) {
    const csrfToken = getCookie('XSRF-TOKEN');
    if (csrfToken) {
      config.headers['X-XSRF-TOKEN'] = csrfToken;
    }
  }
  return config;
}, (error) => {
  return Promise.reject(error);
});

// Response interceptor to normalize error messages
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    let message = 'An unexpected error occurred. Please try again.';
    let validationErrors = null;

    if (error.response && error.response.data) {
      const data = error.response.data;
      if (typeof data === 'object' && data.message) {
        message = data.message;
      }
      if (data.data && typeof data.data === 'object') {
        validationErrors = data.data;
      }
    } else if (!error.response) {
      message = error.code === 'ECONNABORTED' ? 'The request timed out. Please try again.' : 'Network connection failed. Check your connection and try again.';
    }

    if (error.response?.status === 401 && !['/api/auth/login', '/api/auth/me'].includes(error.config?.url)) {
      window.dispatchEvent(new Event('budgetwise-session-expired'));
    }
    const enhancedError = new Error(message);
    enhancedError.status = error.response ? error.response.status : null;
    enhancedError.validationErrors = validationErrors;
    enhancedError.originalError = error;

    return Promise.reject(enhancedError);
  }
);

export default apiClient;
