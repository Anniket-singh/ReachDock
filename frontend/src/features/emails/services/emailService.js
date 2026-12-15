import api from '../../../services/api/apiClient'

export const getEmails = async () => {
  const { data } = await api.get('/emails')
  return data
}

export const getEmail = async (id) => {
  const { data } = await api.get(`/emails/${id}`)
  return data
}

export const updateEmail = async (id, payload) => {
  const { data } = await api.put(`/emails/${id}`, payload)
  return data
}

export const cancelEmail = async (id) => {
  const { data } = await api.post(`/emails/${id}/cancel`)
  return data
}

export const deleteEmail = async (id) => {
  await api.delete(`/emails/${id}`)
}