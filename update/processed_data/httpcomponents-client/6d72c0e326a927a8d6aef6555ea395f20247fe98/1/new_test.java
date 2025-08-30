    public void noRetryOnConnectionTimeout() throws Exception{
        final HttpUriRequest request = new HttpGet("/");

        final DefaultHttpRequestRetryHandler retryHandler = new DefaultHttpRequestRetryHandler();

        Assert.assertFalse(retryHandler.retryRequest(request, new ConnectTimeoutException(), 3, null));
    }