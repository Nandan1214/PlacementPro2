import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { KeyRound } from 'lucide-react'
import api from '../services/api'

export default function ForgotPassword() {
    const [email, setEmail] = useState('')
    const [otp, setOtp] = useState('')
    const [sent, setSent] = useState(false)
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    const navigate = useNavigate()

    const sendOtp = async e => {
        e.preventDefault()
        setError('')
        setLoading(true)

        try {
            await api.post('/api/auth/forgot-password', { email })
            setSent(true)
        } catch (err) {
            setError(
                err.response?.data?.message || 'Unable to send OTP.'
            )
        } finally {
            setLoading(false)
        }
    }

    const verifyOtp = async e => {
        e.preventDefault()
        setError('')
        setLoading(true)

        try {
            const response = await api.post(
                '/api/auth/verify-reset-otp',
                {
                    email,
                    otp,
                    purpose: 'RESET_PASSWORD'
                }
            )

            navigate('/reset-password', {
                state: {
                    email,
                    resetToken: response.data.resetToken
                }
            })
        } catch (err) {
            setError(
                err.response?.data?.message || 'Invalid or expired OTP.'
            )
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="auth-page">
            <div className="auth-card">
                <KeyRound size={48} />
                <h1>Forgot Password</h1>
                <p>Recover access to your PlacementPro account.</p>

                {error && <div className="error-message">{error}</div>}

                {!sent ? (
                    <form onSubmit={sendOtp}>
                        <label>Registered Email</label>
                        <input
                            type="email"
                            value={email}
                            onChange={e => setEmail(e.target.value)}
                            placeholder="Enter registered email"
                            required
                        />

                        <button disabled={loading}>
                            {loading ? 'Sending...' : 'Send OTP'}
                        </button>
                    </form>
                ) : (
                    <form onSubmit={verifyOtp}>
                        <div className="success-message">
                            If your account exists, an OTP has been sent.
                        </div>

                        <label>Enter OTP</label>
                        <input
                            className="otp-input"
                            value={otp}
                            onChange={e =>
                                setOtp(e.target.value.replace(/\D/g, '').slice(0, 6))
                            }
                            inputMode="numeric"
                            autoComplete="one-time-code"
                            pattern="[0-9]{6}"
                            placeholder="000000"
                            required
                        />

                        <button disabled={loading}>
                            {loading ? 'Verifying...' : 'Verify OTP'}
                        </button>

                        <button
                            type="button"
                            className="secondary-button"
                            onClick={sendOtp}
                            disabled={loading}
                        >
                            Resend OTP
                        </button>

                        <button
                            type="button"
                            className="secondary-button"
                            onClick={() => {
                                setSent(false)
                                setOtp('')
                                setError('')
                            }}
                        >
                            Change Email
                        </button>
                    </form>
                )}

                <Link to="/login">Back to Login</Link>
            </div>
        </div>
    )
}