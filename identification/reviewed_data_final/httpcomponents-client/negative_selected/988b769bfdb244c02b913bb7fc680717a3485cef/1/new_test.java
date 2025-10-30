    public void testFundamentals() throws Exception {
        final HttpRoute route = new HttpRoute(target);
        final HttpRequestWrapper request = HttpRequestWrapper.wrap(new HttpGet("/test"));
        final HttpClientContext context = HttpClientContext.create();

        final CloseableHttpResponse response = Mockito.mock(CloseableHttpResponse.class);

        Mockito.when(requestExecutor.execute(
                Mockito.eq(route),
                Mockito.<HttpRequestWrapper>any(),
                Mockito.<HttpClientContext>any(),
                Mockito.<HttpExecutionAware>any())).thenReturn(response);

        protocolExec.execute(route, request, context, execAware);

        Mockito.verify(httpProcessor).process(request, context);
        Mockito.verify(requestExecutor).execute(route, request, context, execAware);
        Mockito.verify(httpProcessor).process(response, context);

        Assert.assertEquals(new HttpHost("foo", 80), context.getTargetHost());
        Assert.assertEquals(target, context.getTargetHost());
        Assert.assertEquals(route, context.getHttpRoute());
        Assert.assertSame(request, context.getRequest());
        Assert.assertSame(response, context.getResponse());
    }