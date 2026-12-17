import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true,
  headers: {
    Accept: 'application/json',
    'Content-Type': 'application/json',
  },
})

let csrfToken = null

export function setCsrfToken(token) {
  csrfToken = token
}

api.interceptors.request.use((config) => {
  const method = config.method?.toLowerCase()

  // Handle multipart CSV uploads
  if (config.data instanceof FormData) {
    // Remove the global JSON Content-Type.
    // The browser will automatically add multipart boundary.
    if (typeof config.headers.delete === 'function') {
      config.headers.delete('Content-Type')
    } else {
      delete config.headers['Content-Type']
      delete config.headers['content-type']
    }
  }

  // CSRF protection
  if (
    ['post', 'put', 'patch', 'delete'].includes(method) &&
    csrfToken
  ) {
    config.headers['X-CSRF-TOKEN'] = csrfToken
  }

  return config
})

export default api