    public void testMalformedCacheControlMaxAgeHeaderReturnsZero() {

        Header[] headers = new Header[] { new BasicHeader("Cache-Control", "max-age=asdf") };
        CacheEntry entry = getEntry(headers);

        long maxage = entry.getMaxAge();

        Assert.assertEquals(0, maxage);
    }