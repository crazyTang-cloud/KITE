    protected long getResidentTimeSecs(final HttpCacheEntry entry, final Date now) {
        long diff = now.getTime() - entry.getResponseDate().getTime();
        return (diff / 1000L);
    }