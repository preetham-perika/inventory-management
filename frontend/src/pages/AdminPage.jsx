import { useCallback, useEffect, useState } from 'react';
import { RefreshCw, Search, ShieldCheck, Users } from 'lucide-react';
import { MovementFeed } from '../components/MovementFeed';
import { ProductTable } from '../components/ProductTable';
import { SummaryCards } from '../components/SummaryCards';
import { APP_CONFIG } from '../config/config';
import { adminService } from '../services/adminService';

const EMPTY_SUMMARY = {
  totalProducts: 0,
  totalUnits: 0,
  totalStockValue: 0,
  lowStockCount: 0,
  outOfStockCount: 0,
};

export function AdminPage() {
  const [summary, setSummary] = useState(EMPTY_SUMMARY);
  const [users, setUsers] = useState([]);
  const [products, setProducts] = useState([]);
  const [movements, setMovements] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMessage, setErrorMessage] = useState('');

  const [selectedOwnerId, setSelectedOwnerId] = useState('');
  const [selectedVertical, setSelectedVertical] = useState('ALL');
  const [search, setSearch] = useState('');
  const [lowStockOnly, setLowStockOnly] = useState(false);

  const loadAdminMonitor = useCallback(async () => {
    setIsLoading(true);
    setErrorMessage('');
    try {
      const [globalSummary, userList, productList, movementList] = await Promise.all([
        adminService.getGlobalSummary(),
        adminService.listAllUsers(),
        adminService.listAllProducts({
          ownerId: selectedOwnerId,
          inventoryType: selectedVertical,
          search,
          lowStockOnly,
        }),
        adminService.listAllMovements({
          ownerId: selectedOwnerId,
          inventoryType: selectedVertical,
          limit: 15,
        }),
      ]);
      setSummary(globalSummary);
      setUsers(userList);
      setProducts(productList);
      setMovements(movementList);
    } catch (error) {
      setErrorMessage(error.message || 'Failed to load admin console');
    } finally {
      setIsLoading(false);
    }
  }, [selectedOwnerId, selectedVertical, search, lowStockOnly]);

  useEffect(() => {
    loadAdminMonitor();
  }, [loadAdminMonitor]);

  const customerAccounts = users.filter((account) => account.role === 'CUSTOMER');

  return (
    <div className="page-stack">
      <section className="workspace-banner">
        <div>
          <span className="badge badge-ok">
            <ShieldCheck size={13} aria-hidden="true" style={{ marginRight: 5 }} />
            Administrator Global Monitor
          </span>
          <h1 className="page-heading">All Customers &amp; Live Inventory Updates</h1>
        </div>
        <button type="button" className="btn" onClick={loadAdminMonitor} disabled={isLoading}>
          <RefreshCw size={16} aria-hidden="true" />
          Refresh All
        </button>
      </section>

      {errorMessage && <div className="alert-error">{errorMessage}</div>}

      <SummaryCards summary={summary} />

      <section className="card" aria-label="Registered customer accounts">
        <div className="panel-header">
          <h2 className="panel-title">Registered Organizations ({customerAccounts.length})</h2>
          <Users size={18} aria-hidden="true" />
        </div>
        <div className="org-chip-grid">
          <button
            type="button"
            className={`btn btn-sm ${selectedOwnerId === '' ? 'btn-primary' : ''}`}
            onClick={() => setSelectedOwnerId('')}
          >
            All Customers
          </button>
          {customerAccounts.map((customer) => (
            <button
              key={customer.id}
              type="button"
              className={`btn btn-sm ${String(customer.id) === selectedOwnerId ? 'btn-primary' : ''}`}
              onClick={() => setSelectedOwnerId(String(customer.id))}
            >
              {customer.organizationName} ({customer.inventoryTypeLabel})
            </button>
          ))}
        </div>
      </section>

      <main className="main-grid">
        <section className="card" aria-label="All customer products">
          <div className="panel-header">
            <h2 className="panel-title">Customer Uploaded Products ({products.length})</h2>
            <div className="filter-bar">
              <div className="search-wrap">
                <Search size={16} aria-hidden="true" />
                <input
                  type="search"
                  className="input"
                  aria-label="Search products, organization, or email"
                  placeholder="Search product, organization, or email..."
                  value={search}
                  onChange={(event) => setSearch(event.target.value)}
                />
              </div>

              <select
                className="select"
                aria-label="Filter by inventory vertical"
                value={selectedVertical}
                onChange={(event) => setSelectedVertical(event.target.value)}
              >
                <option value="ALL">All inventory verticals</option>
                {APP_CONFIG.inventoryVerticals.map((vertical) => (
                  <option key={vertical.code} value={vertical.code}>
                    {vertical.label}
                  </option>
                ))}
              </select>

              <label className="checkbox-pill">
                <input
                  type="checkbox"
                  checked={lowStockOnly}
                  onChange={(event) => setLowStockOnly(event.target.checked)}
                />
                <span>Low stock only</span>
              </label>
            </div>
          </div>

          <ProductTable products={products} loading={isLoading} showOwner readOnly />
        </section>

        <MovementFeed movements={movements} />
      </main>
    </div>
  );
}
