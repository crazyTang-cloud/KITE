    public void testResidentTimeSecondsIsTimeSinceResponseTime() {
        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(now, sixSecondsAgo);
        impl = new CacheValidityPolicy();
        assertEquals(6, impl.getResidentTimeSecs(entry, now));
    }