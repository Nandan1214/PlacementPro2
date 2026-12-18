import { useEffect, useState } from 'react'
import { Printer } from 'lucide-react'
import api from '../services/api'

export default function Resume() {
    const [form, setForm] = useState({
        fullName: '',
        email: '',
        phone: '',
        location: '',
        college: '',
        branch: '',
        cgpa: '',
        objective: '',
        skills: '',
        projects: '',
        internships: '',
        certifications: ''
    })

    const [error, setError] = useState('')

    useEffect(() => {
        api.get('/api/resume')
            .then(response => {
                setForm(previous => ({
                    ...previous,
                    fullName: previous.fullName || response.data.username,
                    branch: response.data.branch,
                    cgpa: response.data.cgpa
                }))
            })
            .catch(() => {
                setError('Academic profile unavailable. Enter details manually.')
            })
    }, [])

    const change = e => {
        setForm(previous => ({
            ...previous,
            [e.target.name]: e.target.value
        }))
    }

    const fields = [
        ['fullName', 'Full Name'],
        ['email', 'Email Address'],
        ['phone', 'Phone Number'],
        ['location', 'Location'],
        ['college', 'College Name'],
        ['branch', 'Branch'],
        ['cgpa', 'CGPA']
    ]

    const sections = [
        ['objective', 'Career Objective'],
        ['skills', 'Technical Skills'],
        ['projects', 'Projects'],
        ['internships', 'Internships'],
        ['certifications', 'Certifications']
    ]

    return (
        <div className="resume-page">
            <div className="section-heading no-print">
                <h1>Resume Builder</h1>
                <p>Create and preview your professional resume.</p>
            </div>

            {error && (
                <div className="error-message no-print">{error}</div>
            )}

            <div className="resume-layout">
                <section className="panel no-print">
                    <h2>Resume Details</h2>

                    <div className="resume-form">
                        {fields.map(([name, label]) => (
                            <div key={name}>
                                <label>{label}</label>
                                <input
                                    name={name}
                                    value={form[name]}
                                    onChange={change}
                                    placeholder={label}
                                />
                            </div>
                        ))}

                        {sections.map(([name, label]) => (
                            <div key={name}>
                                <label>{label}</label>
                                <textarea
                                    name={name}
                                    value={form[name]}
                                    onChange={change}
                                    placeholder={label}
                                    rows={4}
                                />
                            </div>
                        ))}

                        <button
                            className="primary-button"
                            onClick={() => window.print()}
                        >
                            <Printer size={20} />
                            Print / Save as PDF
                        </button>
                    </div>
                </section>

                <article className="resume-preview" id="print-resume">
                    <header>
                        <h1>{form.fullName || 'Your Name'}</h1>
                        <p>
                            {[form.email, form.phone, form.location]
                                .filter(Boolean).join(' | ')}
                        </p>
                    </header>

                    {form.objective && (
                        <section>
                            <h2>Career Objective</h2>
                            <p>{form.objective}</p>
                        </section>
                    )}

                    <section>
                        <h2>Education</h2>
                        <h3>{form.college || 'College Name'}</h3>
                        <p>B.Tech — {form.branch}</p>
                        <p>CGPA: {form.cgpa}</p>
                    </section>

                    {sections
                        .filter(([name]) => name !== 'objective')
                        .map(([name, label]) => form[name] && (
                            <section key={name}>
                                <h2>{label}</h2>
                                <p style={{ whiteSpace: 'pre-wrap' }}>
                                    {form[name]}
                                </p>
                            </section>
                        ))}
                </article>
            </div>
        </div>
    )
}