import { useState } from 'react';
import { useMessages } from './hooks/useMessages';
import { FilterBar } from './components/FilterBar';
import { ConnectionStatus } from './components/ConnectionStatus';
import { MessageList } from './components/MessageList';
import { MessageDetail } from './components/MessageDetail';
import { ServiceGraph } from './components/ServiceGraph';
import { MessageFlow } from './components/MessageFlow';
import { ReplayView } from './components/ReplayView';
import './styles/index.css';

type ViewTab = 'messages' | 'graph' | 'flow' | 'replay';

function App() {
  const {
    messages,
    commandTypes,
    stats,
    connected,
    loading,
    totalElements,
    filter,
    liveMode,
    loadMore,
    updateFilter,
    toggleLiveMode,
    refresh,
  } = useMessages();

  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState<ViewTab>('messages');

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-left">
          <h1>Message Viewer</h1>
          <nav className="tab-nav">
            <button
              className={`tab-btn ${activeTab === 'messages' ? 'active' : ''}`}
              onClick={() => setActiveTab('messages')}
            >
              Messages
            </button>
            <button
              className={`tab-btn ${activeTab === 'graph' ? 'active' : ''}`}
              onClick={() => setActiveTab('graph')}
            >
              Service Graph
            </button>
            <button
              className={`tab-btn ${activeTab === 'flow' ? 'active' : ''}`}
              onClick={() => setActiveTab('flow')}
            >
              Message Flow
            </button>
            <button
              className={`tab-btn ${activeTab === 'replay' ? 'active' : ''}`}
              onClick={() => setActiveTab('replay')}
            >
              Replay
            </button>
          </nav>
        </div>
        <ConnectionStatus connected={connected} stats={stats} />
      </header>

      {activeTab === 'messages' && (
        <>
          <FilterBar
            commandTypes={commandTypes}
            selectedType={filter.commandType}
            keyword={filter.keyword}
            sortOrder={filter.order}
            liveMode={liveMode}
            onFilterChange={(commandType) => updateFilter({ commandType })}
            onKeywordChange={(keyword) => updateFilter({ keyword })}
            onSortToggle={() =>
              updateFilter({ order: filter.order === 'DESC' ? 'ASC' : 'DESC' })
            }
            onLiveModeToggle={toggleLiveMode}
            onRefresh={refresh}
          />
          <div className="main-content">
            <MessageList
              messages={messages}
              selectedId={selectedId}
              onSelect={setSelectedId}
              onLoadMore={loadMore}
              loading={loading}
              totalElements={totalElements}
            />
          </div>
          <MessageDetail
            messageId={selectedId}
            onClose={() => setSelectedId(null)}
          />
        </>
      )}

      {activeTab === 'graph' && (
        <div className="graph-content">
          <ServiceGraph />
        </div>
      )}

      {activeTab === 'flow' && (
        <div className="flow-content">
          <MessageFlow />
        </div>
      )}

      {activeTab === 'replay' && (
        <div className="flow-content">
          <ReplayView />
        </div>
      )}
    </div>
  );
}

export default App;
