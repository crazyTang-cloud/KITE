    public void testEstablishRouteViaProxyTunnelUnexpectedResponse() throws Exception {
        final HttpRoute route = new HttpRoute(target, null, proxy, true);
        final HttpClientContext context = new HttpClientContext();
        final RoutedHttpRequest request = RoutedHttpRequest.adapt(new HttpGet("http://bar/test"), route);
        final ClassicHttpResponse response = new BasicClassicHttpResponse(101, "Lost");

        Mockito.when(endpoint.isConnected()).thenReturn(Boolean.TRUE);
        Mockito.when(endpoint.execute(
                Mockito.<ClassicHttpRequest>any(),
                Mockito.<HttpRequestExecutor>any(),
                Mockito.<HttpClientContext>any())).thenReturn(response);

        mainClientExec.establishRoute(endpoint, route, request, context);
    }