import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import axios from 'axios'

const money = value => new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  minimumFractionDigits: 2,
}).format(Number(value || 0))

const displayDate = value => value
  ? new Intl.DateTimeFormat('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
      .format(new Date(`${value}T00:00:00`))
  : '—'

const statusLabel = status => status.replaceAll('_', ' ')

export default function InvoiceList() {
  const [invoices, setInvoices] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('ALL')

  useEffect(() => {
    let active = true
    axios.get('/api/invoices')
      .then(({ data }) => active && setInvoices(data))
      .catch(() => active && setError('Unable to load invoices. Please try again.'))
      .finally(() => active && setLoading(false))
    return () => { active = false }
  }, [])

  const filtered = useMemo(() => {
    const term = search.trim().toLowerCase()
    return invoices.filter(invoice => {
      const matchesSearch = !term || [
        invoice.invoiceNumber,
        invoice.customerName,
        invoice.customerState,
      ].some(value => value?.toLowerCase().includes(term))
      return matchesSearch && (status === 'ALL' || invoice.status === status)
    })
  }, [invoices, search, status])

  const totals = useMemo(() => ({
    total: invoices.reduce((sum, invoice) => sum + Number(invoice.total || 0), 0),
    balance: invoices.reduce((sum, invoice) => sum + Number(invoice.balance || 0), 0),
  }), [invoices])

  return (
    <section>
      <div className="page-heading">
        <div>
          <p className="eyebrow">Overview</p>
          <h1>Invoices</h1>
          <p>Manage GST invoices, balances and customer payments.</p>
        </div>
        <Link className="button button-primary" to="/create">＋ New invoice</Link>
      </div>

      <div className="summary-grid">
        <article className="summary-card">
          <span>Total invoiced</span>
          <strong>{money(totals.total)}</strong>
          <small>{invoices.length} invoices</small>
        </article>
        <article className="summary-card">
          <span>Outstanding balance</span>
          <strong>{money(totals.balance)}</strong>
          <small>Across all invoices</small>
        </article>
        <article className="summary-card">
          <span>Paid invoices</span>
          <strong>{invoices.filter(item => item.status === 'PAID').length}</strong>
          <small>Fully settled</small>
        </article>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      <section className="panel">
        <div className="toolbar">
          <label className="search-field">
            <span aria-hidden="true">⌕</span>
            <input
              value={search}
              onChange={event => setSearch(event.target.value)}
              placeholder="Search invoice or customer"
              aria-label="Search invoices"
            />
          </label>
          <select value={status} onChange={event => setStatus(event.target.value)} aria-label="Filter by status">
            <option value="ALL">All statuses</option>
            <option value="UNPAID">Unpaid</option>
            <option value="PARTIALLY_PAID">Partially paid</option>
            <option value="PAID">Paid</option>
          </select>
        </div>

        {loading ? (
          <div className="empty-state">Loading invoices…</div>
        ) : filtered.length === 0 ? (
          <div className="empty-state">
            <strong>{invoices.length ? 'No matching invoices' : 'No invoices yet'}</strong>
            <p>{invoices.length ? 'Try a different search or status.' : 'Create your first GST invoice to get started.'}</p>
            {!invoices.length && <Link className="button button-primary" to="/create">Create invoice</Link>}
          </div>
        ) : (
          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>Invoice</th>
                  <th>Customer</th>
                  <th>Date</th>
                  <th className="numeric">Total</th>
                  <th className="numeric">Balance</th>
                  <th>Status</th>
                  <th><span className="sr-only">Actions</span></th>
                </tr>
              </thead>
              <tbody>
                {filtered.map(invoice => (
                  <tr key={invoice.id}>
                    <td><Link className="invoice-link" to={`/invoices/${invoice.id}`}>{invoice.invoiceNumber}</Link></td>
                    <td>
                      <strong>{invoice.customerName}</strong>
                      <small>{invoice.customerState}</small>
                    </td>
                    <td>{displayDate(invoice.invoiceDate)}</td>
                    <td className="numeric">{money(invoice.total)}</td>
                    <td className="numeric">{money(invoice.balance)}</td>
                    <td><span className={`badge ${invoice.status}`}>{statusLabel(invoice.status)}</span></td>
                    <td className="actions"><Link to={`/invoices/${invoice.id}`}>View →</Link></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </section>
  )
}
