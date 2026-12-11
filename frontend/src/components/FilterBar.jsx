import { Search } from 'lucide-react';

export function FilterBar({
  search,
  onSearchChange,
  category,
  onCategoryChange,
  categories,
  lowStockOnly,
  onLowStockChange,
}) {
  return (
    <div className="filter-bar">
      <div className="search-wrap">
        <Search size={16} aria-hidden="true" />
        <input
          type="search"
          className="input"
          aria-label="Search by product code or name"
          placeholder="Search by product code or name..."
          value={search}
          onChange={(event) => onSearchChange(event.target.value)}
        />
      </div>

      <select
        className="select"
        aria-label="Filter by category"
        value={category}
        onChange={(event) => onCategoryChange(event.target.value)}
      >
        <option value="ALL">All categories</option>
        {categories.map((categoryOption) => (
          <option key={categoryOption} value={categoryOption}>
            {categoryOption}
          </option>
        ))}
      </select>

      <label className="checkbox-pill">
        <input
          type="checkbox"
          checked={lowStockOnly}
          onChange={(event) => onLowStockChange(event.target.checked)}
        />
        <span>Low stock only</span>
      </label>
    </div>
  );
}
