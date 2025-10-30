    public void testMalformedContentLengthReturnsNegativeOne() {

        Header[] headers = new Header[] { new BasicHeader("Content-Length", "asdf") };
        CacheEntry entry = getEntry(headers);

        long length = entry.getContentLengthValue();

        Assert.assertEquals(-1, length);
    }