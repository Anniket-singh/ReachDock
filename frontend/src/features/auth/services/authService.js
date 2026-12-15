import api, { setCsrfToken } from '../../../services/api/apiClient'

export async function getCurrentUser() {
  const csrfResponse = await api.get('/auth/csrf')

  setCsrfToken(csrfResponse.data.token)

  const response = await api.get('/auth/success')

  return response.data
}