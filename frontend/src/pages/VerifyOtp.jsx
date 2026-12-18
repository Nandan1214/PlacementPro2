import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { ShieldCheck } from 'lucide-react'
import api from '../services/api'

export default function VerifyOtp() {
    const location = useLocation()
    const navigate = useNavigate()

    const [email, setEmail] = useState(location.state?.email || '')
    const [otp, setOtp] = useState('')
    const [error, setError] = useState('')
    const [message, setMessage] = useState('')
    const [loading, setLoading] = useState(false)

    const verify = async e => {
        e.preventDefault()
        setError('')
        setMessage('')
        setLoading(true)

        try {
            await api.post('/api/auth/verify-email', {
                email,
                otp,
                purpose: 'REGISTER'
            })

            navigate('/login')
        } catch (err) {
            setError(
                err.response?.data?.message || 'Invalid or expired OTP.'
            )
        } finally {
            setLoading(false)
        }
    }

    const resend = async () => {
        setError('')
        setMessage('')
        setLoading(true)

        try {
            await api.post('/api/auth/resend-otp', { email })
            setMessage('A new OTP has been sent to your email.')
        } catch (err) {
            setError(
                err.response?.data?.message || 'Unable to resend OTP.'
            )
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">
            <div className="auth-card">
                <ShieldCheck size={48} />
                <h1>Verify Email</h1>
                <p>Enter the six-digit OTP sent to your email.</p>

                {error && <div className="error-message">{error}</div>}
                {message && <div className="success-message">{message}</div>}

                <form onSubmit={verify}>
                    <label>Email Address</label>
                    <input
                        type="email"
                        value={email}
                        onChange={e => setEmail(e.target.value)}
                        required
                    />

                    <label>Verification Code</label>
                    <input
                        className="otp-input"
                        value={otp}
                        onChange={e =>
                            setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))
                        }
                        inputMode="numeric"
                        autoComplete="one-time-code"
                        placeholder="000000"
                        pattern="[0-9]{6}"
                        required
                    />

                    <button type="submit" disabled={loading}>
                        {loading ? 'Please wait...' : 'Verify Email'}
                    </button>

                    <button
                        type="button"
                        className="secondary-button"
                        onClick={resend}
                        disabled={loading || !email}
                    >
                        Resend OTP
                    </button>
                </form>

                <p>OTP expires after 5 minutes.</p>
                <Link to="/login">Back to Login</Link>
            </div>
        </div>
    )
}