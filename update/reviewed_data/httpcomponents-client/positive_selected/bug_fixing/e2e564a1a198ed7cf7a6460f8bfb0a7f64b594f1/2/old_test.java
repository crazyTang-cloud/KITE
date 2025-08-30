    public void testUpgrade() throws Exception {
        HttpContext context = new BasicHttpContext();
        HttpParams params = new BasicHttpParams();
        HttpHost host = new HttpHost("somehost", -1, "https");

        Mockito.when(sslSocketFactory.createLayeredSocket(
                Mockito.<Socket>any(),
                Mockito.eq("somehost"),
                Mockito.eq(443),
                Mockito.<HttpParams>any())).thenReturn(socket);

        connectionOperator.upgrade(conn, host, context, params);

        Mockito.verify(conn).bind(socket);
    }