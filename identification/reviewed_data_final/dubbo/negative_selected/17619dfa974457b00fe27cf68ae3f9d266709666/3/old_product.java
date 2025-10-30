    public static RouteRule copyWithReplace(RouteRule copy, Map<String, MatchPair> whenCondition, Map<String, MatchPair> thenCondition) {
        if(null == copy) {
            throw new NullPointerException("Argument copy is null!");
        }
        
        Map<String, MatchPair> when = new HashMap<String, RouteRule.MatchPair>();
        when.putAll(copy.getWhenCondition());
        if(whenCondition != null) {
            when.putAll(whenCondition);
        }
        
        Map<String, MatchPair> then = new HashMap<String, RouteRule.MatchPair>();
        then.putAll(copy.getThenCondition());
        if(thenCondition != null) {
            then.putAll(thenCondition);
        }
        
        return new RouteRule(when, then);
    }