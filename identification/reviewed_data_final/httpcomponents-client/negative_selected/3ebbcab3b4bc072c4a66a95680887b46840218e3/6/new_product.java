    protected long getApparentAgeSecs(final HttpCacheEntry entry) {
        final Date dateValue = getDateValue(entry);
        if (dateValue == null) {
            return MAX_AGE;
        }
        final long diff = entry.getResponseDate().getTime() - dateValue.getTime();
        if (diff < 0L) {
            return 0;
        }
        return (diff / 1000);
    }