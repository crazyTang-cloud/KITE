    public void testMalformedContentLengthReturnsNegativeOne() {
        Header[] headers = new Header[] { new BasicHeader("Content-Length", "asdf") };
        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);
        assertEquals(-1, impl.getContentLengthValue(entry));
    }