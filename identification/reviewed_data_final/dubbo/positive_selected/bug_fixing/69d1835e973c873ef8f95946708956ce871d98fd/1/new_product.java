    public static Map<String, String> previewRoute(String serviceName, String consumerAddress, String queryUrl, Map<String, String> serviceUrls,
            Route route, Map<String, List<String>> clusters, List<Route> routed) {
        if(null == route) {
            throw new IllegalArgumentException("Route is null.");
        }
        List<Route> routes = new ArrayList<Route>();
        routes.add(route);
        return route(serviceName, consumerAddress, queryUrl, serviceUrls, routes, clusters, routed);
    }