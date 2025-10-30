    public static RouteRule copyWithRemove(RouteRule copy, Set<String> whenParams, Set<String> thenParams) {
        Map<String, MatchPair> when = new HashMap<String, RouteRule.MatchPair>();
        for(Entry<String, MatchPair> entry : copy.getWhenCondition().entrySet()) {
            if(whenParams == null || !whenParams.contains(entry.getKey())) {
                when.put(entry.getKey(), entry.getValue());
            }
        }
        
        Map<String, MatchPair> then = new HashMap<String, RouteRule.MatchPair>();
        for(Entry<String, MatchPair> entry : copy.getThenCondition().entrySet()) {
            if(thenParams ==null || !thenParams.contains(entry.getKey())) {
                then.put(entry.getKey(), entry.getValue());
            }
        }
        
        return new RouteRule(when, then);
    }