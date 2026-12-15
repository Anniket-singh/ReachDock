import api from '../../../services/api/apiClient'

export const getSenders = async () => {
  const { data } = await api.get('/senders')
  return data
}

export const createSender = async (payload) => {
  const { data } = await api.post('/senders', payload)
  return data
}

export const verifySender = async (id) => {
  const { data } = await api.post(`/senders/${id}/verify`)
  return data
}

export const deleteSender = async (id) => {
  await api.delete(`/senders/${id}`)
}