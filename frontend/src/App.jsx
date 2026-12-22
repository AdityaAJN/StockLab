import { useEffect, useState } from 'react'
import axios from 'axios'
import {
  LayoutDashboard, CandlestickChart, Layers3, Play, Database,
  Settings, Search, Bell, ArrowUpRight, TrendingUp, Wallet, UploadCloud, FileSpreadsheet, CheckCircle2, AlertCircle,
  Activity, Plus, RefreshCw, ChevronDown, Menu, X, Trash2, Pencil, Save
} from 'lucide-react'
import {
  AreaChart, Area, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer
} from 'recharts'
import './App.css'

const API = 'http://localhost:8080'

const chartData = [
  { date: 'Jan', value: 98500 },
  { date: 'Feb', value: 100200 },
  { date: 'Mar', value: 99800 },
  { date: 'Apr', value: 102400 },
  { date: 'May', value: 101700 },
  { date: 'Jun', value: 104300 },
  { date: 'Jul', value: 103800 },
  { date: 'Aug', value: 106500 },
  { date: 'Sep', value: 105900 },
  { date: 'Oct', value: 108200 },
  { date: 'Nov', value: 107600 },
  { date: 'Dec', value: 110400 },
]

function App() {
  const [page, setPage] = useState('Overview')
  const [strategies, setStrategies] = useState([])
  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('')
  const [mobileMenu, setMobileMenu] = useState(false)
  const [uploadFile, setUploadFile] = useState(null)
  const [uploadSymbol, setUploadSymbol] = useState('TCS')
  const [uploadTimeframe, setUploadTimeframe] = useState('ONE_DAY')
  const [importing, setImporting] = useState(false)
  const [importResult, setImportResult] = useState(null)

  const [result, setResult] = useState(null)
  const [editingStrategyId, setEditingStrategyId] = useState(null)
  const [strategySaving, setStrategySaving] = useState(false)
  const [strategyDraft, setStrategyDraft] = useState({
    name: '',
    description: '',
    symbol: 'TCS',
    timeframe: 'ONE_DAY',
    strategyType: 'VISUAL',
    shortPeriod: 10,
    longPeriod: 30,
  })

  const [form, setForm] = useState({
    strategyId: '',
    startTime: '2025-12-22T00:00:00',
    endTime: '2026-12-21T23:59:59',
    quantity: 1,
    initialCapital: 100000,
  })

  const navigation = [
    { name: 'Overview', icon: LayoutDashboard },
    { name: 'Strategies', icon: Layers3 },
    { name: 'Backtesting', icon: Play },
    { name: 'Market Data', icon: Database },
  ]

  const loadStrategies = async () => {
    setLoading(true)
    try {
      const response = await axios.get(`${API}/api/strategies`)
      const data = Array.isArray(response.data)
        ? response.data
        : response.data.content || response.data.data || []
      setStrategies(data)
      if (data.length && !form.strategyId) {
        setForm(current => ({ ...current, strategyId: data[0].id }))
      }
      setMessage('')
    } catch {
      setMessage('Could not connect to backend. Make sure Spring Boot is running.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadStrategies()
  }, [])


  const resetStrategyForm = () => {
    setEditingStrategyId(null)
    setStrategyDraft({
      name: '',
      description: '',
      symbol: 'TCS',
      timeframe: 'ONE_DAY',
      strategyType: 'VISUAL',
      shortPeriod: 10,
      longPeriod: 30,
    })
  }

  const saveStrategy = async (event) => {
    event.preventDefault()
    setStrategySaving(true)
    setMessage('')

    const payload = {
      name: strategyDraft.name.trim(),
      description: strategyDraft.description.trim(),
      symbol: strategyDraft.symbol.trim().toUpperCase(),
      timeframe: strategyDraft.timeframe,
      strategyType: strategyDraft.strategyType,
      configuration: strategyDraft.strategyType === 'VISUAL'
        ? {
            shortPeriod: Number(strategyDraft.shortPeriod),
            longPeriod: Number(strategyDraft.longPeriod),
          }
        : {},
    }

    if (payload.strategyType === 'VISUAL' &&
        payload.configuration.shortPeriod >= payload.configuration.longPeriod) {
      setMessage('Short SMA period must be smaller than long SMA period.')
      setStrategySaving(false)
      return
    }

    try {
      if (editingStrategyId) {
        await axios.put(`${API}/api/strategies/${editingStrategyId}`, payload)
        setMessage('Strategy updated successfully.')
      } else {
        await axios.post(`${API}/api/strategies`, payload)
        setMessage('Strategy created successfully.')
      }

      resetStrategyForm()
      await loadStrategies()
      setMessage(editingStrategyId ? 'Strategy updated successfully.' : 'Strategy created successfully.')
    } catch (error) {
      setMessage(error.response?.data?.message || 'Could not save strategy. Check the backend.')
    } finally {
      setStrategySaving(false)
    }
  }

  const editStrategy = (strategy) => {
    const config = strategy.configuration || {}

    setEditingStrategyId(strategy.id)
    setStrategyDraft({
      name: strategy.name || '',
      description: strategy.description || '',
      symbol: strategy.symbol || '',
      timeframe: strategy.timeframe || 'ONE_DAY',
      strategyType: strategy.strategyType || strategy.strategy_type || 'VISUAL',
      shortPeriod: config.shortPeriod ?? 10,
      longPeriod: config.longPeriod ?? 30,
    })

    setMessage('')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const deleteStrategy = async (strategy) => {
    if (!window.confirm(`Delete "${strategy.name}"? This action cannot be undone.`)) return

    setMessage('')
    try {
      await axios.delete(`${API}/api/strategies/${strategy.id}`)
      if (editingStrategyId === strategy.id) resetStrategyForm()
      await loadStrategies()
      setMessage('Strategy deleted successfully.')
    } catch (error) {
      setMessage(error.response?.data?.message || 'Could not delete strategy.')
    }
  }


  const importMarketData = async (event) => {
    event.preventDefault()

    if (!uploadFile) {
      setMessage('Please select a CSV file first.')
      return
    }

    const data = new FormData()
    data.append('file', uploadFile)
    data.append('symbol', uploadSymbol.trim().toUpperCase())
    data.append('timeframe', uploadTimeframe)

    setImporting(true)
    setImportResult(null)
    setMessage('')

    try {
      const response = await axios.post(
        `${API}/api/market-data/candles/import`,
        data
      )
      setImportResult(response.data)
      setMessage('Market data imported successfully.')
      setUploadFile(null)

      const fileInput = document.getElementById('market-csv-file')
      if (fileInput) fileInput.value = ''
    } catch (error) {
      setMessage(
        error.response?.data?.message ||
        'CSV import failed. Check the file format and backend logs.'
      )
    } finally {
      setImporting(false)
    }
  }

  const runBacktest = async (event) => {
    event.preventDefault()
    setLoading(true)
    setMessage('')
    setResult(null)
    try {
      const response = await axios.post(`${API}/api/backtests/run`, {
        ...form,
        quantity: Number(form.quantity),
        initialCapital: Number(form.initialCapital),
      })
      setResult(response.data)
      setMessage('Backtest completed successfully.')
    } catch (error) {
      setMessage(error.response?.data?.message || 'Backtest failed. Check your backend and request details.')
    } finally {
      setLoading(false)
    }
  }

  const money = (value) =>
    `₹${Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 })}`

  const Metric = ({ title, value, change, icon: Icon, tone = 'green' }) => (
    <div className="metric-card">
      <div className="metric-top">
        <span>{title}</span>
        <div className={`metric-icon ${tone}`}><Icon size={19} /></div>
      </div>
      <div className="metric-value">{value}</div>
      <div className="metric-foot">
        <span className="positive"><ArrowUpRight size={14} /> {change}</span>
        <span>Sample dashboard data</span>
      </div>
    </div>
  )

  return (
    <div className="app-shell">
      <aside className={`sidebar ${mobileMenu ? 'mobile-open' : ''}`}>
        <div className="brand">
          <div className="brand-mark"><CandlestickChart size={23} /></div>
          <div>
            <strong>stocklab<span>.</span></strong>
            <small>STRATEGY INTELLIGENCE</small>
          </div>
          <button className="mobile-close" onClick={() => setMobileMenu(false)}><X /></button>
        </div>

        <div className="workspace-label">WORKSPACE</div>
        <nav>
          {navigation.map(item => (
            <button
              key={item.name}
              className={`nav-item ${page === item.name ? 'active' : ''}`}
              onClick={() => { setPage(item.name); setMobileMenu(false) }}
            >
              <item.icon size={18} />
              <span>{item.name}</span>
              {item.name === 'Strategies' && <span className="nav-count">{strategies.length}</span>}
            </button>
          ))}
        </nav>

        <div className="sidebar-bottom">
          <div className="upgrade-card">
            <div className="upgrade-icon"><TrendingUp size={19} /></div>
            <strong>Trade smarter.</strong>
            <p>Test ideas. Understand performance. Improve your edge.</p>
            <button onClick={() => setPage('Backtesting')}>Run a backtest <ArrowUpRight size={14} /></button>
          </div>
          <button className="nav-item settings-item" onClick={() => setPage('Settings')}>
            <Settings size={18} /><span>Settings</span>
          </button>
          <div className="profile">
            <div className="avatar">A</div>
            <div className="profile-text"><strong>My Workspace</strong><small>Personal account</small></div>
            <ChevronDown size={16} />
          </div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <button className="menu-toggle" onClick={() => setMobileMenu(true)}><Menu /></button>
          <div className="breadcrumb">Workspace <span>/</span> <strong>{page}</strong></div>
          <div className="top-actions">
            <div className="market-status"><span></span> Market data workspace</div>
            <button className="icon-button" aria-label="Search"><Search size={18} /></button>
            <button className="icon-button" aria-label="Notifications"><Bell size={18} /></button>
            <div className="top-avatar">A</div>
          </div>
        </header>

        <div className="content">
          {page === 'Overview' && (
            <>
              <section className="welcome-row">
                <div>
                  <div className="eyebrow">MONDAY, YOUR MARKET WORKSPACE</div>
                  <h1>Good to see you <span>👋</span></h1>
                  <p className="subtitle">Your strategies, performance and market research — all in one place.</p>
                </div>
                <button className="primary-button" onClick={() => setPage('Backtesting')}>
                  <Plus size={17} /> New backtest
                </button>
              </section>

              <section className="metric-grid">
                <Metric title="Portfolio value" value="₹1,10,400" change="+4.8%" icon={Wallet} />
                <Metric title="Total strategies" value={strategies.length} change="Saved strategies" icon={Layers3} tone="blue" />
                <Metric title="Backtests run" value="—" change="Live API integration" icon={Activity} tone="purple" />
                <Metric title="Market coverage" value="NSE" change="Historical data" icon={CandlestickChart} tone="orange" />
              </section>

              <section className="dashboard-grid">
                <div className="panel performance-panel">
                  <div className="panel-heading">
                    <div><h2>Performance overview</h2><p>Illustrative portfolio curve · Not live account data</p></div>
                    <button className="period-select">This year <ChevronDown size={14} /></button>
                  </div>
                  <div className="chart-summary">
                    <strong>₹1,10,400</strong><span className="positive"><ArrowUpRight size={15} /> +10.4%</span>
                  </div>
                  <div className="chart-wrap">
                    <ResponsiveContainer width="100%" height="100%">
                      <AreaChart data={chartData}>
                        <defs>
                          <linearGradient id="chartFill" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="0%" stopColor="#16a37b" stopOpacity={0.19} />
                            <stop offset="100%" stopColor="#16a37b" stopOpacity={0.01} />
                          </linearGradient>
                        </defs>
                        <CartesianGrid stroke="#edf0f2" vertical={false} />
                        <XAxis dataKey="date" axisLine={false} tickLine={false} tick={{ fill: '#929ba5', fontSize: 11 }} />
                        <YAxis domain={['dataMin - 3000', 'dataMax + 3000']} axisLine={false} tickLine={false} tick={{ fill: '#929ba5', fontSize: 11 }} tickFormatter={v => `₹${v / 1000}k`} />
                        <Tooltip formatter={v => money(v)} contentStyle={{ border: '1px solid #edf0f2', borderRadius: 12, boxShadow: '0 8px 25px #1c29330d' }} />
                        <Area type="monotone" dataKey="value" stroke="#159b76" strokeWidth={2.5} fill="url(#chartFill)" />
                      </AreaChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                <div className="panel insight-panel">
                  <div className="panel-heading"><div><h2>Quick insights</h2><p>Your research workspace</p></div><span className="sparkle">✦</span></div>
                  <div className="insight-item">
                    <div className="insight-symbol green-bg"><TrendingUp size={18} /></div>
                    <div><strong>Backtest before you trade</strong><p>Evaluate a strategy against historical candles before relying on it.</p></div>
                  </div>
                  <div className="insight-item">
                    <div className="insight-symbol blue-bg"><Activity size={18} /></div>
                    <div><strong>Measure risk, not just returns</strong><p>Review drawdown, win rate and profit factor together.</p></div>
                  </div>
                  <button className="text-link" onClick={() => setPage('Backtesting')}>Explore backtesting <ArrowUpRight size={15} /></button>
                </div>
              </section>

              <section className="panel strategies-panel">
                <div className="panel-heading">
                  <div><h2>Your strategies</h2><p>Strategies saved in your StockLab backend</p></div>
                  <button className="secondary-button" onClick={loadStrategies}><RefreshCw size={15} /> Refresh</button>
                </div>
                {message && <div className="notice">{message}</div>}
                {strategies.length ? (
                  <div className="table-scroll">
                    <table>
                      <thead><tr><th>STRATEGY</th><th>SYMBOL</th><th>TIMEFRAME</th><th>TYPE</th><th>STATUS</th></tr></thead>
                      <tbody>{strategies.slice(0, 6).map((s, i) => (
                        <tr key={s.id || i}>
                          <td><strong className="strategy-name">{s.name}</strong><small className="table-sub">{s.description || 'Custom trading strategy'}</small></td>
                          <td><span className="symbol-pill">{s.symbol}</span></td>
                          <td>{s.timeframe}</td>
                          <td>{s.strategyType || s.strategy_type || '—'}</td>
                          <td><span className="status-pill"><i></i> Saved</span></td>
                        </tr>
                      ))}</tbody>
                    </table>
                  </div>
                ) : (
                  <div className="empty-state"><Layers3 size={27} /><strong>{loading ? 'Loading strategies…' : 'No strategies loaded'}</strong><p>Create or save a strategy through your backend, then refresh this section.</p></div>
                )}
              </section>
            </>
          )}

          {page === 'Strategies' && (
            <section className="strategy-management">
              <div className="page-heading">
                <div>
                  <div className="eyebrow">YOUR RESEARCH LIBRARY</div>
                  <h1>Strategy management</h1>
                  <p className="subtitle">Create, configure and manage your trading strategies.</p>
                </div>
                <button className="secondary-button" onClick={loadStrategies}>
                  <RefreshCw size={15} /> Refresh
                </button>
              </div>

              {message && <div className="notice">{message}</div>}

              <div className="strategy-management-layout">
                <form className="panel strategy-editor" onSubmit={saveStrategy}>
                  <div className="strategy-editor-heading">
                    <div className="strategy-editor-icon"><Layers3 size={20} /></div>
                    <div>
                      <h2>{editingStrategyId ? 'Edit strategy' : 'Create a strategy'}</h2>
                      <p>{editingStrategyId ? 'Update your saved strategy settings.' : 'Define a new trading strategy for backtesting.'}</p>
                    </div>
                  </div>

                  <label>Strategy name</label>
                  <input
                    type="text"
                    required
                    maxLength="100"
                    placeholder="e.g. TCS SMA Crossover"
                    value={strategyDraft.name}
                    onChange={e => setStrategyDraft({ ...strategyDraft, name: e.target.value })}
                  />

                  <label>Description</label>
                  <textarea
                    rows="3"
                    placeholder="Describe the trading idea and its rules..."
                    value={strategyDraft.description}
                    onChange={e => setStrategyDraft({ ...strategyDraft, description: e.target.value })}
                  />

                  <div className="form-two">
                    <div>
                      <label>Stock symbol</label>
                      <input
                        type="text"
                        required
                        maxLength="30"
                        placeholder="TCS"
                        value={strategyDraft.symbol}
                        onChange={e => setStrategyDraft({ ...strategyDraft, symbol: e.target.value.toUpperCase() })}
                      />
                    </div>
                    <div>
                      <label>Timeframe</label>
                      <select
                        value={strategyDraft.timeframe}
                        onChange={e => setStrategyDraft({ ...strategyDraft, timeframe: e.target.value })}
                      >
                        <option value="ONE_MINUTE">1 minute</option>
                        <option value="FIVE_MINUTES">5 minutes</option>
                        <option value="FIFTEEN_MINUTES">15 minutes</option>
                        <option value="THIRTY_MINUTES">30 minutes</option>
                        <option value="ONE_HOUR">1 hour</option>
                        <option value="FOUR_HOURS">4 hours</option>
                        <option value="ONE_DAY">1 day</option>
                        <option value="ONE_WEEK">1 week</option>
                      </select>
                    </div>
                  </div>

                  <label>Strategy type</label>
                  <div className="strategy-type-options">
                    <button
                      type="button"
                      className={strategyDraft.strategyType === 'VISUAL' ? 'type-option selected' : 'type-option'}
                      onClick={() => setStrategyDraft({ ...strategyDraft, strategyType: 'VISUAL' })}
                    >
                      <Activity size={18} />
                      <span><strong>Visual strategy</strong><small>Configure indicators and parameters</small></span>
                    </button>
                    <button
                      type="button"
                      className={strategyDraft.strategyType === 'CODE' ? 'type-option selected' : 'type-option'}
                      onClick={() => setStrategyDraft({ ...strategyDraft, strategyType: 'CODE' })}
                    >
                      <Layers3 size={18} />
                      <span><strong>Code strategy</strong><small>Save a strategy for future code integration</small></span>
                    </button>
                  </div>

                  {strategyDraft.strategyType === 'VISUAL' && (
                    <div className="indicator-config">
                      <div className="indicator-config-heading">
                        <div><strong>SMA crossover settings</strong><small>Moving average parameters</small></div>
                        <span>INDICATOR</span>
                      </div>
                      <div className="form-two">
                        <div>
                          <label>Short SMA period</label>
                          <input
                            type="number"
                            min="1"
                            required
                            value={strategyDraft.shortPeriod}
                            onChange={e => setStrategyDraft({ ...strategyDraft, shortPeriod: e.target.value })}
                          />
                        </div>
                        <div>
                          <label>Long SMA period</label>
                          <input
                            type="number"
                            min="2"
                            required
                            value={strategyDraft.longPeriod}
                            onChange={e => setStrategyDraft({ ...strategyDraft, longPeriod: e.target.value })}
                          />
                        </div>
                      </div>
                      <p className="config-help">Buy when the short SMA crosses above the long SMA; sell when it crosses below.</p>
                    </div>
                  )}

                  {strategyDraft.strategyType === 'CODE' && (
                    <div className="config-help code-strategy-note">
                      Code-based strategy execution is not yet enabled in the backtesting engine. You can save and manage this strategy, but it cannot currently be backtested.
                    </div>
                  )}

                  <div className="strategy-form-actions">
                    <button className="primary-button" type="submit" disabled={strategySaving}>
                      <Save size={16} /> {strategySaving ? 'Saving...' : editingStrategyId ? 'Update strategy' : 'Save strategy'}
                    </button>
                    {editingStrategyId && (
                      <button className="secondary-button" type="button" onClick={resetStrategyForm}>
                        <X size={15} /> Cancel
                      </button>
                    )}
                  </div>
                </form>

                <div className="strategy-library">
                  <div className="panel library-heading">
                    <div>
                      <div className="eyebrow">SAVED COLLECTION</div>
                      <h2>Your strategies</h2>
                      <p>{strategies.length} saved {strategies.length === 1 ? 'strategy' : 'strategies'}</p>
                    </div>
                    <div className="library-count">{strategies.length}</div>
                  </div>

                  {strategies.length ? (
                    <div className="strategy-card-list">
                      {strategies.map((s, i) => (
                        <div className="panel managed-strategy-card" key={s.id || i}>
                          <div className="managed-card-top">
                            <div className="strategy-card-icon"><CandlestickChart size={20} /></div>
                            <span className="status-pill"><i></i> Saved</span>
                          </div>

                          <h3>{s.name}</h3>
                          <p>{s.description || 'No description provided.'}</p>

                          <div className="strategy-meta">
                            <span>{s.symbol}</span>
                            <span>{s.timeframe}</span>
                            <span>{s.strategyType || s.strategy_type}</span>
                          </div>

                          {s.configuration && (
                            <div className="managed-config">
                              {s.configuration.shortPeriod && s.configuration.longPeriod
                                ? `SMA ${s.configuration.shortPeriod} / ${s.configuration.longPeriod}`
                                : 'Custom configuration'}
                            </div>
                          )}

                          <div className="managed-card-actions">
                            <button className="text-link" onClick={() => {
                              setForm(f => ({ ...f, strategyId: s.id }))
                              setPage('Backtesting')
                            }}>
                              <Play size={14} /> Backtest
                            </button>
                            <button className="icon-button edit-action" title="Edit strategy" onClick={() => editStrategy(s)}>
                              <Pencil size={16} />
                            </button>
                            <button className="icon-button delete-action" title="Delete strategy" onClick={() => deleteStrategy(s)}>
                              <Trash2 size={16} />
                            </button>
                          </div>
                        </div>
                      ))}
                    </div>
                  ) : (
                    <div className="panel empty-state strategy-empty">
                      <Layers3 size={30} />
                      <strong>No strategies saved yet</strong>
                      <p>Create your first strategy using the form.</p>
                    </div>
                  )}
                </div>
              </div>
            </section>
          )}

          {page === 'Backtesting' && (
            <section>
              <div className="page-heading"><div><div className="eyebrow">TEST YOUR EDGE</div><h1>Backtesting studio</h1><p className="subtitle">Run your saved strategy against historical market data.</p></div></div>
              <div className="backtest-layout">
                <form className="panel backtest-form" onSubmit={runBacktest}>
                  <h2>Configure backtest</h2>
                  <p className="form-description">Choose a strategy and define your test parameters.</p>
                  <label>Saved strategy</label>
                  <select required value={form.strategyId} onChange={e => setForm({ ...form, strategyId: e.target.value })}>
                    <option value="">Select a strategy</option>
                    {strategies.map(s => <option key={s.id} value={s.id}>{s.name} · {s.symbol}</option>)}
                  </select>
                  <div className="form-two">
                    <div><label>Start date & time</label><input type="datetime-local" required value={form.startTime} onChange={e => setForm({ ...form, startTime: e.target.value + ':00' })} /></div>
                    <div><label>End date & time</label><input type="datetime-local" required value={form.endTime.slice(0, 16)} onChange={e => setForm({ ...form, endTime: e.target.value + ':00' })} /></div>
                  </div>
                  <div className="form-two">
                    <div><label>Quantity</label><input type="number" min="1" required value={form.quantity} onChange={e => setForm({ ...form, quantity: e.target.value })} /></div>
                    <div><label>Initial capital (₹)</label><input type="number" min="1" required value={form.initialCapital} onChange={e => setForm({ ...form, initialCapital: e.target.value })} /></div>
                  </div>
                  <button className="primary-button run-button" type="submit" disabled={loading || !form.strategyId}><Play size={16} /> {loading ? 'Running…' : 'Run backtest'}</button>
                  {message && <div className="notice">{message}</div>}
                </form>
                <div className="panel result-panel">
                  <div className="panel-heading"><div><h2>Backtest results</h2><p>Results from your Java backtesting engine</p></div><span className="result-icon"><Activity /></span></div>
                  {result ? (
                    <>
                      <div className="result-grid">
                        <div><small>Net profit</small><strong>{money(result.netProfit)}</strong></div>
                        <div><small>Final capital</small><strong>{money(result.finalCapital)}</strong></div>
                        <div><small>Return</small><strong>{result.returnPercentage ?? '—'}%</strong></div>
                        <div><small>Win rate</small><strong>{result.winRate ?? '—'}%</strong></div>
                        <div><small>Total trades</small><strong>{result.totalTrades ?? result.trades?.length ?? 0}</strong></div>
                        <div><small>Max drawdown</small><strong>{result.maximumDrawdown ?? '—'}%</strong></div>
                        <div><small>Profit factor</small><strong>{result.profitFactor ?? '—'}</strong></div>
                        <div><small>Average win</small><strong>{money(result.averageWin)}</strong></div>
                      </div>

                      <div className="performance-charts">
                        <div className="chart-panel">
                          <div className="chart-panel-heading">
                            <div>
                              <h3>Equity curve</h3>
                              <p>Capital progression throughout the backtest</p>
                            </div>
                            <span className="chart-indicator positive-indicator">CAPITAL</span>
                          </div>

                          {result.equityCurve?.length ? (
                            <ResponsiveContainer width="100%" height={260}>
                              <AreaChart
                                data={result.equityCurve.map((value, index) => ({
                                  point: index === 0 ? 'Start' : `Trade ${index}`,
                                  equity: Number(value)
                                }))}
                                margin={{ top: 10, right: 10, left: 0, bottom: 0 }}
                              >
                                <defs>
                                  <linearGradient id="equityGradient" x1="0" y1="0" x2="0" y2="1">
                                    <stop offset="0%" stopColor="#16a57a" stopOpacity={0.25} />
                                    <stop offset="95%" stopColor="#16a57a" stopOpacity={0.01} />
                                  </linearGradient>
                                </defs>
                                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#edf1f3" />
                                <XAxis dataKey="point" tick={{ fontSize: 10, fill: '#98a3aa' }} axisLine={false} tickLine={false} />
                                <YAxis
                                  tick={{ fontSize: 10, fill: '#98a3aa' }}
                                  axisLine={false}
                                  tickLine={false}
                                  width={65}
                                  tickFormatter={(value) => `₹${Math.round(value / 1000)}k`}
                                  domain={['auto', 'auto']}
                                />
                                <Tooltip
                                  formatter={(value) => [money(value), 'Capital']}
                                  contentStyle={{ borderRadius: 12, border: '1px solid #e9eeec', fontSize: 12 }}
                                />
                                <Area
                                  type="monotone"
                                  dataKey="equity"
                                  stroke="#16a57a"
                                  strokeWidth={2.5}
                                  fill="url(#equityGradient)"
                                  activeDot={{ r: 5, strokeWidth: 0 }}
                                  animationDuration={1200}
                                />
                              </AreaChart>
                            </ResponsiveContainer>
                          ) : (
                            <div className="chart-empty">No equity curve data available.</div>
                          )}
                        </div>

                        <div className="chart-panel">
                          <div className="chart-panel-heading">
                            <div>
                              <h3>Drawdown analysis</h3>
                              <p>Percentage decline from the previous equity peak</p>
                            </div>
                            <span className="chart-indicator negative-indicator">RISK</span>
                          </div>

                          {result.equityCurve?.length ? (
                            <ResponsiveContainer width="100%" height={260}>
                              <AreaChart
                                data={result.equityCurve.map((value, index, values) => {
                                  const peak = Math.max(...values.slice(0, index + 1));
                                  return {
                                    point: index === 0 ? 'Start' : `Trade ${index}`,
                                    drawdown: peak > 0
                                      ? Number(((peak - Number(value)) / peak * 100).toFixed(2))
                                      : 0
                                  };
                                })}
                                margin={{ top: 10, right: 10, left: 0, bottom: 0 }}
                              >
                                <defs>
                                  <linearGradient id="drawdownGradient" x1="0" y1="0" x2="0" y2="1">
                                    <stop offset="0%" stopColor="#e36b70" stopOpacity={0.25} />
                                    <stop offset="95%" stopColor="#e36b70" stopOpacity={0.02} />
                                  </linearGradient>
                                </defs>
                                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#edf1f3" />
                                <XAxis dataKey="point" tick={{ fontSize: 10, fill: '#98a3aa' }} axisLine={false} tickLine={false} />
                                <YAxis
                                  tick={{ fontSize: 10, fill: '#98a3aa' }}
                                  axisLine={false}
                                  tickLine={false}
                                  width={45}
                                  tickFormatter={(value) => `${value}%`}
                                  domain={[0, 'auto']}
                                />
                                <Tooltip
                                  formatter={(value) => [`${Number(value).toFixed(2)}%`, 'Drawdown']}
                                  contentStyle={{ borderRadius: 12, border: '1px solid #e9eeec', fontSize: 12 }}
                                />
                                <Area
                                  type="monotone"
                                  dataKey="drawdown"
                                  stroke="#e36b70"
                                  strokeWidth={2.5}
                                  fill="url(#drawdownGradient)"
                                  activeDot={{ r: 5, strokeWidth: 0 }}
                                  animationDuration={1200}
                                />
                              </AreaChart>
                            </ResponsiveContainer>
                          ) : (
                            <div className="chart-empty">No drawdown data available.</div>
                          )}
                        </div>
                      </div>

                      <div className="trade-history">
                        <div className="trade-history-heading">
                          <div>
                            <h3>Executed trades</h3>
                            <p>Individual entry and exit performance</p>
                          </div>
                          <span>{result.trades?.length || 0} trades</span>
                        </div>

                        {result.trades?.length ? (
                          <div className="table-scroll">
                            <table>
                              <thead>
                                <tr>
                                  <th>SYMBOL</th>
                                  <th>TYPE</th>
                                  <th>ENTRY DATE</th>
                                  <th>EXIT DATE</th>
                                  <th>ENTRY PRICE</th>
                                  <th>EXIT PRICE</th>
                                  <th>QTY</th>
                                  <th>P&L</th>
                                </tr>
                              </thead>
                              <tbody>
                                {result.trades.map((trade, index) => (
                                  <tr key={index}>
                                    <td><strong>{trade.symbol}</strong></td>
                                    <td>{trade.tradeType}</td>
                                    <td>{trade.entryTime?.replace('T', ' ')}</td>
                                    <td>{trade.exitTime?.replace('T', ' ')}</td>
                                    <td>{money(trade.entryPrice)}</td>
                                    <td>{money(trade.exitPrice)}</td>
                                    <td>{trade.quantity}</td>
                                    <td className={Number(trade.profitLoss) >= 0 ? 'trade-profit' : 'trade-loss'}>
                                      {money(trade.profitLoss)}
                                    </td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          </div>
                        ) : (
                          <div className="empty-state">
                            <Activity size={25} />
                            <strong>No completed trades</strong>
                            <p>No trades were generated during this backtest period.</p>
                          </div>
                        )}
                      </div>
                    </>
                  ) : (
                    <div className="empty-state result-empty">
                      <Activity size={30} />
                      <strong>Your results will appear here</strong>
                      <p>Run a backtest to see profit, drawdown, win rate and other performance metrics.</p>
                    </div>
                  )}
                </div>
              </div>
            </section>
          )}

          {page === 'Market Data' && (
            <section className="market-data-page">
              <div className="page-heading">
                <div>
                  <div className="eyebrow">HISTORICAL MARKET DATABASE</div>
                  <h1>Market data</h1>
                  <p className="subtitle">Import historical OHLCV data into your StockLab database.</p>
                </div>
              </div>

              <div className="market-import-layout">
                <form className="panel market-import-panel" onSubmit={importMarketData}>
                  <div className="market-import-heading">
                    <div className="market-import-icon"><UploadCloud size={22} /></div>
                    <div>
                      <h2>Import historical data</h2>
                      <p>Upload a CSV file containing historical stock candles.</p>
                    </div>
                  </div>

                  <label className="market-field-label">Stock symbol</label>
                  <input
                    className="market-field"
                    type="text"
                    required
                    maxLength="30"
                    placeholder="e.g. TCS"
                    value={uploadSymbol}
                    onChange={e => setUploadSymbol(e.target.value.toUpperCase())}
                  />

                  <label className="market-field-label">Candle timeframe</label>
                  <select
                    className="market-field"
                    value={uploadTimeframe}
                    onChange={e => setUploadTimeframe(e.target.value)}
                  >
                    <option value="ONE_MINUTE">1 minute</option>
                    <option value="FIVE_MINUTES">5 minutes</option>
                    <option value="FIFTEEN_MINUTES">15 minutes</option>
                    <option value="THIRTY_MINUTES">30 minutes</option>
                    <option value="ONE_HOUR">1 hour</option>
                    <option value="FOUR_HOURS">4 hours</option>
                    <option value="ONE_DAY">1 day</option>
                    <option value="ONE_WEEK">1 week</option>
                  </select>

                  <label className="market-field-label">CSV file</label>
                  <label className={`csv-dropzone ${uploadFile ? 'file-selected' : ''}`} htmlFor="market-csv-file">
                    <div className="csv-upload-icon">
                      {uploadFile ? <FileSpreadsheet size={29} /> : <UploadCloud size={31} />}
                    </div>
                    <strong>{uploadFile ? uploadFile.name : 'Choose your CSV file'}</strong>
                    <span>{uploadFile ? `${(uploadFile.size / 1024).toFixed(1)} KB · Ready to import` : 'Click to browse and select a file'}</span>
                    <small>CSV format only</small>
                    <input
                      id="market-csv-file"
                      type="file"
                      accept=".csv,text/csv"
                      required
                      onChange={e => {
                        setUploadFile(e.target.files?.[0] || null)
                        setImportResult(null)
                      }}
                    />
                  </label>

                  <div className="csv-format-info">
                    <div className="csv-format-title">
                      <FileSpreadsheet size={16} />
                      <strong>Required CSV columns</strong>
                    </div>
                    <code>Date, Open, High, Low, Close, Volume</code>
                    <p>Supported dates include YYYY-MM-DD, DD-MM-YYYY and DD/MM/YYYY, along with supported date-time formats.</p>
                  </div>

                  <button className="primary-button market-upload-button" type="submit" disabled={importing || !uploadFile}>
                    <UploadCloud size={17} />
                    {importing ? 'Importing data...' : 'Import market data'}
                  </button>

                  {message && (
                    <div className="notice">
                      {message}
                    </div>
                  )}
                </form>

                <div className="market-import-sidebar">
                  <div className="panel import-info-card">
                    <div className="eyebrow">HOW IT WORKS</div>
                    <h2>Import in three steps</h2>
                    <div className="import-step">
                      <span>01</span>
                      <div><strong>Select instrument</strong><p>Enter the stock symbol and candle timeframe.</p></div>
                    </div>
                    <div className="import-step">
                      <span>02</span>
                      <div><strong>Upload historical CSV</strong><p>Choose a file containing OHLCV market data.</p></div>
                    </div>
                    <div className="import-step">
                      <span>03</span>
                      <div><strong>Import and validate</strong><p>StockLab validates candle data and skips duplicate records.</p></div>
                    </div>
                  </div>

                  <div className="panel import-warning-card">
                    <AlertCircle size={19} />
                    <div>
                      <strong>Data quality matters</strong>
                      <p>Use accurate historical data with the correct symbol and timeframe. Check the source and date range before importing.</p>
                    </div>
                  </div>

                  {importResult && (
                    <div className="panel import-result-card">
                      <div className="import-success-heading">
                        <CheckCircle2 size={21} />
                        <div><strong>Import completed</strong><p>{importResult.symbol} · {importResult.timeframe}</p></div>
                      </div>
                      <div className="import-stat-grid">
                        <div><small>Total rows</small><strong>{importResult.totalRows}</strong></div>
                        <div><small>Imported</small><strong className="import-green">{importResult.importedRows}</strong></div>
                        <div><small>Duplicates skipped</small><strong>{importResult.skippedDuplicates}</strong></div>
                      </div>
                    </div>
                  )}
                </div>
              </div>
            </section>
          )}

          {page === 'Settings' && (
            <section><div className="page-heading"><div><div className="eyebrow">PREFERENCES</div><h1>Settings</h1><p className="subtitle">StockLab workspace configuration.</p></div></div><div className="panel data-info"><h2>Backend connection</h2><p>API base URL</p><code>{API}</code><p className="data-note">This is the local development API address.</p><button className="secondary-button" onClick={loadStrategies}><RefreshCw size={15} /> Test connection</button>{message && <div className="notice">{message}</div>}</div></section>
          )}
        </div>
        <footer className="footer"><span>© 2026 StockLab</span><span>Built for strategy research & backtesting</span></footer>
      </main>
    </div>
  )
}

export default App
