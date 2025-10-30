    public void testResponseDelayIsDifferenceBetweenResponseAndRequestTimes() {
        HttpCacheEntry entry = HttpTestUtils.makeCacheEntry(tenSecondsAgo, sixSecondsAgo);
        assertEquals(4, impl.getResponseDelaySecs(entry));
    }