    public void testNegativeAgeHeaderValueReturnsMaxAge() {

        Header[] headers = new Header[] { new BasicHeader("Age", "-100") };
        CacheEntry entry = getEntry(headers);

        long length = entry.getAgeValue();

        Assert.assertEquals(CacheEntry.MAX_AGE, length);
    }