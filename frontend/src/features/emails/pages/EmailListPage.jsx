import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { RefreshCw, Trash2, XCircle, Clock } from 'lucide-react'
import { getEmails, cancelEmail, deleteEmail } from '../services/emailService'

const formatDate = (date) =>
  date ? new Date(date).toLocaleString() : '—'

export default function EmailListPage({ title, status }) {
  const queryClient = useQueryClient()

  const { data = [], isLoading, isError, refetch } = useQuery({
    queryKey: ['emails'],
    queryFn: getEmails,
  })

  const refresh = () =>
    queryClient.invalidateQueries({ queryKey: ['emails'] })

  const cancelMutation = useMutation({
    mutationFn: cancelEmail,
    onSuccess: refresh,
  })

  const deleteMutation = useMutation({
    mutationFn: deleteEmail,
    onSuccess: refresh,
  })

  const emails = data.filter((email) => email.status === status)

  if (isLoading) return <p>Loading emails...</p>

  if (isError) {
    return (
      <div className="panel">
        <p>Unable to load emails.</p>
        <button className="secondary-button" onClick={refetch}>
          Retry
        </button>
      </div>
    )
  }

  return (
    <>
      <div className="page-heading">
        <div>
          <h1>{title}</h1>
          <p>Manage and track your email activity.</p>
        </div>

        <button className="secondary-button" onClick={refetch}>
          <RefreshCw size={16} /> Refresh
        </button>
      </div>

      <div className="panel">
        {emails.length === 0 ? (
          <div className="empty-senders">
            <Clock size={30} />
            <h3>No {title.toLowerCase()} yet</h3>
            <p>Your emails will appear here.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th>Recipient</th>
                  <th>Subject</th>
                  <th>Created</th>
                  <th>Scheduled</th>
                  <th>Attempts</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {emails.map((email) => (
                  <tr key={email.id}>
                    <td>{email.recipient}</td>
                    <td>{email.subject}</td>
                    <td>{formatDate(email.createdAt)}</td>
                    <td>{formatDate(email.scheduledAt)}</td>
                    <td>{email.attempts}</td>

                    <td>
                      <div className="compose-actions">
                        {email.status === 'SCHEDULED' && (
                          <button
                            className="secondary-button"
                            disabled={cancelMutation.isPending}
                            onClick={() => {
                              if (window.confirm('Cancel this email?')) {
                                cancelMutation.mutate(email.id)
                              }
                            }}
                          >
                            <XCircle size={15} />
                            Cancel
                          </button>
                        )}

                        {(email.status === 'DRAFT' ||
                          email.status === 'CANCELLED') && (
                          <button
                            className="secondary-button"
                            disabled={deleteMutation.isPending}
                            onClick={() => {
                              if (window.confirm('Delete this email?')) {
                                deleteMutation.mutate(email.id)
                              }
                            }}
                          >
                            <Trash2 size={15} />
                            Delete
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