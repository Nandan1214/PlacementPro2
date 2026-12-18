import { useState } from 'react'
import { Code2, Database } from 'lucide-react'
import QuizPanel from '../components/QuizPanel'

export default function Coding() {
    const [topic, setTopic] = useState('JAVA')

    return (
        <div>
            <div className="section-heading">
                <h1>Coding Practice</h1>
                <p>Strengthen your Java and SQL knowledge.</p>
            </div>

            <div className="topic-grid">
                <button
                    className={`topic-card ${topic === 'JAVA' ? 'active' : ''}`}
                    onClick={() => setTopic('JAVA')}
                >
                    <Code2 size={36} />
                    <h2>Java</h2>
                    <p>Programming and OOP concepts</p>
                </button>

                <button
                    className={`topic-card ${topic === 'SQL' ? 'active' : ''}`}
                    onClick={() => setTopic('SQL')}
                >
                    <Database size={36} />
                    <h2>SQL</h2>
                    <p>Database and query concepts</p>
                </button>
            </div>

            <QuizPanel
                key={topic}
                title={`${topic} Assessment`}
                topic={topic}
                questionUrl={`/api/coding/${topic.toLowerCase()}`}
                submitUrl="/api/coding/submit"
                resultsUrl="/api/coding/results"
            />
        </div>
    )
}