import { Moon, Sun, UserCircle } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { useTheme } from '../context/ThemeContext'

export default function Navbar() {
    const { user } = useAuth()
    const { theme, toggleTheme } = useTheme()

    const isAdmin = user?.roles?.includes('ROLE_ADMIN')

    return (
        <header className="navbar">
            <div className="navbar-heading">
                <h2>PlacementPro Portal</h2>
                <span>
          {new Date().toLocaleDateString('en-IN', {
              weekday: 'long',
              day: 'numeric',
              month: 'long',
              year: 'numeric'
          })}
        </span>
            </div>

            <div className="navbar-actions">
                <button
                    className="theme-button"
                    onClick={toggleTheme}
                >
                    {theme === 'dark'
                        ? <Moon size={18} />
                        : <Sun size={18} />
                    }

                    {theme === 'dark'
                        ? 'Dark Theme'
                        : 'Blue Theme'
                    }
                </button>

                <div className="user-info">
                    <UserCircle size={36} />

                    <div>
                        <strong>{user?.username}</strong>
                        <small>
                            {isAdmin ? 'Administrator' : 'Student'}
                        </small>
                    </div>
                </div>
            </div>
        </header>
    )
}