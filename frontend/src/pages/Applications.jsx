import { useEffect, useState } from 'react'
import { Briefcase, RefreshCw } from 'lucide-react'
import api from '../services/api'

export default function Applications() {
    const [applications, setApplications] = useState([])
    const [companies, setCompanies] = useState([])
    const [filter, setFilter] = useState('All')
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    const loadApplications = async () => {
        setLoading(true)
        setError('')

        try {
            const [applicationResponse, companyResponse] =
                await Promise.all([
                    api.get('/api/applications'),
                    api.get('/api/companies')
                ])

            setApplications(applicationResponse.data)
            setCompanies(companyResponse.data)
        } catch {
            setError('Unable to load applications.')
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadApplications()
    }, [])

    const statuses = [
        'Applied',
        'Shortlisted',
        'Interview Scheduled',
        'Selected',
        'Rejected'
    ]

    const filtered = applications.filter(item =>
        filter === 'All' || item.status === filter
    )

    return (
        <div className="applications-page">
            <div className="section-heading">
                <h1>My Applications</h1>
                <p>Track the status of your placement applications.</p>
            </div>

            <div className="application-stats">
                {statuses.map(status => (
                    <div className="panel" key={status}>
                        <h3>{status}</h3>
                        <h1>
                            {applications.filter(item => item.status === status).length}
                        </h1>
                    </div>
                ))}
            </div>

            <section className="panel">
                <div className="filter-bar">
                    <h2>Application History</h2>

                    <select
                        value={filter}
                        onChange={e => setFilter(e.target.value)}
                    >
                        <option value="All">All Statuses</option>
                        {statuses.map(status => (
                            <option key={status}>{status}</option>
                        ))}
                    </select>

                    <button
                        className="secondary-button"
                        onClick={loadApplications}
                        disabled={loading}
                    >
                        <RefreshCw size={18} />
                        Refresh
                    </button>
                </div>

                {error && <div className="error-message">{error}</div>}

                {loading ? (
                    <p>Loading applications...</p>
                ) : (
                    <div className="table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>Company</th>
                                <th>Job Role</th>
                                <th>Package</th>
                                <th>Status</th>
                            </tr>
                            </thead>

                            <tbody>
                            {filtered.map(application => {
                                const company = companies.find(
                                    item => item.id === application.companyId
                                )

                                return (
                                    <tr key={application.companyId}>
                                        <td>
                                            {company?.name ||
                                                `Company #${application.companyId}`}
                                        </td>
                                        <td>{company?.job || 'Unavailable'}</td>
                                        <td>{company?.packageText || '-'}</td>
                                        <td>
                        <span className={`status-badge ${
                            application.status.toLowerCase()
                                .replaceAll(' ', '-')
                        }`}>
                          {application.status}
                        </span>
                                        </td>
                                    </tr>
                                )
                            })}
                            </tbody>
                        </table>

                        {filtered.length === 0 && (
                            <div className="empty-state">
                                <Briefcase size={40} />
                                <p>No matching applications found.</p>
                            </div>
                        )}
                    </div>
                )}
            </section>
        </div>
    )
}