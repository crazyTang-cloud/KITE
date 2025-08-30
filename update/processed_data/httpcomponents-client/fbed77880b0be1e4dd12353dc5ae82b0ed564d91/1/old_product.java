    public boolean mayReturnStaleWhileRevalidating(final HttpCacheEntry entry, final Instant now) {
        final ResponseCacheControl cacheControl = CacheControlHeaderParser.INSTANCE.parse(entry);
        if (cacheControl.getStaleWhileRevalidate() >= 0) {
            final TimeValue staleness = getStaleness(entry, now);
            if (staleness.compareTo(TimeValue.ofSeconds(cacheControl.getStaleWhileRevalidate())) <= 0) {
                return true;
            }
        }
        return false;
    }