import { createContext, useContext, useEffect, useState } from 'react'
import api from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        api.get('/api/auth/me')
            .then(response => setUser(response.data))
            .catch(() => setUser(null))
            .finally(() => setLoading(false))
    }, [])

    const login = async (username, password) => {
        const form = new URLSearchParams()
        form.append('username', username)
        form.append('password', password)

        await api.post('/login', form, {
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
            }
        })

        const response = await api.get('/api/auth/me')
        setUser(response.data)
        return response.data
    }

    const logout = async () => {
        await api.post('/logout')
        setUser(null)
    }

    return (
        <AuthContext.Provider value={{
            user, loading, login, logout
        }}>
            {children}
        </AuthContext.Provider>
    )
}

export const useAuth = () => useContext(AuthContext)