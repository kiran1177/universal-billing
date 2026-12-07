
import { useState, useEffect } from 'react'
import './App.css'
import { apiRequest } from './api'

function App() {
  const [role, setRole] = useState('OWNER')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [loggedIn, setLoggedIn] = useState(false)
  const [credentials, setCredentials] = useState(null)

  const [products, setProducts] = useState([])
  const [dashboardLoading, setDashboardLoading] = useState(false)

  // Dashboard navigation
  const [activeTab, setActiveTab] = useState('PRODUCTS')

  // Product search and filters
  const [searchTerm, setSearchTerm] = useState('')
  const [stockFilter, setStockFilter] = useState('ALL')

  // Add product
  const [productName, setProductName] = useState('')
  const [productPrice, setProductPrice] = useState('')
  const [productQuantity, setProductQuantity] = useState('')
  const [trackStock, setTrackStock] = useState(true)
  const [barcode, setBarcode] = useState('')

  // Edit product
  const [editingProductId, setEditingProductId] = useState(null)
  const [editName, setEditName] = useState('')
  const [editPrice, setEditPrice] = useState('')
  const [editQuantity, setEditQuantity] = useState('')
  const [editTrackStock, setEditTrackStock] = useState(true)
  const [editBarcode, setEditBarcode] = useState('')

  // Billing
  const [taxRate, setTaxRate] = useState('0')
  const [discountPercent, setDiscountPercent] = useState('0')
  const [currentBill, setCurrentBill] = useState(null)
  const [selectedProductId, setSelectedProductId] = useState('')
  const [billQuantity, setBillQuantity] = useState('1')
  const [paymentMethod, setPaymentMethod] = useState('CASH')
  const [billingLoading, setBillingLoading] = useState(false)

  // Login
  async function handleLogin(event) {
    event.preventDefault()
    setError('')
    setMessage('')
    setLoading(true)

    try {
      await apiRequest('/api/bills', username, password)
      setCredentials({ username, password })
      setLoggedIn(true)
    } catch (error) {
      setError('Login failed. Check your username, password, and server.')
    } finally {
      setLoading(false)
    }
  }

  // Load products after login
  useEffect(() => {
    if (loggedIn && credentials) {
      loadProducts()
    }
  }, [loggedIn, credentials])

  async function loadProducts() {
    if (!credentials) return

    setDashboardLoading(true)

    try {
      const data = await apiRequest(
        '/api/products',
        credentials.username,
        credentials.password
      )

      setProducts(data)
    } catch (error) {
      setError('Could not load products: ' + error.message)
    } finally {
      setDashboardLoading(false)
    }
  }

  // Add product
  async function handleAddProduct(event) {
    event.preventDefault()
    setError('')
    setMessage('')

    const newProduct = {
      name: productName.trim(),
      price: Number(productPrice),
      quantity: Number(productQuantity),
      trackStock,
      barcode: barcode.trim() || null
    }

    try {
      await apiRequest(
        '/api/products',
        credentials.username,
        credentials.password,
        {
          method: 'POST',
          body: JSON.stringify(newProduct)
        }
      )

      setMessage('Product added successfully!')
      setProductName('')
      setProductPrice('')
      setProductQuantity('')
      setBarcode('')
      setTrackStock(true)

      await loadProducts()
    } catch (error) {
      setError(error.message)
    }
  }

  // Start editing
  function startEditing(product) {
    setEditingProductId(product.productId)
    setEditName(product.name)
    setEditPrice(String(product.price))
    setEditQuantity(String(product.quantity))
    setEditTrackStock(product.trackStock)
    setEditBarcode(product.barcode || '')
    setError('')
    setMessage('')
  }

  // Update product
  async function handleUpdateProduct(event) {
    event.preventDefault()
    setError('')
    setMessage('')

    const updatedProduct = {
      name: editName.trim(),
      price: Number(editPrice),
      quantity: Number(editQuantity),
      trackStock: editTrackStock,
      barcode: editBarcode.trim() || null
    }

    try {
      await apiRequest(
        `/api/products/${editingProductId}`,
        credentials.username,
        credentials.password,
        {
          method: 'PUT',
          body: JSON.stringify(updatedProduct)
        }
      )

      setMessage('Product updated successfully!')
      setEditingProductId(null)
      await loadProducts()
    } catch (error) {
      setError(error.message)
    }
  }

  function cancelEditing() {
    setEditingProductId(null)
    setError('')
  }

  // Delete product
  async function handleDeleteProduct(productId, name) {
    const confirmed = window.confirm(
      `Are you sure you want to delete ${name}?`
    )

    if (!confirmed) return

    setError('')
    setMessage('')

    try {
      await apiRequest(
        `/api/products/${productId}`,
        credentials.username,
        credentials.password,
        { method: 'DELETE' }
      )

      setMessage('Product deleted successfully!')
      setEditingProductId(null)
      await loadProducts()
    } catch (error) {
      setError(error.message)
    }
  }

  // Product search and stock filtering
  const filteredProducts = products.filter((product) => {
    const search = searchTerm.trim().toLowerCase()

    const matchesSearch =
      product.name.toLowerCase().includes(search) ||
      (product.barcode || '').toLowerCase().includes(search)

    let matchesStock = true

    if (stockFilter === 'IN_STOCK') {
      matchesStock = !product.trackStock || product.quantity > 0
    } else if (stockFilter === 'OUT_OF_STOCK') {
      matchesStock = product.trackStock && product.quantity <= 0
    }

    return matchesSearch && matchesStock
  })

  // Create a new bill
  async function handleCreateBill() {
    setError('')
    setMessage('')
    setBillingLoading(true)

    try {
      const bill = await apiRequest(
        `/api/bills?taxRate=${encodeURIComponent(Number(taxRate))}`,
        credentials.username,
        credentials.password,
        { method: 'POST' }
      )

      setCurrentBill(bill)
      setDiscountPercent(String(bill.discountPercent ?? 0))
      setSelectedProductId('')
      setBillQuantity('1')
      setMessage(`Bill #${bill.billId} created successfully!`)
    } catch (error) {
      setError(error.message)
    } finally {
      setBillingLoading(false)
    }
  }

  // Refresh current bill
  async function refreshBill() {
    if (!currentBill) return

    const bill = await apiRequest(
      `/api/bills/${currentBill.billId}`,
      credentials.username,
      credentials.password
    )

    setCurrentBill(bill)
    setDiscountPercent(String(bill.discountPercent ?? 0))
  }

  // Add product to current bill
  async function handleAddBillItem(event) {
    event.preventDefault()
    setError('')
    setMessage('')

    if (!currentBill) {
      setError('Create a bill first.')
      return
    }

    if (!selectedProductId) {
      setError('Please select a product.')
      return
    }

    setBillingLoading(true)

    try {
      await apiRequest(
        `/api/bills/${currentBill.billId}/items?productId=${selectedProductId}&quantity=${Number(billQuantity)}`,
        credentials.username,
        credentials.password,
        { method: 'POST' }
      )

      await refreshBill()
      await loadProducts()

      setSelectedProductId('')
      setBillQuantity('1')
      setMessage('Product added to bill successfully!')
    } catch (error) {
      setError(error.message)
    } finally {
      setBillingLoading(false)
    }
  }

  // Apply discount
  async function handleApplyDiscount() {
    if (!currentBill) return

    setError('')
    setMessage('')
    setBillingLoading(true)

    try {
      await apiRequest(
        `/api/bills/${currentBill.billId}/discount?discountPercent=${Number(discountPercent)}`,
        credentials.username,
        credentials.password,
        { method: 'PUT' }
      )

      await refreshBill()
      setMessage('Discount applied successfully!')
    } catch (error) {
      setError(error.message)
    } finally {
      setBillingLoading(false)
    }
  }

  // Finalize bill
  async function handleFinalizeBill() {
    if (!currentBill) return

    const confirmed = window.confirm(
      `Finalize bill #${currentBill.billId} using ${paymentMethod}? Stock will be updated.`
    )

    if (!confirmed) return

    setError('')
    setMessage('')
    setBillingLoading(true)

    try {
      await apiRequest(
        `/api/bills/${currentBill.billId}/finalize?paymentMethod=${paymentMethod}`,
        credentials.username,
        credentials.password,
        { method: 'POST' }
      )

      await refreshBill()
      await loadProducts()

      setMessage('Bill finalized successfully!')
    } catch (error) {
      setError(error.message)
    } finally {
      setBillingLoading(false)
    }
  }

  // Logout
  function handleLogout() {
    setCredentials(null)
    setLoggedIn(false)
    setPassword('')
    setUsername('')
    setProducts([])
    setEditingProductId(null)
    setSearchTerm('')
    setStockFilter('ALL')
    setCurrentBill(null)
    setActiveTab('PRODUCTS')
    setMessage('')
    setError('')
  }

  const money = (amount) =>
    `₹${Number(amount || 0).toFixed(2)}`

  // Dashboard
  if (loggedIn) {
    const billItems = currentBill?.items || []
    const billIsPaid = currentBill?.paymentStatus === 'PAID'

    const addedProductIds = billItems.map(
      (item) => item.product?.productId
    )

    const availableForBill = products.filter(
      (product) => !addedProductIds.includes(product.productId)
    )

    return (
      <div className="app-container">
        <div className="login-card dashboard-card">

          <div className="brand">
            <div className="brand-icon">UB</div>
            <h1>Universal Billing</h1>
            <p>Business Dashboard</p>
          </div>

          <div className="welcome">
            <h2>Welcome, {credentials.username}!</h2>
            <p>Business Management</p>
          </div>

          {/* Dashboard navigation */}
          <div className="role-selector">
            <button
              type="button"
              className={activeTab === 'PRODUCTS' ? 'active' : ''}
              onClick={() => {
                setActiveTab('PRODUCTS')
                setError('')
                setMessage('')
              }}
            >
              Products
            </button>

            <button
              type="button"
              className={activeTab === 'BILLING' ? 'active' : ''}
              onClick={() => {
                setActiveTab('BILLING')
                setError('')
                setMessage('')
              }}
            >
              Billing
            </button>
          </div>

          {error && <p className="error-message">{error}</p>}
          {message && <p style={{ color: 'green' }}>{message}</p>}

          {/* PRODUCTS TAB */}
          {activeTab === 'PRODUCTS' && (
            <>
              <div className="dashboard-stats">
                <h3>Total Products</h3>
                <h2>{products.length}</h2>
              </div>

              <h3>Product Catalogue</h3>

              <input
                type="search"
                placeholder="Search by product name or barcode..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />

              <div style={{
                display: 'flex',
                gap: '8px',
                flexWrap: 'wrap',
                margin: '12px 0'
              }}>
                <button
                  type="button"
                  className={stockFilter === 'ALL' ? 'active' : ''}
                  onClick={() => setStockFilter('ALL')}
                >
                  All Products
                </button>

                <button
                  type="button"
                  className={stockFilter === 'IN_STOCK' ? 'active' : ''}
                  onClick={() => setStockFilter('IN_STOCK')}
                >
                  In Stock
                </button>

                <button
                  type="button"
                  className={stockFilter === 'OUT_OF_STOCK' ? 'active' : ''}
                  onClick={() => setStockFilter('OUT_OF_STOCK')}
                >
                  Out of Stock
                </button>
              </div>

              <p>
                Showing {filteredProducts.length} of {products.length} products
              </p>

              {dashboardLoading ? (
                <p>Loading products...</p>
              ) : filteredProducts.length === 0 ? (
                <p>No matching products found.</p>
              ) : (
                filteredProducts.map((product) => (
                  <div className="product-row" key={product.productId}>
                    <strong>{product.name}</strong>
                    <span>{money(product.price)}</span>
                    <span>
                      {product.trackStock
                        ? `Stock: ${product.quantity}`
                        : 'Stock not tracked'}
                    </span>

                    <button
                      type="button"
                      onClick={() => startEditing(product)}
                    >
                      Edit
                    </button>

                    <button
                      type="button"
                      onClick={() =>
                        handleDeleteProduct(product.productId, product.name)
                      }
                    >
                      Delete
                    </button>
                  </div>
                ))
              )}

              {/* Edit Product */}
              {editingProductId !== null && (
                <div className="add-product-section">
                  <h3>Edit Product</h3>

                  <form onSubmit={handleUpdateProduct}>
                    <label>Product Name</label>
                    <input
                      type="text"
                      value={editName}
                      onChange={(e) => setEditName(e.target.value)}
                      required
                    />

                    <label>Price (₹)</label>
                    <input
                      type="number"
                      min="0"
                      step="0.01"
                      value={editPrice}
                      onChange={(e) => setEditPrice(e.target.value)}
                      required
                    />

                    <label>Quantity</label>
                    <input
                      type="number"
                      min="0"
                      step="1"
                      value={editQuantity}
                      onChange={(e) => setEditQuantity(e.target.value)}
                      required
                    />

                    <label>Barcode (Optional)</label>
                    <input
                      type="text"
                      value={editBarcode}
                      onChange={(e) => setEditBarcode(e.target.value)}
                    />

                    <label>
                      <input
                        type="checkbox"
                        checked={editTrackStock}
                        onChange={(e) => setEditTrackStock(e.target.checked)}
                      />
                      Track stock
                    </label>

                    <button className="login-button" type="submit">
                      Save Changes
                    </button>

                    <button
                      className="login-button"
                      type="button"
                      onClick={cancelEditing}
                    >
                      Cancel
                    </button>
                  </form>
                </div>
              )}

              {/* Add Product */}
              <div className="add-product-section">
                <h3>Add New Product</h3>

                <form onSubmit={handleAddProduct}>
                  <label>Product Name</label>
                  <input
                    type="text"
                    placeholder="Enter product name"
                    value={productName}
                    onChange={(e) => setProductName(e.target.value)}
                    required
                  />

                  <label>Price (₹)</label>
                  <input
                    type="number"
                    min="0"
                    step="0.01"
                    placeholder="Enter price"
                    value={productPrice}
                    onChange={(e) => setProductPrice(e.target.value)}
                    required
                  />

                  <label>Quantity</label>
                  <input
                    type="number"
                    min="0"
                    step="1"
                    placeholder="Enter quantity"
                    value={productQuantity}
                    onChange={(e) => setProductQuantity(e.target.value)}
                    required
                  />

                  <label>Barcode (Optional)</label>
                  <input
                    type="text"
                    placeholder="Enter barcode"
                    value={barcode}
                    onChange={(e) => setBarcode(e.target.value)}
                  />

                  <label>
                    <input
                      type="checkbox"
                      checked={trackStock}
                      onChange={(e) => setTrackStock(e.target.checked)}
                    />
                    Track stock
                  </label>

                  <button className="login-button" type="submit">
                    Add Product
                  </button>
                </form>
              </div>

              <button className="login-button" onClick={loadProducts}>
                Refresh Products
              </button>
            </>
          )}

          {/* BILLING TAB */}
          {activeTab === 'BILLING' && (
            <div className="add-product-section">
              <h2>Create Bill</h2>

              {!currentBill && (
                <>
                  <p>Enter the tax percentage to create a new bill.</p>

                  <label>Tax Rate (%)</label>
                  <input
                    type="number"
                    min="0"
                    step="0.01"
                    value={taxRate}
                    onChange={(e) => setTaxRate(e.target.value)}
                  />

                  <button
                    className="login-button"
                    type="button"
                    disabled={billingLoading}
                    onClick={handleCreateBill}
                  >
                    {billingLoading ? 'Creating...' : 'Create New Bill'}
                  </button>
                </>
              )}

              {currentBill && (
                <>
                  <div className="dashboard-stats">
                    <h3>Bill #{currentBill.billId}</h3>
                    <h2>{currentBill.paymentStatus}</h2>
                    <p>Payment: {currentBill.paymentMethod}</p>
                  </div>

                  {!billIsPaid && (
                    <>
                      <h3>Add Products</h3>

                      <form onSubmit={handleAddBillItem}>
                        <label>Select Product</label>
                        <select
                          value={selectedProductId}
                          onChange={(e) => setSelectedProductId(e.target.value)}
                          required
                        >
                          <option value="">Choose a product</option>

                          {availableForBill.map((product) => (
                            <option
                              key={product.productId}
                              value={product.productId}
                              disabled={
                                product.trackStock && product.quantity <= 0
                              }
                            >
                              {product.name} — {money(product.price)}
                              {product.trackStock
                                ? ` (Stock: ${product.quantity})`
                                : ''}
                            </option>
                          ))}
                        </select>

                        <label>Quantity</label>
                        <input
                          type="number"
                          min="1"
                          step="1"
                          value={billQuantity}
                          onChange={(e) => setBillQuantity(e.target.value)}
                          required
                        />

                        <button
                          className="login-button"
                          type="submit"
                          disabled={billingLoading}
                        >
                          Add to Bill
                        </button>
                      </form>

                      <h3>Discount</h3>

                      <label>Discount (%)</label>
                      <input
                        type="number"
                        min="0"
                        max="100"
                        step="0.01"
                        value={discountPercent}
                        onChange={(e) => setDiscountPercent(e.target.value)}
                      />

                      <button
                        className="login-button"
                        type="button"
                        disabled={billingLoading}
                        onClick={handleApplyDiscount}
                      >
                        Apply Discount
                      </button>
                    </>
                  )}

                  <h3>Bill Items</h3>

                  {billItems.length === 0 ? (
                    <p>No products added yet.</p>
                  ) : (
                    billItems.map((item) => (
                      <div className="product-row" key={item.itemId}>
                        <strong>{item.product?.name || 'Product'}</strong>
                        <span>Qty: {item.quantity}</span>
                        <span>Unit: {money(item.unitPrice)}</span>
                        <strong>
                          {money(item.quantity * item.unitPrice)}
                        </strong>
                      </div>
                    ))
                  )}

                  <div style={{
                    border: '1px solid #ccc',
                    borderRadius: '8px',
                    padding: '14px',
                    marginTop: '16px'
                  }}>
                    <p>
                      Subtotal: <strong>{money(
                        billItems.reduce(
                          (sum, item) =>
                            sum + item.quantity * item.unitPrice,
                          0
                        )
                      )}</strong>
                    </p>

                    <p>
                      Discount ({currentBill.discountPercent}%):{' '}
                      <strong>
                        {money(
                          billItems.reduce(
                            (sum, item) =>
                              sum + item.quantity * item.unitPrice,
                            0
                          ) *
                          currentBill.discountPercent / 100
                        )}
                      </strong>
                    </p>

                    <p>
                      Tax ({currentBill.taxRate}%):{' '}
                      <strong>
                        {money(
                          (
                            billItems.reduce(
                              (sum, item) =>
                                sum + item.quantity * item.unitPrice,
                              0
                            ) *
                            (1 - currentBill.discountPercent / 100)
                          ) *
                          currentBill.taxRate / 100
                        )}
                      </strong>
                    </p>

                    <h2>
                      Total: {money(
                        (
                          billItems.reduce(
                            (sum, item) =>
                              sum + item.quantity * item.unitPrice,
                            0
                          ) *
                          (1 - currentBill.discountPercent / 100)
                        ) *
                        (1 + currentBill.taxRate / 100)
                      )}
                    </h2>
                  </div>

                  {!billIsPaid ? (
                    <>
                      <h3>Payment Method</h3>

                      <select
                        value={paymentMethod}
                        onChange={(e) => setPaymentMethod(e.target.value)}
                      >
                        <option value="CASH">Cash</option>
                        <option value="UPI">UPI</option>
                        <option value="CARD">Card</option>
                      </select>

                      <button
                        className="login-button"
                        type="button"
                        disabled={billingLoading || billItems.length === 0}
                        onClick={handleFinalizeBill}
                      >
                        {billingLoading ? 'Processing...' : 'Finalize Bill'}
                      </button>
                    </>
                  ) : (
                    <p style={{ color: 'green', fontWeight: 'bold' }}>
                      This bill has been finalized successfully.
                    </p>
                  )}

                  <button
                    className="login-button"
                    type="button"
                    onClick={() => {
                      setCurrentBill(null)
                      setDiscountPercent('0')
                      setMessage('')
                      setError('')
                    }}
                  >
                    Start Another Bill
                  </button>
                </>
              )}
            </div>
          )}

          <button className="login-button" onClick={handleLogout}>
            Sign Out
          </button>

        </div>
      </div>
    )
  }

  // Login Page
  return (
    <div className="app-container">
      <div className="login-card">

        <div className="brand">
          <div className="brand-icon">UB</div>
          <h1>Universal Billing</h1>
          <p>Smart billing. Simple business.</p>
        </div>

        <div className="welcome">
          <h2>Welcome back</h2>
          <p>Sign in to manage your business</p>
        </div>

        <div className="role-selector">
          <button
            className={role === 'OWNER' ? 'active' : ''}
            onClick={() => setRole('OWNER')}
            type="button"
          >
            Owner
          </button>

          <button
            className={role === 'STAFF' ? 'active' : ''}
            onClick={() => setRole('STAFF')}
            type="button"
          >
            Staff
          </button>
        </div>

        <form onSubmit={handleLogin}>
          <label>Username</label>
          <input
            type="text"
            placeholder="Enter your username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />

          <label>Password</label>
          <input
            type="password"
            placeholder="Enter your password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />

          {error && <p className="error-message">{error}</p>}

          <button
            className="login-button"
            type="submit"
            disabled={loading}
          >
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <p className="footer-text">
          Secure business management system
        </p>

      </div>
    </div>
  )
}

export default App
