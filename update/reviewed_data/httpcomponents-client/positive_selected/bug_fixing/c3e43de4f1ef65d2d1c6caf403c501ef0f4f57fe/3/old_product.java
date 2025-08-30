    public boolean isResponseFresh(final HttpCacheEntry entry) {
        return (getCurrentAgeSecs(entry) < getFreshnessLifetimeSecs(entry));
    }