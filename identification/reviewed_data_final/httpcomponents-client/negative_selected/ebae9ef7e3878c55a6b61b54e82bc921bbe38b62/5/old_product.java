    protected long getAgeValue(final HttpCacheEntry entry) {
        final Header age = entry.getFirstHeader(HttpHeaders.AGE);
        if (age != null) {
            final AtomicReference<String> firstToken = new AtomicReference<>();
            CacheSupport.parseTokens(age, token -> firstToken.compareAndSet(null, token));
            final long delta = CacheSupport.deltaSeconds(firstToken.get());
            if (delta == -1 && LOG.isDebugEnabled()) {
                LOG.debug("Malformed Age value: {}", age);
            }
            return delta > 0 ? delta : 0;
        }
        // If we've got here, there were no valid Age headers
        return 0;
    }