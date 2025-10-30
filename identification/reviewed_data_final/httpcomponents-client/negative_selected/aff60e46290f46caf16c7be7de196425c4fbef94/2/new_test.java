    public void testCstrFullRoute() {
        // create a route with all arguments and check the details
        HttpHost[] chain3 = { PROXY1, PROXY2, PROXY3 };

        HttpRoute route = new HttpRoute(TARGET1, LOCAL41, chain3, false,
                                        TunnelType.PLAIN, LayerType.PLAIN);
        assertEquals("wrong target",
                     TARGET1, route.getTargetHost());
        assertEquals("wrong local address",
                     LOCAL41, route.getLocalAddress());
        assertEquals("wrong proxy host",
                     PROXY1, route.getProxyHost());
        assertEquals("wrong hop count",
                     4, route.getHopCount());
        assertEquals("wrong hop 0",
                     PROXY1, route.getHopTarget(0));
        assertEquals("wrong hop 1",
                     PROXY2, route.getHopTarget(1));
        assertEquals("wrong hop 2",
                     PROXY3, route.getHopTarget(2));
        assertEquals("wrong hop 3",
                     TARGET1, route.getHopTarget(3));
        assertEquals("wrong flag: secured",
                     false, route.isSecure());
        assertEquals("wrong flag: tunnelled",
                     false, route.isTunnelled());
        assertEquals("wrong flag: layered",
                     false, route.isLayered());

        String routestr = route.toString();
        assertTrue("missing target in toString",
                   routestr.indexOf(TARGET1.getHostName()) >= 0);
        assertTrue("missing local address in toString",
                   routestr.indexOf(LOCAL41.toString()) >= 0);
        assertTrue("missing proxy 1 in toString",
                   routestr.indexOf(PROXY1.getHostName()) >= 0);
        assertTrue("missing proxy 2 in toString",
                   routestr.indexOf(PROXY2.getHostName()) >= 0);
        assertTrue("missing proxy 3 in toString",
                   routestr.indexOf(PROXY3.getHostName()) >= 0);
    }