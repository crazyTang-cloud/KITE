    public boolean isResponseFresh(final HttpCacheEntry entry, final Date now) {
        return getCurrentAge(entry, now).compareTo(getFreshnessLifetime(entry)) == -1;
    }