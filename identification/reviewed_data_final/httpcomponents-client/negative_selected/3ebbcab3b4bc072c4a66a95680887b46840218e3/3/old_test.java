    public void testMayReturnStaleWhileRevalidatingIsFalseWhenDirectiveIsAbsent() {
        Date now = new Date();

        Header[] headers = new Header[] { new BasicHeader("Cache-control", "public") };
        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);

        CacheValidityPolicy impl = new CacheValidityPolicy();

        assertFalse(impl.mayReturnStaleWhileRevalidating(entry, now));
    }