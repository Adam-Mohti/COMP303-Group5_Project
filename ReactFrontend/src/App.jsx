import { useCallback, useEffect, useMemo, useState } from 'react'
import { api } from './api'
import './App.css'

const emptySeller = {
  sellerName: '',
  businessName: '',
  email: '',
  phone: '',
  businessAddress: '',
  registrationDate: new Date().toISOString().slice(0, 10),
  status: 'Active',
}

const emptyProduct = {
  productName: '',
  description: '',
  category: 'Electronics',
  price: '',
  quantityAvailable: '',
  imageUrl: '',
  sellerId: '',
  status: 'Available',
}

const emptyCustomer = {
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  shippingAddress: '',
  city: '',
  country: '',
}

const emptyOrder = {
  customerId: '',
  shippingAddress: '',
  purchasedProducts: [{ productId: '', quantity: 1 }],
}

const categories = ['Electronics', 'Clothing', 'Books', 'Home', 'Sports', 'Other']
const productStatuses = ['Available', 'Out of Stock', 'Discontinued']

function formatMoney(value) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value || 0)
}

function formatDate(value) {
  if (!value) return '-'
  return new Intl.DateTimeFormat('en-US', { dateStyle: 'medium' }).format(
    typeof value === 'string' ? new Date(value) : value,
  )
}

