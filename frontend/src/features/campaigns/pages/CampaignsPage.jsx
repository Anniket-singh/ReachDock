import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Upload, Trash2, XCircle, Plus } from 'lucide-react'

import api from '../../../services/api/apiClient'
import {
  getCampaigns,
  createCampaign,
  cancelCampaign,
  deleteCampaign,
} from '../services/campaignService'

const initialForm = {
  senderId: '',
  name: '',
  subject: '',
  body: '',
  scheduledAt: '',
}

export default function CampaignsPage() {
  const [form, setForm] = useState(initialForm)
  const [file, setFile] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [feedback, setFeedback] = useState('')

  const queryClient = useQueryClient()

  const { data: campaigns = [], isLoading } = useQuery({
    queryKey: ['campaigns'],
    queryFn: getCampaigns,
  })

  const { data: senders = [] } = useQuery({
    queryKey: ['senders'],
    queryFn: async () => (await api.get('/senders')).data,
  })

  const refresh = () => {
    queryClient.invalidateQueries({ queryKey: ['campaigns'] })
    queryClient.invalidateQueries({ queryKey: ['emails'] })
  }

  const createMutation = useMutation({
    mutationFn: createCampaign,
    onSuccess: () => {
      setForm(initialForm)
      setFile(null)
      setShowForm(false)
      setFeedback('Campaign created successfully.')
      refresh()
    },
    onError: (error) => {
      setFeedback(
        error.response?.data?.detail ||
        error.response?.data?.message ||
        'Campaign creation failed.'
      )
    },
  })

  const cancelMutation = useMutation({
    mutationFn: cancelCampaign,
    onSuccess: refresh,
  })

  const deleteMutation = useMutation({
    mutationFn: deleteCampaign,
    onSuccess: refresh,
  })

  const submit = (event) => {
    event.preventDefault()
    setFeedback('')

    if (!file) {
      setFeedback('Please select a CSV file.')
      return
    }

    const request = {
      ...form,
      scheduledAt: form.scheduledAt
        ? new Date(form.scheduledAt).toISOString()
        : null,
    }

    if (
      request.scheduledAt &&
      new Date(request.scheduledAt) <= new Date()
    ) {
      setFeedback('Choose a future campaign schedule.')
      return
    }

    const data = new FormData()

    data.append(
      'request',
      new Blob([JSON.stringify(request)], {
        type: 'application/json',
      })
    )

    data.append('file', file)

    createMutation.mutate(data)
  }

  return (
    <>
      <div className="page-heading">
        <div>
          <h1>Campaigns</h1>
          <p>Send emails to multiple recipients using CSV uploads.</p>
        </div>

        <button
          className="primary-button"
          onClick={() => setShowForm(!showForm)}
        >
          <Plus size={17} /> New campaign
        </button>
      </div>

      {feedback && <div className="feedback success">{feedback}</div>}

      {showForm && (
        <form className="compose-card compose-form" onSubmit={submit}>
          <h3>Create campaign</h3>

          <div className="form-field">
            <label>Sender account</label>
            <select
              required
              value={form.senderId}
              onChange={(e) =>
                setForm({ ...form, senderId: e.target.value })
              }
            >
              <option value="">Select active sender</option>

              {senders
                .filter((sender) => sender.status === 'ACTIVE')
                .map((sender) => (
                  <option key={sender.id} value={sender.id}>
                    {sender.displayName} ({sender.email})
                  </option>
                ))}
            </select>
          </div>

          {[
            ['name', 'Campaign name'],
            ['subject', 'Email subject'],
          ].map(([name, label]) => (
            <div className="form-field" key={name}>
              <label>{label}</label>
              <input
                required
                value={form[name]}
                onChange={(e) =>
                  setForm({ ...form, [name]: e.target.value })
                }
              />
            </div>
          ))}

          <div className="form-field">
            <label>Email body</label>
            <textarea
              required
              rows="8"
              value={form.body}
              onChange={(e) =>
                setForm({ ...form, body: e.target.value })
              }
            />
          </div>

          <div className="form-field">
            <label>Recipient CSV</label>
            <input
              required
              type="file"
              accept=".csv,text/csv"
              onChange={(e) => setFile(e.target.files?.[0] || null)}
            />
            <small>Upload a CSV supported by the backend recipient parser.</small>
          </div>

          <div className="form-field">
            <label>Schedule (optional)</label>
            <input
              type="datetime-local"
              value={form.scheduledAt}
              onChange={(e) =>
                setForm({ ...form, scheduledAt: e.target.value })
              }
            />
            <small>Leave empty to create the campaign without scheduling.</small>
          </div>

          <button
            className="primary-button"
            disabled={createMutation.isPending}
          >
            <Upload size={16} />
            {createMutation.isPending ? 'Creating...' : 'Create campaign'}
          </button>
        </form>
      )}

      <div className="panel">
        {isLoading ? (
          <p>Loading campaigns...</p>
        ) : campaigns.length === 0 ? (
          <div className="empty-senders">
            <h3>No campaigns yet</h3>
            <p>Your campaigns will appear here.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Subject</th>
                  <th>Recipients</th>
                  <th>Scheduled</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {campaigns.map((campaign) => (
                  <tr key={campaign.id}>
                    <td>{campaign.name}</td>
                    <td>{campaign.subject}</td>
                    <td>{campaign.recipientCount}</td>
                    <td>
                      {campaign.scheduledAt
                        ? new Date(campaign.scheduledAt).toLocaleString()
                        : 'Not scheduled'}
                    </td>
                    <td>{campaign.status}</td>
                    <td>
                      <div className="compose-actions">
                        {campaign.status === 'SCHEDULED' && (
                          <button
                            className="secondary-button"
                            onClick={() => cancelMutation.mutate(campaign.id)}
                          >
                            <XCircle size={15} /> Cancel
                          </button>
                        )}

                        {(campaign.status === 'DRAFT' ||
                          campaign.status === 'CANCELLED') && (
                          <button
                            className="secondary-button"
                            onClick={() => {
                              if (window.confirm('Delete this campaign?')) {
                                deleteMutation.mutate(campaign.id)
                              }
                            }}
                          >
                            <Trash2 size={15} /> Delete
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  )
}