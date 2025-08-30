    public void testResponseIsFreshIfFreshnessLifetimeExceedsCurrentAge() {
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry();
        final Date now = new Date();
        CacheValidityPolicy impl = new CacheValidityPolicy() {

            @Override
            public long getCurrentAgeSecs(HttpCacheEntry e, Date d) {
                Assert.assertSame(entry, e);
                Assert.assertEquals(now, d);
                return 6;
            }

            @Override
            public long getFreshnessLifetimeSecs(HttpCacheEntry e) {
                Assert.assertSame(entry, e);
                return 10;
            }
        };

        Assert.assertTrue(impl.isResponseFresh(entry, now));
    }