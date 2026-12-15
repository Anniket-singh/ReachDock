import { useQuery } from '@tanstack/react-query'
import { NavLink } from 'react-router-dom'
import {
  Send,
  Clock,
  AlertCircle,
  CheckCircle2,
  Plus,
  Users,
} from 'lucide-react'

import api from '../../../services/api/apiClient'
import { getEmails } from '../../emails/services/emailService'

export default function DashboardPage() {
  const emailsQuery = useQuery({
    queryKey: ['emails'],
    queryFn: getEmails,
  })

  const sendersQuery = useQuery({
    queryKey: ['senders'],
    queryFn: async () => (await api.get('/senders')).data,
  })

  if (emailsQuery.isLoading || sendersQuery.isLoading) {
    return <p>Loading dashboard...</p>
  }

  if (emailsQuery.isError || sendersQuery.isError) {
    return <p>Unable to load dashboard data. Refresh the page.</p>
  }

  const emails = emailsQuery.data
  const senders = sendersQuery.data

  const sent = emails.filter((e) => e.status === 'SENT').length
  const scheduled = emails.filter((e) => e.status === 'SCHEDULED').length
  const failed = emails.filter((e) => e.status === 'FAILED').length
  const drafts = emails.filter((e) => e.status === 'DRAFT').length

  const stats = [
    { label: 'Emails sent', value: sent, icon: Send },
    { label: 'Scheduled', value: scheduled, icon: Clock },
    { label: 'Failed', value: failed, icon: AlertCircle },
    { label: 'Drafts', value: drafts, icon: CheckCircle2 },
  ]

  return (
    <>
      <div className="page-heading">
        <div>
          <h1>Overview 👋</h1>
          <p>Here's what's happening with your workspace.</p>
        </div>

        <NavLink to="/compose" className="primary-button">
          <Plus size={17} /> New email
        </NavLink>
      </div>

      <section className="stats-grid">
        {stats.map(({ label, value, icon: Icon }) => (
          <article className="stat-card" key={label}>
            <div className="stat-top">
              <span>{label}</span>
              <div className="stat-icon blue">
                <Icon size={19} />
              </div>
            </div>

            <h2>{value}</h2>
          </article>
        ))}
      </section>

      <section className="content-grid">
        <article className="panel">
          <h3>Workspace overview</h3>

          <div className="overview-item">
            <Send size={20} />
            <div>
              <strong>{emails.length}</strong>
              <span>Total emails</span>
            </div>
          </div>

          <div className="overview-item">
            <Users size={20} />
            <div>
              <strong>{senders.length}</strong>
              <span>Connected senders</span>
            </div>
          </div>

          <div className="overview-item">
            <CheckCircle2 size={20} />
            <div>
              <strong>
                {senders.filter((s) => s.status === 'ACTIVE').length}
              </strong>
              <span>Verified senders</span>
            </div>
          </div>
        </article>

        <article className="panel">
          <h3>Recent email activity</h3>

          {emails.slice(0, 6).map((email) => (
            <div className="overview-item" key={email.id}>
              <div>
                <strong>{email.subject}</strong>
                <span>{email.recipient}</span>
              </div>

              <span className={`status ${email.status.toLowerCase()}`}>
                {email.status}
              </span>
            </div>
          ))}

          {emails.length === 0 && <p>No email activity yet.</p>}
        </article>
      </section>
    </>
  )
}