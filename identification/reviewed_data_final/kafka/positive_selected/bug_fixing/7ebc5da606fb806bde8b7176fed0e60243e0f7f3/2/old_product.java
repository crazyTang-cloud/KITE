    public LRUCacheEntry putIfAbsent(final String namespace, byte[] key, LRUCacheEntry value) {
        final NamedCache cache = getOrCreateCache(namespace);

        final LRUCacheEntry result = cache.putIfAbsent(Bytes.wrap(key), value);
        maybeEvict(namespace);

        if (result == null) {
            numPuts++;
        }
        return result;
    }