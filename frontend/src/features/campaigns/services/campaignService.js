import api from '../../../services/api/apiClient'

export const getCampaigns = async () => {
  const { data } = await api.get('/campaigns')
  return data
}

export const createCampaign = async (formData) => {
  const { data } = await api.post('/campaigns', formData)
  return data
}

export const cancelCampaign = async (id) => {
  const { data } = await api.post(`/campaigns/${id}/cancel`)
  return data
}

export const deleteCampaign = async (id) => {
  await api.delete(`/campaigns/${id}`)
}