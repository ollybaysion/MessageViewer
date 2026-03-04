import { useState, useEffect } from 'react';

interface FilterBarProps {
  commandTypes: string[];
  selectedType?: string;
  keyword?: string;
  sortOrder: string;
  liveMode: boolean;
  onFilterChange: (commandType?: string) => void;
  onKeywordChange: (keyword?: string) => void;
  onSortToggle: () => void;
  onLiveModeToggle: () => void;
  onRefresh: () => void;
}

export function FilterBar({
  commandTypes,
  selectedType,
  keyword,
  sortOrder,
  liveMode,
  onFilterChange,
  onKeywordChange,
  onSortToggle,
  onLiveModeToggle,
  onRefresh,
}: FilterBarProps) {
  const [searchInput, setSearchInput] = useState(keyword || '');

  useEffect(() => {
    const timer = setTimeout(() => {
      onKeywordChange(searchInput || undefined);
    }, 300);
    return () => clearTimeout(timer);
  }, [searchInput, onKeywordChange]);

  return (
    <div className="filter-bar">
      <select
        value={selectedType || ''}
        onChange={(e) => onFilterChange(e.target.value || undefined)}
        className="filter-select"
      >
        <option value="">All Command Types</option>
        {commandTypes.map((type) => (
          <option key={type} value={type}>
            {type}
          </option>
        ))}
      </select>

      <input
        type="text"
        placeholder="Search messages..."
        value={searchInput}
        onChange={(e) => setSearchInput(e.target.value)}
        className="filter-search"
      />

      <button onClick={onSortToggle} className="filter-btn" title="Toggle sort order">
        {sortOrder === 'DESC' ? 'Newest First' : 'Oldest First'}
      </button>

      <button
        onClick={onLiveModeToggle}
        className={`filter-btn ${liveMode ? 'live-active' : ''}`}
        title="Toggle live updates"
      >
        {liveMode ? 'LIVE' : 'PAUSED'}
      </button>

      <button onClick={onRefresh} className="filter-btn" title="Refresh">
        Refresh
      </button>
    </div>
  );
}
