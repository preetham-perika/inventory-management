import { ArrowDownLeft, ArrowUpRight, Pencil, Trash2 } from 'lucide-react';
import { formatCurrency, getStockBadge } from '../utils/formatters';

export function ProductTable({
  products,
  loading,
  showOwner = false,
  readOnly = false,
  onSell,
  onRestock,
  onEdit,
  onDelete,
}) {
  if (loading && products.length === 0) {
    return <div className="empty-state">Loading inventory...</div>;
  }

  if (products.length === 0) {
    return <div className="empty-state">No products match the current filters.</div>;
  }

  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th>Product Code</th>
            <th>Product Name</th>
            {showOwner && <th>Customer / Vertical</th>}
            <th>Category</th>
            <th>Unit Price</th>
            <th>Quantity</th>
            <th>Stock Value</th>
            <th>Status</th>
            {!readOnly && <th style={{ textAlign: 'right' }}>Actions</th>}
          </tr>
        </thead>
        <tbody>
          {products.map((product) => {
            const stockBadge = getStockBadge(product);
            const rowKey = `${product.ownerEmail || 'self'}-${product.productCode}`;
            return (
              <tr key={rowKey}>
                <td className="code-cell">{product.productCode}</td>
                <td>
                  <strong>{product.name}</strong>
                  <div className="movement-meta">Reorder at &le; {product.reorderLevel}</div>
                </td>
                {showOwner && (
                  <td>
                    <div>
                      <strong>{product.organizationName}</strong>
                    </div>
                    <div className="movement-meta">
                      {product.ownerEmail} &middot; {product.inventoryTypeLabel}
                    </div>
                  </td>
                )}
                <td>{product.category}</td>
                <td>{formatCurrency(product.unitPrice)}</td>
                <td>
                  <strong>{product.quantity}</strong>
                </td>
                <td>{formatCurrency(product.stockValue)}</td>
                <td>
                  <span className={stockBadge.className}>{stockBadge.label}</span>
                </td>
                {!readOnly && (
                  <td>
                    <div className="row-actions">
                      <button
                        type="button"
                        className="btn btn-sm"
                        disabled={product.quantity === 0}
                        onClick={() => onSell(product)}
                        aria-label={`Sell ${product.name}`}
                        title="Sell stock"
                      >
                        <ArrowUpRight size={14} aria-hidden="true" />
                        Sell
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm"
                        onClick={() => onRestock(product)}
                        aria-label={`Restock ${product.name}`}
                        title="Restock"
                      >
                        <ArrowDownLeft size={14} aria-hidden="true" />
                        Restock
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm"
                        onClick={() => onEdit(product)}
                        aria-label={`Edit ${product.name}`}
                        title="Edit product"
                      >
                        <Pencil size={14} aria-hidden="true" />
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        onClick={() => onDelete(product)}
                        aria-label={`Delete ${product.name}`}
                        title="Delete product"
                      >
                        <Trash2 size={14} aria-hidden="true" />
                      </button>
                    </div>
                  </td>
                )}
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
