    public static Map<String, String> route(ConcurrentMap<String, Map<String, Route>> routed, String serviceName, String consumerAddress, String consumerQueryUrl,
            Map<String, String> serviceUrls, List<Route> routes, Map<String, List<String>> clusters) {
        if (serviceUrls == null || serviceUrls.size() == 0) {
            return serviceUrls;
        }
        if (routes == null || routes.isEmpty()) {
            setRoute(routed, consumerAddress, serviceName, null);
            return serviceUrls;
        }

        Map<Long, RouteRule> rules = route2RouteRule(routes, clusters);
        
        final Map<String, String> consumerSample = ParseUtils.parseQuery("consumer.", consumerQueryUrl);
        final int index = consumerAddress.lastIndexOf(":");
        final String consumerHost;
        if(consumerAddress != null && index != -1){
            consumerHost = consumerAddress.substring(0, index);
        }
        else {
            consumerHost = consumerAddress;
        }
        consumerSample.put("consumer.host", consumerHost);
        
        Map<String, Map<String, String>> url2ProviderSample = new HashMap<String, Map<String, String>>();
        for (Map.Entry<String, String> entry : serviceUrls.entrySet()) {
            URI uri;
            try {
                uri = new URI(entry.getKey());
            } catch (URISyntaxException e) {
                throw new IllegalStateException("fail to parse url(" + entry.getKey() + "):" + e.getMessage(), e);
            }
            Map<String, String> sample = new HashMap<String, String>();
            sample.putAll(ParseUtils.parseQuery("provider.", entry.getValue()));
            sample.put("provider.protocol", uri.getScheme());
            sample.put("provider.host", uri.getHost());
            sample.put("provider.port", String.valueOf(uri.getPort()));
            
            url2ProviderSample.put(entry.getKey(), sample);
        }
        
        
        Map<String, Set<String>> url2Methods = new HashMap<String, Set<String>>();
        
        // consumer可以通过consumer.methods Key指定需要的方法
        String methodsString = consumerSample.get("consumer.methods");
        String[] methods = methodsString == null || methodsString.length() == 0 ? new String[]{Route.ALL_METHOD} : methodsString.split(ParseUtils.METHOD_SPLIT);
        for (String method : methods) {
            consumerSample.put("method", method);
            // NOTE: 
            // <*方法>只配置 <no method key> 
            // method1方法匹配 <no method key> 和 <method = method1>, 此时要把<no method key>的Route的优先级降低即可
            if (routes != null && routes.size() > 0) {
                for (Route route : routes) {
                    setRoute(routed, consumerAddress, serviceName, route);
                    if (isSerivceNameMatched(route.getService(), serviceName)) {
                        RouteRule rule = rules.get(route.getId());
                        // 当满足when条件时
                        if (rule != null && RouteRuleUtils.isMatchCondition(
                                rule.getWhenCondition(), consumerSample, consumerSample)) {
                            Map<String, RouteRule.MatchPair> then = rule.getThenCondition();
                            if (then != null) {
                                Map<String, Map<String, String>> tmp = getUrlsMatchedCondition(then, consumerSample, url2ProviderSample);
                                // 如果规则的结果是空，则该规则无效，使用所有Provider
                                if (route.isForce() || ! tmp.isEmpty()){
                                    url2ProviderSample = tmp;
                                }
                            }
                        }
                    }
                }
            }
            for (String url : url2ProviderSample.keySet()) {
                Set<String> mts = url2Methods.get(url);
                if (mts == null) {
                    mts = new HashSet<String>();
                    url2Methods.put(url, mts);
                }
                mts.add(method);
            }
        } // end of for methods

        return appendMethodsToUrls(serviceUrls, url2Methods);
    }