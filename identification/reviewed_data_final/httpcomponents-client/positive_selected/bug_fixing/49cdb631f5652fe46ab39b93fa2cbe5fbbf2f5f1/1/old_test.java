    public void testReleaseEndpointReusable() throws Exception {
        final HttpClientContext context = HttpClientContext.create();

        Mockito.when(mgr.lease(Mockito.eq(route), Mockito.<Timeout>any(), Mockito.any())).thenReturn(leaseRequest);
        Mockito.when(leaseRequest.get(
                Mockito.anyLong(), Mockito.<TimeUnit>any())).thenReturn(connectionEndpoint);

        execRuntime.acquireConnection(route, null, context);
        Assert.assertTrue(execRuntime.isConnectionAcquired());

        execRuntime.setConnectionState("some state");
        execRuntime.setConnectionValidFor(TimeValue.ofMillis(100000));
        execRuntime.markConnectionReusable();

        execRuntime.releaseConnection();

        Assert.assertFalse(execRuntime.isConnectionAcquired());

        Mockito.verify(connectionEndpoint, Mockito.never()).close();
        Mockito.verify(mgr).release(connectionEndpoint, "some state", TimeValue.ofMillis(100000));

        execRuntime.releaseConnection();

        Mockito.verify(mgr, Mockito.times(1)).release(
                Mockito.<ConnectionEndpoint>any(),
                Mockito.any(),
                Mockito.<TimeValue>any());
    }