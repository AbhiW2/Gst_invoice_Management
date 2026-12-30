import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import axios from 'axios'

const STATES = [
  'Maharashtra', 'Andhra Pradesh', 'Arunachal Pradesh', 'Assam', 'Bihar',
  'Chhattisgarh', 'Goa', 'Gujarat', 'Haryana', 'Himachal Pradesh', 'Jharkhand',
  'Karnataka', 'Kerala', 'Madhya Pradesh', 'Manipur', 'Meghalaya', 'Mizoram',
  'Nagaland', 'Odisha', 'Punjab', 'Rajasthan', 'Sikkim', 'Tamil Nadu',
  'Telangana', 'Tripura', 'Uttar Pradesh', 'Uttarakhand', 'West Bengal',
  'Andaman and Nicobar Islands', 'Chandigarh',
  'Dadra and Nagar Haveli and Daman and Diu', 'Delhi', 'Jammu and Kashmir',
  'Ladakh', 'Lakshadweep', 'Puducherry'
]

const emptyItem = { description: '', quantity: '', unitPrice: '', gstRate: '18' }

export default function CreateInvoice() {
  const navigate = useNavigate()
  const [customer, setCustomer] = useState({
    customerName: '',
    customerState: 'Maharashtra',
    invoiceDate: new Date().toLocaleDateString('en-CA')
  })
  const [items, setItems] = useState([emptyItem])
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  const changeCustomer = e =>
    setCustomer({ ...customer, [e.target.name]: e.target.value })

  const changeItem = (index, e) =>
    setItems(items.map((item, i) =>
      i === index ? { ...item, [e.target.name]: e.target.value } : item))

  const taxable = items.reduce(
    (sum, item) => sum + Number(item.quantity) * Number(item.unitPrice), 0)

  const submit = async e => {
    e.preventDefault()
    setError('')
    if (!customer.customerName.trim()) {
      setError('Customer name is required')
      return
    }
    if (!customer.customerState.trim()) {
      setError('Customer state is required')
      return
    }
    if (!customer.invoiceDate) {
      setError('Invoice date is required')
      return
    }
    if (items.some(item => !item.description.trim())) {
      setError('Item description is required')
      return
    }
    if (items.some(item => Number(item.quantity) <= 0)) {
      setError('Quantity must be greater than 0')
      return
    }
    if (items.some(item => Number(item.unitPrice) <= 0)) {
      setError('Unit price must be greater than 0')
      return
    }
    setSaving(true)
    try {
      const res = await axios.post('/api/invoices', { ...customer, items })
      navigate(`/invoices/${res.data.id}`)
    } catch (err) {
      setError(err.response?.data?.message || 'Could not create invoice')
      setSaving(false)
    }
  }

  const buttons = (
    <>
      <Link to="/" className="button button-secondary">Cancel</Link>
      <button type="submit" className="button button-primary" disabled={saving}>
        {saving ? 'Saving...' : 'Create invoice'}
      </button>
    </>
  )

  return (
    <div className="create-page">
      <div className="page-heading">
        <div>
          <h1>New invoice</h1>
          <p>Enter the customer details and add items.</p>
        </div>
      </div>

      <form className="invoice-form" onSubmit={submit}>
        {error && <div className="alert alert-error">{error}</div>}

        <section className="panel">
          <div className="panel-heading"><h2>Customer details</h2></div>
          <div className="form-grid">
            <label className="field">
              <span>Customer name</span>
              <input name="customerName" placeholder="e.g. Ravi Traders"
                value={customer.customerName} onChange={changeCustomer} required />
            </label>
            <label className="field">
              <span>State</span>
              <select name="customerState" value={customer.customerState} onChange={changeCustomer} required>
                {STATES.map(state => <option key={state}>{state}</option>)}
              </select>
            </label>
            <label className="field">
              <span>Invoice date</span>
              <input type="date" name="invoiceDate"
                value={customer.invoiceDate} onChange={changeCustomer} required />
            </label>
          </div>
        </section>

        <section className="panel form-panel">
          <div className="panel-heading">
            <h2>Items</h2>
            <button type="button" className="button button-secondary"
              onClick={() => setItems([...items, emptyItem])}>+ Add item</button>
          </div>

          <div className="item-list">
            {items.map((item, i) => (
              <div className="item-card" key={i}>
                <div className="item-card-heading">
                  <div><span className="item-number">{i + 1}</span><strong>Item</strong></div>
                  {items.length > 1 && (
                    <button type="button" className="remove-item"
                      onClick={() => setItems(items.filter((_, x) => x !== i))}>Remove</button>
                  )}
                </div>
                <div className="item-grid">
                  <label className="field">
                    <span>Description</span>
                    <input name="description" value={item.description}
                      onChange={e => changeItem(i, e)} required />
                  </label>
                  <label className="field">
                    <span>Quantity</span>
                    <input type="number" name="quantity" min="0.01" step="0.01"
                      value={item.quantity} onChange={e => changeItem(i, e)} required />
                  </label>
                  <label className="field">
                    <span>Unit price (₹)</span>
                    <input type="number" name="unitPrice" min="0.01" step="0.01"
                      value={item.unitPrice} onChange={e => changeItem(i, e)} required />
                  </label>
                  <label className="field">
                    <span>GST rate</span>
                    <select name="gstRate" value={item.gstRate} onChange={e => changeItem(i, e)} required>
                      {['0', '5', '18', '40'].map(r => <option key={r} value={r}>{r}%</option>)}
                    </select>
                  </label>
                </div>
              </div>
            ))}
          </div>

          <div className="invoice-estimate">
            <div>
              <span>Value before GST</span>
              <small>GST and final total are calculated after saving.</small>
            </div>
            <strong>₹{taxable.toFixed(2)}</strong>
          </div>
        </section>

        <div className="form-actions">{buttons}</div>
        <div className="mobile-submit-bar">{buttons}</div>
      </form>
    </div>
  )
}