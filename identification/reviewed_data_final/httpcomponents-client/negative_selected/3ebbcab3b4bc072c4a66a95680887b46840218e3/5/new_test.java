    public void testMalformedContentLengthReturnsNegativeOne() {
        final Header[] headers = new Header[] { new BasicHeader("Content-Length", "asdf") };
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);
        assertEquals(-1, impl.getContentLengthValue(entry));
    }