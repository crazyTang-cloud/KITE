    public void testStoreInCachePutsNonVariantEntryInPlace() throws Exception {
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry();
        assertFalse(entry.hasVariants());
        final HttpHost host = new HttpHost("foo.example.com");
        final HttpRequest req = new HttpGet("http://foo.example.com/bar");
        final String key = CacheKeyGenerator.INSTANCE.generateKey(host, req);

        impl.storeInCache(key, host, req, entry);
        assertSame(entry, backing.map.get(key));
    }