    public void testRequestParameterCheck() throws Exception {
        final HttpClientContext context = HttpClientContext.create();
        final HttpRequestInterceptor interceptor = new RequestAddCookies();
        Assertions.assertThrows(NullPointerException.class, () ->
                interceptor.process(null, null, context));
    }