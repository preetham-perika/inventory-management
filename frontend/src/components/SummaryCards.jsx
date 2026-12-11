import { AlertTriangle, Boxes, IndianRupee, PackageCheck } from 'lucide-react';
import { formatCurrency } from '../utils/formatters';

export function SummaryCards({ summary }) {
  const summaryCards = [
    { label: 'Total Products', value: summary.totalProducts, icon: Boxes, tone: 'kpi-indigo' },
    { label: 'Units in Stock', value: summary.totalUnits, icon: PackageCheck, tone: 'kpi-emerald' },
    { label: 'Inventory Value', value: formatCurrency(summary.totalStockValue), icon: IndianRupee, tone: 'kpi-amber' },
    {
      label: 'Low / Out Alerts',
      value: `${summary.lowStockCount} (${summary.outOfStockCount} out)`,
      icon: AlertTriangle,
      tone: 'kpi-rose',
    },
  ];

  return (
    <section className="kpi-grid" aria-label="Inventory summary">
      {summaryCards.map((cardItem) => {
        const CardIcon = cardItem.icon;
        return (
          <article key={cardItem.label} className={`card kpi-card ${cardItem.tone}`}>
            <div>
              <div className="kpi-label">{cardItem.label}</div>
              <div className="kpi-value">{cardItem.value}</div>
            </div>
            <div className="kpi-icon" aria-hidden="true">
              <CardIcon size={20} />
            </div>
          </article>
        );
      })}
    </section>
  );
}
