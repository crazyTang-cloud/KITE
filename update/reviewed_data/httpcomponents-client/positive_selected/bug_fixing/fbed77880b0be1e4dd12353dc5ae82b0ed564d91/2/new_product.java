    public TimeValue getFreshnessLifetime(final ResponseCacheControl responseCacheControl, final HttpCacheEntry entry) {
        final long maxAge = getMaxAge(responseCacheControl);
        if (maxAge > -1) {
            return TimeValue.ofSeconds(maxAge);
        }

        final Instant dateValue = entry.getInstant();
        if (dateValue == null) {
            return TimeValue.ZERO_MILLISECONDS;
        }

        final Instant expiry = DateUtils.parseStandardDate(entry, HttpHeaders.EXPIRES);
        if (expiry == null) {
            return TimeValue.ZERO_MILLISECONDS;
        }
        final Duration diff = Duration.between(dateValue, expiry);
        return TimeValue.ofSeconds(diff.getSeconds());
    }