    public void maybeForward(final K key,
                             final V newValue,
                             final V oldValue,
                             final long timestamp) {
        if (!cachingEnabled) {
            context.forward(key, new Change<>(newValue, sendOldValues ? oldValue : null), To.all().withTimestamp(timestamp));
        }
    }