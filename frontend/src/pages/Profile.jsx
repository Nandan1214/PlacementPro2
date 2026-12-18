import { useEffect, useState } from 'react'
import { UserRound, Save } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import api from '../services/api'

export default function Profile() {
    const { user } = useAuth()

    const [form, setForm] = useState({
        branch: 'CSE',
        cgpa: '',
        backlogs: 0
    })

    const [loading, setLoading] = useState(true)
    const [saving, setSaving] = useState(false)
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')

    useEffect(() => {
        api.get('/api/student/profile')
            .then(response => {
                const profile = response.data

                setForm({
                    branch: profile.branch,
                    cgpa: profile.cgpa,
                    backlogs: profile.backlogs
                })
            })
            .catch(err => {
                if (err.response?.data?.message === 'Student profile not found') {
                    setMessage('Complete your academic profile to get started.')
                } else {
                    setError('Unable to load your profile.')
                }
            })
            .finally(() => setLoading(false))
    }, [])

    const handleChange = e => {
        setForm(previous => ({
            ...previous,
            [e.target.name]: e.target.value
        }))
    }

    const handleSubmit = async e => {
        e.preventDefault()
        setSaving(true)
        setError('')
        setMessage('')

        try {
            await api.put('/api/student/profile', {
                branch: form.branch,
                cgpa: Number(form.cgpa),
                backlogs: Number(form.backlogs)
            })

            setMessage('Profile updated successfully!')
        } catch (err) {
            setError(
                err.response?.data?.message ||
                'Unable to update profile.'
            )
        } finally {
            setSaving(false)
        }
    }

    if (loading) {
        return <div className="loading-screen">Loading profile...</div>
    }

    return (
        <div className="profile-page">
            <div className="section-heading">
                <h1>My Profile</h1>
                <p>Manage your personal and academic information.</p>
            </div>

            <section className="panel profile-header">
                <UserRound size={64} />

                <div>
                    <h2>{user?.username}</h2>
                    <p>Student Account</p>
                </div>
            </section>

            <section className="panel">
                <h2>Academic Information</h2>

                {message && (
                    <div className="success-message">{message}</div>
                )}

                {error && (
                    <div className="error-message">{error}</div>
                )}

                <form
                    className="profile-form"
                    onSubmit={handleSubmit}
                >
                    <label>Username</label>
                    <input
                        value={user?.username || ''}
                        readOnly
                    />

                    <label>Branch</label>
                    <select
                        name="branch"
                        value={form.branch}
                        onChange={handleChange}
                        required
                    >
                        <option value="CSE">Computer Science Engineering</option>
                        <option value="IT">Information Technology</option>
                        <option value="ECE">Electronics and Communication</option>
                        <option value="EEE">Electrical Engineering</option>
                        <option value="MECH">Mechanical Engineering</option>
                        <option value="CIVIL">Civil Engineering</option>
                        <option value="Other">Other</option>
                    </select>

                    <label>CGPA (out of 10)</label>
                    <input
                        type="number"
                        name="cgpa"
                        min="0"
                        max="10"
                        step="0.01"
                        value={form.cgpa}
                        onChange={handleChange}
                        placeholder="Enter your CGPA"
                        required
                    />

                    <label>Active Backlogs</label>
                    <input
                        type="number"
                        name="backlogs"
                        min="0"
                        step="1"
                        value={form.backlogs}
                        onChange={handleChange}
                        required
                    />

                    <button
                        className="primary-button"
                        type="submit"
                        disabled={saving}
                    >
                        <Save size={18} />
                        {saving ? 'Saving...' : 'Save Profile'}
                    </button>
                </form>
            </section>
        </div>
    )
}