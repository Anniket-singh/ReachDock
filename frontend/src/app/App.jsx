import { useQuery } from '@tanstack/react-query'

import { getCurrentUser } from '../features/auth/services/authService'
import LoginPage from '../features/auth/pages/LoginPage'
import ComposePage from '../features/compose/pages/ComposePage'

import DashboardPage from '../features/dashboard/pages/DashboardPage'
import EmailListPage from '../features/emails/pages/EmailListPage'
import SendersPage from '../features/senders/pages/SendersPage'
import CampaignsPage from '../features/campaigns/pages/CampaignsPage'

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
  { label: 'Drafts', path: '/drafts', icon: Mail },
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
            <Route path="/" element={<DashboardPage />} />

            <Route path="/compose" element={<ComposePage />} />

            <Route
              path="/drafts"
              element={<EmailListPage title="Drafts" status="DRAFT" />}
            />

            <Route
              path="/scheduled"
              element={<EmailListPage title="Scheduled Emails" status="SCHEDULED" />}
            />

            <Route
              path="/sent"
              element={<EmailListPage title="Sent Emails" status="SENT" />}
            />

            <Route
              path="/failed"
              element={<EmailListPage title="Failed Emails" status="FAILED" />}
            />

            <Route path="/campaigns" element={<CampaignsPage />} />

            <Route path="/senders" element={<SendersPage />} />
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