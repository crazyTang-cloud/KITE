    public void testDisonnectEndpoint() throws Exception {
        final HttpClientContext context = HttpClientContext.create();

        Mockito.when(mgr.lease(route, null)).thenReturn(leaseRequest);
        Mockito.when(leaseRequest.get(
                Mockito.anyLong(), Mockito.<TimeUnit>any())).thenReturn(connectionEndpoint);

        execRuntime.acquireConnection(route, null, context);
        Assert.assertTrue(execRuntime.isConnectionAcquired());

        Mockito.when(connectionEndpoint.isConnected()).thenReturn(true);
        Assert.assertTrue(execRuntime.isConnected());

        execRuntime.connect(context);

        Mockito.verify(mgr, Mockito.never()).connect(
                Mockito.same(connectionEndpoint), Mockito.<TimeValue>any(), Mockito.<HttpClientContext>any());

        execRuntime.disconnect();

        Mockito.verify(connectionEndpoint).close();
    }