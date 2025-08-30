    public boolean mayReturnStaleWhileRevalidating(final ResponseCacheControl responseCacheControl,
                                                   final HttpCacheEntry entry, final Instant now) {
        if (responseCacheControl.getStaleWhileRevalidate() >= 0) {
            final TimeValue staleness = getStaleness(responseCacheControl, entry, now);
            if (staleness.compareTo(TimeValue.ofSeconds(responseCacheControl.getStaleWhileRevalidate())) <= 0) {
                return true;
            }
        }
        return false;
    }