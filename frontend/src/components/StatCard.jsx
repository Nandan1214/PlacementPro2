export default function StatCard({
                                     title,
                                     value,
                                     icon: Icon,
                                     color,
                                     description
                                 }) {
    return (
        <div className={`stat-card ${color}`}>
            <div className="stat-card-header">
                <span>{title}</span>

                <div className="stat-icon">
                    {Icon && <Icon size={26} />}
                </div>
            </div>

            <h2>{value ?? 0}</h2>

            <p>{description}</p>
        </div>
    )
}