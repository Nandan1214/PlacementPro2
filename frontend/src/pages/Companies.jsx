import { useEffect, useState } from 'react'
import { Building2, Search, Briefcase } from 'lucide-react'
import api from '../services/api'

export default function Companies() {
    const [companies, setCompanies] = useState([])
    const [applications, setApplications] = useState([])
    const [search, setSearch] = useState('')
    const [eligibleOnly, setEligibleOnly] = useState(false)
    const [loading, setLoading] = useState(true)
    const [applying, setApplying] = useState(null)
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')

    useEffect(() => {
        setLoading(true)
        setError('')

        Promise.all([
            api.get(eligibleOnly
                ? '/api/companies/eligible'
                : '/api/companies'),
            api.get('/api/applications')
        ])
            .then(([companyResponse, applicationResponse]) => {
                setCompanies(companyResponse.data)
                setApplications(applicationResponse.data)
            })
            .catch(err => {
                setCompanies([])
                setError(err.response?.data?.message ||
                    'Unable to load companies.')
            })
            .finally(() => setLoading(false))
    }, [eligibleOnly])

    const apply = async companyId => {
        setApplying(companyId)
        setError('')
        setMessage('')

        try {
            const response = await api.post(
                '/api/applications/apply',
                { companyId }
            )

            setApplications(previous => [
                ...previous, response.data
            ])

            setMessage('Application submitted successfully!')
        } catch (err) {
            setError(err.response?.data?.message ||
                'Application failed.')
        } finally {
            setApplying(null)
        }
    }

    const filtered = companies.filter(company =>
        `${company.name} ${company.job} ${company.branch}`
            .toLowerCase()
            .includes(search.toLowerCase())
    )

    return (
        <div className="companies-page">
            <div className="section-heading">
                <h1>Placement Opportunities</h1>
                <p>Discover companies and apply for suitable jobs.</p>
            </div>

            <div className="panel filter-bar">
                <div className="search-box">
                    <Search size={20} />
                    <input
                        placeholder="Search companies or job roles..."
                        value={search}
                        onChange={e => setSearch(e.target.value)}
                    />
                </div>

                <button
                    className="primary-button"
                    onClick={() => setEligibleOnly(!eligibleOnly)}
                >
                    {eligibleOnly ? 'Show All Companies' : 'Eligible Only'}
                </button>
            </div>

            {message && <div className="success-message">{message}</div>}
            {error && <div className="error-message">{error}</div>}

            {loading ? (
                <div className="loading-screen">Loading companies...</div>
            ) : (
                <div className="company-grid">
                    {filtered.map(company => {
                        const applied = applications.some(
                            item => item.companyId === company.id
                        )

                        return (
                            <article className="panel company-card" key={company.id}>
                                <div className="company-icon">
                                    <Building2 size={32} />
                                </div>

                                <h2>{company.name}</h2>
                                <h3>{company.job}</h3>

                                <div className="company-details">
                                    <p>Package: <strong>{company.packageText}</strong></p>
                                    <p>Minimum CGPA: <strong>{company.cgpa}</strong></p>
                                    <p>Branch: <strong>{company.branch}</strong></p>
                                    <p>Allowed Backlogs: <strong>{company.backlogs}</strong></p>
                                    <p>Deadline: <strong>{company.deadline}</strong></p>
                                </div>

                                <button
                                    className="primary-button"
                                    disabled={applied || applying !== null}
                                    onClick={() => apply(company.id)}
                                >
                                    <Briefcase size={18} />
                                    {applied
                                        ? 'Already Applied'
                                        : applying === company.id
                                            ? 'Applying...'
                                            : 'Apply Now'}
                                </button>
                            </article>
                        )
                    })}

                    {filtered.length === 0 && (
                        <div className="panel">No matching companies found.</div>
                    )}
                </div>
            )}
        </div>
    )
}