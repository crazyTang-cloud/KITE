    public void testResponseIsFreshIfFreshnessLifetimeExceedsCurrentAge() {
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry();
        impl = new CacheValidityPolicy() {
            @Override
            public TimeValue getCurrentAge(final HttpCacheEntry e, final Date d) {
                assertSame(entry, e);
                assertEquals(DateUtils.toDate(now), d);
                return TimeValue.ofSeconds(6);
            }
            @Override
            public TimeValue getFreshnessLifetime(final HttpCacheEntry e) {
                assertSame(entry, e);
                return TimeValue.ofSeconds(10);
            }
        };
        assertTrue(impl.isResponseFresh(entry, DateUtils.toDate(now)));
    }