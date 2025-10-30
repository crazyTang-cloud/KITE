    public TimeValue getCurrentAge(final HttpCacheEntry entry, final Date now) {
        return TimeValue.ofSeconds(getCorrectedInitialAge(entry).toSeconds() + getResidentTime(entry, now).toSeconds());
    }