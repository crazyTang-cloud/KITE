    public void testConnectFailover() throws Exception {
        HttpContext context = new BasicHttpContext();
        HttpParams params = new BasicHttpParams();
        HttpHost host = new HttpHost("somehost");
        InetAddress local = InetAddress.getByAddress(new byte[] {127, 0, 0, 0});
        InetAddress ip1 = InetAddress.getByAddress(new byte[] {10, 0, 0, 1});
        InetAddress ip2 = InetAddress.getByAddress(new byte[] {10, 0, 0, 2});

        Mockito.when(dnsResolver.resolve("somehost")).thenReturn(new InetAddress[] { ip1, ip2 });
        Mockito.when(plainSocketFactory.connectSocket(
                Mockito.<Socket>any(),
                Mockito.eq(new HttpInetSocketAddress(host, ip1, 80)),
                Mockito.<InetSocketAddress>any(),
                Mockito.<HttpParams>any())).thenThrow(new ConnectTimeoutException());
        Mockito.when(plainSocketFactory.connectSocket(
                Mockito.<Socket>any(),
                Mockito.eq(new HttpInetSocketAddress(host, ip2, 80)),
                Mockito.<InetSocketAddress>any(),
                Mockito.<HttpParams>any())).thenReturn(socket);

        connectionOperator.connect(conn, host, local, context, params);

        Mockito.verify(plainSocketFactory).connectSocket(socket,
                new HttpInetSocketAddress(host, ip2, 80),
                new InetSocketAddress(local, 0), params);
        Mockito.verify(conn, Mockito.times(3)).bind(socket);
    }