    public void testReleaseConnectionReusable() throws Exception {
        connHolder.setState("some state");
        connHolder.setValidFor(TimeValue.ofSeconds(100));
        connHolder.markReusable();

        connHolder.releaseConnection();

        Assert.assertTrue(connHolder.isReleased());

        Mockito.verify(endpoint, Mockito.never()).close();
        Mockito.verify(mgr).release(endpoint, "some state", TimeValue.ofSeconds(100));

        connHolder.releaseConnection();

        Mockito.verify(mgr, Mockito.times(1)).release(
                Mockito.<ConnectionEndpoint>any(), Mockito.anyObject(), Mockito.<TimeValue>any());
    }