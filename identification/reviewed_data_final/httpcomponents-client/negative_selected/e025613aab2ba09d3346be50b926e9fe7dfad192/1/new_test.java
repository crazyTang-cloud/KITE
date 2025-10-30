    public void testDoesNotInvalidateGETRequest() throws Exception {
        HttpRequest request = new BasicHttpRequest("GET","/",HTTP_1_1);

        replayMocks();

        impl.flushInvalidatedCacheEntries(host, request);

        verifyMocks();
    }