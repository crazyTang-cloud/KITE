    public void testReleaseConnectionReusable() throws Exception {
        connHolder.setState("some state");
        connHolder.setValidFor(100, TimeUnit.SECONDS);
        connHolder.markReusable();

        connHolder.releaseConnection();

        Assert.assertTrue(connHolder.isReleased());

        Mockito.verify(conn, Mockito.never()).close();
        Mockito.verify(mgr).releaseConnection(conn, "some state", 100, TimeUnit.SECONDS);

        connHolder.releaseConnection();

        Mockito.verify(mgr, Mockito.times(1)).releaseConnection(
                Mockito.<HttpClientConnection>any(),
                Mockito.anyObject(),
                Mockito.anyLong(),
                Mockito.<TimeUnit>any());
    }