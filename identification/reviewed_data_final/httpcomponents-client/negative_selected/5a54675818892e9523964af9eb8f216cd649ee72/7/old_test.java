    public void testMalformedExpirationDateReturnsNull() {
        Header[] headers = new Header[] { new BasicHeader("Expires", "asdf") };
        CacheEntry entry = getEntry(headers);

        Date expirationDate = entry.getExpirationDate();

        Assert.assertNull(expirationDate);
    }