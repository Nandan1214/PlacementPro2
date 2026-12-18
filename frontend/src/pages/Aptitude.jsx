import QuizPanel from '../components/QuizPanel'

export default function Aptitude() {
    return (
        <div>
            <div className="section-heading">
                <h1>Aptitude Practice</h1>
                <p>Improve your logical and quantitative abilities.</p>
            </div>

            <QuizPanel
                title="Aptitude Assessment"
                topic="APTITUDE"
                questionUrl="/api/aptitude/questions?topic=APTITUDE"
                submitUrl="/api/aptitude/submit"
                resultsUrl="/api/aptitude/results"
            />
        </div>
    )
}