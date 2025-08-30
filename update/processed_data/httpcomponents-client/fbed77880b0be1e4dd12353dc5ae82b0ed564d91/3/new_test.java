    public void testResponseIsNotFreshIfFreshnessLifetimeEqualsCurrentAge() {
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry();
        final ResponseCacheControl responseCacheControl = ResponseCacheControl.builder().build();
        impl = new CacheValidityPolicy() {
            @Override
            public TimeValue getCurrentAge(final HttpCacheEntry e, final Instant d) {
                assertEquals(now, d);
                assertSame(entry, e);
                return TimeValue.ofSeconds(6);
            }
            @Override
            public TimeValue getFreshnessLifetime(final ResponseCacheControl cacheControl, final HttpCacheEntry e) {
                assertSame(entry, e);
                return TimeValue.ofSeconds(6);
            }
        };
        assertFalse(impl.isResponseFresh(responseCacheControl, entry, now));
    }