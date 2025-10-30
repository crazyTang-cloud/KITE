    public void testCallsSelfForExecuteOnHostRequestWithNullContext() throws Exception {
        final Counter c = new Counter();
        final HttpHost theHost = host;
        final HttpRequest theRequest = mockRequest;
        final HttpResponse theResponse = mockBackendResponse;
        impl = new CachingHttpClient(mockBackend, mockResponsePolicy, mockEntryGenerator,
                                     mockExtractor, mockCache, mockResponseGenerator, mockInvalidator,
                                     mockRequestPolicy, mockSuitabilityChecker, mockConditionalRequestBuilder,
                                     mockCacheEntryUpdater, mockResponseProtocolCompliance,
                                     mockRequestProtocolCompliance) {
            @Override
            public HttpResponse execute(HttpHost target, HttpRequest request, HttpContext context) {
                Assert.assertSame(theHost, target);
                Assert.assertSame(theRequest, request);
                Assert.assertNull(context);
                c.incr();
                return theResponse;
            }
        };

        replayMocks();
        HttpResponse result = impl.execute(host, mockRequest);
        verifyMocks();
        Assert.assertSame(mockBackendResponse, result);
        Assert.assertEquals(1, c.getCount());
    }