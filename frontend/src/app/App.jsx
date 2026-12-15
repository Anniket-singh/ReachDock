import { useQuery } from '@tanstack/react-query'

import { getCurrentUser } from '../features/auth/services/authService'
import LoginPage from '../features/auth/pages/LoginPage'
import ComposePage from '../features/compose/pages/ComposePage'

import {
  BrowserRouter,
  NavLink,
  Routes,
  Route,
} from 'react-router-dom'

import {
  LayoutDashboard,
  Send,
  Clock,
  Mail,
  AlertCircle,
  Users,
  Megaphone,
  Settings,
  Search,
  Bell,
  Plus,
  ArrowUpRight,
  CheckCircle2,
} from 'lucide-react'

const navigation = [
  { label: 'Overview', path: '/', icon: LayoutDashboard },
  { label: 'Compose', path: '/compose', icon: Plus },
  { label: 'Scheduled', path: '/scheduled', icon: Clock },
  { label: 'Sent', path: '/sent', icon: Send },
  { label: 'Failed', path: '/failed', icon: AlertCircle },
  { label: 'Campaigns', path: '/campaigns', icon: Megaphone },
  { label: 'Senders', path: '/senders', icon: Users },
]

function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="brand">
        <div className="brand-icon">R</div>
        <span>ReachDock</span>
      </div>

      <NavLink to="/compose" className="compose-button">
        <Plus size={19} />
        Compose email
      </NavLink>

      <nav className="navigation">
        <p className="nav-heading">WORKSPACE</p>

        {navigation.map(({ label, path, icon: Icon }) => (
          <NavLink
            key={path}
            to={path}
            end={path === '/'}
            className={({ isActive }) =>
              `nav-link ${isActive ? 'active' : ''}`
            }
          >
            <Icon size={19} />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>

      <div className="sidebar-bottom">
        <NavLink to="/settings" className="nav-link">
          <Settings size={19} />
          <span>Settings</span>
        </NavLink>

        <div className="user-profile">
          <div className="avatar">A</div>
          <div>
            <strong>My Workspace</strong>
            <span>Personal account</span>
          </div>
        </div>
      </div>
    </aside>
  )
}

function Header() {
  return (
    <header className="header">
      <div className="breadcrumb">Workspace / Overview</div>

      <div className="header-actions">
        <div className="search-box">
          <Search size={17} />
          <input placeholder="Search emails..." />
          <kbd>⌘ K</kbd>
        </div>

        <button className="icon-button" aria-label="Notifications">
          <Bell size={19} />
        </button>

        <div className="avatar">A</div>
      </div>
    </header>
  )
}

const stats = [
  {
    label: 'Total emails sent',
    value: '2,450',
    change: '+12.5%',
    icon: Send,
    color: 'blue',
  },
  {
    label: 'Scheduled emails',
    value: '128',
    change: 'Upcoming',
    icon: Clock,
    color: 'purple',
  },
  {
    label: 'Successful deliveries',
    value: '2,391',
    change: '97.6%',
    icon: CheckCircle2,
    color: 'green',
  },
  {
    label: 'Failed emails',
    value: '59',
    change: '2.4%',
    icon: AlertCircle,
    color: 'red',
  },
]

const recentEmails = [
  {
    recipient: 'john@example.com',
    subject: 'Project proposal',
    date: 'Today, 10:30 AM',
    status: 'Delivered',
  },
  {
    recipient: 'sarah@example.com',
    subject: 'Meeting follow-up',
    date: 'Today, 09:15 AM',
    status: 'Scheduled',
  },
  {
    recipient: 'alex@example.com',
    subject: 'Product introduction',
    date: 'Yesterday',
    status: 'Delivered',
  },
  {
    recipient: 'team@example.com',
    subject: 'Weekly newsletter',
    date: 'Yesterday',
    status: 'Failed',
  },
]

function Dashboard() {
  return (
    <>
      <div className="page-heading">
        <div>
          <h1>Good morning 👋</h1>
          <p>Here's what's happening with your emails today.</p>
        </div>

        <NavLink to="/compose" className="primary-button">
          <Plus size={18} />
          New email
        </NavLink>
      </div>

      <section className="stats-grid">
        {stats.map(({ label, value, change, icon: Icon, color }) => (
          <article className="stat-card" key={label}>
            <div className="stat-top">
              <span>{label}</span>
              <div className={`stat-icon ${color}`}>
                <Icon size={19} />
              </div>
            </div>

            <h2>{value}</h2>
            <span className="stat-change">{change}</span>
          </article>
        ))}
      </section>

      <section className="content-grid">
        <article className="panel activity-panel">
          <div className="panel-heading">
            <div>
              <h3>Email activity</h3>
              <p>Your email delivery overview</p>
            </div>
            <button className="text-button">
              Last 7 days <ArrowUpRight size={15} />
            </button>
          </div>

          <div className="chart-placeholder">
            <div className="chart-bars">
              {[42, 65, 48, 85, 57, 92, 72].map((height, index) => (
                <div className="chart-column" key={index}>
                  <div style={{ height: `${height}%` }} />
                  <span>{['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'][index]}</span>
                </div>
              ))}
            </div>
          </div>
        </article>

        <article className="panel">
          <div className="panel-heading">
            <div>
              <h3>Quick overview</h3>
              <p>Workspace summary</p>
            </div>
          </div>

          <div className="overview-item">
            <div className="overview-icon blue">
              <Mail size={19} />
            </div>
            <div>
              <strong>2,450</strong>
              <span>Emails processed</span>
            </div>
          </div>

          <div className="overview-item">
            <div className="overview-icon green">
              <CheckCircle2 size={19} />
            </div>
            <div>
              <strong>97.6%</strong>
              <span>Delivery success rate</span>
            </div>
          </div>

          <div className="overview-item">
            <div className="overview-icon purple">
              <Users size={19} />
            </div>
            <div>
              <strong>3</strong>
              <span>Connected senders</span>
            </div>
          </div>
        </article>
      </section>

      <section className="panel recent-panel">
        <div className="panel-heading">
          <div>
            <h3>Recent emails</h3>
            <p>Latest email activity across your workspace</p>
          </div>

          <NavLink to="/sent" className="text-button">
            View all <ArrowUpRight size={15} />
          </NavLink>
        </div>

        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Recipient</th>
                <th>Subject</th>
                <th>Date</th>
                <th>Status</th>
              </tr>
            </thead>

            <tbody>
              {recentEmails.map((email) => (
                <tr key={email.recipient}>
                  <td>{email.recipient}</td>
                  <td>{email.subject}</td>
                  <td>{email.date}</td>
                  <td>
                    <span className={`status ${email.status.toLowerCase()}`}>
                      {email.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </>
  )
}

function Placeholder({ title }) {
  return (
    <div className="page-heading">
      <div>
        <h1>{title}</h1>
        <p>This section is being prepared.</p>
      </div>
    </div>
  )
}

function AppContent() {
  const { isLoading, isError, error } = useQuery({
    queryKey: ['auth', 'currentUser'],
    queryFn: getCurrentUser,
    retry: false,
    staleTime: 5 * 60 * 1000,
  })

  if (isLoading) {
    return (
      <div className="loading-screen">
        <div className="loading-spinner" />
        <p>Loading ReachDock...</p>
      </div>
    )
  }

  if (isError) {
    const message = error.response
      ? 'Please sign in to access your workspace.'
      : 'Unable to connect to the backend. Check that Spring Boot is running.'

    return <LoginPage message={message} />
  }

  return (
    <div className="app-layout">
      <Sidebar />

      <main className="main-area">
        <Header />

        <div className="page-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />

            <Route path="/compose" element={<ComposePage />} />

            <Route
              path="/scheduled"
              element={<Placeholder title="Scheduled emails" />}
            />

            <Route
              path="/sent"
              element={<Placeholder title="Sent emails" />}
            />

            <Route
              path="/failed"
              element={<Placeholder title="Failed emails" />}
            />

            <Route
              path="/campaigns"
              element={<Placeholder title="Campaigns" />}
            />

            <Route
              path="/senders"
              element={<Placeholder title="Senders" />}
            />

            <Route
              path="/settings"
              element={<Placeholder title="Settings" />}
            />
          </Routes>
        </div>
      </main>
    </div>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AppContent />
    </BrowserRouter>
  )
}