import { useState, useEffect, useCallback } from 'react'

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

// ─── Icon helper ───────────────────────────────────────────────────
function Icon({ name, className = '' }) {
  return <span className={`material-symbols-outlined ${className}`}>{name}</span>
}

// ─── Header ────────────────────────────────────────────────────────
function Header({ serverOnline, onBackToHome, showBack }) {
  return (
    <header className="app-header">
      <div className="logo" style={{ cursor: 'pointer' }} onClick={onBackToHome}>
        <div className="logo-icon"><Icon name="rocket_launch" /></div>
        <span className="logo-text">Interview Prep Planner</span>
      </div>
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
        {showBack && (
          <button
            onClick={onBackToHome}
            style={{
              background: 'rgba(255,255,255,0.06)', border: '1px solid rgba(255,255,255,0.1)',
              color: 'white', padding: '0.5rem 1rem', borderRadius: '0.5rem',
              fontSize: '0.8rem', fontWeight: 600, display: 'flex', alignItems: 'center', gap: '0.375rem',
            }}
          >
            <Icon name="arrow_back" style={{ fontSize: '1rem' }} /> New Plan
          </button>
        )}
        <div className={`health-badge ${serverOnline ? 'online' : 'offline'}`}>
          <span className={`health-dot pulse-dot ${serverOnline ? 'online' : 'offline'}`} />
          {serverOnline ? 'Server Online' : 'Server Offline'}
        </div>
      </div>
    </header>
  )
}

// ─── Landing Page ──────────────────────────────────────────────────
function LandingPage({ onSubmit, loading, error }) {
  const [company, setCompany] = useState('')
  const [role, setRole] = useState('')
  const [interviewDate, setInterviewDate] = useState('')

  const handleSubmit = (e) => {
    e.preventDefault()
    onSubmit({ company, role, interviewDate })
  }

  return (
    <section className="landing-hero">
      <div className="bg-blob-1" />
      <div className="bg-blob-2" />
      <div className="landing-content">
        <div style={{ textAlign: 'center', marginBottom: '3rem' }}>
          <span className="landing-badge">AI-Powered Career Growth</span>
          <h1 className="landing-title">
            Crush Your Next<br />
            <span className="gradient-text">Technical Interview</span>
          </h1>
          <p className="landing-subtitle">
            Personalized study roadmaps, real-time progress tracking, and company-specific
            resources tailored to your dream role.
          </p>
        </div>

        {error && (
          <div className="error-banner">
            <Icon name="error" /> {error}
          </div>
        )}

        <form className="plan-form glass" onSubmit={handleSubmit}>
          <div className="form-grid">
            <div className="form-group">
              <label className="form-label">Company</label>
              <div className="form-input-wrapper">
                <Icon name="apartment" className="icon" />
                <input
                  className="form-input" type="text" placeholder="e.g. Google"
                  value={company} onChange={(e) => setCompany(e.target.value)} required
                />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Role</label>
              <div className="form-input-wrapper">
                <Icon name="code" className="icon" />
                <input
                  className="form-input" type="text" placeholder="Software Engineer"
                  value={role} onChange={(e) => setRole(e.target.value)} required
                />
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">Interview Date</label>
              <div className="form-input-wrapper">
                <Icon name="calendar_today" className="icon" />
                <input
                  className="form-input" type="date"
                  value={interviewDate} onChange={(e) => setInterviewDate(e.target.value)} required
                />
              </div>
            </div>
          </div>
          <div className="submit-row">
            <button type="submit" className="submit-btn glow-button" disabled={loading}>
              {loading ? <div className="spinner" /> : null}
              <span>{loading ? 'Generating Plan…' : 'Generate My Custom Prep Plan'}</span>
              {!loading && <Icon name="arrow_forward" />}
            </button>
          </div>
        </form>

        <div className="trusted-section">
          <p className="trusted-label">Helping engineers get hired at</p>
          <div className="trusted-logos">
            <span><Icon name="data_object" /> META</span>
            <span><Icon name="grid_view" /> MICROSOFT</span>
            <span><Icon name="shield" /> AMAZON</span>
            <span><Icon name="cloud" /> GOOGLE</span>
          </div>
        </div>
      </div>
    </section>
  )
}

