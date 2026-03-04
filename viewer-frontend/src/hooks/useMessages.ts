import { useState, useEffect, useCallback, useRef } from 'react';
import type { ViewerMessage, BufferStats, PagedResponse } from '../types/message';
import { fetchMessages, fetchCommandTypes, fetchStats } from '../api/messageApi';

interface UseMessagesOptions {
  pageSize?: number;
}

export function useMessages(options: UseMessagesOptions = {}) {
  const { pageSize = 50 } = options;

  const [messages, setMessages] = useState<ViewerMessage[]>([]);
  const [commandTypes, setCommandTypes] = useState<string[]>([]);
  const [stats, setStats] = useState<BufferStats | null>(null);
  const [connected] = useState(true);
  const [loading, setLoading] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [filter, setFilter] = useState<{ commandType?: string; keyword?: string; order: string }>({
    order: 'DESC',
  });
  const [liveMode, setLiveMode] = useState(false);

  const loadMessages = useCallback(async (pageNum: number = 0) => {
    setLoading(true);
    try {
      const result: PagedResponse<ViewerMessage> = await fetchMessages(
        pageNum,
        pageSize,
        filter.commandType,
        filter.keyword,
        filter.order
      );
      if (pageNum === 0) {
        setMessages(result.content);
      } else {
        setMessages(prev => [...prev, ...result.content]);
      }
      setPage(pageNum);
      setTotalPages(result.totalPages);
      setTotalElements(result.totalElements);
    } catch (err) {
      console.error('Failed to load messages:', err);
    } finally {
      setLoading(false);
    }
  }, [pageSize, filter]);

  const loadCommandTypes = useCallback(async () => {
    try {
      const types = await fetchCommandTypes();
      setCommandTypes(types);
    } catch (err) {
      console.error('Failed to load command types:', err);
    }
  }, []);

  // Initial load + reload on filter change
  const initialLoadDone = useRef(false);
  useEffect(() => {
    loadMessages(0);
    if (!initialLoadDone.current) {
      loadCommandTypes();
      fetchStats().then(setStats).catch(() => {});
      initialLoadDone.current = true;
    }
  }, [loadMessages, loadCommandTypes]);

  const loadMore = useCallback(() => {
    if (!loading && page + 1 < totalPages) {
      loadMessages(page + 1);
    }
  }, [loading, page, totalPages, loadMessages]);

  const updateFilter = useCallback((newFilter: Partial<typeof filter>) => {
    setFilter(prev => ({ ...prev, ...newFilter }));
    setPage(0);
  }, []);

  const toggleLiveMode = useCallback(() => {
    setLiveMode(prev => !prev);
  }, []);

  const refresh = useCallback(() => {
    loadMessages(0);
    loadCommandTypes();
    fetchStats().then(setStats).catch(() => {});
  }, [loadMessages, loadCommandTypes]);

  return {
    messages,
    commandTypes,
    stats,
    connected,
    loading,
    page,
    totalPages,
    totalElements,
    filter,
    liveMode,
    loadMore,
    updateFilter,
    toggleLiveMode,
    refresh,
  };
}