function App() {
  const [activePage, setActivePage] = useState('dashboard')
  const [sellers, setSellers] = useState([])
  const [products, setProducts] = useState([])
  const [customers, setCustomers] = useState([])
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [notice, setNotice] = useState(null)
  const [modal, setModal] = useState(null)
  const [form, setForm] = useState({})
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('All')
  const [sellerFilter, setSellerFilter] = useState('All')
  const [orderCustomerFilter, setOrderCustomerFilter] = useState('All')

  const showNotice = useCallback((type, message) => {
    setNotice({ type, message })
  }, [])

  const loadData = useCallback(async () => {
    setLoading(true)
    try {
      const [sellerData, productData, customerData, orderData] = await Promise.all([
        api.sellers.list(),
        api.products.list(),
        api.customers.list(),
        api.orders.list(),
      ])
      setSellers(sellerData || [])
      setProducts(productData || [])
      setCustomers(customerData || [])
      setOrders(orderData || [])
    } catch (error) {
      showNotice('error', error.message)
    } finally {
      setLoading(false)
    }
  }, [showNotice])

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect -- Initial gateway data synchronization.
    loadData()
  }, [loadData])

  const navigate = (page) => {
    setActivePage(page)
    setSearch('')
    setModal(null)
  }

  const openCreate = (type) => {
    const initial = type === 'seller' ? emptySeller :
      type === 'product' ? emptyProduct :
      type === 'customer' ? emptyCustomer : emptyOrder
    setForm(type === 'order' ? { ...initial, purchasedProducts: [{ productId: '', quantity: 1 }] } : { ...initial })
    setModal({ type, mode: 'create' })
  }

  const openEdit = (type, item) => {
    setForm({ ...item })
    setModal({ type, mode: 'edit', id: item.id })
  }

  const closeModal = () => setModal(null)

  const removeItem = async (type, item) => {
    const name = item.sellerName || item.productName ||
      `${item.firstName || ''} ${item.lastName || ''}`.trim() || `Order ${item.id}`
    if (!window.confirm(`Delete ${name}?`)) return

    try {
      await api[`${type}s`].delete(item.id)
      showNotice('success', `${type[0].toUpperCase() + type.slice(1)} deleted successfully`)
      await loadData()
    } catch (error) {
      showNotice('error', error.message)
    }
  }

  const submitModal = async (event) => {
    event.preventDefault()
    if (!modal) return

    try {
      const { type, mode, id } = modal
      let payload = { ...form }

      if (type === 'seller') {
        payload.registrationDate = payload.registrationDate || new Date().toISOString().slice(0, 10)
      }
      if (type === 'product') {
        payload.price = Number(payload.price)
        payload.quantityAvailable = Number(payload.quantityAvailable)
      }
      if (type === 'order') {
        payload.purchasedProducts = payload.purchasedProducts.map((item) => ({
          productId: item.productId,
          quantity: Number(item.quantity),
        }))
      }

      if (mode === 'create') {
        await api[`${type}s`].create(payload)
        showNotice('success', `${type[0].toUpperCase() + type.slice(1)} created successfully`)
      } else {
        await api[`${type}s`].update(id, payload)
        showNotice('success', `${type[0].toUpperCase() + type.slice(1)} updated successfully`)
      }
      closeModal()
      await loadData()
    } catch (error) {
      showNotice('error', error.message)
    }
  }

  const updateStatus = async (order, status) => {
    try {
      if (status === 'Cancelled') await api.orders.cancel(order.id)
      else await api.orders.updateStatus(order.id, status)
      showNotice('success', `Order status changed to ${status}`)
      await loadData()
    } catch (error) {
      showNotice('error', error.message)
    }
  }

  const updateField = (field, value) => setForm((current) => ({ ...current, [field]: value }))

  const filteredProducts = useMemo(() => products.filter((product) => {
    const matchesSearch = `${product.productName || ''} ${product.description || ''}`
      .toLowerCase().includes(search.toLowerCase())
    const matchesCategory = category === 'All' || product.category === category
    const matchesSeller = sellerFilter === 'All' || product.sellerId === sellerFilter
    return matchesSearch && matchesCategory && matchesSeller
  }), [products, search, category, sellerFilter])

  const filteredOrders = useMemo(() => orders.filter((order) =>
    orderCustomerFilter === 'All' || order.customerId === orderCustomerFilter
  ), [orders, orderCustomerFilter])

  const getSellerName = (sellerId) => sellers.find((seller) => seller.id === sellerId)?.businessName || sellerId
  const getCustomerName = (customerId) => {
    const customer = customers.find((entry) => entry.id === customerId)
    return customer ? `${customer.firstName} ${customer.lastName}` : customerId
  }

  const orderPreview = useMemo(() => {
    if (!form.purchasedProducts) return 0
    return form.purchasedProducts.reduce((total, item) => {
      const product = products.find((entry) => entry.id === item.productId)
      return total + (product ? product.price * Number(item.quantity || 0) : 0)
    }, 0)
  }, [form.purchasedProducts, products])

  const navItems = [
    ['dashboard', 'Dashboard'],
    ['sellers', 'Sellers'],
    ['products', 'Products'],
    ['customers', 'Customers'],
    ['orders', 'Orders'],
  ]

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <button className="brand" type="button" onClick={() => navigate('dashboard')}>
          <span className="brand-mark">M</span>
          <span>MarketHub</span>
        </button>
        <nav aria-label="Main navigation">
          {navItems.map(([page, label]) => (
            <button
              key={page}
              type="button"
              className={activePage === page ? 'nav-item active' : 'nav-item'}
              onClick={() => navigate(page)}
            >
              {label}
            </button>
          ))}
        </nav>
        <div className="sidebar-footer">
          <span className="status-dot"></span>
          API Gateway
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <div>
            <p className="eyebrow">Online Marketplace</p>
            <h1>{navItems.find(([page]) => page === activePage)?.[1]}</h1>
          </div>
          {activePage !== 'dashboard' && (
            <button type="button" className="primary-button" onClick={() => openCreate(activePage.slice(0, -1))}>
              + Add {activePage.slice(0, -1)}
            </button>
          )}
        </header>

        {notice && (
          <div className={`notice ${notice.type}`} role="alert">
            <span>{notice.message}</span>
            <button type="button" aria-label="Dismiss" onClick={() => setNotice(null)}>×</button>
          </div>
        )}

        {loading ? (
          <div className="loading">Loading marketplace data...</div>
        ) : (
          <>
            {activePage === 'dashboard' && (
              <Dashboard
                sellers={sellers}
                products={products}
                customers={customers}
                orders={orders}
                navigate={navigate}
              />
            )}
            {activePage === 'sellers' && (
              <SellerView
                sellers={sellers}
                search={search}
                setSearch={setSearch}
                openCreate={() => openCreate('seller')}
                openEdit={(item) => openEdit('seller', item)}
                removeItem={(item) => removeItem('seller', item)}
              />
            )}
            {activePage === 'products' && (
              <ProductView
                products={filteredProducts}
                sellers={sellers}
                search={search}
                setSearch={setSearch}
                category={category}
                setCategory={setCategory}
                sellerFilter={sellerFilter}
                setSellerFilter={setSellerFilter}
                openCreate={() => openCreate('product')}
                openEdit={(item) => openEdit('product', item)}
                removeItem={(item) => removeItem('product', item)}
                getSellerName={getSellerName}
              />
            )}
            {activePage === 'customers' && (
              <CustomerView
                customers={customers}
                search={search}
                setSearch={setSearch}
                openCreate={() => openCreate('customer')}
                openEdit={(item) => openEdit('customer', item)}
                removeItem={(item) => removeItem('customer', item)}
              />
            )}
            {activePage === 'orders' && (
              <OrderView
                orders={filteredOrders}
                customers={customers}
                getCustomerName={getCustomerName}
                customerFilter={orderCustomerFilter}
                setCustomerFilter={setOrderCustomerFilter}
                openCreate={() => openCreate('order')}
                removeItem={(item) => removeItem('order', item)}
                updateStatus={updateStatus}
              />
            )}
          </>
        )}
      </main>

      {modal && (
        <Modal title={`${modal.mode === 'create' ? 'Add' : 'Edit'} ${modal.type}`} onClose={closeModal}>
          {modal.type === 'seller' && (
            <SellerForm form={form} updateField={updateField} onSubmit={submitModal} onCancel={closeModal} />
          )}
          {modal.type === 'product' && (
            <ProductForm form={form} sellers={sellers} updateField={updateField} onSubmit={submitModal} onCancel={closeModal} />
          )}
          {modal.type === 'customer' && (
            <CustomerForm form={form} updateField={updateField} onSubmit={submitModal} onCancel={closeModal} />
          )}
          {modal.type === 'order' && (
            <OrderForm
              form={form}
              setForm={setForm}
              updateField={updateField}
              customers={customers}
              products={products}
              preview={orderPreview}
              onSubmit={submitModal}
              onCancel={closeModal}
            />
          )}
        </Modal>
      )}
    </div>
  )
}

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => {
      if (event.target === event.currentTarget) onClose()
    }}>
      <section className="modal" role="dialog" aria-modal="true" aria-label={title}>
        <div className="modal-header">
          <h2>{title}</h2>
          <button type="button" className="icon-button" aria-label="Close" onClick={onClose}>×</button>
        </div>
        {children}
      </section>
    </div>
  )
}

