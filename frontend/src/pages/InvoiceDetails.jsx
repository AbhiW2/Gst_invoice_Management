import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import axios from 'axios'

const money = value => new Intl.NumberFormat('en-IN', {
  style: 'currency', currency: 'INR', minimumFractionDigits: 2,
}).format(Number(value || 0))

const displayDate = value => value
  ? new Intl.DateTimeFormat('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })
      .format(new Date(`${value}T00:00:00`))
  : '—'

const statusLabel = status => status?.replaceAll('_', ' ') || ''

export default function InvoiceDetails() {
  const { id } = useParams()
  const [invoice, setInvoice] = useState(null)
  const [amount, setAmount] = useState('')
  const [error, setError] = useState('')
  const [paymentError, setPaymentError] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    let active = true
    axios.get(`/api/invoices/${id}`)
      .then(({ data }) => active && setInvoice(data))
      .catch(err => active && setError(err.response?.data?.message || 'Could not load invoice'))
      .finally(() => active && setLoading(false))
    return () => { active = false }
  }, [id])

  const recordPayment = async event => {
    event.preventDefault()
    setPaymentError('')
    setSubmitting(true)
    try {
      const response = await axios.post(`/api/invoices/${id}/payments`, { amount: Number(amount) })
      setInvoice(response.data)
      setAmount('')
    } catch (err) {
      setPaymentError(err.response?.data?.message || 'Payment could not be recorded.')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <div className="panel empty-state">Loading invoice…</div>
  if (error || !invoice) {
    return (
      <div className="panel empty-state">
        <strong>{error || 'Invoice not found'}</strong>
        <Link className="button button-secondary" to="/">Back to invoices</Link>
      </div>
    )
  }

  const isPaid = invoice.status === 'PAID'

  return (
    <section className="details-page">
      <div className="details-heading">
        <div>
          <Link className="back-link" to="/">← All invoices</Link>
          <div className="title-line">
            <h1>{invoice.invoiceNumber}</h1>
            <span className={`badge ${invoice.status}`}>{statusLabel(invoice.status)}</span>
          </div>
          <p>GST invoice details and payment history</p>
        </div>
        <button className="button button-secondary" type="button" onClick={() => window.print()}>Print / Save PDF</button>
      </div>

      <section className="invoice-meta panel">
        <div>
          <span>Bill to</span>
          <strong>{invoice.customerName}</strong>
          <small>{invoice.customerState}</small>
        </div>
        <div>
          <span>Invoice date</span>
          <strong>{displayDate(invoice.invoiceDate)}</strong>
        </div>
        <div>
          <span>Invoice number</span>
          <strong>{invoice.invoiceNumber}</strong>
        </div>
        <div>
          <span>Payment status</span>
          <strong className={`status-text ${invoice.status}`}>{statusLabel(invoice.status)}</strong>
        </div>
      </section>

      <div className="detail-grid">
        <div>
          <section className="panel">
            <div className="panel-heading">
              <div>
                <h2>Invoice items</h2>
                <p>{invoice.items.length} item{invoice.items.length === 1 ? '' : 's'}</p>
              </div>
            </div>
            <div className="table-scroll">
              <table className="details-table">
                <thead>
                  <tr>
                    <th>Item</th>
                    <th className="numeric">Qty</th>
                    <th className="numeric">Unit price</th>
                    <th className="numeric">GST</th>
                    <th className="numeric">Taxable</th>
                  </tr>
                </thead>
                <tbody>
                  {invoice.items.map((item, index) => (
                    <tr key={index}>
                      <td><strong>{item.description}</strong></td>
                      <td className="numeric">{item.quantity}</td>
                      <td className="numeric">{money(item.unitPrice)}</td>
                      <td className="numeric">{item.gstRate}%</td>
                      <td className="numeric">{money(item.taxableValue)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          <section className="panel tax-panel">
            <div className="panel-heading">
              <div>
                <h2>Tax breakdown</h2>
                <p>Calculated per item and rounded to 2 decimals</p>
              </div>
            </div>
            <div className="tax-grid">
              <div><span>Taxable value</span><strong>{money(invoice.taxableTotal)}</strong></div>
              <div><span>CGST</span><strong>{money(invoice.cgstTotal)}</strong></div>
              <div><span>SGST</span><strong>{money(invoice.sgstTotal)}</strong></div>
              <div><span>IGST</span><strong>{money(invoice.igstTotal)}</strong></div>
            </div>
          </section>
        </div>

        <aside>
          <section className="panel summary-panel">
            <h2>Invoice summary</h2>
            <dl>
              <div><dt>Subtotal</dt><dd>{money(invoice.taxableTotal)}</dd></div>
              <div><dt>Tax</dt><dd>{money(invoice.cgstTotal + invoice.sgstTotal + invoice.igstTotal)}</dd></div>
              <div className="total-row"><dt>Total</dt><dd>{money(invoice.total)}</dd></div>
              <div><dt>Paid</dt><dd>{money(invoice.paidAmount)}</dd></div>
              <div className="balance-row"><dt>Balance</dt><dd>{money(invoice.balance)}</dd></div>
            </dl>
          </section>

          <section className="panel payments-panel">
            <div className="panel-heading">
              <div>
                <h2>Payments</h2>
                <p>{invoice.payments.length} recorded</p>
              </div>
            </div>
            {invoice.payments.length === 0 ? (
              <p className="muted">No payments have been recorded.</p>
            ) : (
              <ul className="payment-list">
                {invoice.payments.map((payment, index) => (
                  <li key={index}>
                    <span>
                      <strong>{money(payment.amount)}</strong>
                      <small>{displayDate(payment.paymentDate)}</small>
                    </span>
                    <span className="payment-check">✓</span>
                  </li>
                ))}
              </ul>
            )}

            {!isPaid ? (
              <form className="payment-form" onSubmit={recordPayment}>
                <label className="field">
                  <span>Payment amount (₹)</span>
                  <input
                    type="number"
                    min="0.01"
                    max={Number(invoice.balance)}
                    step="0.01"
                    value={amount}
                    onChange={event => setAmount(event.target.value)}
                    placeholder="0.00"
                    required
                  />
                </label>
                <button className="button button-primary" type="submit" disabled={submitting}>
                  {submitting ? 'Recording…' : 'Record payment'}
                </button>
                {paymentError && <div className="alert alert-error">{paymentError}</div>}
              </form>
            ) : (
              <div className="paid-note">This invoice is fully paid.</div>
            )}
          </section>
        </aside>
      </div>
    </section>
  )
}
