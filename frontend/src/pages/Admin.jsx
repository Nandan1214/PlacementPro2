import { useEffect, useState } from 'react'
import {
    Users, Building2, Briefcase, Plus, Pencil, Trash2
} from 'lucide-react'
import StatCard from '../components/StatCard'
import api from '../services/api'

const emptyCompany = {
    name: '',
    job: '',
    cgpa: 0,
    branch: 'Any',
    backlogs: 0,
    deadline: '',
    packageText: ''
}

const emptyQuestion = {
    topic: 'APTITUDE',
    question: '',
    optionA: '',
    optionB: '',
    optionC: '',
    optionD: '',
    correctAnswer: 'A'
}

export default function Admin() {
    const [tab, setTab] = useState('overview')
    const [stats, setStats] = useState({})
    const [companies, setCompanies] = useState([])
    const [students, setStudents] = useState([])
    const [applications, setApplications] = useState([])
    const [company, setCompany] = useState({...emptyCompany})
    const [question, setQuestion] = useState({...emptyQuestion})
    const [editing, setEditing] = useState(null)
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    const loadData = async () => {
        try {
            const [a, b, c, d] = await Promise.all([
                api.get('/api/admin/dashboard'),
                api.get('/api/admin/companies'),
                api.get('/api/admin/students'),
                api.get('/api/admin/applications')
            ])

            setStats(a.data)
            setCompanies(b.data)
            setStudents(c.data)
            setApplications(d.data)
        } catch {
            setError('Unable to load admin data.')
        }
    }

    useEffect(() => {
        loadData()
    }, [])

    const saveCompany = async e => {
        e.preventDefault()
        setBusy(true)
        setError('')
        setMessage('')

        const payload = {
            ...company,
            cgpa: Number(company.cgpa),
            backlogs: Number(company.backlogs)
        }

        try {
            if (editing !== null) {
                await api.put(`/api/admin/companies/${editing}`, payload)
            } else {
                await api.post('/api/admin/companies', payload)
            }

            setMessage('Company saved successfully.')
            setCompany({...emptyCompany})
            setEditing(null)
            await loadData()
        } catch (err) {
            setError(err.response?.data?.message || 'Unable to save company.')
        } finally {
            setBusy(false)
        }
    }

    const deleteCompany = async id => {
        if (!window.confirm('Delete this company?')) return

        setError('')
        setMessage('')

        try {
            await api.delete(`/api/admin/companies/${id}`)
            setMessage('Company deleted.')
            await loadData()
        } catch (err) {
            setError(err.response?.data?.message || 'Unable to delete company.')
        }
    }

    const saveQuestion = async e => {
        e.preventDefault()
        setBusy(true)
        setError('')
        setMessage('')

        try {
            await api.post('/api/admin/questions', question)
            setQuestion({...emptyQuestion})
            setMessage('Question added successfully.')
        } catch (err) {
            setError(err.response?.data?.message || 'Unable to add question.')
        } finally {
            setBusy(false)
        }
    }

    const updateStatus = async (application, status) => {
        setError('')
        setMessage('')

        try {
            await api.put(
                `/api/admin/applications/${encodeURIComponent(application.username)}/${application.companyId}`,
                { status }
            )

            setMessage('Application status updated.')
            await loadData()
        } catch (err) {
            setError(err.response?.data?.message || 'Unable to update status.')
        }
    }

    const statuses = [
        'Applied',
        'Shortlisted',
        'Interview Scheduled',
        'Selected',
        'Rejected'
    ]

    return (
        <div className="admin-page">
            <div className="section-heading">
                <h1>Admin Control Panel</h1>
                <p>Manage placement activities and student records.</p>
            </div>

            <div className="admin-tabs">
                {['overview', 'companies', 'students', 'questions', 'applications']
                    .map(item => (
                        <button
                            key={item}
                            className={tab === item ? 'active' : ''}
                            onClick={() => {
                                setTab(item)
                                setError('')
                                setMessage('')
                            }}
                        >
                            {item.charAt(0).toUpperCase() + item.slice(1)}
                        </button>
                    ))}
            </div>

            {message && <div className="success-message">{message}</div>}
            {error && <div className="error-message">{error}</div>}

            {tab === 'overview' && (
                <div className="stats-grid">
                    <StatCard
                        title="Student Profiles"
                        value={stats.totalStudents}
                        icon={Users}
                        color="card-blue"
                        description="Completed student profiles"
                    />

                    <StatCard
                        title="Total Companies"
                        value={stats.totalCompanies}
                        icon={Building2}
                        color="card-green"
                        description="Placement opportunities"
                    />

                    <StatCard
                        title="Applications"
                        value={stats.totalApplications}
                        icon={Briefcase}
                        color="card-purple"
                        description="Student applications"
                    />
                </div>
            )}

            {tab === 'companies' && (
                <>
                    <section className="panel">
                        <h2>{editing !== null ? 'Edit Company' : 'Add Company'}</h2>

                        <form className="admin-form" onSubmit={saveCompany}>
                            {[
                                ['name', 'Company Name', 'text'],
                                ['job', 'Job Role', 'text'],
                                ['cgpa', 'Minimum CGPA', 'number'],
                                ['branch', 'Eligible Branch', 'text'],
                                ['backlogs', 'Allowed Backlogs', 'number'],
                                ['deadline', 'Application Deadline', 'date'],
                                ['packageText', 'Salary Package', 'text']
                            ].map(([name, label, type]) => (
                                <div key={name}>
                                    <label>{label}</label>
                                    <input
                                        type={type}
                                        value={company[name]}
                                        min={type === 'number' ? 0 : undefined}
                                        max={name === 'cgpa' ? 10 : undefined}
                                        step={name === 'cgpa' ? '0.01' : undefined}
                                        onChange={e => setCompany(previous => ({
                                            ...previous,
                                            [name]: e.target.value
                                        }))}
                                        required
                                    />
                                </div>
                            ))}

                            <button className="primary-button" disabled={busy}>
                                <Plus size={18} />
                                {editing !== null ? 'Update Company' : 'Add Company'}
                            </button>

                            {editing !== null && (
                                <button
                                    type="button"
                                    className="secondary-button"
                                    onClick={() => {
                                        setEditing(null)
                                        setCompany({...emptyCompany})
                                    }}
                                >
                                    Cancel Editing
                                </button>
                            )}
                        </form>
                    </section>

                    <section className="panel">
                        <h2>Manage Companies</h2>

                        <div className="table-wrapper">
                            <table>
                                <thead>
                                <tr>
                                    <th>Company</th>
                                    <th>Job</th>
                                    <th>CGPA</th>
                                    <th>Package</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>

                                <tbody>
                                {companies.map(item => (
                                    <tr key={item.id}>
                                        <td>{item.name}</td>
                                        <td>{item.job}</td>
                                        <td>{item.cgpa}</td>
                                        <td>{item.packageText}</td>
                                        <td>
                                            <div className="table-actions">
                                                <button
                                                    className="secondary-button"
                                                    onClick={() => {
                                                        setCompany({...item})
                                                        setEditing(item.id)
                                                    }}
                                                >
                                                    <Pencil size={16} /> Edit
                                                </button>

                                                <button
                                                    className="danger-button"
                                                    onClick={() => deleteCompany(item.id)}
                                                >
                                                    <Trash2 size={16} /> Delete
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                                </tbody>
                            </table>
                        </div>
                    </section>
                </>
            )}

            {tab === 'students' && (
                <section className="panel">
                    <h2>Student Profiles</h2>

                    <div className="table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>Username</th>
                                <th>Branch</th>
                                <th>CGPA</th>
                                <th>Backlogs</th>
                            </tr>
                            </thead>

                            <tbody>
                            {students.map(student => (
                                <tr key={student.username}>
                                    <td>{student.username}</td>
                                    <td>{student.branch}</td>
                                    <td>{student.cgpa}</td>
                                    <td>{student.backlogs}</td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>

                    {!students.length && <p>No student profiles available.</p>}
                </section>
            )}

            {tab === 'questions' && (
                <section className="panel">
                    <h2>Add Practice Question</h2>

                    <form className="admin-form" onSubmit={saveQuestion}>
                        <div>
                            <label>Topic</label>
                            <select
                                value={question.topic}
                                onChange={e => setQuestion({
                                    ...question, topic: e.target.value
                                })}
                            >
                                {['APTITUDE', 'JAVA', 'SQL', 'TECHNICAL', 'HR']
                                    .map(topic => (
                                        <option key={topic}>{topic}</option>
                                    ))}
                            </select>
                        </div>

                        <div>
                            <label>Question</label>
                            <textarea
                                value={question.question}
                                onChange={e => setQuestion({
                                    ...question, question: e.target.value
                                })}
                                rows={4}
                                required
                            />
                        </div>

                        {['A', 'B', 'C', 'D'].map(option => (
                            <div key={option}>
                                <label>Option {option}</label>
                                <input
                                    value={question[`option${option}`]}
                                    onChange={e => setQuestion(previous => ({
                                        ...previous,
                                        [`option${option}`]: e.target.value
                                    }))}
                                    required
                                />
                            </div>
                        ))}

                        <div>
                            <label>Correct Answer</label>
                            <select
                                value={question.correctAnswer}
                                onChange={e => setQuestion({
                                    ...question, correctAnswer: e.target.value
                                })}
                            >
                                {['A', 'B', 'C', 'D'].map(option => (
                                    <option key={option}>{option}</option>
                                ))}
                            </select>
                        </div>

                        <button className="primary-button" disabled={busy}>
                            Add Question
                        </button>
                    </form>
                </section>
            )}

            {tab === 'applications' && (
                <section className="panel">
                    <h2>Manage Applications</h2>

                    <div className="table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>Student</th>
                                <th>Company</th>
                                <th>Application Status</th>
                            </tr>
                            </thead>

                            <tbody>
                            {applications.map(item => (
                                <tr key={`${item.username}-${item.companyId}`}>
                                    <td>{item.username}</td>
                                    <td>
                                        {companies.find(c => c.id === item.companyId)?.name
                                            || item.companyId}
                                    </td>
                                    <td>
                                        <select
                                            value={item.status}
                                            onChange={e => updateStatus(item, e.target.value)}
                                        >
                                            {statuses.map(status => (
                                                <option key={status}>{status}</option>
                                            ))}
                                        </select>
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>

                    {!applications.length && <p>No applications available.</p>}
                </section>
            )}
        </div>
    )
}