import { useEffect, useState } from 'react';
import { getVerticalMeta } from '../config/config';
import { Modal } from './Modal';

const EMPTY_FORM = {
  productCode: '',
  name: '',
  category: '',
  unitPrice: '',
  quantity: '0',
  reorderLevel: '5',
};

export function ProductModal({ product, inventoryType, onClose, onSave }) {
  const isEditMode = Boolean(product);
  const verticalMeta = getVerticalMeta(inventoryType);
  const [formState, setFormState] = useState(EMPTY_FORM);
  const [fieldErrors, setFieldErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (product) {
      setFormState({
        productCode: product.productCode,
        name: product.name,
        category: product.category,
        unitPrice: String(product.unitPrice),
        quantity: String(product.quantity),
        reorderLevel: String(product.reorderLevel),
      });
    } else {
      setFormState(EMPTY_FORM);
    }
    setFieldErrors({});
    setServerError('');
  }, [product]);

  const handleFieldChange = (fieldName) => (event) => {
    setFormState((previous) => ({ ...previous, [fieldName]: event.target.value }));
  };

  async function handleSubmit(event) {
    event.preventDefault();
    setIsSubmitting(true);
    setFieldErrors({});
    setServerError('');

    try {
      const requestPayload = {
        name: formState.name.trim(),
        category: formState.category.trim(),
        unitPrice: Number(formState.unitPrice),
        reorderLevel: Number(formState.reorderLevel),
      };
      if (!isEditMode) {
        requestPayload.productCode = formState.productCode.trim();
        requestPayload.quantity = Number(formState.quantity);
      }
      await onSave(requestPayload, isEditMode ? product.productCode : null);
      onClose();
    } catch (error) {
      setFieldErrors(error.fieldErrors || {});
      setServerError(error.message || 'Unable to save product');
    } finally {
      setIsSubmitting(false);
    }
  }

  let submitLabel = isEditMode ? 'Save Changes' : 'Create Product';
  if (isSubmitting) {
    submitLabel = 'Saving...';
  }

  return (
    <Modal
      titleId="product-modal-title"
      title={isEditMode ? `Edit ${product.productCode}` : `Add Item (${verticalMeta.label})`}
      onClose={onClose}
    >
      {serverError && <div className="alert-error">{serverError}</div>}

      <form onSubmit={handleSubmit} className="form-grid">
        {!isEditMode && (
          <div className="field">
            <label htmlFor="product-code-input">Product Code</label>
            <input
              id="product-code-input"
              className="input"
              required
              placeholder={verticalMeta.placeholderCode}
              value={formState.productCode}
              onChange={handleFieldChange('productCode')}
            />
            {fieldErrors.productCode && <div className="field-error">{fieldErrors.productCode}</div>}
          </div>
        )}

        <div className="field">
          <label htmlFor="name-input">Product Name</label>
          <input
            id="name-input"
            className="input"
            required
            placeholder="Enter item name"
            value={formState.name}
            onChange={handleFieldChange('name')}
          />
          {fieldErrors.name && <div className="field-error">{fieldErrors.name}</div>}
        </div>

        <div className="field">
          <label htmlFor="category-input">Category</label>
          <input
            id="category-input"
            className="input"
            list="vertical-categories"
            required
            placeholder={`e.g. ${verticalMeta.suggestedCategories[0]}`}
            value={formState.category}
            onChange={handleFieldChange('category')}
          />
          <datalist id="vertical-categories">
            {verticalMeta.suggestedCategories.map((suggestion) => (
              <option key={suggestion} value={suggestion} />
            ))}
          </datalist>
          {fieldErrors.category && <div className="field-error">{fieldErrors.category}</div>}
        </div>

        <div className="form-row-2">
          <div className="field">
            <label htmlFor="price-input">Unit Price</label>
            <input
              id="price-input"
              className="input"
              type="number"
              step="0.01"
              min="0"
              required
              value={formState.unitPrice}
              onChange={handleFieldChange('unitPrice')}
            />
            {fieldErrors.unitPrice && <div className="field-error">{fieldErrors.unitPrice}</div>}
          </div>

          <div className="field">
            <label htmlFor="reorder-input">Reorder Level</label>
            <input
              id="reorder-input"
              className="input"
              type="number"
              min="0"
              required
              value={formState.reorderLevel}
              onChange={handleFieldChange('reorderLevel')}
            />
            {fieldErrors.reorderLevel && <div className="field-error">{fieldErrors.reorderLevel}</div>}
          </div>
        </div>

        {!isEditMode && (
          <div className="field">
            <label htmlFor="qty-input">Initial Quantity</label>
            <input
              id="qty-input"
              className="input"
              type="number"
              min="0"
              required
              value={formState.quantity}
              onChange={handleFieldChange('quantity')}
            />
            {fieldErrors.quantity && <div className="field-error">{fieldErrors.quantity}</div>}
          </div>
        )}

        <div className="modal-footer">
          <button type="button" className="btn" onClick={onClose}>
            Cancel
          </button>
          <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
            {submitLabel}
          </button>
        </div>
      </form>
    </Modal>
  );
}
