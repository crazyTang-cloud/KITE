    protected TimeValue getCorrectedAgeValue(final HttpCacheEntry entry) {
        final long ageValue = getAgeValue(entry);
        final long responseDelay = getResponseDelay(entry).toSeconds();
        return TimeValue.ofSeconds(ageValue + responseDelay);
    }