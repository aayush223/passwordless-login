export default function Dashboard({ email, onLogout }) {
  return (
    <div className="dashboard" id="dashboard">
      <div className="dashboard-card">
        <div className="dashboard-avatar" id="dashboard-avatar">
          ✓
        </div>
        <h1 className="dashboard-title" id="dashboard-title">Welcome!</h1>
        <p className="dashboard-email" id="dashboard-email">
          Logged in as <strong>{email}</strong>
        </p>
        <button
          id="logout-btn"
          className="logout-btn"
          onClick={onLogout}
        >
          Sign Out
        </button>
      </div>
    </div>
  );
}
