    public static Map<String, String> previewRoute(ConcurrentMap<String, Map<String, Route>> routed, String serviceName, String consumerAddress, String queryUrl,
            Map<String, String> serviceUrls, Route route, Map<String, List<String>> clusters) {
        if(null == route) {
            throw new IllegalArgumentException("Route is null.");
        }
        List<Route> routes = new ArrayList<Route>();
        routes.add(route);
        return route(routed, serviceName, consumerAddress, queryUrl, serviceUrls, routes, clusters);
    }