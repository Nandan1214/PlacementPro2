import { useEffect, useState } from 'react'
import { Clock, Trophy } from 'lucide-react'
import api from '../services/api'

export default function QuizPanel({
                                      title,
                                      topic,
                                      questionUrl,
                                      submitUrl,
                                      resultsUrl
                                  }) {
    const [questions, setQuestions] = useState([])
    const [answers, setAnswers] = useState({})
    const [history, setHistory] = useState([])
    const [result, setResult] = useState(null)
    const [seconds, setSeconds] = useState(600)
    const [started, setStarted] = useState(false)
    const [submitting, setSubmitting] = useState(false)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {
        api.get(resultsUrl)
            .then(response => setHistory(response.data))
            .catch(() => setError('Unable to load test history.'))
    }, [resultsUrl])

    useEffect(() => {
        if (!started || seconds <= 0) return

        const timer = setInterval(() => {
            setSeconds(previous => Math.max(0, previous - 1))
        }, 1000)

        return () => clearInterval(timer)
    }, [started, seconds])

    const startTest = async () => {
        setLoading(true)
        setError('')

        try {
            const response = await api.get(questionUrl)

            if (response.data.length === 0) {
                setError('No questions available for this topic.')
                return
            }

            setQuestions(response.data)
            setAnswers({})
            setResult(null)
            setSeconds(600)
            setStarted(true)
        } catch {
            setError('Unable to load questions.')
        } finally {
            setLoading(false)
        }
    }

    const submitTest = async () => {
        setSubmitting(true)
        setError('')

        try {
            const response = await api.post(submitUrl, {
                topic,
                answers
            })

            setResult(response.data)
            setHistory(previous => [response.data, ...previous])
            setStarted(false)
        } catch (err) {
            setError(err.response?.data?.message ||
                'Unable to submit test.')
        } finally {
            setSubmitting(false)
        }
    }

    const minutes = Math.floor(seconds / 60)
    const remainingSeconds = String(seconds % 60).padStart(2, '0')

    return (
        <div className="quiz-page">
            {error && <div className="error-message">{error}</div>}

            {!started && !result && (
                <section className="panel quiz-intro">
                    <h2>{title}</h2>
                    <p>Test your knowledge and improve your skills.</p>
                    <p>Duration: 10 minutes</p>

                    <button
                        className="primary-button"
                        onClick={startTest}
                        disabled={loading}
                    >
                        {loading ? 'Loading...' : 'Start Test'}
                    </button>
                </section>
            )}

            {started && (
                <>
                    <div className="panel quiz-toolbar">
                        <h2>{title}</h2>

                        <div className="quiz-timer">
                            <Clock size={22} />
                            {minutes}:{remainingSeconds}
                        </div>

                        <span>
              Answered: {Object.keys(answers).length}/{questions.length}
            </span>
                    </div>

                    {seconds === 0 && (
                        <div className="error-message">
                            Time is over. Submit your answers now.
                        </div>
                    )}

                    {questions.map((question, index) => (
                        <section className="panel question-card" key={question.id}>
                            <h3>{index + 1}. {question.question}</h3>

                            {['A', 'B', 'C', 'D'].map(option => (
                                <label
                                    key={option}
                                    className={`quiz-option ${
                                        answers[question.id] === option ? 'selected' : ''
                                    }`}
                                >
                                    <input
                                        type="radio"
                                        name={`question-${question.id}`}
                                        checked={answers[question.id] === option}
                                        disabled={seconds === 0 || submitting}
                                        onChange={() => setAnswers(previous => ({
                                            ...previous,
                                            [question.id]: option
                                        }))}
                                    />

                                    <span>
                    {option}. {question[`option${option}`]}
                  </span>
                                </label>
                            ))}
                        </section>
                    ))}

                    <button
                        className="primary-button"
                        onClick={submitTest}
                        disabled={submitting || Object.keys(answers).length === 0}
                    >
                        {submitting ? 'Submitting...' : 'Submit Test'}
                    </button>

                    <button
                        className="secondary-button"
                        disabled={submitting}
                        onClick={() => {
                            if (window.confirm('Cancel this test?')) {
                                setStarted(false)
                                setAnswers({})
                            }
                        }}
                    >
                        Cancel Test
                    </button>
                </>
            )}

            {result && (
                <section className="panel result-card">
                    <Trophy size={64} />
                    <h2>Test Completed!</h2>
                    <h1>{Number(result.percentage).toFixed(1)}%</h1>
                    <p>Correct Answers: {result.score}/{result.totalQuestions}</p>

                    <button
                        className="primary-button"
                        onClick={startTest}
                        disabled={loading}
                    >
                        Try Again
                    </button>
                </section>
            )}

            {!started && (
                <section className="panel">
                    <h2>Test History</h2>

                    <div className="table-wrapper">
                        <table>
                            <thead>
                            <tr>
                                <th>Topic</th>
                                <th>Score</th>
                                <th>Percentage</th>
                                <th>Date</th>
                            </tr>
                            </thead>

                            <tbody>
                            {history
                                .filter(item =>
                                    item.topic.toUpperCase() === topic.toUpperCase()
                                )
                                .map(item => (
                                    <tr key={item.id}>
                                        <td>{item.topic}</td>
                                        <td>{item.score}/{item.totalQuestions}</td>
                                        <td>{Number(item.percentage).toFixed(1)}%</td>
                                        <td>
                                            {new Date(item.submittedAt).toLocaleDateString()}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    {!history.some(item =>
                        item.topic.toUpperCase() === topic.toUpperCase()
                    ) && <p>No completed tests yet.</p>}
                </section>
            )}
        </div>
    )
}