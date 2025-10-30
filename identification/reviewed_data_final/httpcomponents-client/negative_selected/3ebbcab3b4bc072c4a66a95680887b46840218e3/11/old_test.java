    public void testMalformedCacheControlMaxAgeHeaderReturnsZero() {
        Header[] headers = new Header[] { new BasicHeader("Cache-Control", "max-age=asdf") };
        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);
        assertEquals(0, impl.getMaxAge(entry));
    }