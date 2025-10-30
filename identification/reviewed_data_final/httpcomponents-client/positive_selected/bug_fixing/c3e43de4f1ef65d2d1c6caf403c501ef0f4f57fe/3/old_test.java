    public void testResponseIsFreshIfFreshnessLifetimeExceedsCurrentAge() {
        CacheEntry entry = new CacheEntry();
        CacheValidityPolicy impl = new CacheValidityPolicy() {

            @Override
            public long getCurrentAgeSecs(HttpCacheEntry entry) {
                return 6;
            }

            @Override
            public long getFreshnessLifetimeSecs(HttpCacheEntry entry) {
                return 10;
            }
        };

        Assert.assertTrue(impl.isResponseFresh(entry));
    }