    public void testMalformedExpirationDateReturnsNull() {
        final Header[] headers = new Header[] { new BasicHeader("Expires", "asdf") };
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);
        assertNull(impl.getExpirationDate(entry));
    }