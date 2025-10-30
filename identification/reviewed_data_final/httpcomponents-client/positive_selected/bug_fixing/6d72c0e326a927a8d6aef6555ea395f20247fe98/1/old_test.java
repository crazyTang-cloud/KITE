    public void noRetryOnConnectionTimeout() throws Exception{

        final HttpContext context = mock(HttpContext.class);
        final HttpUriRequest request = mock(HttpUriRequest.class);

        final DefaultHttpRequestRetryHandler retryHandler = new DefaultHttpRequestRetryHandler();

        when(request.isAborted()).thenReturn(false);
        when(context.getAttribute(HttpCoreContext.HTTP_REQUEST)).thenReturn(request);

        Assert.assertFalse(retryHandler.retryRequest(new ConnectTimeoutException(),3,context));
    }