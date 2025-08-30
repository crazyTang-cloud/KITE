    public void testResponseIsFreshIfFreshnessLifetimeExceedsCurrentAge() {
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry();
        impl = new CacheValidityPolicy() {
            @Override
            public TimeValue getCurrentAge(final HttpCacheEntry e, final Instant d) {
                assertSame(entry, e);
                assertEquals(now, d);
                return TimeValue.ofSeconds(6);
            }
            @Override
            public TimeValue getFreshnessLifetime(final HttpCacheEntry e) {
                assertSame(entry, e);
                return TimeValue.ofSeconds(10);
            }
        };
        assertTrue(impl.isResponseFresh(entry, now));
    }