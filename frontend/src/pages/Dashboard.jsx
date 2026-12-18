import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
    Building2,
    CheckCircle2,
    Briefcase,
    Trophy,
    ClipboardCheck,
    Target,
    Brain,
    Code2,
    MessagesSquare,
    FileText
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import StatCard from '../components/StatCard'
import api from '../services/api'

export default function Dashboard() {
    const { user } = useAuth()
    const [data, setData] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        api.get('/api/dashboard')
            .then(response => setData(response.data))
            .catch(() => setError('Unable to load dashboard.'))
            .finally(() => setLoading(false))
    }, [])

    if (loading) {
        return <div className="loading-screen">Loading dashboard...</div>
    }

    if (error) {
        return <div className="error-message">{error}</div>
    }

    const average = Number(data?.averageScore ?? 0)

    const actions = [
        {
            title: 'Aptitude Practice',
            description: 'Improve your problem-solving skills',
            icon: Brain,
            path: '/aptitude'
        },
        {
            title: 'Coding Practice',
            description: 'Practice Java and SQL questions',
            icon: Code2,
            path: '/coding'
        },
        {
            title: 'Interview Preparation',
            description: 'Prepare for technical and HR rounds',
            icon: MessagesSquare,
            path: '/interview'
        },
        {
            title: 'Resume Builder',
            description: 'Create your professional resume',
            icon: FileText,
            path: '/resume'
        }
    ]

    return (
        <div className="dashboard-page">
            <section className="welcome-banner">
                <div>
                    <span>YOUR CAREER STARTS HERE</span>
                    <h1>Welcome, {user?.username}!</h1>
                    <p>
                        Prepare, practice and track your placement journey.
                    </p>

                    <Link
                        to="/companies"
                        className="primary-button"
                    >
                        Explore Companies
                    </Link>
                </div>

                <Trophy size={100} />
            </section>

            <div className="section-heading">
                <h2>Placement Overview</h2>
                <p>Track your placement activities and progress.</p>
            </div>

            <div className="stats-grid">
                <StatCard
                    title="Total Companies"
                    value={data?.totalCompanies}
                    icon={Building2}
                    color="card-blue"
                    description="Available companies"
                />

                <StatCard
                    title="Eligible Companies"
                    value={data?.eligibleCompanies}
                    icon={CheckCircle2}
                    color="card-green"
                    description="Matching your profile"
                />

                <StatCard
                    title="Applications"
                    value={data?.totalApplications}
                    icon={Briefcase}
                    color="card-purple"
                    description="Submitted applications"
                />

                <StatCard
                    title="Selected"
                    value={data?.selectedApplications}
                    icon={Trophy}
                    color="card-orange"
                    description="Successful selections"
                />

                <StatCard
                    title="Completed Tests"
                    value={data?.completedTests}
                    icon={ClipboardCheck}
                    color="card-pink"
                    description="Practice tests completed"
                />

                <StatCard
                    title="Average Score"
                    value={`${average.toFixed(1)}%`}
                    icon={Target}
                    color="card-teal"
                    description="Overall test performance"
                />
            </div>

            <section className="panel performance-panel">
                <h2>Your Performance</h2>

                <div className="performance-details">
                    <span>Average test score</span>
                    <strong>{average.toFixed(1)}%</strong>
                </div>

                <div className="progress-track">
                    <div
                        className="progress-fill"
                        style={{
                            width: `${Math.max(0, Math.min(100, average))}%`
                        }}
                    />
                </div>

                <p>
                    Shortlisted applications:
                    {' '}{data?.shortlistedApplications ?? 0}
                </p>
            </section>

            <div className="section-heading">
                <h2>Quick Actions</h2>
                <p>Continue your placement preparation.</p>
            </div>

            <div className="quick-actions-grid">
                {actions.map(action => (
                    <Link
                        key={action.path}
                        to={action.path}
                        className="quick-action-card"
                    >
                        <action.icon size={30} />
                        <h3>{action.title}</h3>
                        <p>{action.description}</p>
                        <span>Get Started →</span>
                    </Link>
                ))}
            </div>
        </div>
    )
}