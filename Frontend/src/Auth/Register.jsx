import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'

export default function Register() {
  const navigate = useNavigate()
  const { register } = useAuth()
  const [form, setForm] = useState({ username: '', email: '', password: '', confirm: '', fullName: '', role: 'CUSTOMER' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState('')

  const onChange = (e) => setForm(prev => ({ ...prev, [e.target.name]: e.target.value }))

  const onSubmit = async (e) => {
    e.preventDefault()
    setError(''); setSuccess('')
    if (!form.username.trim() || !form.email.trim() || !form.password || !form.fullName.trim()) {
      setError('All fields are required'); return
    }
    if (form.password !== form.confirm) {
      setError('Passwords do not match'); return
    }
    try {
      setLoading(true)
      const userData = {
        username: form.username,
        email: form.email,
        password: form.password,
        fullName: form.fullName,
        role: form.role
      }
      const result = await register(userData)
      if (result.success) {
        setSuccess('Registration successful. Redirecting...')
        setTimeout(() => navigate('/', { replace: true }), 700)
      } else {
        setError(result.message || 'Registration failed')
      }
    } catch (e2) {
      setError('Registration failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-bg">
      <div className="container auth-center py-4">
        <div className="card auth-card">
          <div className="card-body">
            <h3 className="auth-title mb-1 text-center">Register</h3>
            <p className="auth-subtitle text-center mb-3">Create your account to get started.</p>

            {success && <div className="alert alert-success">{success}</div>}
            {error && <div className="alert alert-danger">{error}</div>}

            <form onSubmit={onSubmit} className="row g-3">
              <div className="col-md-6">
                <label className="form-label">Username</label>
                <input
                  className="form-control auth-input"
                  name="username"
                  value={form.username}
                  onChange={onChange}
                  autoFocus
                />
              </div>
              <div className="col-md-6">
                <label className="form-label">Email</label>
                <input
                  type="email"
                  className="form-control auth-input"
                  name="email"
                  value={form.email}
                  onChange={onChange}
                />
              </div>
              <div className="col-md-6">
                <label className="form-label">Full Name</label>
                <input
                  className="form-control auth-input"
                  name="fullName"
                  value={form.fullName}
                  onChange={onChange}
                />
              </div>
              <div className="col-md-6">
            <label className="form-label">Role</label>
            <select
              className="form-select auth-input"
              name="role"
              value={form.role}
              onChange={onChange}
            >
              <option value="">Select role</option>
              <option value="CUSTOMER">Customer</option>
              <option value="ADMIN">Admin</option>
            </select>
          </div>

              <div className="col-md-6">
                <label className="form-label">Password</label>
                <input
                  type="password"
                  className="form-control auth-input"
                  name="password"
                  value={form.password}
                  onChange={onChange}
                />
              </div>
              <div className="col-md-6">
                <label className="form-label">Confirm Password</label>
                <input
                  type="password"
                  className="form-control auth-input"
                  name="confirm"
                  value={form.confirm}
                  onChange={onChange}
                />
              </div>
              <div className="col-12 d-grid">
                <button className="btn btn-success auth-btn" disabled={loading} type="submit">
                  {loading ? 'Creating account...' : 'Register'}
                </button>
              </div>
            </form>

            <div className="auth-links text-center mt-3">
              <small className="text-muted">
                Already have an account? <Link to="/login">Login</Link>
              </small>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
