import PasswordInput from '../components/PasswordInput'
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { GraduationCap } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function Login() {
    const [username, setUsername] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    const { login } = useAuth()
    const navigate = useNavigate()

    const handleSubmit = async (e) => {
        e.preventDefault()
        setError('')
        setLoading(true)

        try {
            const user = await login(username, password)

            navigate(
                user.roles?.includes('ROLE_ADMIN')
                    ? '/admin' : '/dashboard'
            )
        } catch {
            setError('Invalid credentials or email not verified.')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">
            <div className="auth-card">
                <GraduationCap size={48} />
                <h1>PlacementPro</h1>
                <p>Welcome back! Login to your account.</p>

                {error && <div className="error-message">{error}</div>}

                <form onSubmit={handleSubmit}>
                    <label>Username</label>
                    <input
                        value={username}
                        onChange={e => setUsername(e.target.value)}
                        placeholder="Enter username"
                        autoComplete="username"
                        required
                    />

                    <label>Password</label>
                    <PasswordInput
                        value={password}
                        onChange={e => setPassword(e.target.value)}
                        placeholder="Enter password"
                        autoComplete="current-password"
                        required
                    />

                    <Link to="/forgot-password">Forgot password?</Link>

                    <button disabled={loading} type="submit">
                        {loading ? 'Logging in...' : 'Login'}
                    </button>
                </form>

                <p>
                    Don't have an account? <Link to="/register">Register</Link>
                </p>

                <Link to="/verify-otp">Verify your email</Link>
            </div>
        </div>
    )
}