import { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'

export default function Login() {
  const navigate = useNavigate()
  const location = useLocation()
  const { login } = useAuth()
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [info, setInfo] = useState(location.state?.info || '')

  const onChange = (e) => setForm(prev => ({ ...prev, [e.target.name]: e.target.value }))

  const onSubmit = async (e) => {
    e.preventDefault()
    setError(''); setInfo('')
    if (!form.username.trim() || !form.password) {
      setError('Please enter username and password'); return
    }
    try {
      setLoading(true)
      const result = await login(form.username, form.password)
      if (result.success) {
        navigate('/', { replace: true })
      } else {
        setError(result.message || 'Login failed')
      }
    } catch (e2) {
      setError('Login failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-bg">
      <div className="container auth-center py-4">
        <div className="card auth-card">
          <div className="card-body">
            <h3 className="auth-title mb-1 text-center">Login</h3>
            <p className="auth-subtitle text-center mb-3">Welcome back! Please enter your details.</p>

            {info && <div className="alert alert-success">{info}</div>}
            {error && <div className="alert alert-danger">{error}</div>}

            <form onSubmit={onSubmit} className="row g-3">
              <div className="col-12">
                <label className="form-label">Username</label>
                <input
                  className="form-control auth-input"
                  name="username"
                  value={form.username}
                  onChange={onChange}
                  autoFocus
                />
              </div>
              <div className="col-12">
                <label className="form-label">Password</label>
                <input
                  type="password"
                  className="form-control auth-input"
                  name="password"
                  value={form.password}
                  onChange={onChange}
                />
              </div>
              <div className="col-12 d-grid">
                <button className="btn btn-primary auth-btn" disabled={loading} type="submit">
                  {loading ? 'Logging in...' : 'Login'}
                </button>
              </div>
            </form>

            <div className="auth-links text-center mt-3">
              <small className="text-muted">
                New here? <Link to="/register">Create an account</Link>
              </small>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
