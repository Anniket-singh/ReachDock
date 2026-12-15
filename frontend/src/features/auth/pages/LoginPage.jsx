import { Mail } from 'lucide-react'

export default function LoginPage({ message }) {
  const login = () => {
    const serverUrl =
      import.meta.env.VITE_SERVER_BASE_URL || 'http://localhost:8080'

    window.location.assign(`${serverUrl}/oauth2/authorization/google`)
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="brand-icon login-icon">
          <Mail size={25} />
        </div>

        <h1>Welcome to ReachDock</h1>

        <p>
          Manage, schedule and deliver your emails from one workspace.
        </p>

        {message && <div className="login-message">{message}</div>}

        <button onClick={login} className="google-button">
          <span>G</span>
          Continue with Google
        </button>

        <small>Secure authentication powered by Google.</small>
      </div>
    </div>
  )
}