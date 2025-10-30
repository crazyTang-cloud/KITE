    public void testMayReturnStaleWhileRevalidatingIsFalseWhenDirectiveIsAbsent() {
        final Date now = new Date();

        final Header[] headers = new Header[] { new BasicHeader("Cache-control", "public") };
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);

        final CacheValidityPolicy impl = new CacheValidityPolicy();

        assertFalse(impl.mayReturnStaleWhileRevalidating(entry, now));
    }