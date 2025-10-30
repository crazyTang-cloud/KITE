    public void testApparentAgeIsMaxIntIfDateHeaderNotPresent() {
        Header[] headers = new Header[0];
        CacheEntry entry = getEntry(headers);
        Assert.assertEquals(2147483648L, entry.getApparentAgeSecs());
    }