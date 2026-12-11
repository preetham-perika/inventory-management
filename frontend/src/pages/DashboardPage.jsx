import { useCallback, useEffect, useState } from 'react';
import { Plus, RefreshCw } from 'lucide-react';
import { FilterBar } from '../components/FilterBar';
import { MovementFeed } from '../components/MovementFeed';
import { ProductModal } from '../components/ProductModal';
import { ProductTable } from '../components/ProductTable';
import { StockActionModal } from '../components/StockActionModal';
import { SummaryCards } from '../components/SummaryCards';
import { getVerticalMeta } from '../config/config';
import { useAuth } from '../context/AuthContext';
import { inventoryService } from '../services/inventoryService';

const EMPTY_SUMMARY = {
  totalProducts: 0,
  totalUnits: 0,
  totalStockValue: 0,
  lowStockCount: 0,
  outOfStockCount: 0,
};

export function DashboardPage() {
  const { user } = useAuth();
  const verticalMeta = getVerticalMeta(user?.inventoryType);

  const [products, setProducts] = useState([]);
  const [summary, setSummary] = useState(EMPTY_SUMMARY);
  const [categories, setCategories] = useState([]);
  const [movements, setMovements] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('ALL');
  const [lowStockOnly, setLowStockOnly] = useState(false);

  const [productModalState, setProductModalState] = useState({ open: false, product: null });
  const [stockModalState, setStockModalState] = useState(null);
  const [toast, setToast] = useState(null);

  const showToast = useCallback((message, isError = false) => {
    setToast({ message, isError });
  }, []);

  useEffect(() => {
    if (!toast) return undefined;
    const timer = setTimeout(() => setToast(null), 3500);
    return () => clearTimeout(timer);
  }, [toast]);

  const loadDashboard = useCallback(async () => {
    setIsLoading(true);
    try {
      const [productList, summaryData, categoryList, movementList] = await Promise.all([
        inventoryService.listProducts({ search, category, lowStockOnly }),
        inventoryService.getSummary(),
        inventoryService.getCategories(),
        inventoryService.getMovements(12),
      ]);
      setProducts(productList);
      setSummary(summaryData);
      setCategories(categoryList);
      setMovements(movementList);
    } catch (error) {
      showToast(error.message || 'Failed to load inventory data', true);
    } finally {
      setIsLoading(false);
    }
  }, [search, category, lowStockOnly, showToast]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  async function handleSaveProduct(requestPayload, existingProductCode) {
    if (existingProductCode) {
      await inventoryService.updateProduct(existingProductCode, requestPayload);
      showToast(`Updated ${existingProductCode}`);
    } else {
      await inventoryService.createProduct(requestPayload);
      showToast(`Created ${requestPayload.productCode.toUpperCase()}`);
    }
    await loadDashboard();
  }

  async function handleStockAction(productCode, mode, amount, note) {
    if (mode === 'sell') {
      await inventoryService.sellProduct(productCode, amount, note);
      showToast(`Sold ${amount} unit(s) of ${productCode}`);
    } else {
      await inventoryService.restockProduct(productCode, amount, note);
      showToast(`Restocked ${amount} unit(s) of ${productCode}`);
    }
    await loadDashboard();
  }

  async function handleDeleteProduct(product) {
    if (!window.confirm(`Delete ${product.name} (${product.productCode})?`)) {
      return;
    }
    try {
      await inventoryService.deleteProduct(product.productCode);
      showToast(`Deleted ${product.productCode}`);
      await loadDashboard();
    } catch (error) {
      showToast(error.message || 'Failed to delete product', true);
    }
  }

  return (
    <div className="page-stack">
      <section className="workspace-banner">
        <div>
          <span className="badge badge-ok">{verticalMeta.label}</span>
          <h1 className="page-heading">{user?.organizationName} Workspace</h1>
        </div>
        <div className="topbar-actions">
          <button type="button" className="btn" onClick={loadDashboard} disabled={isLoading}>
            <RefreshCw size={16} aria-hidden="true" />
            Refresh
          </button>
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setProductModalState({ open: true, product: null })}
          >
            <Plus size={16} aria-hidden="true" />
            Add Product
          </button>
        </div>
      </section>

      <SummaryCards summary={summary} />

      <main className="main-grid">
        <section className="card" aria-label="Product catalog">
          <div className="panel-header">
            <h2 className="panel-title">Products ({products.length})</h2>
            <FilterBar
              search={search}
              onSearchChange={setSearch}
              category={category}
              onCategoryChange={setCategory}
              categories={categories}
              lowStockOnly={lowStockOnly}
              onLowStockChange={setLowStockOnly}
            />
          </div>

          <ProductTable
            products={products}
            loading={isLoading}
            onSell={(product) => setStockModalState({ mode: 'sell', product })}
            onRestock={(product) => setStockModalState({ mode: 'restock', product })}
            onEdit={(product) => setProductModalState({ open: true, product })}
            onDelete={handleDeleteProduct}
          />
        </section>

        <MovementFeed movements={movements} />
      </main>

      {productModalState.open && (
        <ProductModal
          product={productModalState.product}
          inventoryType={user?.inventoryType}
          onClose={() => setProductModalState({ open: false, product: null })}
          onSave={handleSaveProduct}
        />
      )}

      {stockModalState && (
        <StockActionModal
          actionState={stockModalState}
          onClose={() => setStockModalState(null)}
          onConfirm={handleStockAction}
        />
      )}

      {toast && (
        <div role="status" aria-live="polite" className={`toast ${toast.isError ? 'toast-error' : ''}`}>
          {toast.message}
        </div>
      )}
    </div>
  );
}