// ─── Dashboard Page ────────────────────────────────────────────────
function DashboardPage({ plan }) {
  const storageKey = `plan-${plan.company}`

  const [checked, setChecked] = useState(() => {
    try {
      const raw = localStorage.getItem(storageKey)
      return raw ? JSON.parse(raw) : {}
    } catch { return {} }
  })

  useEffect(() => {
    localStorage.setItem(storageKey, JSON.stringify(checked))
  }, [checked, storageKey])

  const toggle = useCallback((dayIdx, probIdx) => {
    const key = `${dayIdx}-${probIdx}`
    setChecked((prev) => ({ ...prev, [key]: !prev[key] }))
  }, [])

  const totalProblems = plan.schedule.reduce((s, d) => s + d.problems.length, 0)
  const totalDone = Object.values(checked).filter(Boolean).length
  const overallPercent = totalProblems > 0 ? Math.round((totalDone / totalProblems) * 100) : 0

  return (
    <div className="dashboard fade-in-up">
      {/* Hero Summary */}
      <section className="hero-summary">
        <div className="hero-left">
          <div className="hero-icon-box">
            <Icon name="terminal" />
          </div>
          <div>
            <span className="hero-badge">Targeting</span>
            <h1 className="hero-title">
              {capitalize(plan.company)} | <span className="gradient-text">{capitalize(plan.role || 'Engineer')}</span>
            </h1>
            <div className="hero-meta">
              <span><Icon name="calendar_today" style={{ fontSize: '0.875rem' }} /> {plan.interviewDate || 'TBD'}</span>
              <span><Icon name="trending_up" style={{ fontSize: '0.875rem' }} /> {totalProblems} Problems</span>
            </div>
          </div>
        </div>
        <div className="hero-stats">
          <div className="glass-card stat-card" style={{ borderLeftColor: 'var(--primary)' }}>
            <p className="stat-label">Time Remaining</p>
            <div style={{ display: 'flex', alignItems: 'baseline', gap: '0.25rem' }}>
              <span className="stat-value">{plan.daysRemaining}</span>
              <span className="stat-unit">Days</span>
            </div>
            <div className="stat-bar">
              <div className="stat-bar-fill progress-gradient" style={{ width: `${Math.min(100, 100 - (plan.daysRemaining / 60) * 100)}%` }} />
            </div>
          </div>
          <div className="glass-card stat-card" style={{ borderLeftColor: 'var(--accent-violet)' }}>
            <p className="stat-label">Problems / Day</p>
            <div style={{ display: 'flex', alignItems: 'baseline', gap: '0.25rem' }}>
              <span className="stat-value">{plan.problemsPerDay}</span>
              <span className="stat-unit">Target</span>
            </div>
            <div className="stat-bar">
              <div className="stat-bar-fill progress-gradient" style={{ width: `${overallPercent}%` }} />
            </div>
          </div>
        </div>
      </section>

      {/* Day Cards */}
      <div className="days-grid">
        {plan.schedule.map((day, dayIdx) => {
          const done = day.problems.filter((_, pi) => checked[`${dayIdx}-${pi}`]).length
          const pct = Math.round((done / day.problems.length) * 100)
          const isComplete = done === day.problems.length

          return (
            <div key={dayIdx} className="glass-card day-card" style={isComplete ? { borderColor: 'rgba(34,197,94,0.3)' } : {}}>
              <div className="day-card-header">
                <div>
                  <div className="day-card-title" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                    Day {day.day}
                    {isComplete && <span style={{ width: 8, height: 8, borderRadius: '50%', background: 'var(--success)' }} />}
                  </div>
                  <div className="day-card-subtitle">{day.problems.length} problems</div>
                </div>
                {isComplete ? (
                  <span className="day-progress-complete">✓ Done</span>
                ) : (
                  <span className="day-progress-label">{done} / {day.problems.length}</span>
                )}
              </div>

              <div className="problem-list">
                {day.problems.map((prob, pi) => {
                  const isTavily = prob.source && prob.source.includes('tavily')
                  const isDone = !!checked[`${dayIdx}-${pi}`]
                  return (
                    <div key={pi} className="problem-item" onClick={() => toggle(dayIdx, pi)}>
                      <div className={`problem-checkbox ${isDone ? 'checked' : 'unchecked'}`}>
                        {isDone && <Icon name="check" style={{ color: 'white', fontSize: '0.875rem', fontWeight: 700 }} />}
                      </div>
                      <span className={`problem-title ${isDone ? 'done' : 'pending'} ${isTavily ? 'tavily-highlight' : ''}`}>
                        {prob.title}
                      </span>
                      {isTavily && (
                        <Icon name="star" className="tavily-icon" />
                      )}
                    </div>
                  )
                })}
              </div>

              <div className="day-progress">
                <div className="day-progress-row">
                  <span>Progress</span>
                  <span>{pct}%</span>
                </div>
                <div className="day-progress-bar">
                  <div
                    className="day-progress-bar-fill progress-gradient"
                    style={{ width: `${pct}%` }}
                  />
                </div>
              </div>
            </div>
          )
        })}
      </div>

      {/* Footer */}
      <footer className="app-footer" style={{ marginTop: '3rem' }}>
        <div className="footer-inner">
          <div className="footer-progress">
            Total Progress: <strong>{totalDone}/{totalProblems} Solved</strong>
            <div className="footer-bar">
              <div className="footer-bar-fill" style={{ width: `${overallPercent}%` }} />
            </div>
          </div>
          <div className="footer-links">
            <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontSize: '0.65rem', fontWeight: 700, color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.1em' }}>
              <span style={{ width: 8, height: 8, borderRadius: '50%', background: 'var(--success)' }} />
              Interview Prep Active
            </span>
          </div>
        </div>
      </footer>
    </div>
  )
}

