import PasswordInput from '../components/PasswordInput'
import { useState } from 'react'
import {
    Link,
    Navigate,
    useLocation,
    useNavigate
} from 'react-router-dom'
import { LockKeyhole } from 'lucide-react'
import api from '../services/api'

export default function ResetPassword() {
    const location = useLocation()
    const navigate = useNavigate()

    const email = location.state?.email
    const resetToken = location.state?.resetToken

    const [password, setPassword] = useState('')
    const [confirmPassword, setConfirmPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    if (!email || !resetToken) {
        return <Navigate to="/forgot-password" replace />
    }

    const handleSubmit = async e => {
        e.preventDefault()
        setError('')

        if (password !== confirmPassword) {
            setError('Passwords do not match.')
            return
        }

        setLoading(true)

        try {
            await api.post('/api/auth/reset-password', {
                email,
                resetToken,
                newPassword: password
            })

            navigate('/login', { replace: true })
        } catch (err) {
            setError(
                err.response?.data?.message || 'Password reset failed.'
            )
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">
            <div className="auth-card">
                <LockKeyhole size={48} />
                <h1>Reset Password</h1>
                <p>Create a new password for your account.</p>

                {error && <div className="error-message">{error}</div>}

                <form onSubmit={handleSubmit}>
                    <label>New Password</label>
                    <PasswordInput
                        value={password}
                        onChange={e => setPassword(e.target.value)}
                        minLength={8}
                        maxLength={64}
                        autoComplete="new-password"
                        placeholder="Enter new password"
                        required
                    />

                    <label>Confirm Password</label>
                    <PasswordInput
                        value={confirmPassword}
                        onChange={e => setConfirmPassword(e.target.value)}
                        autoComplete="new-password"
                        placeholder="Confirm new password"
                        required
                    />

                    <button type="submit" disabled={loading}>
                        {loading ? 'Updating...' : 'Reset Password'}
                    </button>
                </form>

                <Link to="/login">Back to Login</Link>
            </div>
        </div>
    )
}