import { describe, expect, it } from 'vitest';
import { formatCurrency, getStockBadge } from './formatters';

describe('formatters', () => {
  it('formats INR currency amounts safely', () => {
    expect(formatCurrency(1499)).toContain('1,499.00');
    expect(formatCurrency(null)).toContain('0.00');
  });

  it('returns the right stock badge for out, low, and healthy stock', () => {
    expect(getStockBadge({ quantity: 0, lowStock: true }).label).toBe('Out of stock');
    expect(getStockBadge({ quantity: 3, lowStock: true }).label).toBe('Low stock');
    expect(getStockBadge({ quantity: 12, lowStock: false }).label).toBe('In stock');
  });
});
