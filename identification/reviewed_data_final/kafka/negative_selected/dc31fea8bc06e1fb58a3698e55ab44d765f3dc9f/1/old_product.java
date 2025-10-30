    public KeyValueIterator<Windowed<Bytes>, byte[]> all() {
        removeExpiredSegments();

        final long minTime = this.observedStreamTime - this.retentionPeriod;

        return new WrappedWindowedKeyValueIterator(
            null, null, this.segmentMap.tailMap(minTime, false).entrySet().iterator());
    }