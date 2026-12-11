import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { ProductTable } from './ProductTable';

const SAMPLE_PRODUCTS = [
  {
    productCode: 'KB-MECH-101',
    name: 'Mechanical Keyboard',
    category: 'Peripherals',
    unitPrice: 1499,
    quantity: 20,
    reorderLevel: 6,
    stockValue: 29980,
    lowStock: false,
  },
  {
    productCode: 'DOCK-USB-301',
    name: 'USB-C Docking Station',
    category: 'Accessories',
    unitPrice: 2450,
    quantity: 0,
    reorderLevel: 3,
    stockValue: 0,
    lowStock: true,
  },
];

describe('ProductTable', () => {
  it('renders product rows and disables Sell when quantity is zero', () => {
    render(
      <ProductTable
        products={SAMPLE_PRODUCTS}
        loading={false}
        onSell={vi.fn()}
        onRestock={vi.fn()}
        onEdit={vi.fn()}
        onDelete={vi.fn()}
      />
    );

    expect(screen.getByText('KB-MECH-101')).toBeInTheDocument();
    expect(screen.getByText('In stock')).toBeInTheDocument();
    expect(screen.getByText('Out of stock')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Sell Mechanical Keyboard' })).toBeEnabled();
    expect(screen.getByRole('button', { name: 'Sell USB-C Docking Station' })).toBeDisabled();
  });

  it('invokes action callbacks when row buttons are clicked', async () => {
    const user = userEvent.setup();
    const onSell = vi.fn();
    const onRestock = vi.fn();

    render(
      <ProductTable
        products={[SAMPLE_PRODUCTS[0]]}
        loading={false}
        onSell={onSell}
        onRestock={onRestock}
        onEdit={vi.fn()}
        onDelete={vi.fn()}
      />
    );

    await user.click(screen.getByRole('button', { name: 'Sell Mechanical Keyboard' }));
    await user.click(screen.getByRole('button', { name: 'Restock Mechanical Keyboard' }));

    expect(onSell).toHaveBeenCalledWith(SAMPLE_PRODUCTS[0]);
    expect(onRestock).toHaveBeenCalledWith(SAMPLE_PRODUCTS[0]);
  });
});
