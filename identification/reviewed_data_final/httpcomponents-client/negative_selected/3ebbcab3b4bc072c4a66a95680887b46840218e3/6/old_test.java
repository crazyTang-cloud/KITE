    public void testApparentAgeIsMaxIntIfDateHeaderNotPresent() {
        Header[] headers = {
                new BasicHeader("Server", "MockServer/1.0")
        };
        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(headers);
        assertEquals(2147483648L, impl.getApparentAgeSecs(entry));
    }