function Dashboard({ sellers, products, customers, orders, navigate }) {
  const available = products.filter((product) => product.status === 'Available').length
  const revenue = orders
    .filter((order) => order.status !== 'Cancelled')
    .reduce((total, order) => total + Number(order.totalAmount || 0), 0)

  return (
    <div className="dashboard">
      <section className="stats-grid">
        <StatCard label="Active sellers" value={sellers.filter((seller) => seller.status === 'Active').length} action={() => navigate('sellers')} />
        <StatCard label="Products" value={products.length} detail={`${available} available`} action={() => navigate('products')} />
        <StatCard label="Customers" value={customers.length} action={() => navigate('customers')} />
        <StatCard label="Order revenue" value={formatMoney(revenue)} detail={`${orders.length} total orders`} action={() => navigate('orders')} />
      </section>

      <section className="panel">
        <div className="panel-header">
          <div>
            <p className="eyebrow">Inventory overview</p>
            <h2>Recent products</h2>
          </div>
          <button type="button" className="text-button" onClick={() => navigate('products')}>View all</button>
        </div>
        {products.length === 0 ? (
          <EmptyState text="No products have been added yet." />
        ) : (
          <div className="product-grid">
            {products.slice(0, 6).map((product) => (
              <article className="product-card" key={product.id}>
                <div className="product-image">
                  {product.imageUrl ?
                    <img src={product.imageUrl} alt={product.productName} /> :
                    <span>{product.productName?.charAt(0)?.toUpperCase() || 'P'}</span>}
                </div>
                <div className="product-card-body">
                  <span className="category-label">{product.category}</span>
                  <h3>{product.productName}</h3>
                  <div className="product-card-footer">
                    <strong>{formatMoney(product.price)}</strong>
                    <span>{product.quantityAvailable} left</span>
                  </div>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}

function StatCard({ label, value, detail, action }) {
  return (
    <button type="button" className="stat-card" onClick={action}>
      <span>{label}</span>
      <strong>{value}</strong>
      {detail && <small>{detail}</small>}
    </button>
  )
}

function SellerView({ sellers, search, setSearch, openCreate, openEdit, removeItem }) {
  const filtered = sellers.filter((seller) =>
    `${seller.sellerName} ${seller.businessName} ${seller.email}`.toLowerCase().includes(search.toLowerCase())
  )
  return (
    <section className="panel">
      <div className="toolbar">
        <SearchInput value={search} onChange={setSearch} placeholder="Search sellers..." />
        <button type="button" className="secondary-button" onClick={openCreate}>+ Add seller</button>
      </div>
      {filtered.length === 0 ? <EmptyState text="No sellers match this view." /> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Seller</th><th>Business</th><th>Contact</th><th>Status</th><th>Registered</th><th></th></tr></thead>
            <tbody>
              {filtered.map((seller) => (
                <tr key={seller.id}>
                  <td><strong>{seller.sellerName}</strong></td>
                  <td>{seller.businessName}<small>{seller.businessAddress}</small></td>
                  <td>{seller.email}<small>{seller.phone}</small></td>
                  <td><StatusBadge value={seller.status} /></td>
                  <td>{formatDate(seller.registrationDate)}</td>
                  <td className="actions">
                    <button type="button" onClick={() => openEdit(seller)}>Edit</button>
                    <button type="button" className="danger-text" onClick={() => removeItem(seller)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

function ProductView({ products, sellers, search, setSearch, category, setCategory, sellerFilter, setSellerFilter,
  openCreate, openEdit, removeItem, getSellerName }) {
  return (
    <section className="panel">
      <div className="toolbar">
        <SearchInput value={search} onChange={setSearch} placeholder="Search products..." />
        <select value={category} onChange={(event) => setCategory(event.target.value)} aria-label="Filter category">
          <option>All</option>
          {categories.map((item) => <option key={item}>{item}</option>)}
        </select>
        <select value={sellerFilter} onChange={(event) => setSellerFilter(event.target.value)} aria-label="Filter seller">
          <option value="All">All sellers</option>
          {sellers.map((seller) => <option key={seller.id} value={seller.id}>{seller.businessName}</option>)}
        </select>
        <button type="button" className="secondary-button" onClick={openCreate}>+ Add product</button>
      </div>
      {products.length === 0 ? <EmptyState text="No products match this view." /> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Product</th><th>Seller</th><th>Price</th><th>Stock</th><th>Status</th><th></th></tr></thead>
            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td><strong>{product.productName}</strong><small>{product.category} · {product.description}</small></td>
                  <td>{getSellerName(product.sellerId)}</td>
                  <td>{formatMoney(product.price)}</td>
                  <td>{product.quantityAvailable}</td>
                  <td><StatusBadge value={product.status} /></td>
                  <td className="actions">
                    <button type="button" onClick={() => openEdit(product)}>Edit</button>
                    <button type="button" className="danger-text" onClick={() => removeItem(product)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

function CustomerView({ customers, search, setSearch, openCreate, openEdit, removeItem }) {
  const filtered = customers.filter((customer) =>
    `${customer.firstName} ${customer.lastName} ${customer.email}`.toLowerCase().includes(search.toLowerCase())
  )
  return (
    <section className="panel">
      <div className="toolbar">
        <SearchInput value={search} onChange={setSearch} placeholder="Search customers..." />
        <button type="button" className="secondary-button" onClick={openCreate}>+ Add customer</button>
      </div>
      {filtered.length === 0 ? <EmptyState text="No customers match this view." /> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Customer</th><th>Email</th><th>Phone</th><th>Shipping address</th><th></th></tr></thead>
            <tbody>
              {filtered.map((customer) => (
                <tr key={customer.id}>
                  <td><strong>{customer.firstName} {customer.lastName}</strong></td>
                  <td>{customer.email}</td>
                  <td>{customer.phone}</td>
                  <td>{customer.shippingAddress}<small>{customer.city}{customer.country ? `, ${customer.country}` : ''}</small></td>
                  <td className="actions">
                    <button type="button" onClick={() => openEdit(customer)}>Edit</button>
                    <button type="button" className="danger-text" onClick={() => removeItem(customer)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

function OrderView({ orders, customers, getCustomerName, customerFilter, setCustomerFilter, openCreate, removeItem, updateStatus }) {
  const nextStatus = (status) => ({
    Placed: 'Processing',
    Processing: 'Shipped',
    Shipped: 'Delivered',
  })[status]

  return (
    <section className="panel">
      <div className="toolbar">
        <select value={customerFilter} onChange={(event) => setCustomerFilter(event.target.value)} aria-label="Filter customer">
          <option value="All">All customers</option>
          {customers.map((customer) => (
            <option key={customer.id} value={customer.id}>{customer.firstName} {customer.lastName}</option>
          ))}
        </select>
        <button type="button" className="secondary-button" onClick={openCreate}>+ Place order</button>
      </div>
      {orders.length === 0 ? <EmptyState text="No orders match this view." /> : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Order</th><th>Customer</th><th>Date</th><th>Items</th><th>Total</th><th>Status</th><th></th></tr></thead>
            <tbody>
              {orders.map((order) => (
                <tr key={order.id}>
                  <td><strong>#{order.id?.slice(-8)}</strong></td>
                  <td>{getCustomerName(order.customerId)}</td>
                  <td>{formatDate(order.orderDate)}</td>
                  <td>{order.purchasedProducts?.reduce((sum, item) => sum + item.quantity, 0) || 0} units</td>
                  <td>{formatMoney(order.totalAmount)}</td>
                  <td>
                    <select
                      className="status-select"
                      value={order.status}
                      disabled={order.status === 'Delivered' || order.status === 'Cancelled'}
                      onChange={(event) => updateStatus(order, event.target.value)}
                      aria-label={`Status for order ${order.id}`}
                    >
                      {[order.status, nextStatus(order.status)].filter(Boolean).map((status) => (
                        <option key={status}>{status}</option>
                      ))}
                    </select>
                  </td>
                  <td className="actions">
                    {order.status !== 'Cancelled' && order.status !== 'Delivered' && (
                      <button type="button" className="danger-text" onClick={() => updateStatus(order, 'Cancelled')}>Cancel</button>
                    )}
                    <button type="button" className="danger-text" onClick={() => removeItem(order)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

function SearchInput({ value, onChange, placeholder }) {
  return <input className="search-input" value={value} onChange={(event) => onChange(event.target.value)} placeholder={placeholder} />
}

function StatusBadge({ value }) {
  return <span className={`status-badge ${String(value).toLowerCase().replaceAll(' ', '-')}`}>{value}</span>
}

function EmptyState({ text }) {
  return <div className="empty-state"><strong>Nothing to show</strong><p>{text}</p></div>
}

function FormField({ label, children }) {
  return <label className="form-field"><span>{label}</span>{children}</label>
}

function SellerForm({ form, updateField, onSubmit, onCancel }) {
  return (
    <form className="entity-form" onSubmit={onSubmit}>
      <div className="form-grid">
        <FormField label="Seller name">
          <input required value={form.sellerName || ''} onChange={(event) => updateField('sellerName', event.target.value)} />
        </FormField>
        <FormField label="Business name">
          <input required value={form.businessName || ''} onChange={(event) => updateField('businessName', event.target.value)} />
        </FormField>
        <FormField label="Email">
          <input required type="email" value={form.email || ''} onChange={(event) => updateField('email', event.target.value)} />
        </FormField>
        <FormField label="Phone">
          <input required value={form.phone || ''} onChange={(event) => updateField('phone', event.target.value)} />
        </FormField>
        <FormField label="Business address">
          <input required value={form.businessAddress || ''} onChange={(event) => updateField('businessAddress', event.target.value)} />
        </FormField>
        <FormField label="Registration date">
          <input required type="date" value={form.registrationDate?.slice(0, 10) || ''} onChange={(event) => updateField('registrationDate', event.target.value)} />
        </FormField>
        <FormField label="Status">
          <select value={form.status || 'Active'} onChange={(event) => updateField('status', event.target.value)}>
            <option>Active</option>
            <option>Inactive</option>
          </select>
        </FormField>
      </div>
      <FormActions onCancel={onCancel} />
    </form>
  )
}

function ProductForm({ form, sellers, updateField, onSubmit, onCancel }) {
  return (
    <form className="entity-form" onSubmit={onSubmit}>
      <div className="form-grid">
        <FormField label="Product name">
          <input required value={form.productName || ''} onChange={(event) => updateField('productName', event.target.value)} />
        </FormField>
        <FormField label="Category">
          <select value={form.category || 'Electronics'} onChange={(event) => updateField('category', event.target.value)}>
            {categories.map((category) => <option key={category}>{category}</option>)}
          </select>
        </FormField>
        <FormField label="Price">
          <input required type="number" min="0.01" step="0.01" value={form.price ?? ''} onChange={(event) => updateField('price', event.target.value)} />
        </FormField>
        <FormField label="Quantity available">
          <input required type="number" min="0" step="1" value={form.quantityAvailable ?? ''} onChange={(event) => updateField('quantityAvailable', event.target.value)} />
        </FormField>
        <FormField label="Seller">
          <select required value={form.sellerId || ''} onChange={(event) => updateField('sellerId', event.target.value)}>
            <option value="">Select seller</option>
            {sellers.map((seller) => <option key={seller.id} value={seller.id}>{seller.businessName}</option>)}
          </select>
        </FormField>
        <FormField label="Status">
          <select value={form.status || 'Available'} onChange={(event) => updateField('status', event.target.value)}>
            {productStatuses.map((status) => <option key={status}>{status}</option>)}
          </select>
        </FormField>
        <FormField label="Image URL">
          <input type="url" value={form.imageUrl || ''} onChange={(event) => updateField('imageUrl', event.target.value)} />
        </FormField>
        <FormField label="Description">
          <textarea value={form.description || ''} onChange={(event) => updateField('description', event.target.value)} />
        </FormField>
      </div>
      <FormActions onCancel={onCancel} />
    </form>
  )
}

function CustomerForm({ form, updateField, onSubmit, onCancel }) {
  return (
    <form className="entity-form" onSubmit={onSubmit}>
      <div className="form-grid">
        <FormField label="First name">
          <input required value={form.firstName || ''} onChange={(event) => updateField('firstName', event.target.value)} />
        </FormField>
        <FormField label="Last name">
          <input required value={form.lastName || ''} onChange={(event) => updateField('lastName', event.target.value)} />
        </FormField>
        <FormField label="Email">
          <input required type="email" value={form.email || ''} onChange={(event) => updateField('email', event.target.value)} />
        </FormField>
        <FormField label="Phone">
          <input required value={form.phone || ''} onChange={(event) => updateField('phone', event.target.value)} />
        </FormField>
        <FormField label="Shipping address">
          <input required value={form.shippingAddress || ''} onChange={(event) => updateField('shippingAddress', event.target.value)} />
        </FormField>
        <FormField label="City">
          <input required value={form.city || ''} onChange={(event) => updateField('city', event.target.value)} />
        </FormField>
        <FormField label="Country">
          <input value={form.country || ''} onChange={(event) => updateField('country', event.target.value)} />
        </FormField>
      </div>
      <FormActions onCancel={onCancel} />
    </form>
  )
}

function OrderForm({ form, setForm, updateField, customers, products, preview, onSubmit, onCancel }) {
  const updateItem = (index, field, value) => {
    setForm((current) => ({
      ...current,
      purchasedProducts: current.purchasedProducts.map((item, itemIndex) =>
        itemIndex === index ? { ...item, [field]: value } : item
      ),
    }))
  }

  const addItem = () => setForm((current) => ({
    ...current,
    purchasedProducts: [...current.purchasedProducts, { productId: '', quantity: 1 }],
  }))

  const removeItem = (index) => setForm((current) => ({
    ...current,
    purchasedProducts: current.purchasedProducts.filter((_, itemIndex) => itemIndex !== index),
  }))

  return (
    <form className="entity-form" onSubmit={onSubmit}>
      <div className="form-grid">
        <FormField label="Customer">
          <select required value={form.customerId || ''} onChange={(event) => updateField('customerId', event.target.value)}>
            <option value="">Select customer</option>
            {customers.map((customer) => (
              <option key={customer.id} value={customer.id}>{customer.firstName} {customer.lastName}</option>
            ))}
          </select>
        </FormField>
        <FormField label="Shipping address">
          <input required value={form.shippingAddress || ''} onChange={(event) => updateField('shippingAddress', event.target.value)} />
        </FormField>
      </div>

      <div className="order-items">
        <div className="order-items-header">
          <h3>Purchased products</h3>
          <button type="button" className="text-button" onClick={addItem}>+ Add product</button>
        </div>
        {form.purchasedProducts.map((item, index) => (
          <div className="order-item-row" key={index}>
            <select
              required
              value={item.productId}
              onChange={(event) => updateItem(index, 'productId', event.target.value)}
              aria-label="Product"
            >
              <option value="">Select product</option>
              {products.filter((product) => product.status === 'Available').map((product) => (
                <option key={product.id} value={product.id}>
                  {product.productName} — {formatMoney(product.price)} ({product.quantityAvailable} left)
                </option>
              ))}
            </select>
            <input
              required
              type="number"
              min="1"
              value={item.quantity}
              onChange={(event) => updateItem(index, 'quantity', event.target.value)}
              aria-label="Quantity"
            />
            {form.purchasedProducts.length > 1 && (
              <button type="button" className="icon-button danger-text" onClick={() => removeItem(index)} aria-label="Remove product">×</button>
            )}
          </div>
        ))}
      </div>
      <div className="order-total"><span>Estimated total</span><strong>{formatMoney(preview)}</strong></div>
      <FormActions onCancel={onCancel} submitLabel="Place order" />
    </form>
  )
}

function FormActions({ onCancel, submitLabel = 'Save' }) {
  return (
    <div className="form-actions">
      <button type="button" className="secondary-button" onClick={onCancel}>Cancel</button>
      <button type="submit" className="primary-button">{submitLabel}</button>
    </div>
  )
}

export default App
