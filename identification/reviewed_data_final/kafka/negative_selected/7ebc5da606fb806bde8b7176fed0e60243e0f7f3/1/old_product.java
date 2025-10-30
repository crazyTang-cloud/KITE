    public synchronized WindowStoreIterator<V> fetch(final K key, final long timeFrom, final long timeTo) {
        validateStoreOpen();
        byte[] binaryFrom = WindowStoreUtils.toBinaryKey(key, timeFrom, 0, serdes);
        byte[] binaryTo = WindowStoreUtils.toBinaryKey(key, timeTo, 0, serdes);

        final WindowStoreIterator<byte[]> underlyingIterator = underlying.fetch(Bytes.wrap(serdes.rawKey(key)), timeFrom, timeTo);
        final ThreadCache.MemoryLRUCacheBytesIterator cacheIterator = cache.range(name, binaryFrom, binaryTo);
        return new MergedSortedCacheWindowStoreIterator<>(cacheIterator,
                                                          underlyingIterator,
                                                          new StateSerdes<>(serdes.stateName(), Serdes.Long(), serdes.valueSerde()));
    }