// ─── Main App ──────────────────────────────────────────────────────
export default function App() {
  const [page, setPage] = useState('landing') // 'landing' | 'dashboard'
  const [plan, setPlan] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [serverOnline, setServerOnline] = useState(false)

  // Health check
  useEffect(() => {
    const check = () => {
      fetch(`${API_BASE}/health`)
        .then(r => r.json())
        .then(d => setServerOnline(d.status === 'UP'))
        .catch(() => setServerOnline(false))
    }
    check()
    const id = setInterval(check, 15000)
    return () => clearInterval(id)
  }, [])

  const handleSubmit = async ({ company, role, interviewDate }) => {
    setLoading(true)
    setError(null)
    try {
      const res = await fetch(`${API_BASE}/generate-plan`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ company, role, interviewDate }),
      })
      if (!res.ok) {
        const err = await res.json().catch(() => ({}))
        throw new Error(err.error || `Server returned ${res.status}`)
      }
      const data = await res.json()
      data.role = role
      data.interviewDate = interviewDate
      setPlan(data)
      setPage('dashboard')
    } catch (e) {
      setError(e.message || 'Failed to generate plan. Is the backend running?')
    } finally {
      setLoading(false)
    }
  }

  const goHome = () => { setPage('landing'); setError(null) }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Header serverOnline={serverOnline} onBackToHome={goHome} showBack={page === 'dashboard'} />
      {page === 'landing' ? (
        <LandingPage onSubmit={handleSubmit} loading={loading} error={error} />
      ) : (
        <DashboardPage plan={plan} />
      )}
    </div>
  )
}

function capitalize(s) {
  if (!s) return ''
  return s.split(' ').map(w => w.charAt(0).toUpperCase() + w.slice(1)).join(' ')
}
