    public void testReleaseConnectionReusable() throws Exception {
        connHolder.setState("some state");
        connHolder.setValidFor(100, TimeUnit.SECONDS);
        connHolder.markReusable();

        connHolder.releaseConnection();

        Assert.assertTrue(connHolder.isReleased());

        Mockito.verify(endpoint, Mockito.never()).close();
        Mockito.verify(mgr).release(endpoint, "some state", 100000, TimeUnit.MILLISECONDS);

        connHolder.releaseConnection();

        Mockito.verify(mgr, Mockito.times(1)).release(
                Mockito.<ConnectionEndpoint>any(),
                Mockito.anyObject(),
                Mockito.anyLong(),
                Mockito.<TimeUnit>any());
    }