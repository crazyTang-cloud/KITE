    public void testBuildUnconditionalRequestUsesRequestUri()
        throws Exception {
        final String uri = "/theURI";
        request = HttpRequestWrapper.wrap(new BasicHttpRequest("GET", uri, HttpVersion.HTTP_1_1), host);
        final HttpRequest result = impl.buildUnconditionalRequest(request, entry);
        Assert.assertEquals(uri, result.getRequestLine().getUri());
    }