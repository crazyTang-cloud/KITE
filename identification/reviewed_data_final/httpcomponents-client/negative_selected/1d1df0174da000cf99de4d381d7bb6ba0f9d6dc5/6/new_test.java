    public void testCacheableResponsesGoIntoCache() throws Exception {
        mockImplMethods(STORE_IN_CACHE, GET_RESPONSE_READER);
        responsePolicyAllowsCaching(true);

        responseProtocolValidationIsCalled();

        getMockResponseReader();
        responseIsTooLarge(false);
        byte[] buf = responseReaderReturnsBufferOfSize(100);

        generateCacheEntry(requestDate, responseDate, buf);
        storeInCacheWasCalled();
        responseIsGeneratedFromCache();

        replayMocks();
        HttpResponse result = impl.handleBackendResponse(host, mockRequest, requestDate,
                                                         responseDate, mockBackendResponse);
        verifyMocks();

        Assert.assertSame(mockCachedResponse, result);
    }