import {
  HashRouter,
  Routes,
  Route,
  Navigate,
  Outlet
} from 'react-router-dom'

import { AuthProvider } from './context/AuthContext'
import { ThemeProvider } from './context/ThemeContext'

import Sidebar from './components/Sidebar'
import Navbar from './components/Navbar'
import ProtectedRoute from './components/ProtectedRoute'

import Login from './pages/Login'
import Register from './pages/Register'
import VerifyOtp from './pages/VerifyOtp'
import ForgotPassword from './pages/ForgotPassword'
import ResetPassword from './pages/ResetPassword'

import Dashboard from './pages/Dashboard'
import Profile from './pages/Profile'
import Companies from './pages/Companies'
import Aptitude from './pages/Aptitude'
import Coding from './pages/Coding'
import Interview from './pages/Interview'
import Resume from './pages/Resume'
import Applications from './pages/Applications'
import Admin from './pages/Admin'

function Layout() {
  return (
      <div className="app-layout">
        <Sidebar />

        <div className="main-area">
          <Navbar />

          <main className="main-content">
            <Outlet />
          </main>
        </div>
      </div>
  )
}

export default function App() {
  return (
      <HashRouter>
        <ThemeProvider>
          <AuthProvider>
            <Routes>
              <Route path="/" element={<Navigate to="/login" replace />} />

              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              <Route path="/verify-otp" element={<VerifyOtp />} />
              <Route path="/forgot-password" element={<ForgotPassword />} />
              <Route path="/reset-password" element={<ResetPassword />} />

              <Route element={
                <ProtectedRoute>
                  <Layout />
                </ProtectedRoute>
              }>
                <Route path="/dashboard" element={<Dashboard />} />
                <Route path="/profile" element={<Profile />} />
                <Route path="/companies" element={<Companies />} />
                <Route path="/aptitude" element={<Aptitude />} />
                <Route path="/coding" element={<Coding />} />
                <Route path="/interview" element={<Interview />} />
                <Route path="/resume" element={<Resume />} />
                <Route path="/applications" element={<Applications />} />

                <Route path="/admin" element={
                  <ProtectedRoute admin>
                    <Admin />
                  </ProtectedRoute>
                } />
              </Route>

              <Route path="*" element={<Navigate to="/login" replace />} />
            </Routes>
          </AuthProvider>
        </ThemeProvider>
      </HashRouter>
  )
}