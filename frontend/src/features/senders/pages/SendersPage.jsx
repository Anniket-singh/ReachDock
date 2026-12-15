import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Plus, Trash2, ShieldCheck, RefreshCw } from 'lucide-react'

import {
  getSenders,
  createSender,
  verifySender,
  deleteSender,
} from '../services/senderService'

const initialForm = {
  displayName: '',
  email: '',
  smtpHost: '',
  smtpPort: 587,
  smtpUsername: '',
  smtpPassword: '',
  smtpStarttlsEnabled: true,
  smtpSslEnabled: false,
}

export default function SendersPage() {
  const [form, setForm] = useState(initialForm)
  const [showForm, setShowForm] = useState(false)
  const [feedback, setFeedback] = useState('')

  const queryClient = useQueryClient()

  const { data = [], isLoading, isError, refetch } = useQuery({
    queryKey: ['senders'],
    queryFn: getSenders,
  })

  const refresh = () => {
    queryClient.invalidateQueries({ queryKey: ['senders'] })
  }

  const createMutation = useMutation({
    mutationFn: createSender,
    onSuccess: () => {
      setForm(initialForm)
      setShowForm(false)
      setFeedback('Sender account added. Verify it before using it.')
      refresh()
    },
    onError: (error) => {
      setFeedback(
        error.response?.data?.detail ||
        error.response?.data?.message ||
        'Unable to add sender.'
      )
    },
  })

  const verifyMutation = useMutation({
    mutationFn: verifySender,
    onSuccess: (result) => {
      setFeedback(result.message)
      refresh()
    },
    onError: () => setFeedback('Sender verification request failed.'),
  })

  const deleteMutation = useMutation({
    mutationFn: deleteSender,
    onSuccess: refresh,
  })

  const change = (event) => {
    const { name, value, type, checked } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: type === 'checkbox' ? checked : value,
    }))
  }

  const submit = (event) => {
    event.preventDefault()

    if (form.smtpStarttlsEnabled && form.smtpSslEnabled) {
      setFeedback('Choose either STARTTLS or SSL, not both.')
      return
    }

    createMutation.mutate({
      ...form,
      smtpPort: Number(form.smtpPort),
    })
  }

  return (
    <>
      <div className="page-heading">
        <div>
          <h1>Sender Accounts</h1>
          <p>Manage and verify your SMTP accounts.</p>
        </div>

        <button
          className="primary-button"
          onClick={() => setShowForm(!showForm)}
        >
          <Plus size={17} /> Add sender
        </button>
      </div>

      {feedback && <div className="feedback success">{feedback}</div>}

      {showForm && (
        <form className="compose-card compose-form" onSubmit={submit}>
          <h3>Add SMTP account</h3>

          {[
            ['displayName', 'Display name'],
            ['email', 'Email address'],
            ['smtpHost', 'SMTP host'],
            ['smtpPort', 'SMTP port'],
            ['smtpUsername', 'SMTP username'],
            ['smtpPassword', 'SMTP password'],
          ].map(([name, label]) => (
            <div className="form-field" key={name}>
              <label>{label}</label>
              <input
                required
                name={name}
                type={name === 'smtpPassword' ? 'password' : 'text'}
                value={form[name]}
                onChange={change}
              />
            </div>
          ))}

          <label className="checkbox-field">
            <input
              type="checkbox"
              name="smtpStarttlsEnabled"
              checked={form.smtpStarttlsEnabled}
              onChange={change}
            />
            Enable STARTTLS
          </label>

          <label className="checkbox-field">
            <input
              type="checkbox"
              name="smtpSslEnabled"
              checked={form.smtpSslEnabled}
              onChange={change}
            />
            Enable SSL
          </label>

          <button
            className="primary-button"
            disabled={createMutation.isPending}
          >
            {createMutation.isPending ? 'Adding...' : 'Add account'}
          </button>
        </form>
      )}

      <div className="panel">
        {isLoading ? (
          <p>Loading sender accounts...</p>
        ) : isError ? (
          <button className="secondary-button" onClick={refetch}>
            Retry
          </button>
        ) : data.length === 0 ? (
          <div className="empty-senders">
            <h3>No sender accounts</h3>
            <p>Add your first SMTP account to start composing emails.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Sender</th>
                  <th>SMTP Host</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {data.map((sender) => (
                  <tr key={sender.id}>
                    <td>
                      <strong>{sender.displayName}</strong>
                      <br />
                      {sender.email}
                    </td>

                    <td>{sender.smtpHost}:{sender.smtpPort}</td>

                    <td>
                      <span className={`status ${sender.status.toLowerCase()}`}>
                        {sender.status}
                      </span>
                    </td>

                    <td>
                      <div className="compose-actions">
                        <button
                          className="secondary-button"
                          disabled={verifyMutation.isPending}
                          onClick={() => verifyMutation.mutate(sender.id)}
                        >
                          <ShieldCheck size={15} /> Verify
                        </button>

                        <button
                          className="secondary-button"
                          disabled={deleteMutation.isPending}
                          onClick={() => {
                            if (window.confirm('Delete this sender account?')) {
                              deleteMutation.mutate(sender.id)
                            }
                          }}
                        >
                          <Trash2 size={15} /> Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <button className="secondary-button" onClick={refetch}>
        <RefreshCw size={15} /> Refresh
      </button>
    </>
  )
}