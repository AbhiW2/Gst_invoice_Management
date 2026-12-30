import { BrowserRouter, NavLink, Route, Routes } from 'react-router-dom'
import InvoiceList from './pages/InvoiceList'
import CreateInvoice from './pages/CreateInvoice'
import InvoiceDetails from './pages/InvoiceDetails'
import './App.css'

function Shell() {
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <NavLink className="brand" to="/" aria-label="GST Invoice Manager home">
          <span className="brand-mark">G</span>
          <span>
            <strong>GST Invoice</strong>
            <small>Management</small>
          </span>
        </NavLink>

        <nav className="side-nav" aria-label="Main navigation">
          <NavLink to="/" end>
            <span aria-hidden="true">▦</span>
            Invoices
          </NavLink>
          <NavLink to="/create">
            <span aria-hidden="true">＋</span>
            New invoice
          </NavLink>
        </nav>

        <div className="sidebar-foot">
          <span className="status-dot" />
          Shop: Maharashtra
        </div>
      </aside>

      <div className="workspace">
        <header className="topbar">
          <span>GST Invoice Management</span>
          <span className="topbar-user">Shop owner</span>
        </header>
        <main className="page">
          <Routes>
            <Route path="/" element={<InvoiceList />} />
            <Route path="/create" element={<CreateInvoice />} />
            <Route path="/invoices/:id" element={<InvoiceDetails />} />
          </Routes>
        </main>
      </div>
    </div>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <Shell />
    </BrowserRouter>
  )
}
