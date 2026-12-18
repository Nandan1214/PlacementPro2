import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute({ children, admin = false }) {
    const { user, loading } = useAuth()

    if (loading) {
        return <div className="loading-screen">Loading PlacementPro...</div>
    }

    if (!user) {
        return <Navigate to="/login" replace />
    }

    if (admin && !user.roles?.includes('ROLE_ADMIN')) {
        return <Navigate to="/dashboard" replace />
    }

    return children
}