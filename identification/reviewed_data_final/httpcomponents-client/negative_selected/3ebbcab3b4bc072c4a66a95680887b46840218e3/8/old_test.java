    public void testMalformedAgeHeaderValueReturnsMaxAge() {
        Header[] headers = new Header[] { new BasicHeader("Age", "asdf") };
        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);
        assertEquals(CacheValidityPolicy.MAX_AGE, impl.getAgeValue(entry));
    }