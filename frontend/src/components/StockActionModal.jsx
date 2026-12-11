import { useEffect, useState } from 'react';
import { Modal } from './Modal';

export function StockActionModal({ actionState, onClose, onConfirm }) {
  const [amount, setAmount] = useState('1');
  const [note, setNote] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const isSellAction = actionState?.mode === 'sell';
  const product = actionState?.product;

  useEffect(() => {
    setAmount('1');
    setNote('');
    setErrorMessage('');
  }, [actionState]);

  if (!actionState || !product) return null;

  const numericAmount = Number(amount) || 0;
  const projectedQuantity = isSellAction
    ? product.quantity - numericAmount
    : product.quantity + numericAmount;

  async function handleSubmit(event) {
    event.preventDefault();
    setIsSubmitting(true);
    setErrorMessage('');
    try {
      await onConfirm(product.productCode, actionState.mode, numericAmount, note.trim());
      onClose();
    } catch (error) {
      setErrorMessage(error.message || 'Stock update failed');
    } finally {
      setIsSubmitting(false);
    }
  }

  let submitLabel = isSellAction ? 'Confirm Sale' : 'Confirm Restock';
  if (isSubmitting) {
    submitLabel = 'Updating...';
  }

  return (
    <Modal
      titleId="stock-modal-title"
      title={`${isSellAction ? 'Sell Stock' : 'Restock'} · ${product.productCode}`}
      onClose={onClose}
    >
      <p className="movement-meta" style={{ marginTop: 0 }}>
        <strong>{product.name}</strong> &middot; Current stock: <strong>{product.quantity}</strong> &rarr; New stock:{' '}
        <strong>{projectedQuantity}</strong>
      </p>

      {errorMessage && <div className="alert-error">{errorMessage}</div>}

      <form onSubmit={handleSubmit} className="form-grid">
        <div className="field">
          <label htmlFor="amount-input">Quantity</label>
          <input
            id="amount-input"
            className="input"
            type="number"
            min="1"
            max={isSellAction ? product.quantity : undefined}
            required
            value={amount}
            onChange={(event) => setAmount(event.target.value)}
          />
        </div>

        <div className="field">
          <label htmlFor="note-input">Reason / Reference Note (optional)</label>
          <input
            id="note-input"
            className="input"
            placeholder={isSellAction ? 'e.g. Order #1082' : 'e.g. Vendor delivery #44'}
            value={note}
            onChange={(event) => setNote(event.target.value)}
          />
        </div>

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
