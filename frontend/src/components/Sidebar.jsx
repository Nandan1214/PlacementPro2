import { NavLink } from 'react-router-dom'
import {
    GraduationCap,
    LayoutDashboard,
    UserRound,
    Building2,
    Brain,
    Code2,
    MessagesSquare,
    FileText,
    Briefcase,
    ShieldCheck,
    LogOut
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'

const menuItems = [
    { name: 'Dashboard', path: '/dashboard', icon: LayoutDashboard },
    { name: 'My Profile', path: '/profile', icon: UserRound },
    { name: 'Companies', path: '/companies', icon: Building2 },
    { name: 'Aptitude', path: '/aptitude', icon: Brain },
    { name: 'Coding Practice', path: '/coding', icon: Code2 },
    { name: 'Interview Prep', path: '/interview', icon: MessagesSquare },
    { name: 'Resume Builder', path: '/resume', icon: FileText },
    { name: 'Applications', path: '/applications', icon: Briefcase }
]

export default function Sidebar() {
    const { user, logout } = useAuth()
    const isAdmin = user?.roles?.includes('ROLE_ADMIN')

    const handleLogout = async () => {
        try {
            await logout()
        } catch {
            alert('Logout failed. Please try again.')
        }
    }

    return (
        <aside className="sidebar">
            <div className="sidebar-brand">
                <GraduationCap size={36} />
                <div>
                    <h2>PlacementPro</h2>
                    <span>Career Success Platform</span>
                </div>
            </div>

            <div className="menu-label">MAIN MENU</div>

            <nav className="sidebar-menu">
                {!isAdmin && menuItems.map(item => (
                    <NavLink
                        key={item.path}
                        to={item.path}
                        className={({ isActive }) =>
                            `nav-item ${isActive ? 'active' : ''}`
                        }
                    >
                        <item.icon size={21} />
                        <span>{item.name}</span>
                    </NavLink>
                ))}

                {isAdmin && (
                    <NavLink
                        to="/admin"
                        className={({ isActive }) =>
                            `nav-item ${isActive ? 'active' : ''}`
                        }
                    >
                        <ShieldCheck size={21} />
                        <span>Admin Panel</span>
                    </NavLink>
                )}
            </nav>

            <div className="sidebar-footer">
                <button
                    className="logout-button"
                    onClick={handleLogout}
                >
                    <LogOut size={20} />
                    Logout
                </button>
            </div>
        </aside>
    )
}