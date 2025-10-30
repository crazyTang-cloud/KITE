    protected TimeValue getCorrectedInitialAge(final HttpCacheEntry entry) {
        final long apparentAge = getApparentAge(entry).toSeconds();
        final long correctedReceivedAge = getCorrectedAgeValue(entry).toSeconds();
        return TimeValue.ofSeconds(Math.max(apparentAge, correctedReceivedAge));
    }