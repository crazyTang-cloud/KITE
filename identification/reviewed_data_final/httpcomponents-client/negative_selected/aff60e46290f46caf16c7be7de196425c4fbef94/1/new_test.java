    public void testEqualsHashcodeClone() throws CloneNotSupportedException {
        HttpHost[] chain0 = { };
        HttpHost[] chain1 = { PROXY1 };
        HttpHost[] chain3 = { PROXY1, PROXY2, PROXY3 };
        HttpHost[] chain4 = { PROXY1, PROXY3, PROXY2 };

        // create some identical routes
        HttpRoute route1a = new HttpRoute(TARGET1, LOCAL41, chain3, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route1b = new HttpRoute(TARGET1, LOCAL41, chain3, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route1c = (HttpRoute) route1a.clone();

        assertEquals("1a 1a", route1a, route1a);
        assertEquals("1a 1b", route1a, route1b);
        assertEquals("1a 1c", route1a, route1c);

        assertEquals("hashcode 1a", route1a.hashCode(), route1a.hashCode());
        assertEquals("hashcode 1b", route1a.hashCode(), route1b.hashCode());
        assertEquals("hashcode 1c", route1a.hashCode(), route1c.hashCode());

        assertEquals("toString 1a", route1a.toString(), route1a.toString());
        assertEquals("toString 1b", route1a.toString(), route1b.toString());
        assertEquals("toString 1c", route1a.toString(), route1c.toString());

        // now create some differing routes
        HttpRoute route2a = new HttpRoute(TARGET2, LOCAL41, chain3, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2b = new HttpRoute(TARGET1, LOCAL42, chain3, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2c = new HttpRoute(TARGET1, LOCAL61, chain3, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2d = new HttpRoute(TARGET1, null, chain3, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2e = new HttpRoute(TARGET1, LOCAL41, (HttpHost[]) null,
                                          false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2f = new HttpRoute(TARGET1, LOCAL41, chain0, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2g = new HttpRoute(TARGET1, LOCAL41, chain1, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2h = new HttpRoute(TARGET1, LOCAL41, chain4, false,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2i = new HttpRoute(TARGET1, LOCAL41, chain3, true,
                                          TunnelType.PLAIN, LayerType.PLAIN);
        HttpRoute route2j = new HttpRoute(TARGET1, LOCAL41, chain3, false,
                                        TunnelType.TUNNELLED, LayerType.PLAIN);
        HttpRoute route2k = new HttpRoute(TARGET1, LOCAL41, chain3, false,
                                          TunnelType.PLAIN, LayerType.LAYERED);

        // check a special case first: 2f should be the same as 2e
        assertEquals("2e 2f", route2e, route2f);
        assertEquals("hashcode 2e 2f", route2e.hashCode(), route2f.hashCode());
        assertEquals("toString 2e 2f", route2e.toString(), route2f.toString());

        assertFalse("1a 2a", route1a.equals(route2a));
        assertFalse("1a 2b", route1a.equals(route2b));
        assertFalse("1a 2c", route1a.equals(route2c));
        assertFalse("1a 2d", route1a.equals(route2d));
        assertFalse("1a 2e", route1a.equals(route2e));
        assertFalse("1a 2f", route1a.equals(route2f));
        assertFalse("1a 2g", route1a.equals(route2g));
        assertFalse("1a 2h", route1a.equals(route2h));
        assertFalse("1a 2i", route1a.equals(route2i));
        assertFalse("1a 2j", route1a.equals(route2j));
        assertFalse("1a 2k", route1a.equals(route2k));

        // repeat the checks in the other direction
        // there could be problems with detecting null attributes

        assertFalse("2a 1a", route2a.equals(route1a));
        assertFalse("2b 1a", route2b.equals(route1a));
        assertFalse("2c 1a", route2c.equals(route1a));
        assertFalse("2d 1a", route2d.equals(route1a));
        assertFalse("2e 1a", route2e.equals(route1a));
        assertFalse("2f 1a", route2f.equals(route1a));
        assertFalse("2g 1a", route2g.equals(route1a));
        assertFalse("2h 1a", route2h.equals(route1a));
        assertFalse("2i 1a", route2i.equals(route1a));
        assertFalse("2j 1a", route2j.equals(route1a));
        assertFalse("2k 1a", route2k.equals(route1a));

        // don't check hashCode, it's not guaranteed to be different

        assertFalse("toString 1a 2a",
                    route1a.toString().equals(route2a.toString()));
        assertFalse("toString 1a 2b",
                    route1a.toString().equals(route2b.toString()));
        assertFalse("toString 1a 2c",
                    route1a.toString().equals(route2c.toString()));
        assertFalse("toString 1a 2d",
                    route1a.toString().equals(route2d.toString()));
        assertFalse("toString 1a 2e",
                    route1a.toString().equals(route2e.toString()));
        assertFalse("toString 1a 2f",
                    route1a.toString().equals(route2f.toString()));
        assertFalse("toString 1a 2g",
                    route1a.toString().equals(route2g.toString()));
        assertFalse("toString 1a 2h",
                    route1a.toString().equals(route2h.toString()));
        assertFalse("toString 1a 2i",
                    route1a.toString().equals(route2i.toString()));
        assertFalse("toString 1a 2j",
                    route1a.toString().equals(route2j.toString()));
        assertFalse("toString 1a 2k",
                    route1a.toString().equals(route2k.toString()));

        // now check that all of the routes are different from eachother
        // except for those that aren't :-)
        Set<HttpRoute> routes = new HashSet<HttpRoute>();
        routes.add(route1a);
        routes.add(route2a);
        routes.add(route2b);
        routes.add(route2c);
        routes.add(route2d);
        routes.add(route2e);
        //routes.add(route2f); // 2f is the same as 2e
        routes.add(route2g);
        routes.add(route2h);
        routes.add(route2i);
        routes.add(route2j);
        routes.add(route2k);
        assertEquals("some routes are equal", 11, routes.size());

        // and a run of cloning over the set
        Iterator<HttpRoute> iter = routes.iterator();
        while (iter.hasNext()) {
            HttpRoute origin = iter.next();
            HttpRoute cloned = (HttpRoute) origin.clone();
            assertEquals("clone of " + origin, origin, cloned);
            assertTrue("clone of " + origin, routes.contains(cloned));
        }

        // and don't forget toString
        Set<String> routestrings = new HashSet<String>();
        routestrings.add(route1a.toString());
        routestrings.add(route2a.toString());
        routestrings.add(route2b.toString());
        routestrings.add(route2c.toString());
        routestrings.add(route2d.toString());
        routestrings.add(route2e.toString());
        //routestrings.add(route2f.toString()); // 2f is the same as 2e
        routestrings.add(route2g.toString());
        routestrings.add(route2h.toString());
        routestrings.add(route2i.toString());
        routestrings.add(route2j.toString());
        routestrings.add(route2k.toString());
        assertEquals("some route.toString() are equal",
                     11, routestrings.size());

        // finally, compare with nonsense
        assertFalse("route equals null", route1a.equals(null));
        assertFalse("route equals string", route1a.equals("route1a"));
    }