    public void testMayReturnStaleWhileRevalidatingIsFalseWhenDirectiveIsAbsent() {
        final HttpCacheEntry entry = HttpTestUtils.makeCacheEntry();
        final ResponseCacheControl responseCacheControl = ResponseCacheControl.builder()
                .setCachePublic(true)
                .build();

        assertFalse(impl.mayReturnStaleWhileRevalidating(responseCacheControl, entry, now));
    }