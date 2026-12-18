import PasswordInput from '../components/PasswordInput'
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { UserPlus } from 'lucide-react'
import api from '../services/api'

export default function Register() {
    const [form, setForm] = useState({
        username: '',
        email: '',
        password: '',
        confirmPassword: ''
    })

    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)
    const navigate = useNavigate()

    const handleChange = e => {
        setForm({ ...form, [e.target.name]: e.target.value })
    }

    const handleSubmit = async e => {
        e.preventDefault()
        setError('')

        if (form.password !== form.confirmPassword) {
            setError('Passwords do not match.')
            return
        }

        setLoading(true)

        try {
            await api.post('/api/auth/register', {
                username: form.username,
                email: form.email,
                password: form.password
            })

            navigate('/verify-otp', {
                state: { email: form.email }
            })
        } catch (err) {
            setError(
                err.response?.data?.message || 'Registration failed.'
            )
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">
            <div className="auth-card">
                <UserPlus size={44} />
                <h1>Create Account</h1>
                <p>Start your placement preparation journey.</p>

                {error && <div className="error-message">{error}</div>}

                <form onSubmit={handleSubmit}>
                    <label>Username</label>
                    <input
                        name="username"
                        value={form.username}
                        onChange={handleChange}
                        minLength={3}
                        maxLength={80}
                        placeholder="Enter username"
                        required
                    />

                    <label>Email Address</label>
                    <input
                        name="email"
                        type="email"
                        value={form.email}
                        onChange={handleChange}
                        placeholder="Enter email"
                        required
                    />

                    <label>Password</label>
                    <PasswordInput
                        name="password"
                        value={form.password}
                        onChange={handleChange}
                        minLength={8}
                        maxLength={64}
                        autoComplete="new-password"
                        placeholder="Minimum 8 characters"
                        required
                    />

                    <label>Confirm Password</label>
                    <PasswordInput
                        name="confirmPassword"
                        value={form.confirmPassword}
                        onChange={handleChange}
                        autoComplete="new-password"
                        placeholder="Confirm password"
                        required
                    />

                    <button type="submit" disabled={loading}>
                        {loading ? 'Creating account...' : 'Register'}
                    </button>
                </form>

                <p>
                    Already registered? <Link to="/login">Login</Link>
                </p>
            </div>
        </div>
    )
}