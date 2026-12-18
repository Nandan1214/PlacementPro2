import { useState } from 'react'
import { Monitor, Users } from 'lucide-react'
import QuizPanel from '../components/QuizPanel'

export default function Interview() {
    const [topic, setTopic] = useState('TECHNICAL')

    return (
        <div>
            <div className="section-heading">
                <h1>Interview Preparation</h1>
                <p>Prepare confidently for your placement interviews.</p>
            </div>

            <div className="topic-grid">
                <button
                    className={`topic-card ${
                        topic === 'TECHNICAL' ? 'active' : ''
                    }`}
                    onClick={() => setTopic('TECHNICAL')}
                >
                    <Monitor size={36} />
                    <h2>Technical Interview</h2>
                    <p>Computer science and technical concepts</p>
                </button>

                <button
                    className={`topic-card ${topic === 'HR' ? 'active' : ''}`}
                    onClick={() => setTopic('HR')}
                >
                    <Users size={36} />
                    <h2>HR Interview</h2>
                    <p>Communication and professional skills</p>
                </button>
            </div>

            <QuizPanel
                key={topic}
                title={`${topic} Interview Assessment`}
                topic={topic}
                questionUrl={`/api/interview/${topic.toLowerCase()}`}
                submitUrl="/api/interview/submit"
                resultsUrl="/api/interview/results"
            />
        </div>
    )
}