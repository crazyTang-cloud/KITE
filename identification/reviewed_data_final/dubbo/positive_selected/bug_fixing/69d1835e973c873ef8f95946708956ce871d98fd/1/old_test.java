    public void test_previewRoute() throws Exception {
        Route route = new Route();
        route.setId(1L);
        route.setService("hello.HelloService");
        route.setMatchRule("consumer.host=1.1.2.2,2.2.2.3");
        route.setFilterRule("provider.host=3.3.4.4&provider.application=morgan");
        
        {
            // no methods
            Map<String, String> preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.1.2.2:20880", "application=morgan", serviceUrls, route, clusters);
            Map<String, String> expected = new HashMap<String, String>();
            expected.put("dubbo://3.3.4.4:20880/hello.HelloService", "dubbo=2.0.0&version=1.0.0&revision=1.1.1&methods=*&application=morgan");
            assertEquals(expected, preview);
            
            // 2 methods
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.1.2.2", "application=morgan&methods=getPort,say", serviceUrls, route, clusters);
            expected = new HashMap<String, String>();
            expected.put("dubbo://3.3.4.4:20880/hello.HelloService", "dubbo=2.0.0&version=1.0.0&revision=1.1.1&methods=getPort,say&application=morgan");
            assertEquals(expected, preview);
            
            // ghost methods
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.1.2.2", "application=morgan&methods=getPort,say,ghostMethod", serviceUrls, route, clusters);
            expected = new HashMap<String, String>();
            expected.put("dubbo://3.3.4.4:20880/hello.HelloService", "dubbo=2.0.0&version=1.0.0&revision=1.1.1&methods=getPort,say,ghostMethod&application=morgan");
            assertEquals(expected, preview);
            
            // no route
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.2.3.4", "application=morgan", serviceUrls, route, clusters);
            assertEquals(serviceUrls_starMethods, preview);
            
            // no route, 2 methods
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.2.3.4", "application=morgan&methods=getPort,say", serviceUrls, route, clusters);
            assertEquals(serviceUrls, preview);
            
            // no route, ghost methods
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.2.3.4", "application=morgan&methods=getPort,say,ghostMethod", serviceUrls, route, clusters);
            assertEquals(serviceUrls_ghostMethods, preview);
        }
        
        // with cluster
        {
            route.setMatchRule("consumer.cluster = cluster1");
            
            // no method
            Map<String, String> preview = RouteUtils.previewRoute(null, "hello.HelloService", "7.7.7.7:20880", "application=morgan", serviceUrls, route, clusters);
            Map<String, String> expected = new HashMap<String, String>();
            expected.put("dubbo://3.3.4.4:20880/hello.HelloService", "dubbo=2.0.0&version=1.0.0&revision=1.1.1&methods=*&application=morgan");
            assertEquals(expected, preview);
            
            // 2 methods
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "7.7.7.7", "application=morgan&methods=getPort,say", serviceUrls, route, clusters);
            expected = new HashMap<String, String>();
            expected.put("dubbo://3.3.4.4:20880/hello.HelloService", "dubbo=2.0.0&version=1.0.0&revision=1.1.1&methods=getPort,say&application=morgan");
            assertEquals(expected, preview);
            
            // ghost method
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "7.7.7.7", "application=morgan&methods=getPort,say,ghostMethod", serviceUrls, route, clusters);
            expected = new HashMap<String, String>();
            expected.put("dubbo://3.3.4.4:20880/hello.HelloService", "dubbo=2.0.0&version=1.0.0&revision=1.1.1&methods=getPort,say,ghostMethod&application=morgan");
            assertEquals(expected, preview);
            
            // no route, no methods
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.2.3.4", "application=morgan", serviceUrls, route, clusters);
            assertEquals(serviceUrls_starMethods, preview);
            
            // no route, 2 methods
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.2.3.4", "application=morgan&methods=getPort,say", serviceUrls, route, clusters);
            assertEquals(serviceUrls, preview);
            
            preview = RouteUtils.previewRoute(null, "hello.HelloService", "1.2.3.4", "application=morgan&methods=getPort,say,ghostMethod", serviceUrls, route, clusters);
            assertEquals(serviceUrls_ghostMethods, preview);
        }
    }