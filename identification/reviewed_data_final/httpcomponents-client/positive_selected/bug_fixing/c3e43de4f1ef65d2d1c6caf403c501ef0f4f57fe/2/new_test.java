    public void testResidentTimeSecondsIsTimeSinceResponseTime() {
        final Date now = new Date();
        final Date sixSecondsAgo = new Date(now.getTime() - 6 * 1000L);

        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(now, sixSecondsAgo);

        CacheValidityPolicy impl = new CacheValidityPolicy() {

            @Override
            protected Date getCurrentDate() {
                return now;
            }

        };

        Assert.assertEquals(6, impl.getResidentTimeSecs(entry, now));
    }