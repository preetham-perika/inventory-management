import { History } from 'lucide-react';
import { formatTimestamp } from '../utils/formatters';

export function MovementFeed({ movements }) {
  return (
    <aside className="card" aria-label="Recent stock activity">
      <div className="panel-header">
        <h2 className="panel-title">Recent Stock Activity ({movements.length})</h2>
        <History size={18} aria-hidden="true" />
      </div>

      {movements.length === 0 ? (
        <div className="empty-state">No stock movements recorded yet.</div>
      ) : (
        <ul className="movement-list">
          {movements.map((movement) => {
            const isIncoming = movement.quantityDelta >= 0;
            return (
              <li key={movement.id} className="movement-item">
                <div>
                  <div>
                    <strong>{movement.productCode}</strong> &middot; {movement.productName}
                  </div>
                  <div className="movement-meta">
                    {movement.type}
                    {movement.organizationName ? ` · ${movement.organizationName}` : ''}
                    {` · ${movement.note || 'Stock update'}`}
                  </div>
                  <div className="movement-meta">{formatTimestamp(movement.createdAt)}</div>
                </div>
                <div style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                  <div className={isIncoming ? 'delta-pos' : 'delta-neg'}>
                    {isIncoming ? `+${movement.quantityDelta}` : movement.quantityDelta}
                  </div>
                  <div className="movement-meta">Balance: {movement.resultingQuantity}</div>
                </div>
              </li>
            );
          })}
        </ul>
      )}
    </aside>
  );
}
