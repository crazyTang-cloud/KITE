    protected long getResidentTimeSecs(final HttpCacheEntry entry) {
        long diff = getCurrentDate().getTime() - entry.getResponseDate().getTime();
        return (diff / 1000L);
    }