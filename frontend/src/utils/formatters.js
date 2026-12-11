const currencyFormatter = new Intl.NumberFormat('en-IN', {
  style: 'currency',
  currency: 'INR',
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

export function formatCurrency(amount) {
  const numeric = Number(amount ?? 0);
  return Number.isFinite(numeric) ? currencyFormatter.format(numeric) : '₹0.00';
}

export function formatTimestamp(isoString) {
  if (!isoString) return '';
  return new Date(isoString).toLocaleString(undefined, {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function getStockBadge(product) {
  if (product.quantity === 0) {
    return { label: 'Out of stock', className: 'badge badge-out' };
  }
  if (product.lowStock) {
    return { label: 'Low stock', className: 'badge badge-low' };
  }
  return { label: 'In stock', className: 'badge badge-ok' };
}
