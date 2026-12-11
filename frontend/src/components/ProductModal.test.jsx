import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { ProductModal } from './ProductModal';

describe('ProductModal', () => {
  it('submits a new product payload on create with vertical title', async () => {
    const user = userEvent.setup();
    const onSave = vi.fn().mockResolvedValue(undefined);
    const onClose = vi.fn();

    render(
      <ProductModal
        product={null}
        inventoryType="SIM_INVENTORY"
        onClose={onClose}
        onSave={onSave}
      />
    );

    expect(screen.getByText('Add Item (SIM & Telecom Inventory)')).toBeInTheDocument();

    await user.type(screen.getByLabelText('Product Code'), 'SIM-401');
    await user.type(screen.getByLabelText('Product Name'), '5G eSIM Pack');
    await user.type(screen.getByLabelText('Category'), 'Prepaid SIM');
    await user.type(screen.getByLabelText('Unit Price'), '299');
    await user.clear(screen.getByLabelText('Initial Quantity'));
    await user.type(screen.getByLabelText('Initial Quantity'), '12');
    await user.click(screen.getByRole('button', { name: 'Create Product' }));

    expect(onSave).toHaveBeenCalledWith(
      {
        productCode: 'SIM-401',
        name: '5G eSIM Pack',
        category: 'Prepaid SIM',
        unitPrice: 299,
        reorderLevel: 5,
        quantity: 12,
      },
      null
    );
    expect(onClose).toHaveBeenCalled();
  });

  it('displays server field errors when save rejects', async () => {
    const user = userEvent.setup();
    const apiError = Object.assign(new Error('Validation failed'), {
      fieldErrors: { productCode: 'Product code already exists' },
    });
    const onSave = vi.fn().mockRejectedValue(apiError);

    render(
      <ProductModal
        product={null}
        inventoryType="SCHOOL_STOCK"
        onClose={vi.fn()}
        onSave={onSave}
      />
    );

    await user.type(screen.getByLabelText('Product Code'), 'SCH-101');
    await user.type(screen.getByLabelText('Product Name'), 'Notebook');
    await user.type(screen.getByLabelText('Category'), 'Stationery');
    await user.type(screen.getByLabelText('Unit Price'), '100');
    await user.click(screen.getByRole('button', { name: 'Create Product' }));

    expect(await screen.findByText('Product code already exists')).toBeInTheDocument();
  });
});
